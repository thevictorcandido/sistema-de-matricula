package br.com.matriculas.controller;

import java.util.Map;

import org.springframework.core.env.Environment;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
public class HealthController {

	private final MongoTemplate mongoTemplate;
	private final Environment environment;

	public HealthController(MongoTemplate mongoTemplate, Environment environment) {
		this.mongoTemplate = mongoTemplate;
		this.environment = environment;
	}

	@GetMapping
	public Map<String, Object> health() {
		String[] perfis = environment.getActiveProfiles();
		String perfil = perfis.length > 0 ? perfis[0] : "local";
		String banco = mongoTemplate.getDb().getName();
		return Map.of("status", "UP", "perfil", perfil, "banco", banco);
	}

}
