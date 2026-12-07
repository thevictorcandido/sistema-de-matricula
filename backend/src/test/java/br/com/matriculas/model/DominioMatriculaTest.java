package br.com.matriculas.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

import org.junit.jupiter.api.Test;

import br.com.matriculas.exception.RegraNegocioException;

class DominioMatriculaTest {

	private static final Instant AGORA = Instant.parse("2026-12-07T15:00:00Z");

	@Test
	void devePermitirAteQuatroObrigatoriasEDuasOptativasERecusarExcedentes() {
		InscricaoSemestre inscricao = new InscricaoSemestre("aluno-1", "sem-1", AGORA);

		for (int i = 1; i <= 4; i++) {
			inscricao.adicionarDisciplina(
					new ItemMatricula("of-" + i, "ESW20" + i, "Disciplina " + i, 4, new BigDecimal("540.00"),
							TipoOpcao.OBRIGATORIA, AGORA),
					AGORA);
		}

		assertThrows(RegraNegocioException.class, () -> inscricao.adicionarDisciplina(
				new ItemMatricula("of-5", "ESW205", "Quinta Obrigatória", 4, new BigDecimal("540.00"),
						TipoOpcao.OBRIGATORIA, AGORA),
				AGORA));

		inscricao.adicionarDisciplina(new ItemMatricula("opt-1", "CCO301", "Optativa 1", 2, new BigDecimal("270.00"),
				TipoOpcao.OPTATIVA, AGORA), AGORA);
		inscricao.adicionarDisciplina(new ItemMatricula("opt-2", "CCO304", "Optativa 2", 2, new BigDecimal("270.00"),
				TipoOpcao.OPTATIVA, AGORA), AGORA);

		assertThrows(RegraNegocioException.class, () -> inscricao.adicionarDisciplina(
				new ItemMatricula("opt-3", "CCO305", "Terceira Optativa", 2, new BigDecimal("270.00"),
						TipoOpcao.OPTATIVA, AGORA),
				AGORA));

		assertEquals(20, inscricao.calcularTotalCreditos());
		assertEquals(new BigDecimal("2700.00"), inscricao.calcularValorPrevisto());
	}

	@Test
	void deveLiberarVagaNoLimiteAoCancelarEPermitirNovaInscricao() {
		InscricaoSemestre inscricao = new InscricaoSemestre("aluno-1", "sem-1", AGORA);
		inscricao.adicionarDisciplina(new ItemMatricula("of-1", "ESW204", "Aplicações Web", 4,
				new BigDecimal("540.00"), TipoOpcao.OBRIGATORIA, AGORA), AGORA);

		assertThrows(RegraNegocioException.class, () -> inscricao.adicionarDisciplina(
				new ItemMatricula("of-1", "ESW204", "Aplicações Web", 4, new BigDecimal("540.00"),
						TipoOpcao.OBRIGATORIA, AGORA),
				AGORA));

		inscricao.cancelarDisciplina("of-1", AGORA);
		assertEquals(0, inscricao.contarAtivasPorTipo(TipoOpcao.OBRIGATORIA));
		assertEquals(BigDecimal.ZERO, inscricao.calcularValorPrevisto());

		inscricao.adicionarDisciplina(new ItemMatricula("of-1", "ESW204", "Aplicações Web", 4,
				new BigDecimal("540.00"), TipoOpcao.OBRIGATORIA, AGORA), AGORA);
		assertEquals(1, inscricao.getItens().size());
		assertTrue(inscricao.possuiDisciplinaAtiva("of-1"));
	}

	@Test
	void deveConsolidarTurmaAtivaComMinimoTresECanceladaComMenosDeTres() {
		OfertaDisciplina comDois = new OfertaDisciplina("sem-1", "disc-1", "curso-1", "prof-1", "Seg 19:00");
		comDois.setTotalMatriculados(2);
		assertEquals(StatusOferta.CANCELADA, comDois.consolidarNoEncerramento());

		OfertaDisciplina comTres = new OfertaDisciplina("sem-1", "disc-2", "curso-1", "prof-1", "Ter 19:00");
		comTres.setTotalMatriculados(3);
		assertEquals(StatusOferta.ATIVA, comTres.consolidarNoEncerramento());

		InscricaoSemestre inscricao = new InscricaoSemestre("aluno-1", "sem-1", AGORA);
		inscricao.adicionarDisciplina(new ItemMatricula("of-cancelada", "ESW211", "Testes", 4,
				new BigDecimal("540.00"), TipoOpcao.OBRIGATORIA, AGORA), AGORA);
		inscricao.adicionarDisciplina(new ItemMatricula("of-ativa", "ESW204", "Web", 4, new BigDecimal("540.00"),
				TipoOpcao.OBRIGATORIA, AGORA), AGORA);

		inscricao.consolidarItens(
				Map.of("of-cancelada", StatusOferta.CANCELADA, "of-ativa", StatusOferta.ATIVA), AGORA);

		assertEquals(4, inscricao.calcularTotalCreditos());
		assertEquals(new BigDecimal("540.00"), inscricao.calcularValorPrevisto());
		assertEquals(1, inscricao.gerarItensCobraveis().size());
	}

	@Test
	void deveValidarJanelaETansicoesDoPeriodoDeMatriculas() {
		LocalDate inicio = LocalDate.of(2027, 2, 1);
		LocalDate fim = LocalDate.of(2027, 2, 20);
		SemestreLetivo semestre = new SemestreLetivo("2027-1", inicio, fim, StatusSemestre.PLANEJADO);

		assertFalse(semestre.aceitaAlteracaoMatricula(LocalDate.of(2027, 2, 10)));
		semestre.abrirMatriculas();
		assertTrue(semestre.aceitaAlteracaoMatricula(LocalDate.of(2027, 2, 1)));
		assertTrue(semestre.aceitaAlteracaoMatricula(LocalDate.of(2027, 2, 20)));
		assertFalse(semestre.aceitaAlteracaoMatricula(LocalDate.of(2027, 2, 21)));

		semestre.encerrarMatriculas();
		assertFalse(semestre.aceitaAlteracaoMatricula(LocalDate.of(2027, 2, 10)));
		assertThrows(RegraNegocioException.class, semestre::abrirMatriculas);
	}

}
