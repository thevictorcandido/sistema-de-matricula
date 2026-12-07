package br.com.matriculas.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.matriculas.exception.CampoInvalidoException;
import br.com.matriculas.exception.RecursoNaoEncontradoException;
import br.com.matriculas.model.Aluno;
import br.com.matriculas.model.AlunoRequest;
import br.com.matriculas.model.Curso;
import br.com.matriculas.model.Professor;
import br.com.matriculas.model.ProfessorRequest;
import br.com.matriculas.model.Usuario;
import br.com.matriculas.model.UsuarioResponse;
import br.com.matriculas.repository.AlunoRepository;
import br.com.matriculas.repository.CursoRepository;
import br.com.matriculas.repository.ProfessorRepository;
import br.com.matriculas.repository.UsuarioRepository;

@Service
public class UsuarioService {

	private static final int TAMANHO_MINIMO_SENHA = 6;

	private final UsuarioRepository usuarioRepository;
	private final ProfessorRepository professorRepository;
	private final AlunoRepository alunoRepository;
	private final CursoRepository cursoRepository;
	private final PasswordEncoder passwordEncoder;

	public UsuarioService(UsuarioRepository usuarioRepository, ProfessorRepository professorRepository,
			AlunoRepository alunoRepository, CursoRepository cursoRepository, PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.professorRepository = professorRepository;
		this.alunoRepository = alunoRepository;
		this.cursoRepository = cursoRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public List<UsuarioResponse> listarProfessores() {
		return professorRepository.listarTodosOrdenados().stream()
				.map(p -> UsuarioResponse.de(p, null))
				.toList();
	}

	public UsuarioResponse criarProfessor(ProfessorRequest request) {
		validarSenhaObrigatoria(request.senha());
		String login = normalizarLogin(request.login());
		validarLoginUnico(login, null);
		String registro = request.registroFuncional().trim().toUpperCase();
		validarRegistroUnico(registro, null);

		Professor professor = new Professor(
				login,
				passwordEncoder.encode(request.senha()),
				request.nome().trim(),
				request.email().trim().toLowerCase(),
				registro,
				request.titulacao().trim());
		return UsuarioResponse.de(professorRepository.save(professor), null);
	}

	public UsuarioResponse atualizarProfessor(String id, ProfessorRequest request) {
		Professor professor = professorRepository.buscarDocentePorId(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado."));
		String login = normalizarLogin(request.login());
		validarLoginUnico(login, id);
		String registro = request.registroFuncional().trim().toUpperCase();
		validarRegistroUnico(registro, id);

		professor.setLogin(login);
		professor.atualizarDocente(
				request.nome().trim(),
				request.email().trim().toLowerCase(),
				registro,
				request.titulacao().trim());
		aplicarNovaSenhaSeInformada(professor, request.senha());
		return UsuarioResponse.de(professorRepository.save(professor), null);
	}

	public List<UsuarioResponse> listarAlunos() {
		List<Aluno> alunos = alunoRepository.listarTodosOrdenados();
		if (alunos.isEmpty()) {
			return List.of();
		}
		Set<String> idsCursos = alunos.stream().map(Aluno::getCursoId).collect(Collectors.toSet());
		Map<String, String> nomesCursoPorId = cursoRepository.findAllById(idsCursos).stream()
				.collect(Collectors.toMap(Curso::getId, Curso::getNome));
		return alunos.stream()
				.map(a -> UsuarioResponse.de(a, nomesCursoPorId.get(a.getCursoId())))
				.toList();
	}

	public UsuarioResponse criarAluno(AlunoRequest request) {
		validarSenhaObrigatoria(request.senha());
		Curso curso = validarCurso(request.cursoId());
		String login = normalizarLogin(request.login());
		validarLoginUnico(login, null);
		String matricula = request.matricula().trim();
		validarMatriculaUnica(matricula, null);

		Aluno aluno = new Aluno(
				login,
				passwordEncoder.encode(request.senha()),
				request.nome().trim(),
				request.email().trim().toLowerCase(),
				matricula,
				curso.getId());
		return UsuarioResponse.de(alunoRepository.save(aluno), curso.getNome());
	}

	public UsuarioResponse atualizarAluno(String id, AlunoRequest request) {
		Aluno aluno = alunoRepository.buscarDiscentePorId(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado."));
		Curso curso = validarCurso(request.cursoId());
		String login = normalizarLogin(request.login());
		validarLoginUnico(login, id);
		String matricula = request.matricula().trim();
		validarMatriculaUnica(matricula, id);

		aluno.setLogin(login);
		aluno.atualizarDiscente(
				request.nome().trim(),
				request.email().trim().toLowerCase(),
				matricula,
				curso.getId());
		aplicarNovaSenhaSeInformada(aluno, request.senha());
		return UsuarioResponse.de(alunoRepository.save(aluno), curso.getNome());
	}

	private void validarSenhaObrigatoria(String senha) {
		if (senha == null || senha.trim().length() < TAMANHO_MINIMO_SENHA) {
			throw new CampoInvalidoException("senha", "A senha deve ter pelo menos 6 caracteres.", false);
		}
	}

	private void aplicarNovaSenhaSeInformada(Usuario usuario, String senha) {
		if (senha != null && !senha.isBlank()) {
			if (senha.trim().length() < TAMANHO_MINIMO_SENHA) {
				throw new CampoInvalidoException("senha", "A senha deve ter pelo menos 6 caracteres.", false);
			}
			usuario.atualizarSenhaHash(passwordEncoder.encode(senha));
		}
	}

	private Curso validarCurso(String cursoId) {
		return cursoRepository.findById(cursoId)
				.orElseThrow(() -> new CampoInvalidoException("cursoId", "Curso selecionado não existe.", false));
	}

	private void validarLoginUnico(String login, String idIgnorado) {
		Optional<Usuario> existente = usuarioRepository.findByLogin(login);
		if (existente.isPresent() && !existente.get().getId().equals(idIgnorado)) {
			throw new CampoInvalidoException("login", "Este nome de usuário já está em uso.", true);
		}
	}

	private void validarRegistroUnico(String registro, String idIgnorado) {
		Optional<Professor> existente = professorRepository.buscarPorRegistroFuncional(registro);
		if (existente.isPresent() && !existente.get().getId().equals(idIgnorado)) {
			throw new CampoInvalidoException("registroFuncional", "Já existe professor com este registro funcional.",
					true);
		}
	}

	private void validarMatriculaUnica(String matricula, String idIgnorado) {
		Optional<Aluno> existente = alunoRepository.buscarPorMatricula(matricula);
		if (existente.isPresent() && !existente.get().getId().equals(idIgnorado)) {
			throw new CampoInvalidoException("matricula", "Já existe aluno com este número de matrícula.", true);
		}
	}

	private static String normalizarLogin(String login) {
		return login.trim().toLowerCase();
	}

}
