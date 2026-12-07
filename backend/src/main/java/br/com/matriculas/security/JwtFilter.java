package br.com.matriculas.security;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import br.com.matriculas.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtFilter extends OncePerRequestFilter {

	private final JwtUtil jwtUtil;
	private final String nomeCookie;
	private final UsuarioRepository usuarioRepository;

	public JwtFilter(JwtUtil jwtUtil, String nomeCookie, UsuarioRepository usuarioRepository) {
		this.jwtUtil = jwtUtil;
		this.nomeCookie = nomeCookie;
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		extrairCookie(request)
				.flatMap(jwtUtil::lerToken)
				.filter(autenticado -> usuarioRepository.existsById(autenticado.id()))
				.ifPresent(autenticado -> {
					SimpleGrantedAuthority role = new SimpleGrantedAuthority("ROLE_" + autenticado.perfil().name());
					UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
							autenticado, null, List.of(role));
					SecurityContextHolder.getContext().setAuthentication(auth);
				});

		filterChain.doFilter(request, response);
	}

	private Optional<String> extrairCookie(HttpServletRequest request) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return Optional.empty();
		}
		return Arrays.stream(cookies)
				.filter(c -> nomeCookie.equals(c.getName()) && c.getValue() != null && !c.getValue().isBlank())
				.map(Cookie::getValue)
				.findFirst();
	}

}
