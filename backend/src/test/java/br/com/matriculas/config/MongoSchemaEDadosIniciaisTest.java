package br.com.matriculas.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;

import br.com.matriculas.application.MatriculasApplication;
import br.com.matriculas.model.Curso;
import br.com.matriculas.model.Disciplina;
import br.com.matriculas.repository.AlunoRepository;
import br.com.matriculas.repository.CursoRepository;
import br.com.matriculas.repository.DisciplinaRepository;
import br.com.matriculas.repository.InscricaoSemestreRepository;
import br.com.matriculas.repository.NotificacaoCobrancaRepository;
import br.com.matriculas.repository.OfertaDisciplinaRepository;
import br.com.matriculas.repository.ProfessorRepository;
import br.com.matriculas.repository.UsuarioRepository;

@SpringBootTest(classes = MatriculasApplication.class)
class MongoSchemaEDadosIniciaisTest {

	@Autowired
	private MongoTemplate mongoTemplate;
	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private ProfessorRepository professorRepository;
	@Autowired
	private AlunoRepository alunoRepository;
	@Autowired
	private CursoRepository cursoRepository;
	@Autowired
	private DisciplinaRepository disciplinaRepository;
	@Autowired
	private OfertaDisciplinaRepository ofertaRepository;
	@Autowired
	private InscricaoSemestreRepository inscricaoRepository;
	@Autowired
	private NotificacaoCobrancaRepository cobrancaRepository;

	@Test
	void deveSemearDadosIniciaisEFiltrarSubtiposDeUsuarioCorretamente() {
		assertEquals(8, usuarioRepository.count());
		assertEquals(3, professorRepository.listarTodosOrdenados().size());
		assertEquals(4, alunoRepository.listarTodosOrdenados().size());
		assertEquals(2, cursoRepository.count());
		assertEquals(8, disciplinaRepository.count());
		assertEquals(8, ofertaRepository.count());
		assertEquals(4, inscricaoRepository.count());
		assertEquals(4, cobrancaRepository.count());

		Disciplina esw204 = disciplinaRepository.findByCodigo("ESW204").orElseThrow();
		assertEquals(0, new BigDecimal("540.00").compareTo(esw204.getValorMatricula()));
	}

	@Test
	void deveCriarIndicesUnicosEMultikeyEBloquearDuplicidadeNoBanco() {
		Set<String> indicesInscricoes = mongoTemplate.indexOps("inscricoes").getIndexInfo().stream()
				.map(IndexInfo::getName)
				.collect(Collectors.toSet());

		assertTrue(indicesInscricoes.contains("uk_inscricoes_aluno_semestre"));
		assertTrue(indicesInscricoes.contains("idx_multikey_itens_oferta_status"));

		assertThrows(DuplicateKeyException.class,
				() -> cursoRepository.save(new Curso("ESW", "Curso Duplicado", 200)));
	}

}
