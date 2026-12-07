package br.com.matriculas.config;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import br.com.matriculas.model.Aluno;
import br.com.matriculas.model.Curso;
import br.com.matriculas.model.Disciplina;
import br.com.matriculas.model.InscricaoSemestre;
import br.com.matriculas.model.ItemMatricula;
import br.com.matriculas.model.NotificacaoCobranca;
import br.com.matriculas.model.OfertaDisciplina;
import br.com.matriculas.model.Professor;
import br.com.matriculas.model.Secretaria;
import br.com.matriculas.model.SemestreLetivo;
import br.com.matriculas.model.StatusSemestre;
import br.com.matriculas.model.TipoOpcao;
import br.com.matriculas.repository.CursoRepository;
import br.com.matriculas.repository.DisciplinaRepository;
import br.com.matriculas.repository.InscricaoSemestreRepository;
import br.com.matriculas.repository.NotificacaoCobrancaRepository;
import br.com.matriculas.repository.OfertaDisciplinaRepository;
import br.com.matriculas.repository.SemestreLetivoRepository;
import br.com.matriculas.repository.UsuarioRepository;

/**
 * Carga inicial idempotente de dados fictícios para avaliação e testes locais.
 * Se o banco já possuir usuários cadastrados (como num cluster MongoDB Atlas já povoado), nada é sobrescrito.
 */
@Component
@Order(2)
public class DadosIniciaisRunner implements ApplicationRunner {

	public static final String SENHA_PADRAO = "senha123";

	private final UsuarioRepository usuarioRepository;
	private final CursoRepository cursoRepository;
	private final DisciplinaRepository disciplinaRepository;
	private final SemestreLetivoRepository semestreRepository;
	private final OfertaDisciplinaRepository ofertaRepository;
	private final InscricaoSemestreRepository inscricaoRepository;
	private final NotificacaoCobrancaRepository cobrancaRepository;
	private final PasswordEncoder passwordEncoder;
	private final Clock relogio;

	public DadosIniciaisRunner(UsuarioRepository usuarioRepository, CursoRepository cursoRepository,
			DisciplinaRepository disciplinaRepository, SemestreLetivoRepository semestreRepository,
			OfertaDisciplinaRepository ofertaRepository, InscricaoSemestreRepository inscricaoRepository,
			NotificacaoCobrancaRepository cobrancaRepository, PasswordEncoder passwordEncoder, Clock relogio) {
		this.usuarioRepository = usuarioRepository;
		this.cursoRepository = cursoRepository;
		this.disciplinaRepository = disciplinaRepository;
		this.semestreRepository = semestreRepository;
		this.ofertaRepository = ofertaRepository;
		this.inscricaoRepository = inscricaoRepository;
		this.cobrancaRepository = cobrancaRepository;
		this.passwordEncoder = passwordEncoder;
		this.relogio = relogio;
	}

	@Override
	public void run(ApplicationArguments args) {
		semearSeVazio();
	}

