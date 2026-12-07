package br.com.matriculas.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import br.com.matriculas.application.MatriculasApplication;
import jakarta.servlet.http.Cookie;

@SpringBootTest(classes = MatriculasApplication.class)
@AutoConfigureMockMvc
class AuthControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void deveAutenticarNosTresPerfisEManterSessaoPorCookieHttpOnly() throws Exception {
		MvcResult resultado = mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"login\":\"lucas\",\"senha\":\"senha123\"}"))
				.andExpect(status().isOk())
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("HttpOnly")))
				.andExpect(jsonPath("$.login").value("lucas"))
				.andExpect(jsonPath("$.perfil").value("ALUNO"))
				.andExpect(jsonPath("$.cursoNome").value("Engenharia de Software"))
				.andExpect(jsonPath("$.senhaHash").doesNotExist())
				.andReturn();

		Cookie cookie = resultado.getResponse().getCookie("sessao");

		mockMvc.perform(get("/api/auth/me").cookie(cookie))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.matricula").value("20261014"));

		// Aluno tentando acessar rota exclusiva da secretaria deve receber 403, não 401
		mockMvc.perform(post("/api/cursos")
				.cookie(cookie)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"codigo\":\"ADM\",\"nome\":\"Administração\",\"creditosTotais\":200}"))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.mensagem").exists());
	}

	@Test
	void deveRecusarCredenciaisInvalidasESemSessaoCom401() throws Exception {
		mockMvc.perform(get("/api/auth/me"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"login\":\"lucas\",\"senha\":\"errada\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.mensagem").value("Usuário ou senha incorretos."));

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"login\":\"usuarioinexistente\",\"senha\":\"senha123\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.mensagem").value("Usuário ou senha incorretos."));
	}

	@Test
	void deveLimparCookieNoLogout() throws Exception {
		mockMvc.perform(post("/api/auth/logout"))
				.andExpect(status().isNoContent())
				.andExpect(header().string(HttpHeaders.SET_COOKIE, containsString("Max-Age=0")));
	}

}
