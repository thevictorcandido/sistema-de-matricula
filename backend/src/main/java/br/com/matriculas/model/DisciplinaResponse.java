package br.com.matriculas.model;

import java.math.BigDecimal;

public record DisciplinaResponse(
		String id,
		String codigo,
		String nome,
		int creditos,
		BigDecimal valorMatricula,
		String cursoId,
		String cursoCodigo,
		String cursoNome,
		boolean ativaCatalogo) {

	public static DisciplinaResponse de(Disciplina d, Curso curso) {
		return new DisciplinaResponse(
				d.getId(),
				d.getCodigo(),
				d.getNome(),
				d.getCreditos(),
				d.getValorMatricula(),
				d.getCursoId(),
				curso != null ? curso.getCodigo() : null,
				curso != null ? curso.getNome() : null,
				d.isAtivaCatalogo());
	}

}
