package br.com.matriculas.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.matriculas.exception.CredenciaisInvalidasException;
import br.com.matriculas.exception.RecursoNaoEncontradoException;
import br.com.matriculas.model.Aluno;
import br.com.matriculas.model.Curso;
import br.com.matriculas.model.LoginRequest;
import br.com.matriculas.model.Usuario;
import br.com.matriculas.model.UsuarioResponse;
import br.com.matriculas.repository.CursoRepository;
import br.com.matriculas.repository.UsuarioRepository;

@Service
public class AuthService {

	private final UsuarioRepository usuarioRepository;
	private final CursoRepository cursoRepository;
	private final PasswordEncoder passwordEncoder;
	private final String hashReferencia;

	public AuthService(UsuarioRepository usuarioRepository, CursoRepository cursoRepository,
			PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.cursoRepository = cursoRepository;
		this.passwordEncoder = passwordEncoder;
		this.hashReferencia = passwordEncoder.encode("referencia-tempo-constante-matriculas");
	}

	public Usuario autenticar(LoginRequest request) {
		String loginNormalizado = request.login().trim().toLowerCase();
		Usuario usuario = usuarioRepository.findByLogin(loginNormalizado).orElse(null);
		if (usuario == null) {
			passwordEncoder.matches(request.senha(), hashReferencia);
			throw new CredenciaisInvalidasException();
		}
		if (!passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
			throw new CredenciaisInvalidasException();
		}
		return usuario;
	}

	public UsuarioResponse buscarUsuarioAtual(String id) {
		Usuario usuario = usuarioRepository.findById(id)
				.orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
		return converterParaResponse(usuario);
	}

	public UsuarioResponse converterParaResponse(Usuario usuario) {
		String cursoNome = null;
		if (usuario instanceof Aluno aluno && aluno.getCursoId() != null) {
			cursoNome = cursoRepository.findById(aluno.getCursoId())
					.map(Curso::getNome)
					.orElse(null);
		}
		return UsuarioResponse.de(usuario, cursoNome);
	}

}
