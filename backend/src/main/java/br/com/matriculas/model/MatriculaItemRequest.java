package br.com.matriculas.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MatriculaItemRequest(
		@NotBlank(message = "Selecione a oferta de disciplina.") String ofertaDisciplinaId,
		@NotNull(message = "Informe a modalidade da opção (OBRIGATORIA ou OPTATIVA).") TipoOpcao tipoOpcao) {
}
