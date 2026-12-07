package br.com.matriculas.security;

import br.com.matriculas.model.Perfil;

public record UsuarioAutenticado(String id, String login, Perfil perfil) {
}
