package br.com.matriculas.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ProfessorRequest(
		@NotBlank(message = "Informe o usuário de login.") String login,
		String senha,
		@NotBlank(message = "Informe o nome completo.") String nome,
		@NotBlank(message = "Informe o e-mail institucional.") @Email(message = "Informe um e-mail válido.") String email,
		@NotBlank(message = "Informe o registro funcional.") String registroFuncional,
		@NotBlank(message = "Informe a titulação.") String titulacao) {
}
