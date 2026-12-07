package br.com.matriculas.model;

import java.time.Instant;

public record AlunoMatriculadoResponse(
		String alunoId,
		String nome,
		String matricula,
		String email,
		String cursoNome,
		TipoOpcao tipoOpcao,
		StatusItemMatricula status,
		Instant dataRegistro) {
}
