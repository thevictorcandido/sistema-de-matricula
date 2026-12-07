package br.com.matriculas.model;

import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "usuarios")
@TypeAlias("professor")
public class Professor extends Usuario {

	private String registroFuncional;
	private String titulacao;

	public Professor() {
		setPerfil(Perfil.PROFESSOR);
	}

	public Professor(String login, String senhaHash, String nome, String email, String registroFuncional,
			String titulacao) {
		super(login, senhaHash, nome, email, Perfil.PROFESSOR);
		this.registroFuncional = registroFuncional;
		this.titulacao = titulacao;
	}

	@Override
	public Perfil getPerfil() {
		return Perfil.PROFESSOR;
	}

	public void atualizarDocente(String nome, String email, String registroFuncional, String titulacao) {
		atualizarDadosBasicos(nome, email);
		this.registroFuncional = registroFuncional;
		this.titulacao = titulacao;
	}

	public String getRegistroFuncional() {
		return registroFuncional;
	}

	public void setRegistroFuncional(String registroFuncional) {
		this.registroFuncional = registroFuncional;
	}

	public String getTitulacao() {
		return titulacao;
	}

	public void setTitulacao(String titulacao) {
		this.titulacao = titulacao;
	}

}
