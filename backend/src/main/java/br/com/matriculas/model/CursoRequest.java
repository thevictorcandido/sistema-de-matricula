package br.com.matriculas.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CursoRequest(
		@NotBlank(message = "Informe o código do curso.") String codigo,
		@NotBlank(message = "Informe o nome do curso.") String nome,
		@Min(value = 1, message = "O número de créditos deve ser maior que zero.") int creditosTotais) {
}
