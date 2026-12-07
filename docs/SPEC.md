# Especificação Técnica (`SPEC.md`)

Especificação completa do **Sistema de Matrículas Universitárias** (Laboratório 03 — DIAW). Toda decisão de código, banco de dados, segurança e interface segue este documento e o [DESIGN.md](../DESIGN.md).

---

## 1. Arquitetura e Stack

- **Back-end:** Java 25 (JDK), Spring Boot 4.0.9, Spring WebMVC, Spring Security, Bean Validation, Spring Data MongoDB 5 e JJWT `0.13.0` (`jjwt-gson`), empacotado com Apache Maven (`mvnw`).
- **Pacotes (`br.com.matriculas`):** `application`, `config`, `controller`, `exception`, `model`, `repository`, `security`, `service` (organização usada na disciplina, sem pacote `dto`; modelos de requisição e resposta ficam em `model`, jamais expondo `senhaHash`).
- **Front-end:** React 19, Vite 8, React Router, CSS Modules com os tokens de [DESIGN.md](../DESIGN.md) e ícones `lucide-react`. Proxy de `/api` para `http://127.0.0.1:8080` em desenvolvimento (mesma origem, sem CORS).
- **Banco de Dados:**
  - **Perfil `atlas`:** MongoDB Atlas via `spring.mongodb.uri=${MONGODB_URI}` e `spring.mongodb.database=${MONGODB_DATABASE:matriculas}`, com representação explícita `spring.mongodb.representation.big-decimal=decimal128` e `spring.mongodb.representation.uuid=standard`, mais `MongoTransactionManager` habilitado para transações ACID multi-documento no Replica Set do Atlas.
  - **Perfil `local` (padrão sem `.env` e fixo nos testes):** servidor MongoDB Wire Protocol em memória na JVM com `de.bwaldvogel:mongo-java-server` `1.47.0`, sem necessidade de Docker nem download de binários externos.
- **Fuso horário:** `Clock` injetável fixado em `America/Sao_Paulo` para validação consistente do período de matrículas.

---

## 2. Modelagem de Documentos e Soluções MongoDB

| Coleção | Classe | Chaves, Índices e Garantias Nativas no MongoDB |
|---|---|---|
| `usuarios` | `Usuario` (`Secretaria`, `Professor`, `Aluno` com `@TypeAlias`) | Índice único em `login`; índice parcial/único esparso em `matricula` (alunos) e `registroFuncional` (professores). Validação `$jsonSchema` para campos obrigatórios. |
| `cursos` | `Curso` | Índice único em `codigo` (ex.: `ESW`). Guarda `nome` e `creditosTotais` (`>= 1`). |
| `disciplinas` | `Disciplina` | Índice único em `codigo` (ex.: `ESW204`); índice em `cursoId`. Guarda `nome`, `creditos` (`>= 1`), `valorMatricula` (`Decimal128`) e `ativaCatalogo`. |
| `semestres` | `SemestreLetivo` | Índice único em `codigo` (ex.: `2027-1`). Guarda `inicioMatricula`, `fimMatricula` e `status` (`PLANEJADO`, `MATRICULAS_ABERTAS`, `ENCERRADO`). |
| `ofertas_disciplina` | `OfertaDisciplina` | Índice composto único `{ semestreId: 1, disciplinaId: 1 }`; índice `{ semestreId: 1, professorId: 1 }`. Controla `totalMatriculados` (`0..60`), `minimoAlunos` (`3`), `maximoAlunos` (`60`), `status` (`ABERTA`, `LOTADA`, `ATIVA`, `CANCELADA`) e `@Version Long versao`. |
| `inscricoes` | `InscricaoSemestre` + `List<ItemMatricula>` embutida | Índice composto único `{ alunoId: 1, semestreId: 1 }`; **índice multikey** `{ "itens.ofertaDisciplinaId": 1, "itens.status": 1 }` para consulta rápida de alunos matriculados por turma via Aggregation Pipeline; `@Version Long versao`. |
| `notificacoes_cobranca` | `NotificacaoCobranca` + `List<ItemCobranca>` embutida | Índice único em `protocolo`; índice `{ alunoId: 1, semestreId: 1, criadaEm: -1 }`. Padrão Outbox auditável para integração com o sistema de cobranças. |

### Regras de Concorrência e Integridade no Motor do Banco

1. **Teto atômico de 60 alunos por disciplina:**
   - Ao matricular, o serviço executa `MongoTemplate.findAndModify` na coleção `ofertas_disciplina` com filtro `{ _id: ofertaId, status: "ABERTA", totalMatriculados: { $lt: 60 } }` e atualização `$inc: { totalMatriculados: 1 }`.
   - Se o documento retornado após o incremento tiver `totalMatriculados == 60`, atualiza atomicamente `status` para `LOTADA`. Se o `findAndModify` retornar `null`, a oferta já atingiu 60 ou não está aberta, respondendo `409 Conflict`.
   - Ao cancelar durante período aberto, executa decremento condicional `{ _id: ofertaId, status: { $in: ["ABERTA", "LOTADA"] }, totalMatriculados: { $gt: 0 } }` com `$inc: { totalMatriculados: -1 }` e `$set: { status: "ABERTA" }`.
