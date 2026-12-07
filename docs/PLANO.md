# Plano de Construção (`PLANO.md`)

Tarefas em ordem de entrega. Cada tarefa corresponde a uma issue no GitHub e é desenvolvida em branch própria a partir da `main`, encerrada por Pull Request (`Closes #N`). Especificação completa em [SPEC.md](SPEC.md) e direção visual em [DESIGN.md](../DESIGN.md).

## 1. Esqueleto full stack, perfis de banco e CI

- Criar `backend/` com Spring Boot `4.0.9`, Java `25`, Maven Wrapper (`mvnw`), pacote `br.com.matriculas`, dependências WebMVC, Security, Validation, Spring Data MongoDB, JJWT `0.13.0` e `mongo-java-server` `1.47.0`.
- Configurar `application.properties`, perfil `local` (MongoDB em memória na JVM) e perfil `atlas` (`spring.mongodb.uri`, `spring.mongodb.database` e representação `decimal128` para `BigDecimal`), além de `backend/.env.example` e `spring.profiles.active=local` fixo no `maven-surefire-plugin`.
- Criar `frontend/` com React 19, Vite 8 (`127.0.0.1:5173`, proxy `/api`), React Router, Lucide, Biome, Vitest, Playwright e tokens visuais de `DESIGN.md`.
- Configurar `.github/workflows/ci.yml` e rota `GET /api/health`.

**Pronto quando:** `mvnw verify`, `npx biome check`, `npm test` e `npm run build` passam.

## 2. Modelo de domínio, inicializador MongoDB (`$jsonSchema` + índices) e dados iniciais

- Implementar entidades e enums do modelo (`Usuario`, `Secretaria`, `Professor`, `Aluno`, `Curso`, `Disciplina`, `SemestreLetivo`, `OfertaDisciplina`, `InscricaoSemestre`, `ItemMatricula`, `NotificacaoCobranca`, `ItemCobranca`) e seus repositórios.
- Implementar `MongoLocalConfig` (`mongo-java-server`), `MongoAtlasConfig` (`MongoTransactionManager` no perfil `atlas`), `MongoSchemaInitializer` (índices únicos/compostos/multikey e validação `$jsonSchema`) e `DadosIniciaisRunner`.
- Escrever testes unitários de domínio (limite `4 + 2`, quórum `3..60`, cálculo de cobrança) e atualizar diagramas em `docs/uml/v2` se houver ajuste estrutural.

**Pronto quando:** o banco sobe semeado com índices criados e os testes de domínio e persistência passam.

## 3. Autenticação obrigatória com JWT HttpOnly e moldura por perfil

- Implementar `JwtUtil`, `JwtFilter`, `CookieSessao`, `SecurityConfig`, `GlobalExceptionHandler`, `AuthService` (BCrypt em tempo equivalente) e `AuthController` (`login`, `logout`, `me`).
- Implementar cliente HTTP seguro no front, `AuthContext`, proteção de rotas por perfil, tela `Entrar` e moldura em L (`AppShell`) com navegação específica de Aluno, Professor e Secretaria.

**Pronto quando:** os 3 perfis entram com validação de senha, acessos sem login retornam `401`, perfis trocados retornam `403`, e os testes de API e de front passam.

## 4. Gestão acadêmica da Secretaria e ciclo do currículo semestral

- Implementar serviços e controladores de `Curso`, `Disciplina`, `Usuario` (cadastro e edição de professores e alunos pela secretaria) e `SemestreLetivo` / `OfertaDisciplina` (geração do currículo, abertura e encerramento do período com consolidação `>= 3 ATIVA` e `< 3 CANCELADA`).
- Construir as telas da Secretaria: `Currículo e período` (com `ReguaVagas`, cartões de contagem e diálogo de consolidação), `Cursos e disciplinas` e `Professores e alunos`.

**Pronto quando:** a secretaria mantém todos os cadastros, abre/encerra o período consolidando turmas automaticamente, e testes MockMvc cobrem validações e conflitos (`409`).

## 5. Matrícula `4 + 2` do Aluno, reserva atômica de 60 vagas e notificação de cobranças

- Implementar `MatriculaService` e `CobrancaService` com reserva/liberação atômica de vagas via `MongoTemplate.findAndModify` (`totalMatriculados < 60` → `LOTADA` ao atingir 60), validação `4 obrigatórias + 2 optativas` por curso/semestre e gravação de `NotificacaoCobranca` (Outbox).
- Construir as telas do Aluno (`Matrícula do semestre` com `PainelSlotsSemestre` `4 + 2` + `ReguaVagas` e `Comprovante e cobranças`) e a tela `Cobranças notificadas` da Secretaria.

**Pronto quando:** o aluno matricula e cancela dentro do período aberto, o `61º` inscrito é barrado atomicamente com `409`, o sistema de cobranças registra cada protocolo e um aluno não consegue ler dados de outro (`404`).

## 6. Portal do Professor com Aggregation Pipeline sobre índice multikey

- Implementar consulta agregada no MongoDB (`$match → $unwind → $lookup`) para listar alunos matriculados em cada oferta do professor autenticado, com verificação estrita de titularidade da turma.
- Construir a tela `Minhas disciplinas` do Professor com seleção de turma, indicador de quórum e tabela nominal de alunos inscritos.

**Pronto quando:** o professor consulta suas turmas e a lista nominal de alunos matriculados, recebendo `404` ao pedir turma de outro docente.

## 7. Testes ponta a ponta, auditoria visual, responsividade e segurança

- Escrever suíte Playwright cobrindo o fluxo completo nos 3 perfis (matrícula/cancelamento do aluno, diário do professor e encerramento/consolidação pela secretaria) e auditoria de contraste, responsividade, teclado e autorização.
- Registrar evidências medidas em `docs/VERIFICACAO.md`.

**Pronto quando:** todos os testes unitários, de integração e ponta a ponta passam sem erros de console ou violações visuais.

## 8. Revisão final dos diagramas UML, `README.md`, roteiro de apresentação e guia MongoDB Atlas

- Alinhar diagramas finais (`docs/uml/v3`) 1:1 com o código e regerar SVGs.
- Escrever `README.md` completo seguindo o template oficial do professor, `docs/APRESENTACAO.md` e `docs/GUIA_MONGODB_ATLAS.md` (passo a passo detalhado para criação e conexão do cluster no MongoDB Atlas), atualizando o vault no Obsidian.

**Pronto quando:** repositório GitHub, diagramas, documentação e vault estiverem sincronizados e prontos para entrega e conexão imediata com o Atlas.
