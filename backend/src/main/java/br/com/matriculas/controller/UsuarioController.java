package br.com.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.matriculas.model.AlunoRequest;
import br.com.matriculas.model.ProfessorRequest;
import br.com.matriculas.model.UsuarioResponse;
import br.com.matriculas.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

	private final UsuarioService usuarioService;

	public UsuarioController(UsuarioService usuarioService) {
		this.usuarioService = usuarioService;
	}

	@GetMapping("/professores")
	public List<UsuarioResponse> listarProfessores() {
		return usuarioService.listarProfessores();
	}

	@PostMapping("/professores")
	public ResponseEntity<UsuarioResponse> criarProfessor(@Valid @RequestBody ProfessorRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.criarProfessor(request));
	}

	@PutMapping("/professores/{id}")
	public UsuarioResponse atualizarProfessor(@PathVariable String id, @Valid @RequestBody ProfessorRequest request) {
		return usuarioService.atualizarProfessor(id, request);
	}

	@GetMapping("/alunos")
	public List<UsuarioResponse> listarAlunos() {
		return usuarioService.listarAlunos();
	}

	@PostMapping("/alunos")
	public ResponseEntity<UsuarioResponse> criarAluno(@Valid @RequestBody AlunoRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.criarAluno(request));
	}

	@PutMapping("/alunos/{id}")
	public UsuarioResponse atualizarAluno(@PathVariable String id, @Valid @RequestBody AlunoRequest request) {
		return usuarioService.atualizarAluno(id, request);
	}

}