2. **Limite `4 + 2` por aluno no semestre:**
   - Validado sobre o documento agregado `InscricaoSemestre`: no máximo **4 itens ativos** (`MATRICULADA` / `CONFIRMADA`) com `tipoOpcao == OBRIGATORIA` e no máximo **2 itens ativos** com `tipoOpcao == OPTATIVA`.
   - Disciplinas `OBRIGATORIA` (1ª opção) devem pertencer ao `cursoId` do aluno; disciplinas `OPTATIVA` (alternativas) podem ser escolhidas entre qualquer oferta aberta do semestre em que o aluno ainda não esteja inscrito.
3. **Encerramento e consolidação do semestre (`>= 3` vs `< 3`):**
   - Ao encerrar o período de matrículas de um semestre `MATRICULAS_ABERTAS`, o semestre passa a `ENCERRADO`.
   - Todas as ofertas do semestre com `totalMatriculados >= 3` passam a `ATIVA`; ofertas com `totalMatriculados < 3` passam a `CANCELADA`.
   - Em cada `InscricaoSemestre` daquele semestre, os itens `MATRICULADA` viram `CONFIRMADA` (se a oferta ficou `ATIVA`) ou `DISCIPLINA_CANCELADA` (se a oferta ficou `CANCELADA`), gerando nova `NotificacaoCobranca` consolidada cobrando apenas as disciplinas `CONFIRMADA`.
4. **Prevenção de NoSQL Injection:**
   - Todos os corpos de requisição são classes Java fortemente tipadas com Bean Validation (`@NotBlank`, `@Positive`, `@Size`, `@Email`); nenhum endpoint recebe `Map` ou `Document` cru. Filtros textuais escapam entrada com `Pattern.quote`.

---

## 3. Autenticação, Autorização e Formato de Erro

- **Sessão:** JWT assinado com HMAC-SHA256 (`jjwt 0.13.0`), gravado em cookie `sessao` (`HttpOnly`, `SameSite=Strict`, `Path=/`).
- **Comparação constante no login:** quando o `login` não existe, `BCryptPasswordEncoder.matches` é executado contra um hash de referência pré-calculado antes de lançar `CredenciaisInvalidasException("Usuário ou senha incorretos.")`.
- **Autorização:**
  - Públicas: `GET /api/health`, `POST /api/auth/login`, `POST /api/auth/logout`, `/error`.
  - Qualquer autenticado: `GET /api/auth/me`, `GET /api/semestres`, `GET /api/semestres/{id}/ofertas`, `GET /api/cursos`.
  - `ROLE_SECRETARIA`: CRUD de `/api/cursos/**`, `/api/disciplinas/**`, `/api/usuarios/**`, gestão de `/api/semestres/**` (criar, ofertar disciplina, abrir e encerrar período) e `GET /api/cobrancas`.
  - `ROLE_ALUNO`: `/api/matriculas/**` (consultar minha inscrição, matricular disciplina, cancelar disciplina) e `GET /api/cobrancas/minhas`. Tentar acessar inscrição ou cobrança de outro aluno retorna `404`.
  - `ROLE_PROFESSOR`: `GET /api/professor/ofertas` e `GET /api/professor/ofertas/{ofertaId}/alunos` (se `ofertaId` pertencer a outro professor, retorna `404`).
- **Formato único de erro:**
  ```json
  {
    "mensagem": "Confira os campos destacados.",
    "campos": {
      "codigo": "Já existe uma disciplina com este código."
    }
  }
  ```

---

## 4. Contrato de Rotas da API

