package br.com.matriculas.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.matriculas.exception.RecursoNaoEncontradoException;
import br.com.matriculas.exception.RegraNegocioException;
import br.com.matriculas.model.Aluno;
import br.com.matriculas.model.Disciplina;
import br.com.matriculas.model.InscricaoResponse;
import br.com.matriculas.model.InscricaoSemestre;
import br.com.matriculas.model.ItemMatricula;
import br.com.matriculas.model.MatriculaItemRequest;
import br.com.matriculas.model.NotificacaoCobranca;
import br.com.matriculas.model.OfertaDisciplina;
import br.com.matriculas.model.SemestreLetivo;
import br.com.matriculas.model.StatusOferta;
import br.com.matriculas.model.TipoOpcao;
import br.com.matriculas.repository.AlunoRepository;
import br.com.matriculas.repository.DisciplinaRepository;
import br.com.matriculas.repository.InscricaoSemestreRepository;
import br.com.matriculas.repository.NotificacaoCobrancaRepository;
import br.com.matriculas.repository.OfertaDisciplinaRepository;
import br.com.matriculas.repository.SemestreLetivoRepository;

@Service
public class MatriculaService {

	private final InscricaoSemestreRepository inscricaoRepository;
	private final OfertaDisciplinaRepository ofertaRepository;
	private final DisciplinaRepository disciplinaRepository;
	private final SemestreLetivoRepository semestreRepository;
	private final AlunoRepository alunoRepository;
	private final NotificacaoCobrancaRepository cobrancaRepository;
	private final CobrancaService cobrancaService;
	private final MongoTemplate mongoTemplate;
	private final Clock relogio;

	public MatriculaService(InscricaoSemestreRepository inscricaoRepository,
			OfertaDisciplinaRepository ofertaRepository, DisciplinaRepository disciplinaRepository,
			SemestreLetivoRepository semestreRepository, AlunoRepository alunoRepository,
			NotificacaoCobrancaRepository cobrancaRepository, CobrancaService cobrancaService,
			MongoTemplate mongoTemplate, Clock relogio) {
		this.inscricaoRepository = inscricaoRepository;
		this.ofertaRepository = ofertaRepository;
		this.disciplinaRepository = disciplinaRepository;
		this.semestreRepository = semestreRepository;
		this.alunoRepository = alunoRepository;
		this.cobrancaRepository = cobrancaRepository;
		this.cobrancaService = cobrancaService;
		this.mongoTemplate = mongoTemplate;
		this.relogio = relogio;
	}

	public InscricaoResponse consultarInscricao(String alunoId, String semestreId) {
		SemestreLetivo semestre = buscarSemestre(semestreId);
		return inscricaoRepository.findByAlunoIdAndSemestreId(alunoId, semestreId)
				.map(inscricao -> InscricaoResponse.de(inscricao, semestre,
						buscarUltimoProtocolo(alunoId, semestreId)))
				.orElseGet(() -> InscricaoResponse.vazia(alunoId, semestre));
	}

	@Transactional
	public InscricaoResponse matricular(String alunoId, String semestreId, MatriculaItemRequest request) {
		Aluno aluno = alunoRepository.buscarDiscentePorId(alunoId)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado."));
		SemestreLetivo semestre = buscarSemestre(semestreId);
		validarPeriodoAberto(semestre);

		OfertaDisciplina oferta = ofertaRepository.findById(request.ofertaDisciplinaId())
				.filter(o -> o.getSemestreId().equals(semestreId))
				.orElseThrow(() -> new RecursoNaoEncontradoException(
						"Oferta de disciplina não encontrada neste semestre."));

		Disciplina disciplina = disciplinaRepository.findById(oferta.getDisciplinaId())
				.orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada."));

		if (request.tipoOpcao() == TipoOpcao.OBRIGATORIA && !disciplina.getCursoId().equals(aluno.getCursoId())) {
			throw new RegraNegocioException(
					"Disciplinas de 1ª opção (obrigatórias) devem pertencer ao seu curso. Escolha como alternativa (optativa).");
		}

		Instant agora = Instant.now(relogio);
		InscricaoSemestre inscricao = inscricaoRepository.findByAlunoIdAndSemestreId(alunoId, semestreId)
				.orElseGet(() -> new InscricaoSemestre(alunoId, semestreId, agora));

		ItemMatricula novoItem = new ItemMatricula(oferta.getId(), disciplina.getCodigo(), disciplina.getNome(),
				disciplina.getCreditos(), disciplina.getValorMatricula(), request.tipoOpcao(), agora);
		// Valida limite 4 + 2 e duplicidade antes de reservar vaga atomicamente no banco
		inscricao.adicionarDisciplina(novoItem, agora);

		reservarVagaAtomicamente(oferta);

		try {
			InscricaoSemestre salva = inscricaoRepository.save(inscricao);
			NotificacaoCobranca notificacao = cobrancaService.registrarNotificacao(salva, semestre.getCodigo(),
					"Matrícula efetuada em " + disciplina.getCodigo() + " (" + semestre.getCodigo() + ")");
			return InscricaoResponse.de(salva, semestre, notificacao.getProtocolo());
		} catch (RuntimeException erroPersistencia) {
			liberarVagaAtomicamente(oferta.getId(), semestreId);
			throw erroPersistencia;
		}
	}

