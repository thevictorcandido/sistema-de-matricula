package br.com.matriculas.security;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class CookieSessao {

	private final String nome;
	private final boolean seguro;

	public CookieSessao(
			@Value("${app.cookie.nome:sessao}") String nome,
			@Value("${app.cookie.seguro:false}") boolean seguro) {
		this.nome = nome;
		this.seguro = seguro;
	}

	public ResponseCookie criar(String token, Duration validade) {
		return ResponseCookie.from(nome, token)
				.httpOnly(true)
				.secure(seguro)
				.sameSite("Strict")
				.path("/")
				.maxAge(validade)
				.build();
	}

	public ResponseCookie limpar() {
		return ResponseCookie.from(nome, "")
				.httpOnly(true)
				.secure(seguro)
				.sameSite("Strict")
				.path("/")
				.maxAge(Duration.ZERO)
				.build();
	}

	public String getNome() {
		return nome;
	}

}
