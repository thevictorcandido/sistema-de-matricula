package br.com.matriculas.model;

public record UsuarioResponse(
		String id,
		String login,
		String nome,
		String email,
		Perfil perfil,
		String matricula,
		String cursoId,
		String cursoNome,
		String registroFuncional,
		String titulacao,
		String setor) {

	public static UsuarioResponse de(Usuario usuario, String cursoNome) {
		if (usuario instanceof Aluno aluno) {
			return new UsuarioResponse(aluno.getId(), aluno.getLogin(), aluno.getNome(), aluno.getEmail(),
					aluno.getPerfil(), aluno.getMatricula(), aluno.getCursoId(), cursoNome, null, null, null);
		}
		if (usuario instanceof Professor professor) {
			return new UsuarioResponse(professor.getId(), professor.getLogin(), professor.getNome(),
					professor.getEmail(), professor.getPerfil(), null, null, null, professor.getRegistroFuncional(),
					professor.getTitulacao(), null);
		}
		if (usuario instanceof Secretaria secretaria) {
			return new UsuarioResponse(secretaria.getId(), secretaria.getLogin(), secretaria.getNome(),
					secretaria.getEmail(), secretaria.getPerfil(), null, null, null, null, null,
					secretaria.getSetor());
		}
		return new UsuarioResponse(usuario.getId(), usuario.getLogin(), usuario.getNome(), usuario.getEmail(),
				usuario.getPerfil(), null, null, null, null, null, null);
	}

}
