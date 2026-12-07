package br.com.matriculas.model;

import jakarta.validation.constraints.NotBlank;

public record OfertaRequest(
		@NotBlank(message = "Selecione a disciplina.") String disciplinaId,
		@NotBlank(message = "Selecione o professor responsável.") String professorId,
		@NotBlank(message = "Informe o horário da turma.") String horario) {
}