	@Transactional
	public InscricaoResponse cancelarDisciplina(String alunoId, String semestreId, String ofertaDisciplinaId) {
		SemestreLetivo semestre = buscarSemestre(semestreId);
		validarPeriodoAberto(semestre);

		InscricaoSemestre inscricao = inscricaoRepository.findByAlunoIdAndSemestreId(alunoId, semestreId)
				.orElseThrow(() -> new RecursoNaoEncontradoException(
						"Você não possui matrícula registrada neste semestre."));

		OfertaDisciplina oferta = ofertaRepository.findById(ofertaDisciplinaId)
				.filter(o -> o.getSemestreId().equals(semestreId))
				.orElseThrow(() -> new RecursoNaoEncontradoException("Oferta de disciplina não encontrada."));

		Instant agora = Instant.now(relogio);
		inscricao.cancelarDisciplina(ofertaDisciplinaId, agora);
		InscricaoSemestre salva = inscricaoRepository.save(inscricao);

		liberarVagaAtomicamente(oferta.getId(), semestreId);

		String codigoDisciplina = disciplinaRepository.findById(oferta.getDisciplinaId())
				.map(Disciplina::getCodigo)
				.orElse(ofertaDisciplinaId);

		NotificacaoCobranca notificacao = cobrancaService.registrarNotificacao(salva, semestre.getCodigo(),
				"Cancelamento de matrícula em " + codigoDisciplina + " (" + semestre.getCodigo() + ")");
		return InscricaoResponse.de(salva, semestre, notificacao.getProtocolo());
	}

	private void reservarVagaAtomicamente(OfertaDisciplina oferta) {
		Query filtroAtomico = new Query(Criteria.where("_id").is(oferta.getId())
				.and("status").is(StatusOferta.ABERTA)
				.and("totalMatriculados").lt(oferta.getMaximoAlunos()));
		Update incremento = new Update().inc("totalMatriculados", 1);

		OfertaDisciplina atualizada = mongoTemplate.findAndModify(
				filtroAtomico,
				incremento,
				FindAndModifyOptions.options().returnNew(true),
				OfertaDisciplina.class);

		if (atualizada == null) {
			throw new RegraNegocioException(
					"Inscrições encerradas para esta disciplina (limite máximo de 60 alunos atingido ou turma fechada).");
		}

		if (atualizada.getTotalMatriculados() >= atualizada.getMaximoAlunos()) {
			Query filtroFechamento = new Query(Criteria.where("_id").is(oferta.getId())
					.and("totalMatriculados").gte(atualizada.getMaximoAlunos()));
			mongoTemplate.updateFirst(filtroFechamento, new Update().set("status", StatusOferta.LOTADA),
					OfertaDisciplina.class);
		}
	}

	private void liberarVagaAtomicamente(String ofertaId, String semestreId) {
		Query filtro = new Query(Criteria.where("_id").is(ofertaId)
				.and("semestreId").is(semestreId)
				.and("totalMatriculados").gt(0));
		Update decremento = new Update()
				.inc("totalMatriculados", -1)
				.set("status", StatusOferta.ABERTA);
		mongoTemplate.findAndModify(filtro, decremento, OfertaDisciplina.class);
	}

	private SemestreLetivo buscarSemestre(String semestreId) {
		return semestreRepository.findById(semestreId)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Semestre letivo não encontrado."));
	}

	private void validarPeriodoAberto(SemestreLetivo semestre) {
		if (!semestre.aceitaAlteracaoMatricula(LocalDate.now(relogio))) {
			throw new RegraNegocioException(
					"Fora do período de matrículas aberto deste semestre. Não é permitido incluir ou cancelar disciplinas.");
		}
	}

	private String buscarUltimoProtocolo(String alunoId, String semestreId) {
		return cobrancaRepository.findByAlunoIdOrderByCriadaEmDesc(alunoId).stream()
				.filter(c -> semestreId.equals(c.getSemestreId()))
				.map(NotificacaoCobranca::getProtocolo)
				.findFirst()
				.orElse(null);
	}

}
