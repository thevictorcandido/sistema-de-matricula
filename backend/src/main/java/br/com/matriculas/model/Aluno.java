package br.com.matriculas.model;

import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "usuarios")
@TypeAlias("aluno")
public class Aluno extends Usuario {

	private String matricula;
	private String cursoId;

	public Aluno() {
		setPerfil(Perfil.ALUNO);
	}

	public Aluno(String login, String senhaHash, String nome, String email, String matricula, String cursoId) {
		super(login, senhaHash, nome, email, Perfil.ALUNO);
		this.matricula = matricula;
		this.cursoId = cursoId;
	}

	@Override
	public Perfil getPerfil() {
		return Perfil.ALUNO;
	}

	public void atualizarDiscente(String nome, String email, String matricula, String cursoId) {
		atualizarDadosBasicos(nome, email);
		this.matricula = matricula;
		this.cursoId = cursoId;
	}

	public String getMatricula() {
		return matricula;
	}

	public void setMatricula(String matricula) {
		this.matricula = matricula;
	}

	public String getCursoId() {
		return cursoId;
	}

	public void setCursoId(String cursoId) {
		this.cursoId = cursoId;
	}

}
