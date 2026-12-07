package br.com.matriculas.service;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.project;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;

import java.time.Instant;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import br.com.matriculas.exception.RecursoNaoEncontradoException;
import br.com.matriculas.model.Aluno;
import br.com.matriculas.model.AlunoMatriculadoResponse;
import br.com.matriculas.model.Curso;
import br.com.matriculas.model.OfertaDisciplina;
import br.com.matriculas.model.OfertaResponse;
import br.com.matriculas.model.SemestreLetivo;
import br.com.matriculas.model.StatusItemMatricula;
import br.com.matriculas.model.TipoOpcao;
import br.com.matriculas.repository.AlunoRepository;
import br.com.matriculas.repository.CursoRepository;
import br.com.matriculas.repository.OfertaDisciplinaRepository;
import br.com.matriculas.repository.SemestreLetivoRepository;

@Service
public class ProfessorService {

	private static final List<String> STATUS_ATIVOS = List.of(
			StatusItemMatricula.MATRICULADA.name(), StatusItemMatricula.CONFIRMADA.name());

	private final OfertaDisciplinaRepository ofertaRepository;
	private final SemestreLetivoRepository semestreRepository;
	private final AlunoRepository alunoRepository;
	private final CursoRepository cursoRepository;
	private final SemestreService semestreService;
	private final MongoTemplate mongoTemplate;

	public ProfessorService(OfertaDisciplinaRepository ofertaRepository, SemestreLetivoRepository semestreRepository,
			AlunoRepository alunoRepository, CursoRepository cursoRepository, SemestreService semestreService,
			MongoTemplate mongoTemplate) {
		this.ofertaRepository = ofertaRepository;
		this.semestreRepository = semestreRepository;
		this.alunoRepository = alunoRepository;
		this.cursoRepository = cursoRepository;
		this.semestreService = semestreService;
		this.mongoTemplate = mongoTemplate;
	}

	public List<OfertaResponse> listarOfertas(String professorId, String semestreId) {
		List<OfertaDisciplina> ofertas = (semestreId != null && !semestreId.isBlank())
				? ofertaRepository.findBySemestreIdAndProfessorId(semestreId, professorId)
				: ofertaRepository.findByProfessorId(professorId);
		Map<String, SemestreLetivo> semestres = semestreRepository.findAllById(
				ofertas.stream().map(OfertaDisciplina::getSemestreId).collect(Collectors.toSet())).stream()
				.collect(Collectors.toMap(SemestreLetivo::getId, Function.identity()));
		return semestreService.enriquecerOfertas(ofertas, semestres);
	}

	/**
	 * Lista os alunos matriculados na turma com um Aggregation Pipeline sobre o índice multikey
	 * (itens.ofertaDisciplinaId + itens.status): $match -> $unwind -> $match -> $project.
	 * Os dados dos alunos vêm numa segunda consulta em lote (findAllById), sem N+1.
	 */
	public List<AlunoMatriculadoResponse> listarAlunosDaOferta(String professorId, String ofertaId) {
		OfertaDisciplina oferta = ofertaRepository.findById(ofertaId)
				.filter(o -> o.getProfessorId().equals(professorId))
				.orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada entre as suas turmas."));

		Criteria itemAtivoNaOferta = Criteria.where("itens.ofertaDisciplinaId").is(oferta.getId())
				.and("itens.status").in(STATUS_ATIVOS);

		Aggregation pipeline = newAggregation(
				match(Criteria.where("semestreId").is(oferta.getSemestreId())
						.and("itens.ofertaDisciplinaId").is(oferta.getId())),
				unwind("itens"),
				match(itemAtivoNaOferta),
				project("alunoId")
						.and("itens.tipoOpcao").as("tipoOpcao")
						.and("itens.status").as("status")
						.and("itens.dataRegistro").as("dataRegistro"));

		List<Document> linhas = mongoTemplate.aggregate(pipeline, "inscricoes", Document.class).getMappedResults();
		if (linhas.isEmpty()) {
			return List.of();
		}

		Set<String> idsAlunos = linhas.stream().map(d -> d.getString("alunoId")).collect(Collectors.toSet());
		Map<String, Aluno> alunosPorId = alunoRepository.findAllById(idsAlunos).stream()
				.collect(Collectors.toMap(Aluno::getId, Function.identity()));
		Map<String, String> cursosPorId = cursoRepository.findAllById(
				alunosPorId.values().stream().map(Aluno::getCursoId).collect(Collectors.toSet())).stream()
				.collect(Collectors.toMap(Curso::getId, Curso::getNome));

		return linhas.stream()
				.map(linha -> {
					Aluno aluno = alunosPorId.get(linha.getString("alunoId"));
					Object data = linha.get("dataRegistro");
					Instant dataRegistro = data instanceof Date d ? d.toInstant() : null;
					return new AlunoMatriculadoResponse(
							linha.getString("alunoId"),
							aluno != null ? aluno.getNome() : "Aluno removido",
							aluno != null ? aluno.getMatricula() : null,
							aluno != null ? aluno.getEmail() : null,
							aluno != null ? cursosPorId.get(aluno.getCursoId()) : null,
							TipoOpcao.valueOf(linha.getString("tipoOpcao")),
							StatusItemMatricula.valueOf(linha.getString("status")),
							dataRegistro);
				})
				.sorted(Comparator.comparing(AlunoMatriculadoResponse::nome))
				.toList();
	}

}
