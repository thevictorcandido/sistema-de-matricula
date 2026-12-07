package br.com.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.matriculas.model.OfertaRequest;
import br.com.matriculas.model.OfertaResponse;
import br.com.matriculas.model.SemestreLetivo;
import br.com.matriculas.model.SemestreRequest;
import br.com.matriculas.service.SemestreService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/semestres")
public class SemestreController {

	private final SemestreService semestreService;

	public SemestreController(SemestreService semestreService) {
		this.semestreService = semestreService;
	}

	@GetMapping
	public List<SemestreLetivo> listar() {
		return semestreService.listar();
	}

	@PostMapping
	public ResponseEntity<SemestreLetivo> criar(@Valid @RequestBody SemestreRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(semestreService.criar(request));
	}

	@PostMapping("/{id}/abrir")
	public SemestreLetivo abrir(@PathVariable String id) {
		return semestreService.abrirMatriculas(id);
	}

	@PostMapping("/{id}/encerrar")
	public SemestreLetivo encerrar(@PathVariable String id) {
		return semestreService.encerrarMatriculas(id);
	}

	@GetMapping("/{id}/ofertas")
	public List<OfertaResponse> listarOfertas(@PathVariable String id) {
		return semestreService.listarOfertasDoSemestre(id);
	}

	@PostMapping("/{id}/ofertas")
	public ResponseEntity<OfertaResponse> criarOferta(@PathVariable String id,
			@Valid @RequestBody OfertaRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(semestreService.criarOferta(id, request));
	}

	@DeleteMapping("/{id}/ofertas/{ofertaId}")
	public ResponseEntity<Void> removerOferta(@PathVariable String id, @PathVariable String ofertaId) {
		semestreService.removerOferta(id, ofertaId);
		return ResponseEntity.noContent().build();
	}

}