| Método e Rota | Perfil | Descrição |
|---|---|---|
| `GET /api/health` | Público | Estado da API e perfil ativo |
| `POST /api/auth/login` | Público | Valida usuário/senha, grava cookie `HttpOnly` e devolve `UsuarioResponse` |
| `POST /api/auth/logout` | Público | Limpa o cookie de sessão |
| `GET /api/auth/me` | Autenticado | Retorna o usuário autenticado atual |
| `GET /api/cursos` | Autenticado | Lista cursos cadastrados |
| `POST /api/cursos` | Secretaria | Cria curso (`codigo`, `nome`, `creditosTotais`) |
| `PUT /api/cursos/{id}` | Secretaria | Atualiza curso |
| `DELETE /api/cursos/{id}` | Secretaria | Exclui curso sem disciplinas nem alunos vinculados |
| `GET /api/disciplinas` | Autenticado | Lista disciplinas (opcional `?cursoId=`) |
| `POST /api/disciplinas` | Secretaria | Cria disciplina (`codigo`, `nome`, `creditos`, `valorMatricula`, `cursoId`) |
| `PUT /api/disciplinas/{id}` | Secretaria | Atualiza disciplina |
| `DELETE /api/disciplinas/{id}` | Secretaria | Exclui disciplina sem ofertas vinculadas |
| `GET /api/usuarios/professores` | Secretaria | Lista professores |
| `POST /api/usuarios/professores` | Secretaria | Cadastra professor (secretaria define credenciais) |
| `PUT /api/usuarios/professores/{id}` | Secretaria | Atualiza professor |
| `GET /api/usuarios/alunos` | Secretaria | Lista alunos com curso |
| `POST /api/usuarios/alunos` | Secretaria | Cadastra aluno vinculado a curso |
| `PUT /api/usuarios/alunos/{id}` | Secretaria | Atualiza aluno |
| `GET /api/semestres` | Autenticado | Lista semestres letivos |
| `POST /api/semestres` | Secretaria | Cria semestre letivo |
| `POST /api/semestres/{id}/abrir` | Secretaria | Abre o período de matrículas (`MATRICULAS_ABERTAS`) |
| `POST /api/semestres/{id}/encerrar` | Secretaria | Encerra período, consolida turmas (`>= 3 ATIVA`, `< 3 CANCELADA`) e emite cobranças consolidadas |
| `GET /api/semestres/{id}/ofertas` | Autenticado | Lista currículo ofertado no semestre com ocupação e resumo agregado |
| `POST /api/semestres/{id}/ofertas` | Secretaria | Adiciona oferta de disciplina com professor e horário ao currículo |
| `DELETE /api/semestres/{id}/ofertas/{ofertaId}` | Secretaria | Remove oferta sem inscritos em semestre não encerrado |
| `GET /api/matriculas/semestre/{semestreId}` | Aluno | Obtém a `InscricaoSemestre` do aluno autenticado |
| `POST /api/matriculas/semestre/{semestreId}/itens` | Aluno | Matricula-se em uma oferta (`ofertaDisciplinaId`, `tipoOpcao`) + gera `NotificacaoCobranca` |
| `DELETE /api/matriculas/semestre/{semestreId}/itens/{ofertaId}` | Aluno | Cancela matrícula na oferta durante período aberto + atualiza `NotificacaoCobranca` |
| `GET /api/cobrancas/minhas` | Aluno | Lista notificações enviadas ao sistema de cobranças do aluno autenticado |
| `GET /api/cobrancas` | Secretaria | Lista todas as notificações enviadas ao sistema de cobranças (filtro opcional `?semestreId=`) |
| `GET /api/professor/ofertas` | Professor | Lista disciplinas atribuídas ao professor no semestre (`?semestreId=`) |
| `GET /api/professor/ofertas/{ofertaId}/alunos` | Professor | Lista nominal dos alunos matriculados na turma via Aggregation Pipeline |

---

## 5. Dados Iniciais de Demonstração (`DadosIniciaisRunner`)

Criados de forma idempotente quando o banco sobe vazio, todos com a senha padrão `senha123`:

- **Secretaria:** `secretaria` (Ana Paula Martins — Secretaria Acadêmica Geral)
- **Professores:** `aramuni` (Prof. João Paulo Aramuni, `DOC-1042`), `helena` (Profa. Helena Vasconcelos, `DOC-1085`), `ricardo` (Prof. Ricardo Moura, `DOC-1103`)
- **Alunos:** `lucas` (Lucas Andrade, `20261014`, Engenharia de Software), `beatriz` (Beatriz Rezende, `20261029`, Engenharia de Software), `gabriel` (Gabriel Tavares, `20261088`, Ciência da Computação), `marina` (Marina Costa, `20261095`, Engenharia de Software)
- **Cursos e Disciplinas:** Engenharia de Software (`ESW`, 240 créditos — 6 disciplinas) e Ciência da Computação (`CCO`, 240 créditos — 3 disciplinas), mais um semestre `2027-1` com período `MATRICULAS_ABERTAS` contendo ofertas em cenários reais de avaliação (turmas já com quórum `>= 3` e uma turma com `2` inscritos para demonstrar ao vivo o cancelamento `< 3` ou alcance de quórum).

---

## 6. Estratégia de Testes

- **Domínio (JUnit 5 puro):** regras `4 + 2`, consolidação `< 3` vs `>= 3`, transições de semestre e cálculo financeiro em `BigDecimal`.
- **Integração API + MongoDB (`@SpringBootTest` + MockMvc + `mongo-java-server`):** autenticação `401`/`403`, CRUD da secretaria, reserva atômica até a vaga `60` (recusando o `61º` aluno com `409`), cancelamento reabrindo vaga `60 → 59`, encerramento consolidando turmas e cobranças, isolamento entre 2 professores e entre 2 alunos (`404` ao tentar ler recurso alheio).
- **Front-end (Vitest + Testing Library + Biome):** componentes `ReguaVagas`, `PainelSlotsSemestre`, tela de login e fluxos principais com API simulada.
- **Ponta a ponta (Playwright):** fluxo completo no navegador real (login de aluno, matrícula e cancelamento com atualização de cobrança; consulta de alunos matriculados pelo professor; encerramento e consolidação do semestre pela secretaria).
