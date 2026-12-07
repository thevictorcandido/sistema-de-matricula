package br.com.matriculas.model;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "disciplinas")
public class Disciplina {

	@Id
	private String id;
	private String codigo;
	private String nome;
	private int creditos;
	private BigDecimal valorMatricula;
	private String cursoId;
	private boolean ativaCatalogo = true;

	public Disciplina() {
	}

	public Disciplina(String codigo, String nome, int creditos, BigDecimal valorMatricula, String cursoId) {
		this.codigo = codigo;
		this.nome = nome;
		this.creditos = creditos;
		this.valorMatricula = valorMatricula;
		this.cursoId = cursoId;
		this.ativaCatalogo = true;
	}

	public void atualizar(String codigo, String nome, int creditos, BigDecimal valorMatricula, String cursoId,
			boolean ativaCatalogo) {
		this.codigo = codigo;
		this.nome = nome;
		this.creditos = creditos;
		this.valorMatricula = valorMatricula;
		this.cursoId = cursoId;
		this.ativaCatalogo = ativaCatalogo;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCodigo() {
		return codigo;
	}

	public void setCodigo(String codigo) {
		this.codigo = codigo;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public int getCreditos() {
		return creditos;
	}

	public void setCreditos(int creditos) {
		this.creditos = creditos;
	}

	public BigDecimal getValorMatricula() {
		return valorMatricula;
	}

	public void setValorMatricula(BigDecimal valorMatricula) {
		this.valorMatricula = valorMatricula;
	}

	public String getCursoId() {
		return cursoId;
	}

	public void setCursoId(String cursoId) {
		this.cursoId = cursoId;
	}

	public boolean isAtivaCatalogo() {
		return ativaCatalogo;
	}

	public void setAtivaCatalogo(boolean ativaCatalogo) {
		this.ativaCatalogo = ativaCatalogo;
	}

}
