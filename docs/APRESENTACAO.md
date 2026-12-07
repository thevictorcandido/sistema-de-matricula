# Roteiro de Apresentação Final — Laboratório 03 (DIAW)

Roteiro objetivo para apresentar o **Sistema de Matrículas Universitárias** em ~8 minutos, cobrindo os três critérios de avaliação do enunciado: adequação aos requisitos, alinhamento entre modelos e código, e evolução versionada dos diagramas.

---

## 1. Evolução dos Modelos UML (`v1 → v2 → v3`)

Abrir [docs/uml/README.md](uml/README.md) no GitHub e comparar as versões:

1. **`v1` (Análise inicial a partir do enunciado):**
   - Definiu os 3 perfis herdando de `Usuario` (`Secretaria`, `Professor`, `Aluno`), a separação entre `Disciplina` (catálogo permanente do curso) e `OfertaDisciplina` (disciplina ofertada no currículo de um semestre específico), o documento agregado `InscricaoSemestre` embutindo `ItemMatricula` e o documento `NotificacaoCobranca` para o sistema externo de cobranças.
2. **`v2` (Alinhamento estrutural durante a implementação do MongoDB):**
   - Adicionou o atributo explícito `perfil: Perfil` em `Usuario` (além de `@TypeAlias`) para consultas indexadas por papel dentro da coleção única `usuarios`.
   - Formalizou métodos de manutenção (`atualizarDocente`, `atualizarDiscente`, `consolidarItens`, `gerarItensCobraveis`).
3. **`v3` (Alinhamento final ao código entregue):**
   - Incluiu `UC14` (auditoria de notificações de cobrança pela secretaria) no diagrama de casos de uso.
   - Atualizou o diagrama de pacotes com `utils` e `styles` no front-end e os componentes específicos do MongoDB em `config` (`MongoLocalConfig`, `MongoAtlasConfig`, `MongoSchemaInitializer` e `DadosIniciaisRunner`).

---

## 2. Destaques Técnicos da Integração com MongoDB Atlas

Pontos curtos de engenharia para destacar ao professor:

- **Spring Boot 4.0 + Spring Data MongoDB 5:** novo prefixo `spring.mongodb.uri` e representação explícita `Decimal128` (`spring.mongodb.representation.big-decimal=decimal128`) para valores financeiros sem erro de arredondamento.
- **Concorrência na vaga 60:** reserva atômica via `MongoTemplate.findAndModify` (`status == ABERTA` e `totalMatriculados < 60`), impedindo dois alunos simultâneos de ultrapassarem 60 inscritos.
- **Agregação sobre índice multikey:** o diário do professor consulta `inscricoes` via pipeline `$match → $unwind → $match → $project` apoiado pelo índice `idx_multikey_itens_oferta_status`.
- **Integridade no banco:** validação `$jsonSchema` (`MongoJsonSchema`) + índices únicos e transações ACID multi-documento (`MongoTransactionManager` no Replica Set do Atlas).
- **Portabilidade de avaliação:** perfil `local` com `mongo-java-server` em memória permite rodar e testar sem Docker, enquanto o perfil `atlas` conecta direto ao cluster remoto pelo `.env`.

---

## 3. Demonstração ao Vivo (3 Perfis)

1. **Segurança:** tentar abrir `/matricula` sem login → redireciona para `/entrar`; tentar senha errada → erro genérico `"Usuário ou senha incorretos."`.
2. **Aluno (`lucas` / `senha123`):**
   - Mostrar a tela **Matrícula do semestre 2027-1**, a **Régua de Quórum (`mín. 3 · N/60`)** e o painel **`4 + 2`**.
   - Matricular-se em `ESW201` como `1ª opção` → contador sobe para `3 de 4`, gera protocolo `COB-20271-*`.
   - Abrir **Comprovante e cobranças** e mostrar o histórico de notificações enviadas.
3. **Professor (`aramuni` / `senha123`):**
   - Abrir `ESW204` e mostrar a lista nominal dos alunos matriculados (Lucas, Beatriz e Gabriel como optativa).
4. **Secretaria (`secretaria` / `senha123`):**
   - Mostrar os filtros `Quórum atingido (>= 3)` vs `Abaixo de 3 (ESW211 com 2 inscritos)`.
   - Clicar em **Encerrar período e consolidar** → confirmar no diálogo → mostrar `ESW204` virando **Ativa no semestre**, `ESW211` virando **Cancelada** e abrir **Cobranças notificadas** exibindo as cobranças consolidadas.
5. **Qualidade:** citar a suíte automatizada (`17` testes na API, `6` no front e `7` ponta a ponta no Playwright, todos passando no CI).
