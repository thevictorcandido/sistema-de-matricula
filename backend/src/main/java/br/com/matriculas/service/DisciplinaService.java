package br.com.matriculas.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import br.com.matriculas.exception.CampoInvalidoException;
import br.com.matriculas.exception.RecursoNaoEncontradoException;
import br.com.matriculas.exception.RegraNegocioException;
import br.com.matriculas.model.Curso;
import br.com.matriculas.model.Disciplina;
import br.com.matriculas.model.DisciplinaRequest;
import br.com.matriculas.model.DisciplinaResponse;
import br.com.matriculas.repository.CursoRepository;
import br.com.matriculas.repository.DisciplinaRepository;
import br.com.matriculas.repository.OfertaDisciplinaRepository;

@Service
public class DisciplinaService {

	private final DisciplinaRepository disciplinaRepository;
	private final CursoRepository cursoRepository;
	private final OfertaDisciplinaRepository ofertaRepository;

	public DisciplinaService(DisciplinaRepository disciplinaRepository, CursoRepository cursoRepository,
			OfertaDisciplinaRepository ofertaRepository) {
		this.disciplinaRepository = disciplinaRepository;
		this.cursoRepository = cursoRepository;
		this.ofertaRepository = ofertaRepository;
	}

	public List<DisciplinaResponse> listar(String cursoId) {
		List<Disciplina> disciplinas = (cursoId != null && !cursoId.isBlank())
				? disciplinaRepository.findByCursoIdOrderByCodigoAsc(cursoId)
				: disciplinaRepository.findAllByOrderByCodigoAsc();
		if (disciplinas.isEmpty()) {
			return List.of();
		}
		Set<String> idsCursos = disciplinas.stream().map(Disciplina::getCursoId).collect(Collectors.toSet());
		Map<String, Curso> cursosPorId = cursoRepository.findAllById(idsCursos).stream()
				.collect(Collectors.toMap(Curso::getId, Function.identity()));
		return disciplinas.stream()
				.map(d -> DisciplinaResponse.de(d, cursosPorId.get(d.getCursoId())))
				.toList();
	}

	public DisciplinaResponse criar(DisciplinaRequest request) {
		Curso curso = validarCurso(request.cursoId());
		String codigo = request.codigo().trim().toUpperCase();
		validarCodigoUnico(codigo, null);
		Disciplina disciplina = new Disciplina(codigo, request.nome().trim(), request.creditos(),
				request.valorMatricula(), curso.getId());
		if (request.ativaCatalogo() != null) {
			disciplina.setAtivaCatalogo(request.ativaCatalogo());
		}
		return DisciplinaResponse.de(disciplinaRepository.save(disciplina), curso);
	}

	public DisciplinaResponse atualizar(String id, DisciplinaRequest request) {
		Disciplina disciplina = buscarPorId(id);
		Curso curso = validarCurso(request.cursoId());
		String codigo = request.codigo().trim().toUpperCase();
		validarCodigoUnico(codigo, id);
		boolean ativa = request.ativaCatalogo() != null ? request.ativaCatalogo() : disciplina.isAtivaCatalogo();
		disciplina.atualizar(codigo, request.nome().trim(), request.creditos(), request.valorMatricula(),
				curso.getId(), ativa);
		return DisciplinaResponse.de(disciplinaRepository.save(disciplina), curso);
	}

	public void excluir(String id) {
		Disciplina disciplina = buscarPorId(id);
		if (ofertaRepository.countByDisciplinaId(id) > 0) {
			throw new RegraNegocioException(
					"Não é possível excluir uma disciplina que já foi ofertada em currículo semestral.");
		}
		disciplinaRepository.delete(disciplina);
	}

	public Disciplina buscarPorId(String id) {
		return disciplinaRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada."));
	}

	private Curso validarCurso(String cursoId) {
		return cursoRepository.findById(cursoId)
				.orElseThrow(() -> new CampoInvalidoException("cursoId", "Curso selecionado não existe.", false));
	}

	private void validarCodigoUnico(String codigo, String idIgnorado) {
		Optional<Disciplina> existente = disciplinaRepository.findByCodigo(codigo);
		if (existente.isPresent() && !existente.get().getId().equals(idIgnorado)) {
			throw new CampoInvalidoException("codigo", "Já existe uma disciplina com este código.", true);
		}
	}

}
