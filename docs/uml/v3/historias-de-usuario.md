# Histórias de Usuário (v3)

Versão final alinhada ao código implementado. Cada história aponta para o caso de uso (UC) do [diagrama de casos de uso](casos-de-uso.svg).

## Acesso

### US01 - Entrar no sistema (UC01)

Como aluno, professor ou membro da secretaria, quero autenticar-me com usuário e senha para acessar as funcionalidades do meu perfil.

- Nenhuma rota ou tela interna fica acessível sem autenticação válida (`401`).
- Senhas armazenadas exclusivamente como hash BCrypt, com comparação em tempo equivalente para usuário inexistente e senha incorreta.
- Sessão mantida em cookie `HttpOnly` (`SameSite=Strict`) com JWT HMAC-SHA256; o menu e a API restringem rotas por perfil (`403`).

## Secretaria

### US02 - Manter cursos (UC02)

Como secretaria, quero cadastrar, consultar, atualizar e excluir cursos para estruturar a oferta acadêmica.

- Cada curso possui código único, nome e total de créditos exigidos.
- A exclusão é recusada (`409`) enquanto houver disciplinas ou alunos vinculados.

### US03 - Manter disciplinas (UC03)

Como secretaria, quero manter as disciplinas de cada curso para compor os currículos semestrais.

- Cada disciplina possui código único, nome, créditos, valor semestral (`Decimal128` no MongoDB) e curso vinculado.
- A exclusão é recusada (`409`) se a disciplina já tiver sido ofertada em algum semestre.

### US04 - Manter professores e alunos (UC04, UC05)

Como secretaria, quero cadastrar e manter professores e alunos com suas credenciais de acesso.

- Apenas a secretaria realiza cadastros de professores e alunos.
- Login, matrícula acadêmica e registro funcional são garantidos por índices únicos no MongoDB.

### US05 - Gerar currículo do semestre e controlar período de matrículas (UC06)

Como secretaria, quero criar o semestre letivo, ofertar disciplinas com professores responsáveis e abrir o período de matrículas.

- Cada oferta nasce com `0` inscritos, mínimo `3` e máximo `60`, sem duplicar a mesma disciplina no mesmo semestre (índice composto único `{ semestreId, disciplinaId }`).
- A oferta pode ser removida enquanto não houver inscritos e o semestre não estiver encerrado.

### US06 - Encerrar período e consolidar turmas (UC07, UC08, UC12)

Como secretaria, quero encerrar o período de matrículas para consolidar as disciplinas que ocorrerão no semestre seguinte.

- Turmas com **3 ou mais alunos** passam a `ATIVA`; turmas com **menos de 3 alunos** passam a `CANCELADA`.
- Os itens nas inscrições dos alunos são consolidados para `CONFIRMADA` ou `DISCIPLINA_CANCELADA` e o sistema emite uma notificação consolidada ao sistema de cobranças cobrando apenas as disciplinas ativas.

### US07 - Auditar cobranças notificadas (UC14)

Como secretaria, quero consultar todas as notificações enviadas ao sistema de cobranças, filtrando por semestre, protocolo ou aluno.

- Cada evento registra protocolo único (`COB-<SEMESTRE>-<SUFIXO>`), snapshot dos itens, créditos, valor total e data de envio.

## Aluno

### US08 - Matricular-se em disciplinas no semestre (UC09, UC12)

Como aluno, quero me matricular em até 4 disciplinas obrigatórias (1ª opção, do meu curso) e até 2 alternativas (optativas, de qualquer curso ofertado) durante o período aberto.

- Fora do período aberto, qualquer inscrição é recusada (`409`).
- A reserva de vaga ocorre atomicamente no motor do MongoDB (`findAndModify` sob `totalMatriculados < 60`); ao atingir `60`, a turma passa a `LOTADA` e encerra novas inscrições.
- Cada matrícula gera imediatamente uma notificação auditável ao sistema de cobranças.

### US09 - Cancelar matrícula em disciplina (UC10, UC12)

Como aluno, quero cancelar uma matrícula feita anteriormente enquanto o período estiver aberto.

- Libera atomicamente a vaga (reabrindo turma `LOTADA` para `ABERTA`) e notifica a atualização ao sistema de cobranças.

### US10 - Consultar comprovante e cobranças do semestre (UC11)

Como aluno, quero consultar minhas disciplinas registradas, a situação de cada turma e o histórico de notificações enviadas ao sistema de cobranças.

- O aluno visualiza estritamente os próprios dados.

## Professor

### US11 - Consultar alunos matriculados por disciplina (UC13)

Como professor, quero consultar minhas turmas do semestre e a lista nominal de alunos matriculados em cada uma.

- Consulta executada via Aggregation Pipeline (`$match → $unwind → $match → $project`) apoiada por índice multikey em `inscricoes`, retornando nome, matrícula, curso, e-mail, modalidade (`1ª opção` ou `Optativa`) e data de registro.
- Tentar consultar oferta pertencente a outro professor retorna `404`.
