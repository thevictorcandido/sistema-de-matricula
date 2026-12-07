package br.com.matriculas.model;

import org.springframework.data.annotation.TypeAlias;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "usuarios")
@TypeAlias("secretaria")
public class Secretaria extends Usuario {

	private String setor;

	public Secretaria() {
		setPerfil(Perfil.SECRETARIA);
	}

	public Secretaria(String login, String senhaHash, String nome, String email, String setor) {
		super(login, senhaHash, nome, email, Perfil.SECRETARIA);
		this.setor = setor;
	}

	@Override
	public Perfil getPerfil() {
		return Perfil.SECRETARIA;
	}

	public String getSetor() {
		return setor;
	}

	public void setSetor(String setor) {
		this.setor = setor;
	}

}
