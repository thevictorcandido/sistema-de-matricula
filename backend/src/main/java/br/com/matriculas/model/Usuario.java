package br.com.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "usuarios")
public abstract class Usuario {

	@Id
	private String id;
	private String login;
	private String senhaHash;
	private String nome;
	private String email;
	private Perfil perfil;

	protected Usuario() {
	}

	protected Usuario(String login, String senhaHash, String nome, String email, Perfil perfil) {
		this.login = login;
		this.senhaHash = senhaHash;
		this.nome = nome;
		this.email = email;
		this.perfil = perfil;
	}

	public Perfil getPerfil() {
		return perfil;
	}

	public void setPerfil(Perfil perfil) {
		this.perfil = perfil;
	}

	public void atualizarDadosBasicos(String nome, String email) {
		this.nome = nome;
		this.email = email;
	}

	public void atualizarSenhaHash(String novaSenhaHash) {
		this.senhaHash = novaSenhaHash;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getLogin() {
		return login;
	}

	public void setLogin(String login) {
		this.login = login;
	}

	public String getSenhaHash() {
		return senhaHash;
	}

	public void setSenhaHash(String senhaHash) {
		this.senhaHash = senhaHash;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

}
