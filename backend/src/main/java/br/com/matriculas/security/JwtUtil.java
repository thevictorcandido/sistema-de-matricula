package br.com.matriculas.security;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import br.com.matriculas.model.Perfil;
import br.com.matriculas.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

	private final SecretKey chave;
	private final Duration validade;
	private final Clock relogio;

	public JwtUtil(
			@Value("${app.jwt.secret}") String segredo,
			@Value("${app.jwt.validade-horas:8}") long validadeHoras,
			Clock relogio) {
		this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
		this.validade = Duration.ofHours(validadeHoras);
		this.relogio = relogio;
	}

	public String gerarToken(Usuario usuario) {
		Instant agora = Instant.now(relogio);
		return Jwts.builder()
				.subject(usuario.getId())
				.claim("login", usuario.getLogin())
				.claim("perfil", usuario.getPerfil().name())
				.issuedAt(Date.from(agora))
				.expiration(Date.from(agora.plus(validade)))
				.signWith(chave)
				.compact();
	}

	public Optional<UsuarioAutenticado> lerToken(String token) {
		try {
			Claims claims = Jwts.parser()
					.verifyWith(chave)
					.clock(() -> Date.from(Instant.now(relogio)))
					.build()
					.parseSignedClaims(token)
					.getPayload();
			String id = claims.getSubject();
			String login = claims.get("login", String.class);
			String perfilTexto = claims.get("perfil", String.class);
			if (id == null || login == null || perfilTexto == null) {
				return Optional.empty();
			}
			return Optional.of(new UsuarioAutenticado(id, login, Perfil.valueOf(perfilTexto)));
		} catch (JwtException | IllegalArgumentException e) {
			return Optional.empty();
		}
	}

	public Duration getValidade() {
		return validade;
	}

}
