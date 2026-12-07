package br.com.matriculas.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.matriculas.model.AlunoMatriculadoResponse;
import br.com.matriculas.model.OfertaResponse;
import br.com.matriculas.security.UsuarioAutenticado;
import br.com.matriculas.service.ProfessorService;

@RestController
@RequestMapping("/api/professor")
public class ProfessorController {

	private final ProfessorService professorService;

	public ProfessorController(ProfessorService professorService) {
		this.professorService = professorService;
	}

	@GetMapping("/ofertas")
	public List<OfertaResponse> listarOfertas(@AuthenticationPrincipal UsuarioAutenticado autenticado,
			@RequestParam(required = false) String semestreId) {
		return professorService.listarOfertas(autenticado.id(), semestreId);
	}

	@GetMapping("/ofertas/{ofertaId}/alunos")
	public List<AlunoMatriculadoResponse> listarAlunos(@AuthenticationPrincipal UsuarioAutenticado autenticado,
			@PathVariable String ofertaId) {
		return professorService.listarAlunosDaOferta(autenticado.id(), ofertaId);
	}

}
