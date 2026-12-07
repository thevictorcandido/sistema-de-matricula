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
import org.springframework.web.bind.annotation.RestController;

import br.com.matriculas.model.Curso;
import br.com.matriculas.model.CursoRequest;
import br.com.matriculas.service.CursoService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {

	private final CursoService cursoService;

	public CursoController(CursoService cursoService) {
		this.cursoService = cursoService;
	}

	@GetMapping
	public List<Curso> listar() {
		return cursoService.listar();
	}

	@PostMapping
	public ResponseEntity<Curso> criar(@Valid @RequestBody CursoRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(cursoService.criar(request));
	}

	@PutMapping("/{id}")
	public Curso atualizar(@PathVariable String id, @Valid @RequestBody CursoRequest request) {
		return cursoService.atualizar(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> excluir(@PathVariable String id) {
		cursoService.excluir(id);
		return ResponseEntity.noContent().build();
	}

}
