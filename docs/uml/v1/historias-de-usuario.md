# Histórias de Usuário (v1)

Cada história aponta para o caso de uso (UC) do [diagrama de casos de uso](casos-de-uso.svg).

## Acesso

### US01 - Entrar no sistema (UC01)

Como aluno, professor ou membro da secretaria, quero autenticar-me com usuário e senha para acessar as funcionalidades do meu perfil.

- Nenhuma rota ou tela interna fica acessível sem autenticação válida.
- As senhas são armazenadas exclusivamente como hash BCrypt.
- Usuário inexistente e senha incorreta retornam a mesma mensagem genérica ("Usuário ou senha incorretos") em tempo equivalente.
- A sessão é mantida em cookie `HttpOnly` e o menu exibe apenas as seções permitidas ao perfil autenticado.

## Secretaria

### US02 - Manter cursos (UC02)

Como secretaria, quero cadastrar, consultar, atualizar e desativar cursos para estruturar a oferta acadêmica da universidade.

- Cada curso possui código único, nome e número total de créditos exigidos.
- Não é permitido excluir curso que possua disciplinas ou alunos vinculados.

### US03 - Manter disciplinas (UC03)

Como secretaria, quero cadastrar e manter as disciplinas de cada curso para compor os currículos semestrais.

- Cada disciplina possui código único (ex.: `ESW204`), nome, número de créditos, valor de matrícula e vínculo com um curso.
- Valores monetários são armazenados como `Decimal128` no MongoDB, sem perda de precisão.

### US04 - Manter professores e alunos (UC04, UC05)

Como secretaria, quero cadastrar e manter as informações de professores e alunos, atribuindo suas credenciais iniciais de acesso.

- Login, matrícula do aluno e registro funcional do professor são únicos no banco (garantidos por índices únicos no MongoDB).
- Todo aluno está vinculado a um curso.

### US05 - Gerar currículo do semestre e abrir período de matrículas (UC06)

Como secretaria, quero criar o semestre letivo, definir as disciplinas ofertadas com seus professores e controlar o período de matrículas.

- Cada oferta vincula uma disciplina e um professor ao semestre letivo, iniciando com `0` matriculados, mínimo `3` e máximo `60`.
- Não é permitido duplicar a mesma disciplina/turma conflitante para o mesmo currículo semestral.
- Somente quando o semestre está com `MATRICULAS_ABERTAS` (e dentro da janela configurada) os alunos podem se matricular ou cancelar matrículas.

### US06 - Encerrar período de matrículas e consolidar turmas (UC07, UC08, UC12)

Como secretaria, quero encerrar o período de matrículas para que o sistema consolide automaticamente quais disciplinas ficarão ativas ou canceladas no semestre seguinte.

- Ao encerrar o período, toda disciplina ofertada com **3 ou mais alunos inscritos** passa ao status `ATIVA`.
- Toda disciplina ofertada com **menos de 3 alunos inscritos** passa ao status `CANCELADA`.
- Os itens correspondentes nas inscrições dos alunos são atualizados para `CONFIRMADA` ou `DISCIPLINA_CANCELADA`, e o sistema emite notificação consolidada ao sistema de cobranças considerando apenas as disciplinas efetivamente `ATIVA`.

## Aluno

### US07 - Matricular-se em disciplinas no semestre (UC09, UC12)

Como aluno, quero me matricular em até 4 disciplinas obrigatórias (1ª opção) e até 2 optativas (alternativas) durante o período de matrículas aberto.

- Fora do período de matrículas aberto, qualquer tentativa de inscrição é recusada pela API.
- O limite de **4 obrigatórias** e **2 optativas** ativas por semestre é validado no servidor sobre o documento agregado `InscricaoSemestre`.
- O aluno não pode se matricular duas vezes na mesma disciplina no mesmo semestre.
- O número máximo por disciplina é de **60 alunos inscritos**: a reserva da vaga ocorre de forma atômica no MongoDB (`totalMatriculados < 60`); ao atingir `60`, a oferta passa imediatamente a `LOTADA` e encerra novas inscrições.
- Ao confirmar a matrícula, uma notificação auditável é registrada e enviada ao sistema de cobranças.

### US08 - Cancelar matrícula feita anteriormente (UC10, UC12)

Como aluno, quero cancelar a matrícula em uma disciplina durante o período aberto para reorganizar minhas escolhas do semestre.

- Só é permitido cancelar enquanto o período de matrículas do semestre estiver aberto.
- O cancelamento libera atomicamente 1 vaga na oferta (reabrindo a oferta de `LOTADA` para `ABERTA` caso estivesse com 60 inscritos) e atualiza a notificação ao sistema de cobranças.

### US09 - Consultar comprovante e cobranças do semestre (UC11)

Como aluno, quero consultar minhas disciplinas matriculadas (1ª opção e optativas), a situação de cada turma e as notificações enviadas ao sistema de cobranças.

- O aluno visualiza apenas suas próprias inscrições e cobranças; tentar acessar dados de outro aluno retorna `404`.

## Professor

### US10 - Consultar alunos matriculados por disciplina (UC13)

Como professor, quero acessar minhas disciplinas ofertadas no semestre e visualizar a lista de alunos matriculados em cada uma.

- Mostra nome, matrícula acadêmica, curso e tipo de opção (obrigatória ou optativa) de cada aluno atualmente inscrito, além do indicador de quórum da turma (`mínimo 3` e `ocupação N/60`).
- O professor visualiza a relação de alunos das suas turmas sem acesso a ações administrativas da secretaria.

## Rastreabilidade

| História | Requisitos |
|---|---|
| US01 | RF01, RF02, RNF06 |
| US02 | RF03 |
| US03 | RF04 |
| US04 | RF05, RF06 |
| US05 | RF07 |
| US06 | RF11, RF12, RF15 |
| US07 | RF08, RF10, RF12 |
| US08 | RF09, RF10, RF12 |
| US09 | RF13 |
| US10 | RF14 |
