package br.com.matriculas.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import br.com.matriculas.application.MatriculasApplication;
import br.com.matriculas.config.DadosIniciaisRunner;
import br.com.matriculas.model.Disciplina;
import br.com.matriculas.model.OfertaDisciplina;
import br.com.matriculas.model.SemestreLetivo;
import br.com.matriculas.repository.CursoRepository;
import br.com.matriculas.repository.DisciplinaRepository;
import br.com.matriculas.repository.InscricaoSemestreRepository;
import br.com.matriculas.repository.NotificacaoCobrancaRepository;
import br.com.matriculas.repository.OfertaDisciplinaRepository;
import br.com.matriculas.repository.SemestreLetivoRepository;
import br.com.matriculas.repository.UsuarioRepository;
import jakarta.servlet.http.Cookie;

@SpringBootTest(classes = MatriculasApplication.class)
@AutoConfigureMockMvc
class ProfessorControllerTest {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private DadosIniciaisRunner dadosIniciaisRunner;
	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private CursoRepository cursoRepository;
	@Autowired
	private DisciplinaRepository disciplinaRepository;
	@Autowired
	private SemestreLetivoRepository semestreRepository;
	@Autowired
	private OfertaDisciplinaRepository ofertaRepository;
	@Autowired
	private InscricaoSemestreRepository inscricaoRepository;
	@Autowired
	private NotificacaoCobrancaRepository cobrancaRepository;

	private SemestreLetivo semestre;

	@BeforeEach
	void prepararBanco() {
		cobrancaRepository.deleteAll();
		inscricaoRepository.deleteAll();
		ofertaRepository.deleteAll();
		semestreRepository.deleteAll();
		disciplinaRepository.deleteAll();
		usuarioRepository.deleteAll();
		cursoRepository.deleteAll();
		dadosIniciaisRunner.semearSeVazio();
		semestre = semestreRepository.findByCodigo("2027-1").orElseThrow();
	}

	private Cookie autenticar(String login) throws Exception {
		MvcResult res = mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"login\":\"" + login + "\",\"senha\":\"senha123\"}"))
				.andExpect(status().isOk())
				.andReturn();
		return res.getResponse().getCookie("sessao");
	}

	private OfertaDisciplina oferta(String codigo) {
		Disciplina d = disciplinaRepository.findByCodigo(codigo).orElseThrow();
		return ofertaRepository.findBySemestreIdAndDisciplinaId(semestre.getId(), d.getId()).orElseThrow();
	}

	@Test
	void deveListarAlunosMatriculadosDaPropriaTurmaPorAgregacao() throws Exception {
		Cookie aramuni = autenticar("aramuni");

		mockMvc.perform(get("/api/professor/ofertas").param("semestreId", semestre.getId()).cookie(aramuni))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(3)));

		// ESW204: Lucas e Beatriz (1ª opção) e Gabriel (optativa)
		mockMvc.perform(get("/api/professor/ofertas/" + oferta("ESW204").getId() + "/alunos").cookie(aramuni))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(3)))
				.andExpect(jsonPath("$[*].matricula", containsInAnyOrder("20261014", "20261029", "20261088")))
				.andExpect(jsonPath("$[?(@.matricula == '20261088')].tipoOpcao").value("OPTATIVA"));
	}

	@Test
	void deveResponder404ParaTurmaDeOutroProfessorE403ParaOutroPerfil() throws Exception {
		Cookie aramuni = autenticar("aramuni");
		Cookie lucas = autenticar("lucas");

		// ESW211 pertence ao professor Ricardo
		mockMvc.perform(get("/api/professor/ofertas/" + oferta("ESW211").getId() + "/alunos").cookie(aramuni))
				.andExpect(status().isNotFound());

		mockMvc.perform(get("/api/professor/ofertas").cookie(lucas))
				.andExpect(status().isForbidden());
	}

	@Test
	void naoDeveListarAlunoQueCancelouAMatricula() throws Exception {
		Cookie lucas = autenticar("lucas");
		Cookie aramuni = autenticar("aramuni");
		String ofertaId = oferta("ESW204").getId();

		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
				.delete("/api/matriculas/semestre/" + semestre.getId() + "/itens/" + ofertaId).cookie(lucas))
				.andExpect(status().isOk());

		mockMvc.perform(get("/api/professor/ofertas/" + ofertaId + "/alunos").cookie(aramuni))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)))
				.andExpect(jsonPath("$[*].matricula", containsInAnyOrder("20261029", "20261088")));
	}

}
