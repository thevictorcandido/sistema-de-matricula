package br.com.matriculas.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.matriculas.model.InscricaoResponse;
import br.com.matriculas.model.MatriculaItemRequest;
import br.com.matriculas.security.UsuarioAutenticado;
import br.com.matriculas.service.MatriculaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

	private final MatriculaService matriculaService;

	public MatriculaController(MatriculaService matriculaService) {
		this.matriculaService = matriculaService;
	}

	@GetMapping("/semestre/{semestreId}")
	public InscricaoResponse consultar(@AuthenticationPrincipal UsuarioAutenticado autenticado,
			@PathVariable String semestreId) {
		return matriculaService.consultarInscricao(autenticado.id(), semestreId);
	}

	@PostMapping("/semestre/{semestreId}/itens")
	public ResponseEntity<InscricaoResponse> matricular(@AuthenticationPrincipal UsuarioAutenticado autenticado,
			@PathVariable String semestreId, @Valid @RequestBody MatriculaItemRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(matriculaService.matricular(autenticado.id(), semestreId, request));
	}

	@DeleteMapping("/semestre/{semestreId}/itens/{ofertaId}")
	public InscricaoResponse cancelar(@AuthenticationPrincipal UsuarioAutenticado autenticado,
			@PathVariable String semestreId, @PathVariable String ofertaId) {
		return matriculaService.cancelarDisciplina(autenticado.id(), semestreId, ofertaId);
	}

}
