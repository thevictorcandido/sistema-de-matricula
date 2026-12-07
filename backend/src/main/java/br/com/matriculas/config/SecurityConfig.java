package br.com.matriculas.config;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import br.com.matriculas.repository.UsuarioRepository;
import br.com.matriculas.security.JwtFilter;
import br.com.matriculas.security.JwtUtil;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http, JwtUtil jwtUtil, UsuarioRepository usuarioRepository,
			@Value("${app.cookie.nome:sessao}") String nomeCookie) throws Exception {
		return http
				.csrf(csrf -> csrf.disable())
				.sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(rotas -> rotas
						.requestMatchers("/api/health", "/api/auth/login", "/api/auth/logout", "/error").permitAll()
						.requestMatchers(HttpMethod.GET, "/api/auth/me", "/api/cursos", "/api/disciplinas",
								"/api/semestres", "/api/semestres/*/ofertas")
						.authenticated()
						.requestMatchers("/api/cursos/**", "/api/disciplinas/**", "/api/usuarios/**",
								"/api/semestres/**", "/api/cobrancas")
						.hasRole("SECRETARIA")
						.requestMatchers("/api/matriculas/**", "/api/cobrancas/minhas").hasRole("ALUNO")
						.requestMatchers("/api/professor/**").hasRole("PROFESSOR")
						.anyRequest().authenticated())
				.addFilterBefore(new JwtFilter(jwtUtil, nomeCookie, usuarioRepository),
						UsernamePasswordAuthenticationFilter.class)
				.exceptionHandling(erros -> erros
						.authenticationEntryPoint((req, res, ex) -> {
							res.setStatus(HttpStatus.UNAUTHORIZED.value());
							res.setContentType(MediaType.APPLICATION_JSON_VALUE);
							res.setCharacterEncoding(StandardCharsets.UTF_8.name());
							res.getWriter().write("{\"mensagem\":\"Sessão não autenticada.\",\"campos\":{}}");
						})
						.accessDeniedHandler((req, res, ex) -> {
							res.setStatus(HttpStatus.FORBIDDEN.value());
							res.setContentType(MediaType.APPLICATION_JSON_VALUE);
							res.setCharacterEncoding(StandardCharsets.UTF_8.name());
							res.getWriter().write(
									"{\"mensagem\":\"Você não tem permissão para realizar esta operação.\",\"campos\":{}}");
						}))
				.httpBasic(basic -> basic.disable())
				.formLogin(form -> form.disable())
				.logout(logout -> logout.disable())
				.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
