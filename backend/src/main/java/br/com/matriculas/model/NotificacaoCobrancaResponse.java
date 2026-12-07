package br.com.matriculas.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record NotificacaoCobrancaResponse(
		String id,
		String protocolo,
		String inscricaoId,
		String alunoId,
		String alunoNome,
		String alunoMatricula,
		String semestreId,
		String semestreCodigo,
		List<ItemCobranca> itens,
		int totalCreditos,
		BigDecimal valorTotal,
		String motivo,
		StatusNotificacao status,
		Instant criadaEm,
		Instant enviadaEm) {

	public static NotificacaoCobrancaResponse de(NotificacaoCobranca n, Aluno aluno, SemestreLetivo semestre) {
		return new NotificacaoCobrancaResponse(
				n.getId(),
				n.getProtocolo(),
				n.getInscricaoId(),
				n.getAlunoId(),
				aluno != null ? aluno.getNome() : null,
				aluno != null ? aluno.getMatricula() : null,
				n.getSemestreId(),
				semestre != null ? semestre.getCodigo() : null,
				n.getItens(),
				n.getTotalCreditos(),
				n.getValorTotal(),
				n.getMotivo(),
				n.getStatus(),
				n.getCriadaEm(),
				n.getEnviadaEm());
	}

}
