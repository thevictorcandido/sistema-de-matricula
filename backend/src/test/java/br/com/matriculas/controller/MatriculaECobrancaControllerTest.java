package br.com.matriculas.controller;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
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
import br.com.matriculas.model.Aluno;
import br.com.matriculas.model.Disciplina;
import br.com.matriculas.model.OfertaDisciplina;
import br.com.matriculas.model.SemestreLetivo;
import br.com.matriculas.model.StatusOferta;
import br.com.matriculas.repository.AlunoRepository;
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
class MatriculaECobrancaControllerTest {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private DadosIniciaisRunner dadosIniciaisRunner;
	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private AlunoRepository alunoRepository;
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

	private Cookie cookieLucas;
	private Cookie cookieBeatriz;
	private Cookie cookieSecretaria;
	private SemestreLetivo semestre;

	@BeforeEach
	void prepararBanco() throws Exception {
		cobrancaRepository.deleteAll();
		inscricaoRepository.deleteAll();
		ofertaRepository.deleteAll();
		semestreRepository.deleteAll();
		disciplinaRepository.deleteAll();
		usuarioRepository.deleteAll();
		cursoRepository.deleteAll();
		dadosIniciaisRunner.semearSeVazio();

		semestre = semestreRepository.findByCodigo("2027-1").orElseThrow();
		cookieLucas = autenticar("lucas");
		cookieBeatriz = autenticar("beatriz");
		cookieSecretaria = autenticar("secretaria");
	}

