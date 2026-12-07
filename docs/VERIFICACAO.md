# Relatório de Verificação (`VERIFICACAO.md`)

Verificação realizada em **2026-12-07** sobre o Sistema de Matrículas Universitárias (Spring Boot 4.0.9 + React 19 / Vite 8 + MongoDB).

---

## 1. Resumo das suítes automatizadas

| Camada | Comando | Resultado medido | Status |
|---|---|---|---|
| Domínio + API + MongoDB (`mongo-java-server`) | `mvn verify` (`backend/`) | **17 testes passaram** (0 falhas, 0 erros) | Passou |
| Lint e formatação do front-end | `npx biome check` (`frontend/`) | **39 arquivos verificados**, 0 erros, 0 avisos | Passou |
| Unitários e componentes do front-end | `npm test` (`frontend/`) | **6 testes passaram** em 4 arquivos | Passou |
| Build de produção do front-end | `npm run build` (`frontend/`) | Bundle gerado em `dist/` sem erros | Passou |
| Ponta a ponta (Chromium real + API na 8092 + Vite na 5182) | `npm run e2e` (`frontend/`) | **7 cenários passaram** (45,5 s) | Passou |

---

## 2. Matriz de verificação funcional, segurança e visual

| Item | Evidência medida | Status |
|---|---|---|
| Bloqueio sem autenticação (`401`) | `AuthControllerTest` e Playwright cenário 1: `/matricula` redireciona para `/entrar` e `GET /api/cobrancas/minhas` responde `401`. | Passou |
| Validação de senha com BCrypt em tempo equivalente | `AuthControllerTest`: senha errada e usuário inexistente devolvem a mesma mensagem `"Usuário ou senha incorretos."` (`401`). | Passou |
| Sessão JWT em cookie `HttpOnly` (`SameSite=Strict`) | `AuthControllerTest`: cabeçalho `Set-Cookie` inclui `HttpOnly`; logout expira com `Max-Age=0`. | Passou |
| Controle de acesso por perfil (`403`) | `AuthControllerTest`, `ProfessorControllerTest` e Playwright cenário 4: aluno bloqueado em rotas da secretaria e do professor (`403` na API e tela de acesso restrito no front). | Passou |
| Isolamento entre usuários do mesmo perfil (`404`) | `ProfessorControllerTest` (professor A pedindo oferta `ESW211` do professor B -> `404`) e `MatriculaECobrancaControllerTest` (`GET /api/cobrancas/minhas` filtra estritamente por `alunoId` do token). | Passou |
| Regra `4 obrigatórias + 2 optativas` e curso da obrigatória | `DominioMatriculaTest` e `MatriculaECobrancaControllerTest`: 5ª obrigatória, 3ª optativa e disciplina de outro curso como obrigatória recusadas com `409`. | Passou |
| Teto atômico de 60 alunos (`findAndModify`) e reabertura | `MatriculaECobrancaControllerTest`: 60º aluno transiciona a turma para `LOTADA`; 61º é recusado com `409`; cancelamento no período aberto reabre `59/60` (`ABERTA`). | Passou |
| Consolidação no encerramento (`>= 3 ATIVA`, `< 3 CANCELADA`) | `SecretariaCurriculoControllerTest` e Playwright cenário 7: `ESW204` (3 inscritos) vira `ATIVA`, `ESW211` (2 inscritos) vira `CANCELADA` e o sistema emite cobrança consolidada. | Passou |
| Notificação auditável ao sistema de cobranças (Outbox) | `MatriculaECobrancaControllerTest` e Playwright cenários 3 e 7: protocolos `COB-20271-*` persistidos com valores `Decimal128` e visíveis no comprovante do aluno e no painel da secretaria. | Passou |
| Consulta docente via Aggregation Pipeline + índice multikey | `ProfessorControllerTest` e Playwright cenário 5: lista nominal correta, incluindo remoção imediata após cancelamento do aluno. | Passou |
| Índices únicos no MongoDB | `MongoSchemaEDadosIniciaisTest`: `DuplicateKeyException` ao tentar duplicar código de curso; índice multikey `idx_multikey_itens_oferta_status` registrado. | Passou |
| Arquivos sensíveis não expostos pelo Vite | Playwright cenário 2: `/.env`, `/.git/config` e `/backend/.env` não vazam `MONGODB_URI` nem `[core]`. | Passou |
| Responsividade mobile (`390×844`) sem rolagem horizontal | Playwright cenário 6: `scrollWidth - clientWidth <= 0` nas 6 telas principais dos 3 perfis após correção de `1fr` para `minmax(0, 1fr)` nas grades CSS. | Passou |
| Ausência de erros de console pós-login | Playwright cenários 3, 5 e 7: `console.error` e `pageerror` vazios (`[]`). | Passou |
| Acessibilidade de ações repetidas | Botões de cancelamento no painel `4 + 2` possuem `aria-label` individual (`Cancelar matrícula em ESW201`), corrigido durante a verificação. | Passou |
| Conexão ao vivo contra o cluster MongoDB Atlas | Verificado em 2026-12-07: `GET /api/health` respondeu `{"status":"UP","perfil":"atlas","banco":"matriculas"}`; login `secretaria` autenticado ao vivo no Atlas retornando 2 cursos, 1 semestre (`2027-1`) e 4 notificações de cobrança semeadas automaticamente. | Passou |
| Publicação / domínio / HTTPS / SEO | Entrega acadêmica local via repositório GitHub, sem deploy em produção. | Não se aplica |

---

## 3. Defeitos encontrados e corrigidos na verificação

1. **Estouro horizontal de 463 px em `/matricula` no celular (`390 px`):** causado por `grid-template-columns: 1fr` (que implica `min-width: auto`) impedindo `.tabelaWrap` de encolher dentro da grade. Corrigido com `grid-template-columns: minmax(0, 1fr)` e `.grade > * { min-width: 0; }` em `AlunoMatriculaPage.module.css`, `ProfessorDisciplinasPage.module.css` e `AppShell.module.css`.
2. **Nomes acessíveis duplicados nos botões "Cancelar" do painel `4 + 2`:** três botões idênticos dificultavam leitores de tela e seletores estritos. Corrigido com `aria-label="Cancelar matrícula em <CODIGO>"` em `PainelSlotsSemestre.jsx`.

---

## 4. Limitações conhecidas e aceitas no escopo acadêmico

- O cookie de sessão usa `Secure=false` no perfil `local` por rodar em HTTP em `127.0.0.1` (configurável por `app.cookie.seguro=true` em HTTPS).
- O JWT permanece válido até a expiração caso copiado antes do logout (sem lista de revogação em memória/Redis), limitação aceita para o porte do laboratório.
- A validação `$jsonSchema` no servidor é aplicada no perfil `atlas` (MongoDB oficial); no `mongo-java-server` em memória, o comando `collMod` é ignorado de forma segura sem afetar os testes locais.
