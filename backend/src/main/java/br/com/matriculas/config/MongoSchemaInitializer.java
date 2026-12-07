package br.com.matriculas.config;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.CollectionOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.schema.JsonSchemaProperty;
import org.springframework.data.mongodb.core.schema.MongoJsonSchema;
import org.springframework.stereotype.Component;

/**
 * Inicializador idempotente do MongoDB (equivalente NoSQL às migrações estruturais):
 * aplica validação $jsonSchema no servidor e cria índices únicos, compostos, esparsos e multikey.
 */
@Component
@Order(1)
public class MongoSchemaInitializer implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(MongoSchemaInitializer.class);

	private final MongoTemplate mongoTemplate;

	public MongoSchemaInitializer(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Override
	public void run(ApplicationArguments args) {
		inicializarEsquemaEIndices();
	}

	public void inicializarEsquemaEIndices() {
		garantirColecaoComSchema("usuarios", MongoJsonSchema.builder()
				.required("login", "senhaHash", "nome", "email", "perfil")
				.properties(
						JsonSchemaProperty.string("login").minLength(3),
						JsonSchemaProperty.string("nome").minLength(2),
						JsonSchemaProperty.string("perfil").possibleValues("SECRETARIA", "PROFESSOR", "ALUNO"))
				.build());

		garantirColecaoComSchema("cursos", MongoJsonSchema.builder()
				.required("codigo", "nome", "creditosTotais")
				.properties(
						JsonSchemaProperty.string("codigo").minLength(2),
						JsonSchemaProperty.int32("creditosTotais"))
				.build());

		garantirColecaoComSchema("disciplinas", MongoJsonSchema.builder()
				.required("codigo", "nome", "creditos", "cursoId")
				.properties(
						JsonSchemaProperty.string("codigo").minLength(3),
						JsonSchemaProperty.int32("creditos"))
				.build());

		garantirColecaoComSchema("semestres", MongoJsonSchema.builder()
				.required("codigo", "status")
				.properties(
						JsonSchemaProperty.string("codigo").minLength(4),
						JsonSchemaProperty.string("status").possibleValues("PLANEJADO", "MATRICULAS_ABERTAS",
								"ENCERRADO"))
				.build());

		garantirColecaoComSchema("ofertas_disciplina", MongoJsonSchema.builder()
				.required("semestreId", "disciplinaId", "professorId", "totalMatriculados", "status")
				.properties(
						JsonSchemaProperty.int32("totalMatriculados"))
				.build());

		garantirColecaoComSchema("inscricoes", MongoJsonSchema.builder()
				.required("alunoId", "semestreId")
				.build());

		garantirColecaoComSchema("notificacoes_cobranca", MongoJsonSchema.builder()
				.required("protocolo", "alunoId", "semestreId", "status")
				.build());

		criarIndices();
	}

	private void garantirColecaoComSchema(String colecao, MongoJsonSchema schema) {
		try {
			if (!mongoTemplate.collectionExists(colecao)) {
				mongoTemplate.createCollection(colecao, CollectionOptions.empty().schema(schema));
			} else {
				Document comando = new Document("collMod", colecao)
						.append("validator", schema.toDocument())
						.append("validationLevel", "strict");
				mongoTemplate.getDb().runCommand(comando);
			}
		} catch (Exception e) {
			log.debug("Validador $jsonSchema ignorado ou parcialmente suportado em '{}': {}", colecao, e.getMessage());
		}
	}

	private void criarIndices() {
		// usuarios: login único; matrícula e registro funcional únicos e esparsos; filtro por perfil
		mongoTemplate.indexOps("usuarios")
				.createIndex(new Index().on("login", Sort.Direction.ASC).named("uk_usuarios_login").unique());
		mongoTemplate.indexOps("usuarios")
				.createIndex(new Index().on("matricula", Sort.Direction.ASC).named("uk_usuarios_matricula").unique()
						.sparse());
		mongoTemplate.indexOps("usuarios")
				.createIndex(new Index().on("registroFuncional", Sort.Direction.ASC).named("uk_usuarios_registro")
						.unique().sparse());
		mongoTemplate.indexOps("usuarios")
				.createIndex(new Index().on("perfil", Sort.Direction.ASC).on("nome", Sort.Direction.ASC)
						.named("idx_usuarios_perfil_nome"));

		// cursos e disciplinas
		mongoTemplate.indexOps("cursos")
				.createIndex(new Index().on("codigo", Sort.Direction.ASC).named("uk_cursos_codigo").unique());
		mongoTemplate.indexOps("disciplinas")
				.createIndex(new Index().on("codigo", Sort.Direction.ASC).named("uk_disciplinas_codigo").unique());
		mongoTemplate.indexOps("disciplinas")
				.createIndex(new Index().on("cursoId", Sort.Direction.ASC).named("idx_disciplinas_curso"));

		// semestres e ofertas
		mongoTemplate.indexOps("semestres")
				.createIndex(new Index().on("codigo", Sort.Direction.ASC).named("uk_semestres_codigo").unique());
		mongoTemplate.indexOps("ofertas_disciplina")
				.createIndex(new Index().on("semestreId", Sort.Direction.ASC)
						.on("disciplinaId", Sort.Direction.ASC)
						.named("uk_ofertas_semestre_disciplina")
						.unique());
		mongoTemplate.indexOps("ofertas_disciplina")
				.createIndex(new Index().on("semestreId", Sort.Direction.ASC)
						.on("professorId", Sort.Direction.ASC)
						.named("idx_ofertas_semestre_professor"));

		// inscricoes: índice composto único por aluno+semestre e índice multikey sobre os itens embutidos
		mongoTemplate.indexOps("inscricoes")
				.createIndex(new Index().on("alunoId", Sort.Direction.ASC)
						.on("semestreId", Sort.Direction.ASC)
						.named("uk_inscricoes_aluno_semestre")
						.unique());
		mongoTemplate.indexOps("inscricoes")
				.createIndex(new Index().on("itens.ofertaDisciplinaId", Sort.Direction.ASC)
						.on("itens.status", Sort.Direction.ASC)
						.named("idx_multikey_itens_oferta_status"));

		// notificacoes_cobranca (Outbox)
		mongoTemplate.indexOps("notificacoes_cobranca")
				.createIndex(new Index().on("protocolo", Sort.Direction.ASC).named("uk_cobrancas_protocolo").unique());
		mongoTemplate.indexOps("notificacoes_cobranca")
				.createIndex(new Index().on("alunoId", Sort.Direction.ASC)
						.on("semestreId", Sort.Direction.ASC)
						.on("criadaEm", Sort.Direction.DESC)
						.named("idx_cobrancas_aluno_semestre"));
	}

}
