package br.com.matriculas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

import de.bwaldvogel.mongo.MongoServer;
import de.bwaldvogel.mongo.backend.memory.MemoryBackend;

/**
 * Sobe um servidor MongoDB Wire Protocol em memória na JVM quando o perfil "local" está ativo.
 * Dispensa Docker e evita binários externos não assinados no Windows.
 */
@Configuration
@Profile("local")
public class MongoLocalConfig {

	@Bean(destroyMethod = "shutdown")
	MongoServer mongoServer() {
		MongoServer server = new MongoServer(new MemoryBackend());
		server.bind();
		return server;
	}

	@Bean(destroyMethod = "close")
	MongoClient mongoClient(MongoServer mongoServer) {
		return MongoClients.create(mongoServer.getConnectionString());
	}

}
