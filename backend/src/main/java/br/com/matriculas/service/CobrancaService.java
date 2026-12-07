package br.com.matriculas.service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import br.com.matriculas.model.Aluno;
import br.com.matriculas.model.InscricaoSemestre;
import br.com.matriculas.model.NotificacaoCobranca;
import br.com.matriculas.model.NotificacaoCobrancaResponse;
import br.com.matriculas.model.SemestreLetivo;
import br.com.matriculas.repository.AlunoRepository;
import br.com.matriculas.repository.NotificacaoCobrancaRepository;
import br.com.matriculas.repository.SemestreLetivoRepository;

/**
 * Implementa o padrão Outbox para integração auditável com o sistema de cobranças:
 * toda inscrição, alteração ou consolidação grava o evento com protocolo único e snapshot em Decimal128.
 */
@Service
public class CobrancaService {

	private static final Logger log = LoggerFactory.getLogger(CobrancaService.class);

	private final NotificacaoCobrancaRepository cobrancaRepository;
	private final AlunoRepository alunoRepository;
	private final SemestreLetivoRepository semestreRepository;
	private final Clock relogio;

	public CobrancaService(NotificacaoCobrancaRepository cobrancaRepository, AlunoRepository alunoRepository,
			SemestreLetivoRepository semestreRepository, Clock relogio) {
		this.cobrancaRepository = cobrancaRepository;
		this.alunoRepository = alunoRepository;
		this.semestreRepository = semestreRepository;
		this.relogio = relogio;
	}

	public NotificacaoCobranca registrarNotificacao(InscricaoSemestre inscricao, String codigoSemestre, String motivo) {
		Instant agora = Instant.now(relogio);
		String prefixoSemestre = codigoSemestre != null ? codigoSemestre.replaceAll("[^0-9A-Za-z]", "") : "SEM";
		String sufixo = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
		String protocolo = "COB-" + prefixoSemestre + "-" + sufixo;

		NotificacaoCobranca notificacao = new NotificacaoCobranca(
				protocolo,
				inscricao.getId(),
				inscricao.getAlunoId(),
				inscricao.getSemestreId(),
				inscricao.gerarItensCobraveis(),
				inscricao.calcularTotalCreditos(),
				inscricao.calcularValorPrevisto(),
				motivo,
				agora);

		notificacao.marcarEnviada(agora);
		NotificacaoCobranca salva = cobrancaRepository.save(notificacao);

		log.info("Sistema de cobranças notificado: protocolo={}, alunoId={}, creditos={}, valorTotal={}",
				salva.getProtocolo(), salva.getAlunoId(), salva.getTotalCreditos(), salva.getValorTotal());
		return salva;
	}

	public List<NotificacaoCobrancaResponse> listarDoAluno(String alunoId) {
		List<NotificacaoCobranca> lista = cobrancaRepository.findByAlunoIdOrderByCriadaEmDesc(alunoId);
		return enriquecer(lista);
	}

	public List<NotificacaoCobrancaResponse> listarTodas(String semestreId) {
		List<NotificacaoCobranca> lista = (semestreId != null && !semestreId.isBlank())
				? cobrancaRepository.findBySemestreIdOrderByCriadaEmDesc(semestreId)
				: cobrancaRepository.findAllByOrderByCriadaEmDesc();
		return enriquecer(lista);
	}

	private List<NotificacaoCobrancaResponse> enriquecer(List<NotificacaoCobranca> lista) {
		if (lista.isEmpty()) {
			return List.of();
		}
		Set<String> idsAlunos = lista.stream().map(NotificacaoCobranca::getAlunoId).collect(Collectors.toSet());
		Set<String> idsSemestres = lista.stream().map(NotificacaoCobranca::getSemestreId).collect(Collectors.toSet());

		Map<String, Aluno> alunosPorId = alunoRepository.findAllById(idsAlunos).stream()
				.collect(Collectors.toMap(Aluno::getId, Function.identity()));
		Map<String, SemestreLetivo> semestresPorId = semestreRepository.findAllById(idsSemestres).stream()
				.collect(Collectors.toMap(SemestreLetivo::getId, Function.identity()));

		return lista.stream()
				.map(n -> NotificacaoCobrancaResponse.de(
						n,
						alunosPorId.get(n.getAlunoId()),
						semestresPorId.get(n.getSemestreId())))
				.toList();
	}

}
