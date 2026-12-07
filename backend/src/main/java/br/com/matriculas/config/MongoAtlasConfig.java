package br.com.matriculas.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;

/**
 * Habilita transações ACID multi-documento no Replica Set nativo do MongoDB Atlas (M0+).
 * Isolado no perfil "atlas" porque o servidor em memória do perfil "local" roda standalone.
 */
@Configuration
@Profile("atlas")
public class MongoAtlasConfig {

	@Bean
	MongoTransactionManager transactionManager(MongoDatabaseFactory dbFactory) {
		return new MongoTransactionManager(dbFactory);
	}

}
