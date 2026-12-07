package br.com.matriculas.exception;

public class CredenciaisInvalidasException extends RuntimeException {

	public CredenciaisInvalidasException() {
		super("Usuário ou senha incorretos.");
	}

}
