package br.com.matriculas.model;

import java.util.Map;

public record ErroResponse(String mensagem, Map<String, String> campos) {

	public ErroResponse(String mensagem) {
		this(mensagem, Map.of());
	}

}
