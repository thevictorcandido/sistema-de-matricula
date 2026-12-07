package br.com.matriculas.model;

import java.math.BigDecimal;
import java.time.Instant;

public class ItemMatricula {

	private String ofertaDisciplinaId;
	private String disciplinaCodigo;
	private String disciplinaNome;
	private int creditos;
	private BigDecimal valor;
	private TipoOpcao tipoOpcao;
	private StatusItemMatricula status;
	private Instant dataRegistro;

	public ItemMatricula() {
	}

	public ItemMatricula(String ofertaDisciplinaId, String disciplinaCodigo, String disciplinaNome, int creditos,
			BigDecimal valor, TipoOpcao tipoOpcao, Instant dataRegistro) {
		this.ofertaDisciplinaId = ofertaDisciplinaId;
		this.disciplinaCodigo = disciplinaCodigo;
		this.disciplinaNome = disciplinaNome;
		this.creditos = creditos;
		this.valor = valor;
		this.tipoOpcao = tipoOpcao;
		this.status = StatusItemMatricula.MATRICULADA;
		this.dataRegistro = dataRegistro;
	}

	public boolean isAtiva() {
		return status == StatusItemMatricula.MATRICULADA || status == StatusItemMatricula.CONFIRMADA;
	}

	public String getOfertaDisciplinaId() {
		return ofertaDisciplinaId;
	}

	public void setOfertaDisciplinaId(String ofertaDisciplinaId) {
		this.ofertaDisciplinaId = ofertaDisciplinaId;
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

	public BigDecimal getValor() {
		return valor;
	}

	public void setValor(BigDecimal valor) {
		this.valor = valor;
	}

	public TipoOpcao getTipoOpcao() {
		return tipoOpcao;
	}

	public void setTipoOpcao(TipoOpcao tipoOpcao) {
		this.tipoOpcao = tipoOpcao;
	}

	public StatusItemMatricula getStatus() {
		return status;
	}

	public void setStatus(StatusItemMatricula status) {
		this.status = status;
	}

	public Instant getDataRegistro() {
		return dataRegistro;
	}

	public void setDataRegistro(Instant dataRegistro) {
		this.dataRegistro = dataRegistro;
	}

}
