package br.com.matriculas.model;

import java.math.BigDecimal;

public class ItemCobranca {

	private String disciplinaCodigo;
	private String disciplinaNome;
	private int creditos;
	private TipoOpcao tipoOpcao;
	private BigDecimal valor;

	public ItemCobranca() {
	}

	public ItemCobranca(String disciplinaCodigo, String disciplinaNome, int creditos, TipoOpcao tipoOpcao,
			BigDecimal valor) {
		this.disciplinaCodigo = disciplinaCodigo;
		this.disciplinaNome = disciplinaNome;
		this.creditos = creditos;
		this.tipoOpcao = tipoOpcao;
		this.valor = valor;
	}

	public String getDisciplinaCodigo() {
		return disciplinaCodigo;
	}

	public void setDisciplinaCodigo(String disciplinaCodigo) {
		this.disciplinaCodigo = disciplinaCodigo;
	}

	public String getDisciplinaNome() {
		return disciplinaNome;
	}

	public void setDisciplinaNome(String disciplinaNome) {
		this.disciplinaNome = disciplinaNome;
	}

	public int getCreditos() {
		return creditos;
	}

	public void setCreditos(int creditos) {
		this.creditos = creditos;
	}

	public TipoOpcao getTipoOpcao() {
		return tipoOpcao;
	}

	public void setTipoOpcao(TipoOpcao tipoOpcao) {
		this.tipoOpcao = tipoOpcao;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public void setValor(BigDecimal valor) {
		this.valor = valor;
	}

}
