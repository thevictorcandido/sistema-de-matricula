package br.com.matriculas.model;

import java.math.BigDecimal;

public record OfertaResponse(
		String id,
		String semestreId,
		String semestreCodigo,
		String disciplinaId,
		String disciplinaCodigo,
		String disciplinaNome,
		int creditos,
		BigDecimal valorMatricula,
		String cursoId,
		String cursoCodigo,
		String cursoNome,
		String professorId,
		String professorNome,
		String horario,
		int totalMatriculados,
		int minimoAlunos,
		int maximoAlunos,
		StatusOferta status) {

	public static OfertaResponse de(OfertaDisciplina oferta, SemestreLetivo semestre, Disciplina disciplina,
			Curso curso, Professor professor) {
		return new OfertaResponse(
				oferta.getId(),
				oferta.getSemestreId(),
				semestre != null ? semestre.getCodigo() : null,
				oferta.getDisciplinaId(),
				disciplina != null ? disciplina.getCodigo() : null,
				disciplina != null ? disciplina.getNome() : null,
				disciplina != null ? disciplina.getCreditos() : 0,
				disciplina != null ? disciplina.getValorMatricula() : BigDecimal.ZERO,
				oferta.getCursoId(),
				curso != null ? curso.getCodigo() : null,
				curso != null ? curso.getNome() : null,
				oferta.getProfessorId(),
				professor != null ? professor.getNome() : null,
				oferta.getHorario(),
				oferta.getTotalMatriculados(),
				oferta.getMinimoAlunos(),
				oferta.getMaximoAlunos(),
				oferta.getStatus());
	}

}
