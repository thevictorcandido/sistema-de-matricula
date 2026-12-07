package br.com.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.matriculas.model.DisciplinaRequest;
import br.com.matriculas.model.DisciplinaResponse;
import br.com.matriculas.service.DisciplinaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {

	private final DisciplinaService disciplinaService;

	public DisciplinaController(DisciplinaService disciplinaService) {
		this.disciplinaService = disciplinaService;
	}

	@GetMapping
	public List<DisciplinaResponse> listar(@RequestParam(required = false) String cursoId) {
		return disciplinaService.listar(cursoId);
	}

	@PostMapping
	public ResponseEntity<DisciplinaResponse> criar(@Valid @RequestBody DisciplinaRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(disciplinaService.criar(request));
	}

	@PutMapping("/{id}")
	public DisciplinaResponse atualizar(@PathVariable String id, @Valid @RequestBody DisciplinaRequest request) {
		return disciplinaService.atualizar(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable String id) {
		disciplinaService.excluir(id);
		return ResponseEntity.noContent().build();
	}

}
