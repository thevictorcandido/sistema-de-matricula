package br.com.matriculas.controller;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
import br.com.matriculas.model.Curso;
import br.com.matriculas.model.Disciplina;
import br.com.matriculas.model.OfertaDisciplina;
import br.com.matriculas.model.Professor;
import br.com.matriculas.model.SemestreLetivo;
import br.com.matriculas.model.StatusOferta;
import br.com.matriculas.repository.CursoRepository;
import br.com.matriculas.repository.DisciplinaRepository;
import br.com.matriculas.repository.InscricaoSemestreRepository;
import br.com.matriculas.repository.NotificacaoCobrancaRepository;
import br.com.matriculas.repository.OfertaDisciplinaRepository;
import br.com.matriculas.repository.ProfessorRepository;
import br.com.matriculas.repository.SemestreLetivoRepository;
import br.com.matriculas.repository.UsuarioRepository;
import jakarta.servlet.http.Cookie;

@SpringBootTest(classes = MatriculasApplication.class)
@AutoConfigureMockMvc
class SecretariaCurriculoControllerTest {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private DadosIniciaisRunner dadosIniciaisRunner;
	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private ProfessorRepository professorRepository;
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

	private Cookie cookieSecretaria;

	@BeforeEach
	void prepararEstadoLimpo() throws Exception {
		cobrancaRepository.deleteAll();
		inscricaoRepository.deleteAll();
		ofertaRepository.deleteAll();
		semestreRepository.deleteAll();
		disciplinaRepository.deleteAll();
		usuarioRepository.deleteAll();
		cursoRepository.deleteAll();
		dadosIniciaisRunner.semearSeVazio();

		MvcResult login = mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"login\":\"secretaria\",\"senha\":\"senha123\"}"))
				.andExpect(status().isOk())
				.andReturn();
		cookieSecretaria = login.getResponse().getCookie("sessao");
	}

	@Test
	void deveManterCursosDisciplinasProfessoresEAlunosComValidacaoDeUnicidadeEVinculo() throws Exception {
		// Curso novo pode ser criado e depois excluído se estiver vazio
		MvcResult criado = mockMvc.perform(post("/api/cursos")
				.cookie(cookieSecretaria)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"codigo\":\"SI\",\"nome\":\"Sistemas de Informação\",\"creditosTotais\":220}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.codigo").value("SI"))
				.andReturn();

		Curso cursoSi = cursoRepository.findByCodigo("SI").orElseThrow();

		// Código repetido retorna 409 com o campo destacado
		mockMvc.perform(post("/api/cursos")
				.cookie(cookieSecretaria)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"codigo\":\"SI\",\"nome\":\"Duplicado\",\"creditosTotais\":200}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.campos.codigo").exists());

		// Curso com alunos e disciplinas não pode ser excluído
		Curso esw = cursoRepository.findByCodigo("ESW").orElseThrow();
		mockMvc.perform(delete("/api/cursos/" + esw.getId()).cookie(cookieSecretaria))
				.andExpect(status().isConflict());

		// Curso vazio pode ser excluído
		mockMvc.perform(delete("/api/cursos/" + cursoSi.getId()).cookie(cookieSecretaria))
				.andExpect(status().isNoContent());

		// Cadastra novo professor e novo aluno pela secretaria
		mockMvc.perform(post("/api/usuarios/professores")
				.cookie(cookieSecretaria)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"login\":\"camila\",\"senha\":\"senha123\",\"nome\":\"Camila Nogueira\","
						+ "\"email\":\"camila@pucminas.ficticio.br\",\"registroFuncional\":\"DOC-1200\",\"titulacao\":\"Doutora\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.registroFuncional").value("DOC-1200"));

		mockMvc.perform(post("/api/usuarios/alunos")
				.cookie(cookieSecretaria)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"login\":\"pedro\",\"senha\":\"senha123\",\"nome\":\"Pedro Almeida\","
						+ "\"email\":\"pedro@sga.ficticio.br\",\"matricula\":\"20261199\",\"cursoId\":\"" + esw.getId()
						+ "\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.matricula").value("20261199"))
				.andExpect(jsonPath("$.cursoNome").value("Engenharia de Software"));

		assert (criado.getResponse().getStatus() == 201);
	}

	@Test
	void deveConsolidarTurmasAtivasECanceladasAoEncerrarPeriodoEEmitirCobrancas() throws Exception {
		SemestreLetivo semestre = semestreRepository.findByCodigo("2027-1").orElseThrow();
		Disciplina esw204 = disciplinaRepository.findByCodigo("ESW204").orElseThrow();
		Disciplina esw211 = disciplinaRepository.findByCodigo("ESW211").orElseThrow();
		Professor prof = professorRepository.listarTodosOrdenados().get(0);

		// Tentar ofertar disciplina já presente no semestre retorna 409
		mockMvc.perform(post("/api/semestres/" + semestre.getId() + "/ofertas")
				.cookie(cookieSecretaria)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"disciplinaId\":\"" + esw204.getId() + "\",\"professorId\":\"" + prof.getId()
						+ "\",\"horario\":\"Seg 19:00\"}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.campos.disciplinaId").exists());

		long cobrancasAntes = cobrancaRepository.count();

		// Encerra o semestre 2027-1: ESW204 (3 inscritos) vira ATIVA; ESW211 (2 inscritos) vira CANCELADA
		mockMvc.perform(post("/api/semestres/" + semestre.getId() + "/encerrar")
				.cookie(cookieSecretaria))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ENCERRADO"));

		OfertaDisciplina oferta204 = ofertaRepository
				.findBySemestreIdAndDisciplinaId(semestre.getId(), esw204.getId()).orElseThrow();
		OfertaDisciplina oferta211 = ofertaRepository
				.findBySemestreIdAndDisciplinaId(semestre.getId(), esw211.getId()).orElseThrow();

		org.junit.jupiter.api.Assertions.assertEquals(StatusOferta.ATIVA, oferta204.getStatus());
		org.junit.jupiter.api.Assertions.assertEquals(StatusOferta.CANCELADA, oferta211.getStatus());
		org.junit.jupiter.api.Assertions.assertEquals(cobrancasAntes + 4, cobrancaRepository.count());

		mockMvc.perform(get("/api/semestres/" + semestre.getId() + "/ofertas").cookie(cookieSecretaria))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(8))));
	}

}
