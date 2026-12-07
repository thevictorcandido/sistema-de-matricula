package br.com.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "cursos")
public class Curso {

	@Id
	private String id;
	private String codigo;
	private String nome;
	private int creditosTotais;

	public Curso() {
	}

	public Curso(String codigo, String nome, int creditosTotais) {
		this.codigo = codigo;
		this.nome = nome;
		this.creditosTotais = creditosTotais;
	}

	public void atualizar(String codigo, String nome, int creditosTotais) {
		this.codigo = codigo;
		this.nome = nome;
		this.creditosTotais = creditosTotais;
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

	public int getCreditosTotais() {
		return creditosTotais;
	}

	public void setCreditosTotais(int creditosTotais) {
		this.creditosTotais = creditosTotais;
	}

}