	private Cookie autenticar(String login) throws Exception {
		MvcResult res = mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"login\":\"" + login + "\",\"senha\":\"senha123\"}"))
				.andExpect(status().isOk())
				.andReturn();
		return res.getResponse().getCookie("sessao");
	}

	@Test
	void deveAplicarLimite4Mais2CursoDaObrigatoriaENotificarCobranca() throws Exception {
		// Lucas já começa com 2 obrigatórias (ESW204, ESW202) e 1 optativa (CCO301)
		Disciplina cco304 = disciplinaRepository.findByCodigo("CCO304").orElseThrow();
		OfertaDisciplina ofCco304 = ofertaRepository.findBySemestreIdAndDisciplinaId(semestre.getId(), cco304.getId())
				.orElseThrow();

		// Tentar matricular disciplina de outro curso (CCO) como OBRIGATORIA é recusado com 409
		mockMvc.perform(post("/api/matriculas/semestre/" + semestre.getId() + "/itens")
				.cookie(cookieLucas)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"ofertaDisciplinaId\":\"" + ofCco304.getId() + "\",\"tipoOpcao\":\"OBRIGATORIA\"}"))
				.andExpect(status().isConflict());

		// Como OPTATIVA (2ª optativa) é aceita e gera protocolo de cobrança
		mockMvc.perform(post("/api/matriculas/semestre/" + semestre.getId() + "/itens")
				.cookie(cookieLucas)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"ofertaDisciplinaId\":\"" + ofCco304.getId() + "\",\"tipoOpcao\":\"OPTATIVA\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.totalOptativasAtivas").value(2))
				.andExpect(jsonPath("$.ultimoProtocoloCobranca", startsWith("COB-20271-")));

		// Tentar incluir uma 3ª optativa é recusado com 409
		Disciplina esw201 = disciplinaRepository.findByCodigo("ESW201").orElseThrow();
		OfertaDisciplina ofEsw201 = ofertaRepository.findBySemestreIdAndDisciplinaId(semestre.getId(), esw201.getId())
				.orElseThrow();
		mockMvc.perform(post("/api/matriculas/semestre/" + semestre.getId() + "/itens")
				.cookie(cookieLucas)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"ofertaDisciplinaId\":\"" + ofEsw201.getId() + "\",\"tipoOpcao\":\"OPTATIVA\"}"))
				.andExpect(status().isConflict());

		// Completa as 4 obrigatórias do curso ESW (ESW201 e ESW205) e barra a 5ª (ESW207)
		Disciplina esw205 = disciplinaRepository.findByCodigo("ESW205").orElseThrow();
		Disciplina esw207 = disciplinaRepository.findByCodigo("ESW207").orElseThrow();
		OfertaDisciplina ofEsw205 = ofertaRepository.findBySemestreIdAndDisciplinaId(semestre.getId(), esw205.getId())
				.orElseThrow();
		OfertaDisciplina ofEsw207 = ofertaRepository.findBySemestreIdAndDisciplinaId(semestre.getId(), esw207.getId())
				.orElseThrow();

		mockMvc.perform(post("/api/matriculas/semestre/" + semestre.getId() + "/itens")
				.cookie(cookieLucas)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"ofertaDisciplinaId\":\"" + ofEsw201.getId() + "\",\"tipoOpcao\":\"OBRIGATORIA\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.totalObrigatoriasAtivas").value(3));

		mockMvc.perform(post("/api/matriculas/semestre/" + semestre.getId() + "/itens")
				.cookie(cookieLucas)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"ofertaDisciplinaId\":\"" + ofEsw205.getId() + "\",\"tipoOpcao\":\"OBRIGATORIA\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.totalObrigatoriasAtivas").value(4));

		mockMvc.perform(post("/api/matriculas/semestre/" + semestre.getId() + "/itens")
				.cookie(cookieLucas)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"ofertaDisciplinaId\":\"" + ofEsw207.getId() + "\",\"tipoOpcao\":\"OBRIGATORIA\"}"))
				.andExpect(status().isConflict());

		// Lucas só vê suas próprias cobranças; Secretaria vê todas
		Aluno lucas = alunoRepository.buscarPorMatricula("20261014").orElseThrow();
		mockMvc.perform(get("/api/cobrancas/minhas").cookie(cookieLucas))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].alunoId", everyItem(is(lucas.getId()))));

		mockMvc.perform(get("/api/cobrancas").cookie(cookieSecretaria))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(5))));
	}

	@Test
	void deveEncerrarVagasNaSexagesimaInscricaoEReabrirAoCancelarNoPeriodoAberto() throws Exception {
		Disciplina esw201 = disciplinaRepository.findByCodigo("ESW201").orElseThrow();
		OfertaDisciplina oferta = ofertaRepository.findBySemestreIdAndDisciplinaId(semestre.getId(), esw201.getId())
				.orElseThrow();
		oferta.setTotalMatriculados(59);
		ofertaRepository.save(oferta);

		// Lucas ocupa a vaga 60 -> oferta transiciona atomicamente para LOTADA
		mockMvc.perform(post("/api/matriculas/semestre/" + semestre.getId() + "/itens")
				.cookie(cookieLucas)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"ofertaDisciplinaId\":\"" + oferta.getId() + "\",\"tipoOpcao\":\"OBRIGATORIA\"}"))
				.andExpect(status().isCreated());

		OfertaDisciplina aposVaga60 = ofertaRepository.findById(oferta.getId()).orElseThrow();
		assertEquals(60, aposVaga60.getTotalMatriculados());
		assertEquals(StatusOferta.LOTADA, aposVaga60.getStatus());

		// Beatriz tenta ser a 61ª inscrita -> bloqueada atomicamente com 409
		mockMvc.perform(post("/api/matriculas/semestre/" + semestre.getId() + "/itens")
				.cookie(cookieBeatriz)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"ofertaDisciplinaId\":\"" + oferta.getId() + "\",\"tipoOpcao\":\"OBRIGATORIA\"}"))
				.andExpect(status().isConflict());

		// Lucas cancela sua inscrição -> oferta volta a 59/60 e status ABERTA
		mockMvc.perform(delete("/api/matriculas/semestre/" + semestre.getId() + "/itens/" + oferta.getId())
				.cookie(cookieLucas))
				.andExpect(status().isOk());

		OfertaDisciplina aposCancelamento = ofertaRepository.findById(oferta.getId()).orElseThrow();
		assertEquals(59, aposCancelamento.getTotalMatriculados());
		assertEquals(StatusOferta.ABERTA, aposCancelamento.getStatus());

		// Após encerrar o semestre, tentativas de matrícula ou cancelamento são recusadas
		mockMvc.perform(post("/api/semestres/" + semestre.getId() + "/encerrar").cookie(cookieSecretaria))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/matriculas/semestre/" + semestre.getId() + "/itens")
				.cookie(cookieBeatriz)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"ofertaDisciplinaId\":\"" + oferta.getId() + "\",\"tipoOpcao\":\"OBRIGATORIA\"}"))
				.andExpect(status().isConflict());
	}

}
