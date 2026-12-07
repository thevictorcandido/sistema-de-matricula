package br.com.matriculas.exception;

public class CampoInvalidoException extends RuntimeException {

	private final String campo;
	private final boolean conflito;

	public CampoInvalidoException(String campo, String mensagem, boolean conflito) {
		super(mensagem);
		this.campo = campo;
		this.conflito = conflito;
	}

	public String getCampo() {
		return campo;
	}

	public boolean isConflito() {
		return conflito;
	}

}
