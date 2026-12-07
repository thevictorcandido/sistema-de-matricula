package br.com.matriculas.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import br.com.matriculas.exception.CampoInvalidoException;
import br.com.matriculas.exception.RecursoNaoEncontradoException;
import br.com.matriculas.exception.RegraNegocioException;
import br.com.matriculas.model.Curso;
import br.com.matriculas.model.CursoRequest;
import br.com.matriculas.repository.AlunoRepository;
import br.com.matriculas.repository.CursoRepository;
import br.com.matriculas.repository.DisciplinaRepository;

@Service
public class CursoService {

	private final CursoRepository cursoRepository;
	private final DisciplinaRepository disciplinaRepository;
	private final AlunoRepository alunoRepository;

	public CursoService(CursoRepository cursoRepository, DisciplinaRepository disciplinaRepository,
			AlunoRepository alunoRepository) {
		this.cursoRepository = cursoRepository;
		this.disciplinaRepository = disciplinaRepository;
		this.alunoRepository = alunoRepository;
	}

	public List<Curso> listar() {
		return cursoRepository.findAllByOrderByCodigoAsc();
	}

	public Curso criar(CursoRequest request) {
		String codigo = normalizarCodigo(request.codigo());
		validarCodigoUnico(codigo, null);
		Curso curso = new Curso(codigo, request.nome().trim(), request.creditosTotais());
		return cursoRepository.save(curso);
	}

	public Curso atualizar(String id, CursoRequest request) {
		Curso curso = buscarPorId(id);
		String codigo = normalizarCodigo(request.codigo());
		validarCodigoUnico(codigo, id);
		curso.atualizar(codigo, request.nome().trim(), request.creditosTotais());
		return cursoRepository.save(curso);
	}

	public void excluir(String id) {
		Curso curso = buscarPorId(id);
		if (disciplinaRepository.countByCursoId(id) > 0) {
			throw new RegraNegocioException("Não é possível excluir um curso que possui disciplinas cadastradas.");
		}
		if (alunoRepository.contarPorCursoId(id) > 0) {
			throw new RegraNegocioException("Não é possível excluir um curso que possui alunos vinculados.");
		}
		cursoRepository.delete(curso);
	}

	public Curso buscarPorId(String id) {
		return cursoRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado."));
	}

	private void validarCodigoUnico(String codigo, String idIgnorado) {
		Optional<Curso> existente = cursoRepository.findByCodigo(codigo);
		if (existente.isPresent() && !existente.get().getId().equals(idIgnorado)) {
			throw new CampoInvalidoException("codigo", "Já existe um curso com este código.", true);
		}
	}

	private static String normalizarCodigo(String codigo) {
		return codigo.trim().toUpperCase();
	}

}
