# DESIGN.md

Direção visual do front-end em React + Vite para o **Sistema de Matrículas Universitárias**. Vale para todas as telas dos três perfis (Aluno, Professor e Secretaria). Aprovada em 2026-12-07.

## A ideia

**Neste sistema, a grade `4 + 2` do comprovante semestral e a régua de quórum da turma (`mín. 3 · N/60`) são a identidade da tela.**

Toda disciplina ofertada mostra um selo catalográfico com seu código monoespaçado (`ESW204`) e uma régua horizontal de ocupação com a marca do mínimo de **3 inscritos** (quórum para a turma ocorrer) e o teto de **60 vagas** (fechamento imediato de novas inscrições). Para o aluno, um painel lateral mostra os **4 espaços de 1ª opção (obrigatórias)** e os **2 espaços de alternativas (optativas)** preenchidos ou livres em tempo real, junto ao resumo de créditos e à notificação enviada ao sistema de cobranças. O restante da interface permanece silencioso em tons de papel quente e tinta escura.

## Princípios

- **Ferramenta acadêmica de trabalho, sem adereços:** zero gradientes, zero vidro, zero emojis, zero sombras decorativas em cartões parados e zero animações além de foco, abertura de diálogo e atualização imediata das vagas.
- **A cor pertence às regras do negócio:** menos de 4% dos pixels têm cor cromática — ela só aparece na ação primária, no status do período letivo e na situação de quórum da turma (`< 3` em risco, `3..59` viável/ativa, `60/60` encerrada).
- **Cada tela responde uma pergunta central em menos de 2 segundos** (veja [Telas](#telas)) e deixa a ação principal a um clique.
- **Superfícies planas de arquivo:** separação por um degrau de tom (`--ground` → `--surface` → `--raised`) e fio de `1px`, com sombra reservada apenas a `<dialog>` e menus flutuantes.
- **Linguagem universitária real em português:** "1ª opção (obrigatória)", "Alternativa (optativa)", "Quórum mínimo: 3 alunos", "Inscrições encerradas (60/60)", "Comprovante e cobrança", nunca termos vagos como "Registro", "SlotItem" ou " Objeto".

## Estrutura da aplicação

Moldura superior e lateral em papel quente (`--ground`), abrigando uma folha branca (`--surface`) recuada `8px` das bordas direita e inferior, com borda de `1px` em `--border` e raio de `14px`.

| Parte | Medida | Conteúdo |
|---|---|---|
| Barra lateral | `236px` | Monograma acadêmico + nome do sistema, semestre ativo (`2027-1`), navegação do perfil e identificação do usuário no rodapé |
| Barra superior | `48px` | Indicador ao vivo do período de matrículas (`Matrículas abertas · encerra em 20/02/2027` ou `Período encerrado`) + busca rápida contextual |
| Folha principal | Recuo `8px`, raio `14px`, padding `24px` | Cabeçalho da tela (título + subtítulo objetivo + ação primária) seguido do conteúdo |

A marca é um monograma tipográfico retangular tipo etiqueta de arquivo (`SM`) em `--accent` com texto branco, acompanhado de **Sistema de Matrículas**.

Menu por perfil:

| Aluno | Professor | Secretaria |
|---|---|---|
| Matrícula do semestre | Minhas disciplinas | Currículo e período |
| Comprovante e cobranças | *(detalhe da turma selecionada)* | Cursos e disciplinas |
| | | Professores e alunos |
| | | Cobranças notificadas |

## Cores

Paleta editorial em papel quente e verde-ardósia universitário, com contraste medido acima de `7:1` nos textos principais e nos selos de status.

| Token | Hex | Uso |
|---|---|---|
| `--ground` | `#f7f6f2` | Moldura externa em L (papel quente) |
| `--surface` | `#ffffff` | Folha principal, tabelas, diálogos e comprovante |
| `--raised` | `#f1efe9` | Slots vazios `4 + 2`, cabeçalho discreto e esqueleto de carregamento |
| `--active` | `#e7e4dc` | Item ativo da navegação lateral |
| `--border` | `#dedad0` | Contorno de `1px` da folha, cartões e painéis |
| `--rule` | `#ece9e1` | Divisórias horizontais de linhas de tabela |
| `--control` | `#c2bdb0` | Borda de inputs, selects e botões secundários (contraste > 3:1) |
| `--text` | `#161817` | Texto principal e números em destaque |
| `--muted` | `#575a58` | Rótulos auxiliares, horários e legendas |
| `--accent` | `#1d5c46` | Ação principal, marca, foco de teclado e progresso com quórum atingido |
| `--accent-soft` | `#e5f2ec` | Fundo de seleção ativa e slots preenchidos de 1ª opção |
| `--positive` | `#166534` | Turma ativa / cobrança notificada |
| `--warning` | `#92400e` | Turma abaixo do mínimo (`< 3` alunos) |
| `--negative` | `#b42318` | Turma cancelada, erro de validação e ação destrutiva |

### Selos de situação da disciplina e do semestre

Nenhum estado depende apenas de cor: todo selo traz texto explícito e contraste superior a `7:1`.

| Estado | Rótulo na tela | Fundo | Texto / Borda |
|---|---|---|---|
| `ABERTA` (`< 3` inscritos) | `Aberta · falta quórum (< 3)` | `#fef3c7` | `#78350f` |
| `ABERTA` (`3..59` inscritos) | `Aberta · quórum atingido` | `#dcfce7` | `#14532d` |
| `LOTADA` (`60/60`) | `Encerrada · 60/60 vagas` | `#e7e4dc` | `#161817` |
| `ATIVA` (pós-fechamento `>= 3`) | `Confirmada no semestre` | `#dcfce7` | `#14532d` |
| `CANCELADA` (pós-fechamento `< 3`) | `Cancelada (< 3 inscritos)` | `#fee4e2` | `#7a271a` |
| `OPTATIVA` (tipo de escolha) | `Alternativa (optativa)` | transparente | borda `#857f72`, texto `#444745` |

## Tipografia

- **Família principal:** `Instrument Sans` (pesos `400`, `500`, `600`), carregada via Google Fonts com fallback `system-ui, sans-serif`.
- **Família monoespaçada:** `JetBrains Mono` (pesos `500`, `600`), exclusiva para códigos de disciplina (`ESW204`), número de matrícula (`20261014`), registro funcional, contadores (`18/60`), créditos (`16 cr.`), protocolos de cobrança (`COB-20271-0008`) e valores monetários.
- **Escala:** título da tela `22px/600`; título de painel `16px/600`; número de destaque `26px/600`; corpo `14px/400`; rótulo técnico `12px/500`.
- `font-variant-numeric: tabular-nums` obrigatório em contadores de vagas, créditos, datas (`07/12/2026`) e valores em reais (`R$ 1.920,00`).
- Caixa de frase em todos os títulos e botões, sem `UPPERCASE` espaçado exceto em siglas reais (`ESW204`, `DIAW`).

## Componentes

CSS puro com variáveis em CSS Modules, sem biblioteca externa de UI. Ícones `lucide-react` em `16px`, traço `1.75`. Diálogos com `<dialog>` nativo.

| Componente | Especificação |
|---|---|
| **Etiqueta de código (`CodigoChip`)** | Retângulo em `JetBrains Mono` `12px/600`, fundo `--raised`, borda `1px solid --border`, padding `2px 7px`, raio `4px` (ex.: `ESW204`) |
| **Régua de quórum (`ReguaVagas`)** | Barra de `6px` de altura em `--raised` com marcador vertical fixo na posição do mínimo (`3/60`), preenchimento proporcional em `--warning` (`1..2`), `--accent` (`3..59`) ou `--text` (`60`), acompanhada de `N/60` em `JetBrains Mono` |
| **Grade `4 + 2` (`PainelSlotsSemestre`)** | Painel de `320px` à direita do catálogo do aluno: 4 caixas sólidas numeradas `1ª opção · 1 a 4` e 2 caixas com borda tracejada `Optativa · 1 e 2`, botão rápido de cancelar matrícula dentro do período aberto e rodapé somando créditos + valor previsto |
| **Botão principal** | Altura `34px` (`44px` em toque), fundo `--accent`, texto `#ffffff`, raio `6px`, peso `500`. Apenas um botão primário por contexto |
| **Botão secundário / perigo** | Altura `34px`, fundo `--surface`, borda `1px solid --control`; variante destrutiva com texto `--negative` e confirmação explícita ao encerrar período ou cancelar inscrição |
| **Campo de formulário** | Altura `40px` (`44px` em toque), borda `1px solid --control`, raio `6px`, rótulo `14px/500` acima a `6px`, mensagem de erro vinculada por `aria-describedby` em `--negative` |
| **Tabela acadêmica** | Linhas de `52px` divididas por `--rule`, sem listras zebradas; números e vagas alinhados à direita |
| **Foco visível** | `outline: 2px solid var(--accent); outline-offset: 2px` em todo controle interativo |

## Telas

| Tela | Perfil | Pergunta que responde primeiro | Ação principal |
|---|---|---|---|
| **Entrar** | Todos | Como acesso minha área acadêmica? | Entrar |
| **Matrícula do semestre** | Aluno | Quais turmas têm vaga no semestre e quantos dos meus `4 + 2` espaços já usei? | Matricular como 1ª opção ou optativa / Cancelar |
| **Comprovante e cobranças** | Aluno | Quais disciplinas estão confirmadas e quanto foi notificado ao sistema de cobranças? | Ver detalhe da notificação |
| **Minhas disciplinas** | Professor | Quantos e quais alunos estão matriculados em cada turma minha? | Abrir lista de alunos da disciplina |
| **Currículo e período** | Secretaria | O período está aberto e quais turmas correm risco de cancelamento (`< 3`) ou lotaram (`60/60`)? | Ofertar disciplina no semestre / Abrir ou Encerrar período |
| **Cursos e disciplinas** | Secretaria | Quais cursos existem, quantos créditos exigem e quais disciplinas os compõem? | Novo curso / Nova disciplina |
| **Professores e alunos** | Secretaria | Quem são os docentes e discentes cadastrados e em qual curso cada aluno está? | Cadastrar professor / Cadastrar aluno |
| **Cobranças notificadas** | Secretaria | Quais notificações o sistema de matrículas enviou ao sistema de cobranças? | Filtrar por semestre ou aluno |

### Entrar

Fora da moldura: folha branca de `396px` centralizada sobre `--ground`, monograma `SM` e nome da universidade acima, campos de usuário e senha e botão `Entrar`. Erro genérico único: `"Usuário ou senha incorretos"`.

### Matrícula do semestre (Aluno)

Layout em duas colunas assimétricas (`1fr` catálogo de ofertas do semestre + `328px` painel fixo **Minha matrícula `4 + 2`**):
- Acima do catálogo, filtro rápido: `Do meu curso`, `Todas do semestre (para optativas)` e busca por código/nome/professor.
- Cada linha/cartão de oferta exibe `CodigoChip`, nome da disciplina, curso, professor, horário, créditos, valor, `ReguaVagas` (`mín. 3 · N/60`) e ações claras: `Matricular (1ª opção)` ou `Incluir optativa` (desabilitados com motivo explícito quando o limite `4` ou `2` foi atingido, quando a turma bateu `60/60`, ou quando o período está encerrado).
- No painel `4 + 2`, cada slot ocupado mostra código, nome curto, créditos e botão `Cancelar` (enquanto o período estiver aberto); o rodapé exibe o último protocolo enviado ao sistema de cobranças (`COB-20271-...`).

### Currículo e período (Secretaria)

Faixa de comando do semestre no topo da folha mostrando código (`2027-1`), janela de datas e status (`PLANEJADO`, `MATRICULAS_ABERTAS`, `ENCERRADO`), com o botão de transição (`Abrir matrículas` ou `Encerrar período e consolidar turmas`). Acima da tabela de ofertas, 4 cartões de contagem filtráveis: `Todas as ofertas`, `Quórum atingido (3..59)`, `Abaixo de 3 (serão canceladas)` e `Lotadas (60/60)`. Ao clicar em `Encerrar período`, um `<dialog>` resume exatamente quantas turmas ficarão **Ativas** e quantas serão **Canceladas** antes da confirmação.

### Minhas disciplinas (Professor)

Lista das ofertas atribuídas ao professor autenticado no semestre selecionado, com `ReguaVagas` e contagem. Ao selecionar uma disciplina, exibe a tabela nominal dos alunos matriculados (matrícula, nome, e-mail institucional, curso, tipo `1ª opção` ou `Optativa` e data de inscrição).

## Estados

| Estado | Comportamento |
|---|---|
| **Carregando** | Blocos retangulares em `--raised` com as dimensões exatas das linhas e dos 6 slots, sem cintilação |
| **Vazio** | Frase de domínio + ação: *"Nenhuma disciplina ofertada no currículo deste semestre."* + botão `Ofertar disciplina` |
| **Período fechado (Aluno)** | Faixa informativa no topo do catálogo explicando se o período ainda não abriu ou já encerrou, mantendo o comprovante somente para consulta |
| **Conflito / Vaga 60 disputada (`409`)** | Aviso claro no topo da folha: *"Esta turma acabou de atingir 60 inscritos."* e recarga imediata das vagas |
| **Erro de campo (`400`/`422`)** | Mensagem em `--negative` ligada ao campo por `aria-describedby` |
| **Sem permissão / Sessão expirada** | `403` mostra página *"Acesso restrito ao perfil autorizado"*; `401` redireciona para `Entrar` preservando o aviso de sessão encerrada |

## Responsividade e Celular

Abaixo de `960px`, o painel `4 + 2` do aluno sobe como resumo recolhível fixado no topo da folha (`4/4 obrigatórias · 1/2 optativas · R$ 2.160,00 — Ver slots`) para não obrigar rolagem longa antes do catálogo. Abaixo de `720px`, a moldura lateral vira gaveta acionada pela barra superior de `48px`, tabelas convertem cada linha em cartão estruturado com `CodigoChip` + `ReguaVagas`, e sob `@media (pointer: coarse)` todos os controles clicáveis sobem para `44px` de altura mínima.

## Acessibilidade

- Contraste mínimo `4,5:1` para textos (`> 11:1` em `--text` sobre `--surface`, `> 7,8:1` em branco sobre `--accent`) e `3:1` em bordas de campos e marcadores gráficos.
- A `ReguaVagas` expõe `role="meter"` / texto visível com `N de 60 vagas preenchidas (mínimo 3)`.
- Navegação completa por teclado (`Tab`, `Shift+Tab`, `Enter`, `Escape` nos diálogos) e respeito integral a `prefers-reduced-motion: reduce`.
