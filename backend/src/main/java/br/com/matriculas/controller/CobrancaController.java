package br.com.matriculas.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.matriculas.model.NotificacaoCobrancaResponse;
import br.com.matriculas.security.UsuarioAutenticado;
import br.com.matriculas.service.CobrancaService;

@RestController
@RequestMapping("/api/cobrancas")
public class CobrancaController {

	private final CobrancaService cobrancaService;

	public CobrancaController(CobrancaService cobrancaService) {
		this.cobrancaService = cobrancaService;
	}

	@GetMapping("/minhas")
	public List<NotificacaoCobrancaResponse> listarMinhas(@AuthenticationPrincipal UsuarioAutenticado autenticado) {
		return cobrancaService.listarDoAluno(autenticado.id());
	}

	@GetMapping
	public List<NotificacaoCobrancaResponse> listarTodas(@RequestParam(required = false) String semestreId) {
		return cobrancaService.listarTodas(semestreId);
	}

}
