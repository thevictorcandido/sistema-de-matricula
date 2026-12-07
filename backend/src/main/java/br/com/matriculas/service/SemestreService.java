package br.com.matriculas.service;

import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.matriculas.exception.CampoInvalidoException;
import br.com.matriculas.exception.RecursoNaoEncontradoException;
import br.com.matriculas.exception.RegraNegocioException;
import br.com.matriculas.model.Curso;
import br.com.matriculas.model.Disciplina;
import br.com.matriculas.model.InscricaoSemestre;
import br.com.matriculas.model.OfertaDisciplina;
import br.com.matriculas.model.OfertaRequest;
import br.com.matriculas.model.OfertaResponse;
import br.com.matriculas.model.Professor;
import br.com.matriculas.model.SemestreLetivo;
import br.com.matriculas.model.SemestreRequest;
import br.com.matriculas.model.StatusOferta;
import br.com.matriculas.model.StatusSemestre;
import br.com.matriculas.repository.CursoRepository;
import br.com.matriculas.repository.DisciplinaRepository;
import br.com.matriculas.repository.InscricaoSemestreRepository;
import br.com.matriculas.repository.OfertaDisciplinaRepository;
import br.com.matriculas.repository.ProfessorRepository;
import br.com.matriculas.repository.SemestreLetivoRepository;

@Service
public class SemestreService {

	private final SemestreLetivoRepository semestreRepository;
	private final OfertaDisciplinaRepository ofertaRepository;
	private final DisciplinaRepository disciplinaRepository;
	private final CursoRepository cursoRepository;
	private final ProfessorRepository professorRepository;
	private final InscricaoSemestreRepository inscricaoRepository;
	private final CobrancaService cobrancaService;
	private final Clock relogio;

	public SemestreService(SemestreLetivoRepository semestreRepository, OfertaDisciplinaRepository ofertaRepository,
			DisciplinaRepository disciplinaRepository, CursoRepository cursoRepository,
			ProfessorRepository professorRepository, InscricaoSemestreRepository inscricaoRepository,
			CobrancaService cobrancaService, Clock relogio) {
		this.semestreRepository = semestreRepository;
		this.ofertaRepository = ofertaRepository;
		this.disciplinaRepository = disciplinaRepository;
		this.cursoRepository = cursoRepository;
		this.professorRepository = professorRepository;
		this.inscricaoRepository = inscricaoRepository;
		this.cobrancaService = cobrancaService;
		this.relogio = relogio;
	}

	public List<SemestreLetivo> listar() {
		return semestreRepository.findAllByOrderByCodigoDesc();
	}

	public SemestreLetivo buscarPorId(String id) {
		return semestreRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Semestre letivo não encontrado."));
	}

	public SemestreLetivo criar(SemestreRequest request) {
		String codigo = request.codigo().trim().toUpperCase();
		Optional<SemestreLetivo> existente = semestreRepository.findByCodigo(codigo);
		if (existente.isPresent()) {
			throw new CampoInvalidoException("codigo", "Já existe um semestre cadastrado com este código.", true);
		}
		StatusSemestre statusInicial = Boolean.TRUE.equals(request.abrirImediatamente())
				? StatusSemestre.MATRICULAS_ABERTAS
				: StatusSemestre.PLANEJADO;
		SemestreLetivo semestre = new SemestreLetivo(codigo, request.inicioMatricula(), request.fimMatricula(),
				statusInicial);
		return semestreRepository.save(semestre);
	}

	public SemestreLetivo abrirMatriculas(String semestreId) {
		SemestreLetivo semestre = buscarPorId(semestreId);
		semestre.abrirMatriculas();
		return semestreRepository.save(semestre);
	}

	/**
	 * Encerra o período de matrículas e consolida todas as turmas do currículo:
	 * >= 3 alunos inscritos -> ATIVA; < 3 alunos inscritos -> CANCELADA.
	 * Atualiza os comprovantes dos alunos e emite notificação consolidada ao sistema de cobranças.
	 */
	@Transactional
	public SemestreLetivo encerrarMatriculas(String semestreId) {
		SemestreLetivo semestre = buscarPorId(semestreId);
		semestre.encerrarMatriculas();
		semestre = semestreRepository.save(semestre);

		List<OfertaDisciplina> ofertas = ofertaRepository.findBySemestreId(semestreId);
		Map<String, StatusOferta> statusPorOferta = new HashMap<>();
		for (OfertaDisciplina oferta : ofertas) {
			StatusOferta novoStatus = oferta.consolidarNoEncerramento();
			statusPorOferta.put(oferta.getId(), novoStatus);
		}
		if (!ofertas.isEmpty()) {
			ofertaRepository.saveAll(ofertas);
		}

		Instant agora = Instant.now(relogio);
		List<InscricaoSemestre> inscricoes = inscricaoRepository.findBySemestreId(semestreId);
		for (InscricaoSemestre inscricao : inscricoes) {
			inscricao.consolidarItens(statusPorOferta, agora);
			inscricaoRepository.save(inscricao);
			cobrancaService.registrarNotificacao(inscricao, semestre.getCodigo(),
					"Consolidação de encerramento do período de matrículas (" + semestre.getCodigo() + ")");
		}
		return semestre;
	}

