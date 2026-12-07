package br.com.matriculas.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.matriculas.model.LoginRequest;
import br.com.matriculas.model.Usuario;
import br.com.matriculas.model.UsuarioResponse;
import br.com.matriculas.security.CookieSessao;
import br.com.matriculas.security.JwtUtil;
import br.com.matriculas.security.UsuarioAutenticado;
import br.com.matriculas.service.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;
	private final JwtUtil jwtUtil;
	private final CookieSessao cookieSessao;

	public AuthController(AuthService authService, JwtUtil jwtUtil, CookieSessao cookieSessao) {
		this.authService = authService;
		this.jwtUtil = jwtUtil;
		this.cookieSessao = cookieSessao;
	}

	@PostMapping("/login")
	public ResponseEntity<UsuarioResponse> login(@Valid @RequestBody LoginRequest request) {
		Usuario usuario = authService.autenticar(request);
		String token = jwtUtil.gerarToken(usuario);
		ResponseCookie cookie = cookieSessao.criar(token, jwtUtil.getValidade());
		return ResponseEntity.ok()
				.header(HttpHeaders.SET_COOKIE, cookie.toString())
				.body(authService.converterParaResponse(usuario));
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout() {
		ResponseCookie cookie = cookieSessao.limpar();
		return ResponseEntity.noContent()
				.header(HttpHeaders.SET_COOKIE, cookie.toString())
				.build();
	}

	@GetMapping("/me")
	public UsuarioResponse me(@AuthenticationPrincipal UsuarioAutenticado autenticado) {
		return authService.buscarUsuarioAtual(autenticado.id());
	}

}
