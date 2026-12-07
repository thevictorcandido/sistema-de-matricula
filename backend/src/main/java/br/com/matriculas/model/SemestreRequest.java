package br.com.matriculas.model;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SemestreRequest(
		@NotBlank(message = "Informe o código do semestre (ex.: 2027-2).") String codigo,
		@NotNull(message = "Informe a data inicial de matrículas.") LocalDate inicioMatricula,
		@NotNull(message = "Informe a data final de matrículas.") LocalDate fimMatricula,
		Boolean abrirImediatamente) {
}