	public void semearSeVazio() {
		if (usuarioRepository.count() > 0) {
			return;
		}

		String hashPadrao = passwordEncoder.encode(SENHA_PADRAO);
		Instant agora = Instant.now(relogio);
		LocalDate hoje = LocalDate.now(relogio);

		Curso engSoftware = cursoRepository.save(new Curso("ESW", "Engenharia de Software", 240));
		Curso cienciaComp = cursoRepository.save(new Curso("CCO", "Ciência da Computação", 240));

		usuarioRepository.save(new Secretaria("secretaria", hashPadrao, "Ana Paula Martins",
				"secretaria@pucminas.ficticio.br", "Secretaria Acadêmica Geral"));

		Professor profAramuni = usuarioRepository.save(new Professor("aramuni", hashPadrao,
				"João Paulo Carneiro Aramuni", "aramuni@pucminas.ficticio.br", "DOC-1042", "Doutor"));
		Professor profHelena = usuarioRepository.save(new Professor("helena", hashPadrao, "Helena Vasconcelos",
				"helena@pucminas.ficticio.br", "DOC-1085", "Doutora"));
		Professor profRicardo = usuarioRepository.save(new Professor("ricardo", hashPadrao, "Ricardo Moura",
				"ricardo@pucminas.ficticio.br", "DOC-1103", "Mestre"));

		Aluno lucas = usuarioRepository.save(new Aluno("lucas", hashPadrao, "Lucas Andrade",
				"lucas.andrade@sga.ficticio.br", "20261014", engSoftware.getId()));
		Aluno beatriz = usuarioRepository.save(new Aluno("beatriz", hashPadrao, "Beatriz Rezende",
				"beatriz.rezende@sga.ficticio.br", "20261029", engSoftware.getId()));
		Aluno marina = usuarioRepository.save(new Aluno("marina", hashPadrao, "Marina Costa",
				"marina.costa@sga.ficticio.br", "20261095", engSoftware.getId()));
		Aluno gabriel = usuarioRepository.save(new Aluno("gabriel", hashPadrao, "Gabriel Tavares",
				"gabriel.tavares@sga.ficticio.br", "20261088", cienciaComp.getId()));

		Disciplina esw201 = disciplinaRepository.save(new Disciplina("ESW201", "Arquitetura de Software", 4,
				new BigDecimal("540.00"), engSoftware.getId()));
		Disciplina esw202 = disciplinaRepository.save(new Disciplina("ESW202", "Programação Modular", 4,
				new BigDecimal("540.00"), engSoftware.getId()));
		Disciplina esw204 = disciplinaRepository.save(new Disciplina("ESW204",
				"Desenvolvimento e Integração de Aplicações Web", 4, new BigDecimal("540.00"), engSoftware.getId()));
		Disciplina esw205 = disciplinaRepository.save(new Disciplina("ESW205", "Engenharia de Requisitos", 4,
				new BigDecimal("540.00"), engSoftware.getId()));
		Disciplina esw207 = disciplinaRepository.save(new Disciplina("ESW207", "Bancos de Dados NoSQL", 4,
				new BigDecimal("540.00"), engSoftware.getId()));
		Disciplina esw211 = disciplinaRepository.save(new Disciplina("ESW211",
				"Verificação e Testes Automatizados", 4, new BigDecimal("540.00"), engSoftware.getId()));
		Disciplina cco301 = disciplinaRepository.save(new Disciplina("CCO301", "Inteligência Artificial", 4,
				new BigDecimal("540.00"), cienciaComp.getId()));
		Disciplina cco304 = disciplinaRepository.save(new Disciplina("CCO304", "Computação Distribuída", 2,
				new BigDecimal("270.00"), cienciaComp.getId()));

		SemestreLetivo semestre = semestreRepository.save(new SemestreLetivo("2027-1", hoje.minusDays(5),
				hoje.plusDays(30), StatusSemestre.MATRICULAS_ABERTAS));

		OfertaDisciplina ofEsw204 = criarOferta(semestre, esw204, profAramuni, "Seg/Qua · 19:00", 3);
		OfertaDisciplina ofEsw202 = criarOferta(semestre, esw202, profRicardo, "Seg/Qua · 20:50", 3);
		OfertaDisciplina ofEsw211 = criarOferta(semestre, esw211, profRicardo, "Sex · 19:00", 2);
		OfertaDisciplina ofEsw207 = criarOferta(semestre, esw207, profHelena, "Ter/Qui · 19:00", 1);
		criarOferta(semestre, esw201, profAramuni, "Ter/Qui · 20:50", 0);
		criarOferta(semestre, esw205, profHelena, "Qua/Sex · 20:50", 0);
		OfertaDisciplina ofCco301 = criarOferta(semestre, cco301, profHelena, "Seg/Qua · 19:00", 1);
		criarOferta(semestre, cco304, profAramuni, "Sex · 20:50", 0);

		// Inscrições iniciais coerentes com os contadores das ofertas (3 em ESW204, 3 em ESW202, 2 em ESW211, 1 em ESW207, 1 em CCO301)
		InscricaoSemestre inscLucas = new InscricaoSemestre(lucas.getId(), semestre.getId(), agora);
		inscLucas.adicionarDisciplina(item(ofEsw204, esw204, TipoOpcao.OBRIGATORIA, agora), agora);
		inscLucas.adicionarDisciplina(item(ofEsw202, esw202, TipoOpcao.OBRIGATORIA, agora), agora);
		inscLucas.adicionarDisciplina(item(ofCco301, cco301, TipoOpcao.OPTATIVA, agora), agora);
		inscLucas = inscricaoRepository.save(inscLucas);
		registrarCobrancaInicial("COB-20271-0001", inscLucas, agora);

		InscricaoSemestre inscBeatriz = new InscricaoSemestre(beatriz.getId(), semestre.getId(), agora);
		inscBeatriz.adicionarDisciplina(item(ofEsw204, esw204, TipoOpcao.OBRIGATORIA, agora), agora);
		inscBeatriz.adicionarDisciplina(item(ofEsw202, esw202, TipoOpcao.OBRIGATORIA, agora), agora);
		inscBeatriz.adicionarDisciplina(item(ofEsw211, esw211, TipoOpcao.OBRIGATORIA, agora), agora);
		inscBeatriz = inscricaoRepository.save(inscBeatriz);
		registrarCobrancaInicial("COB-20271-0002", inscBeatriz, agora);

		InscricaoSemestre inscMarina = new InscricaoSemestre(marina.getId(), semestre.getId(), agora);
		inscMarina.adicionarDisciplina(item(ofEsw202, esw202, TipoOpcao.OBRIGATORIA, agora), agora);
		inscMarina.adicionarDisciplina(item(ofEsw207, esw207, TipoOpcao.OBRIGATORIA, agora), agora);
		inscMarina.adicionarDisciplina(item(ofEsw211, esw211, TipoOpcao.OBRIGATORIA, agora), agora);
		inscMarina = inscricaoRepository.save(inscMarina);
		registrarCobrancaInicial("COB-20271-0003", inscMarina, agora);

		InscricaoSemestre inscGabriel = new InscricaoSemestre(gabriel.getId(), semestre.getId(), agora);
		inscGabriel.adicionarDisciplina(item(ofEsw204, esw204, TipoOpcao.OPTATIVA, agora), agora);
		inscGabriel = inscricaoRepository.save(inscGabriel);
		registrarCobrancaInicial("COB-20271-0004", inscGabriel, agora);
	}

