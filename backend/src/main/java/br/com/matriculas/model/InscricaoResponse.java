package br.com.matriculas.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record InscricaoResponse(
		String id,
		String alunoId,
		String semestreId,
		String semestreCodigo,
		StatusSemestre statusSemestre,
		List<ItemMatricula> itens,
		long totalObrigatoriasAtivas,
		long totalOptativasAtivas,
		int totalCreditos,
		BigDecimal valorPrevisto,
		String ultimoProtocoloCobranca,
		Instant atualizadoEm) {

	public static InscricaoResponse de(InscricaoSemestre inscricao, SemestreLetivo semestre, String ultimoProtocolo) {
		return new InscricaoResponse(
				inscricao.getId(),
				inscricao.getAlunoId(),
				semestre.getId(),
				semestre.getCodigo(),
				semestre.getStatus(),
				inscricao.getItens(),
				inscricao.contarAtivasPorTipo(TipoOpcao.OBRIGATORIA),
				inscricao.contarAtivasPorTipo(TipoOpcao.OPTATIVA),
				inscricao.calcularTotalCreditos(),
				inscricao.calcularValorPrevisto(),
				ultimoProtocolo,
				inscricao.getAtualizadoEm());
	}

	public static InscricaoResponse vazia(String alunoId, SemestreLetivo semestre) {
		return new InscricaoResponse(
				null,
				alunoId,
				semestre.getId(),
				semestre.getCodigo(),
				semestre.getStatus(),
				List.of(),
				0,
				0,
				0,
				BigDecimal.ZERO,
				null,
				null);
	}

}
