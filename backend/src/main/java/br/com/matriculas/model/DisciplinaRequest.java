package br.com.matriculas.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DisciplinaRequest(
		@NotBlank(message = "Informe o código da disciplina.") String codigo,
		@NotBlank(message = "Informe o nome da disciplina.") String nome,
		@Min(value = 1, message = "A disciplina deve ter ao menos 1 crédito.") int creditos,
		@NotNull(message = "Informe o valor da matrícula.") @DecimalMin(value = "0.00", message = "O valor não pode ser negativo.") BigDecimal valorMatricula,
		@NotBlank(message = "Selecione o curso da disciplina.") String cursoId,
		Boolean ativaCatalogo) {
}