	private OfertaDisciplina criarOferta(SemestreLetivo semestre, Disciplina disciplina, Professor professor,
			String horario, int matriculadosIniciais) {
		OfertaDisciplina oferta = new OfertaDisciplina(semestre.getId(), disciplina.getId(), disciplina.getCursoId(),
				professor.getId(), horario);
		oferta.setTotalMatriculados(matriculadosIniciais);
		return ofertaRepository.save(oferta);
	}

	private static ItemMatricula item(OfertaDisciplina oferta, Disciplina disciplina, TipoOpcao tipo, Instant agora) {
		return new ItemMatricula(oferta.getId(), disciplina.getCodigo(), disciplina.getNome(), disciplina.getCreditos(),
				disciplina.getValorMatricula(), tipo, agora);
	}

	private void registrarCobrancaInicial(String protocolo, InscricaoSemestre inscricao, Instant agora) {
		NotificacaoCobranca notificacao = new NotificacaoCobranca(protocolo, inscricao.getId(), inscricao.getAlunoId(),
				inscricao.getSemestreId(), inscricao.gerarItensCobraveis(), inscricao.calcularTotalCreditos(),
				inscricao.calcularValorPrevisto(), "Inscrição inicial no semestre 2027-1", agora);
		notificacao.marcarEnviada(agora);
		cobrancaRepository.save(notificacao);
	}

}