	public List<OfertaResponse> listarOfertasDoSemestre(String semestreId) {
		SemestreLetivo semestre = buscarPorId(semestreId);
		List<OfertaDisciplina> ofertas = ofertaRepository.findBySemestreId(semestreId);
		return enriquecerOfertas(ofertas, Map.of(semestre.getId(), semestre));
	}

	public OfertaResponse criarOferta(String semestreId, OfertaRequest request) {
		SemestreLetivo semestre = buscarPorId(semestreId);
		if (semestre.getStatus() == StatusSemestre.ENCERRADO) {
			throw new RegraNegocioException("Não é possível adicionar ofertas a um semestre já encerrado.");
		}
		Disciplina disciplina = disciplinaRepository.findById(request.disciplinaId())
				.orElseThrow(() -> new CampoInvalidoException("disciplinaId", "Disciplina não encontrada.", false));
		if (!disciplina.isAtivaCatalogo()) {
			throw new RegraNegocioException("Esta disciplina está inativa no catálogo e não pode ser ofertada.");
		}
		Professor professor = professorRepository.buscarDocentePorId(request.professorId())
				.orElseThrow(() -> new CampoInvalidoException("professorId", "Professor não encontrado.", false));

		if (ofertaRepository.existsBySemestreIdAndDisciplinaId(semestreId, disciplina.getId())) {
			throw new CampoInvalidoException("disciplinaId",
					"Esta disciplina já faz parte do currículo deste semestre.", true);
		}

		OfertaDisciplina oferta = new OfertaDisciplina(semestreId, disciplina.getId(), disciplina.getCursoId(),
				professor.getId(), request.horario().trim());
		OfertaDisciplina salva = ofertaRepository.save(oferta);
		Curso curso = cursoRepository.findById(disciplina.getCursoId()).orElse(null);
		return OfertaResponse.de(salva, semestre, disciplina, curso, professor);
	}

	public void removerOferta(String semestreId, String ofertaId) {
		SemestreLetivo semestre = buscarPorId(semestreId);
		if (semestre.getStatus() == StatusSemestre.ENCERRADO) {
			throw new RegraNegocioException("Não é possível alterar o currículo de um semestre já encerrado.");
		}
		OfertaDisciplina oferta = ofertaRepository.findById(ofertaId)
				.filter(o -> o.getSemestreId().equals(semestreId))
				.orElseThrow(() -> new RecursoNaoEncontradoException("Oferta de disciplina não encontrada."));
		if (oferta.getTotalMatriculados() > 0) {
			throw new RegraNegocioException("Não é possível remover uma oferta que já possui alunos inscritos.");
		}
		ofertaRepository.delete(oferta);
	}

	public List<OfertaResponse> enriquecerOfertas(List<OfertaDisciplina> ofertas,
			Map<String, SemestreLetivo> semestresConhecidos) {
		if (ofertas.isEmpty()) {
			return List.of();
		}
		Set<String> idsDisciplinas = ofertas.stream().map(OfertaDisciplina::getDisciplinaId)
				.collect(Collectors.toSet());
		Set<String> idsCursos = ofertas.stream().map(OfertaDisciplina::getCursoId).collect(Collectors.toSet());
		Set<String> idsProfessores = ofertas.stream().map(OfertaDisciplina::getProfessorId)
				.collect(Collectors.toSet());

		Map<String, Disciplina> disciplinasPorId = disciplinaRepository.findAllById(idsDisciplinas).stream()
				.collect(Collectors.toMap(Disciplina::getId, Function.identity()));
		Map<String, Curso> cursosPorId = cursoRepository.findAllById(idsCursos).stream()
				.collect(Collectors.toMap(Curso::getId, Function.identity()));
		Map<String, Professor> professoresPorId = professorRepository.findAllById(idsProfessores).stream()
				.collect(Collectors.toMap(Professor::getId, Function.identity()));

		Map<String, SemestreLetivo> semestresPorId = new HashMap<>(semestresConhecidos);
		Set<String> semestresFaltantes = ofertas.stream()
				.map(OfertaDisciplina::getSemestreId)
				.filter(id -> !semestresPorId.containsKey(id))
				.collect(Collectors.toSet());
		if (!semestresFaltantes.isEmpty()) {
			semestreRepository.findAllById(semestresFaltantes)
					.forEach(s -> semestresPorId.put(s.getId(), s));
		}

		return ofertas.stream()
				.map(o -> OfertaResponse.de(
						o,
						semestresPorId.get(o.getSemestreId()),
						disciplinasPorId.get(o.getDisciplinaId()),
						cursosPorId.get(o.getCursoId()),
						professoresPorId.get(o.getProfessorId())))
				.sorted(Comparator.comparing(
						(OfertaResponse r) -> r.disciplinaCodigo() != null ? r.disciplinaCodigo() : ""))
				.toList();
	}

}
