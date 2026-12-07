# 🎓 Sistema de Matrículas Universitárias

> Laboratório 03 — Desenvolvimento e Integração de Aplicações Web (DIAW) · Engenharia de Software · PUC Minas · Professor João Paulo Carneiro Aramuni.

---

## 📋 Índice

- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura e Soluções de Banco de Dados](#-arquitetura-e-soluções-de-banco-de-dados)
- [Instalação e Execução](#-instalação-e-execução)
- [Contas de Demonstração](#-contas-de-demonstração)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Testes](#-testes)
- [Documentações Utilizadas](#-documentações-utilizadas)
- [Autor](#-autor)

---

## 🔗 Links Úteis

- 📐 **Modelagem UML (`v1`, `v2` e `v3`):** [docs/uml/README.md](docs/uml/README.md)
- 📖 **Histórias de Usuário (v3):** [docs/uml/v3/historias-de-usuario.md](docs/uml/v3/historias-de-usuario.md)
- 📄 **Especificação Técnica:** [docs/SPEC.md](docs/SPEC.md)
- 🎨 **Direção Visual:** [DESIGN.md](DESIGN.md)
- 🗂️ **Plano de Construção:** [docs/PLANO.md](docs/PLANO.md)
- 🍃 **Guia Passo a Passo — MongoDB Atlas:** [docs/GUIA_MONGODB_ATLAS.md](docs/GUIA_MONGODB_ATLAS.md)
- ✅ **Relatório de Verificação:** [docs/VERIFICACAO.md](docs/VERIFICACAO.md)
- 🎤 **Roteiro da Apresentação Final:** [docs/APRESENTACAO.md](docs/APRESENTACAO.md)

---

## 📝 Sobre o Projeto

Sistema web para informatização do ciclo de matrículas de uma universidade. A **secretaria** gera o currículo de cada semestre letivo, define os períodos de matrícula e mantém os cadastros de cursos, disciplinas, professores e alunos.

Durante um período de matrículas aberto, cada **aluno** pode se matricular em até **4 disciplinas como 1ª opção (obrigatórias)** do seu curso e até **2 disciplinas alternativas (optativas)**, além de cancelar matrículas realizadas anteriormente. Cada disciplina ofertada aceita no máximo **60 alunos inscritos** (encerrando novas inscrições automaticamente ao atingir o teto) e só permanece **ativa** no semestre seguinte se contar com pelo menos **3 alunos matriculados** ao final do período; caso contrário, é **cancelada**.

A cada inscrição, alteração ou consolidação de semestre, o **sistema de cobranças** é notificado com registro auditável dos créditos e valores cobráveis. Os **professores** acessam o portal docente para consultar a lista nominal dos alunos matriculados em cada uma de suas disciplinas.

---

## ✨ Funcionalidades Principais

- 🔐 **Login obrigatório por perfil:** autenticação com validação de senha (BCrypt em tempo equivalente) e sessão JWT em cookie `HttpOnly` (`SameSite=Strict`) para alunos, professores e secretaria.
- 🏛️ **Gestão acadêmica (Secretaria):** manutenção completa de cursos (nome, código e créditos totais), disciplinas, professores, alunos e geração do currículo de cada semestre letivo.
- 📅 **Ciclo do período de matrículas:** abertura e encerramento do período pela secretaria, com consolidação automática das turmas (`>= 3` inscritos → `ATIVA`; `< 3` inscritos → `CANCELADA`) e atualização dos comprovantes e cobranças.
- 🧾 **Matrícula `4 + 2` (Aluno):** catálogo ofertado lado a lado com a grade de 4 espaços obrigatórios + 2 optativos, régua visual de quórum (`mín. 3 · N/60`), reserva atômica de vagas até `60/60` e cancelamento durante o período aberto.
- 💳 **Notificação ao Sistema de Cobranças:** padrão Outbox persistindo cada evento em `notificacoes_cobranca` com protocolo único (`COB-20271-*`), itens cobráveis em `Decimal128` e consulta tanto pelo aluno quanto pela secretaria.
- 👨‍🏫 **Portal do Professor:** visualização das disciplinas sob responsabilidade do docente e lista nominal de alunos matriculados via MongoDB Aggregation Pipeline.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

- **Biblioteca:** React 19
- **Linguagem:** JavaScript (ES2022+)
- **Build Tool:** Vite 8 (proxy de `/api` para a mesma origem em desenvolvimento)
- **Rotas e Ícones:** React Router 8 e Lucide React
- **Estilização:** CSS Modules com os tokens do [DESIGN.md](DESIGN.md)
- **Qualidade e Testes:** Biome, Vitest + Testing Library e Playwright (ponta a ponta)

### 🖥️ Back-end

- **Linguagem:** Java 25 (JDK)
- **Framework:** Spring Boot 4.0.9 (Spring WebMVC, Spring Security, Bean Validation, Spring Data MongoDB 5)
- **Banco de Dados:** MongoDB Atlas (perfil `atlas`) e `de.bwaldvogel:mongo-java-server` 1.47.0 em memória na JVM (perfil `local`, padrão sem `.env` e fixo nos testes)
- **Autenticação:** JJWT 0.13.0 (`jjwt-gson`) + BCrypt
- **Build:** Apache Maven (Maven Wrapper `mvnw`)

### ⚙️ Infraestrutura & CI

- **CI:** GitHub Actions (`.github/workflows/ci.yml`), executando `mvnw verify`, `biome ci`, `npm test` e `npm run build` em cada Pull Request.

---

## 🏗 Arquitetura e Soluções de Banco de Dados

O projeto segue a arquitetura MVC com pacotes organizados conforme o padrão da disciplina (`application`, `config`, `controller`, `exception`, `model`, `repository`, `security`, `service`, sem pacote `dto`): o `controller` coordena as requisições REST; `service`, `repository` e `model` compõem o Model; e o React + Vite atua como View.

| Diagrama de Pacotes (v3) | Diagrama de Classes (v3) |
| :---: | :---: |
| <img src="docs/uml/v3/pacotes.svg" alt="Diagrama de pacotes v3" width="380px"> | <img src="docs/uml/v3/classes.svg" alt="Diagrama de classes v3" width="380px"> |

### Soluções nativas de MongoDB aplicadas

1. **Modelagem orientada a agregados (`InscricaoSemestre` + `ItemMatricula` embutido):** valida a regra `4 + 2` num único documento protegido por `@Version` e índice composto único `{ alunoId: 1, semestreId: 1 }`.
2. **Reserva atômica de vagas (`MongoTemplate.findAndModify`):** incrementa `totalMatriculados` no motor do MongoDB apenas sob `{ status: "ABERTA", totalMatriculados: { $lt: 60 } }` e fecha a turma (`LOTADA`) ao atingir `60`, impedindo *race conditions*.
3. **Índice Multikey + Aggregation Pipeline:** índice em `{'itens.ofertaDisciplinaId': 1, 'itens.status': 1}` combinado com `$match → $unwind → $match → $project` para o diário nominal do professor sem consultas N+1.
4. **Validação `$jsonSchema` no servidor + Inicializador idempotente:** `MongoSchemaInitializer` aplica schemas JSON nativos e todos os índices únicos/esparsos/compostos na subida.
5. **Precisão monetária `Decimal128` (Spring Boot 4.0):** configurado explicitamente via `spring.mongodb.representation.big-decimal=decimal128` e novo namespace `spring.mongodb.uri`.
6. **Transações ACID Multi-documento no Atlas (`MongoTransactionManager`):** habilitado em `@Profile("atlas")` aproveitando o Replica Set nativo do MongoDB Atlas M0+.
7. **Padrão Outbox (`notificacoes_cobranca`):** garante rastreabilidade de toda notificação enviada ao sistema de cobranças.

---

## 🔧 Instalação e Execução

### Pré-requisitos

- **Java JDK 25**
- **Node.js 24+** com `npm`
- Maven é opcional: o projeto inclui o Maven Wrapper (`mvnw` / `mvnw.cmd`).

### 1. Modo rápido (perfil `local` em memória, sem conta externa)

```bash
# Terminal 1 — Back-end (sobe em http://127.0.0.1:8080 com MongoDB em memória e dados iniciais)
cd backend
./mvnw spring-boot:run
# No Windows PowerShell: .\mvnw.cmd spring-boot:run

# Terminal 2 — Front-end (sobe em http://127.0.0.1:5173)
cd frontend
npm install
npm run dev
```

### 2. Conectando ao MongoDB Atlas (perfil `atlas`)

1. Copie `backend/.env.example` para `backend/.env`.
2. Preencha `MONGODB_URI`, `MONGODB_DATABASE` e `JWT_SECRET` mantendo `spring.profiles.active=atlas`.
3. Suba o back-end com `.\mvnw.cmd spring-boot:run` — as coleções, índices, validadores `$jsonSchema` e dados iniciais são criados automaticamente na primeira subida.

Passo a passo ilustrado em [docs/GUIA_MONGODB_ATLAS.md](docs/GUIA_MONGODB_ATLAS.md).

---

## 👤 Contas de Demonstração

Todos os usuários iniciais utilizam a senha **`senha123`**:

| Perfil | Usuário (`login`) | Nome | Observação |
|---|---|---|---|
| **Secretaria** | `secretaria` | Ana Paula Martins | Mantém cursos, disciplinas, docentes, discentes e encerra o período `2027-1` |
| **Professor** | `aramuni` | João Paulo Carneiro Aramuni | Turma `ESW204` com 3 alunos matriculados |
| **Professor** | `ricardo` | Ricardo Moura | Turma `ESW211` com 2 alunos (abaixo do quórum mínimo de 3) |
| **Professor** | `helena` | Helena Vasconcelos | Turma `ESW207` com 1 aluno |
| **Aluno** | `lucas` | Lucas Andrade (`ESW`) | 2 obrigatórias + 1 optativa já inscritas em `2027-1` |
| **Aluno** | `beatriz` | Beatriz Rezende (`ESW`) | 3 obrigatórias inscritas em `2027-1` |
| **Aluno** | `marina` | Marina Costa (`ESW`) | 3 obrigatórias inscritas em `2027-1` |
| **Aluno** | `gabriel` | Gabriel Tavares (`CCO`) | 1 optativa (`ESW204`) inscrita em `2027-1` |

---

## 📁 Estrutura de Pastas

```text
sistema-de-matriculas/
├── .github/workflows/ci.yml      # Pipeline de CI (back-end + front-end)
├── backend/                      # API Spring Boot 4.0.9 + Spring Data MongoDB 5
│   └── src/main/java/br/com/matriculas/
│       ├── application/          # Classe principal MatriculasApplication
│       ├── config/               # Security, Relógio, MongoLocal/Atlas, SchemaInitializer, DadosIniciais
│       ├── controller/           # Auth, Curso, Disciplina, Usuario, Semestre, Matricula, Cobranca, Professor
│       ├── exception/            # Exceções de domínio e GlobalExceptionHandler
│       ├── model/                # Documentos MongoDB, embutidos, enums e requests/responses
│       ├── repository/           # 9 interfaces MongoRepository
│       ├── security/             # JwtUtil, JwtFilter, CookieSessao, UsuarioAutenticado
│       └── service/              # Regras de negócio, reserva atômica e Aggregation Pipeline
├── frontend/                     # React 19 + Vite 8 + CSS Modules
│   ├── e2e/                      # Testes ponta a ponta com Playwright
│   └── src/
│       ├── components/           # AppShell, ReguaVagas, SeloOferta, PainelSlotsSemestre
│       ├── contexts/             # AuthContext
│       ├── pages/                # Entrar + telas de Aluno, Professor e Secretaria
│       ├── routes/               # ProtectedRoute
│       ├── services/             # Cliente HTTP único
│       ├── styles/               # Tokens aprovados em DESIGN.md
│       └── utils/                # Formatadores de moeda e datas
├── docs/
│   ├── uml/                      # Versões v1, v2 e v3 (PlantUML + SVG + Histórias de Usuário)
│   ├── SPEC.md                   # Especificação técnica
│   ├── PLANO.md                  # Plano de construção por tarefa/issue
│   ├── VERIFICACAO.md            # Relatório medido de testes e auditoria
│   ├── APRESENTACAO.md           # Roteiro da apresentação final
│   └── GUIA_MONGODB_ATLAS.md     # Passo a passo para conectar ao MongoDB Atlas
├── DESIGN.md                     # Direção visual aprovada
└── README.md
```

---

## 🧪 Testes

```bash
# Back-end (17 testes de domínio, autenticação, reserva atômica 60 vagas, consolidação e agregação)
cd backend && ./mvnw verify

# Front-end (lint Biome, 6 testes unitários Vitest e build)
cd frontend && npx biome check && npm test && npm run build

# Ponta a ponta (7 cenários Playwright no navegador real)
cd frontend && npm run e2e
```

Detalhes completos em [docs/VERIFICACAO.md](docs/VERIFICACAO.md).

---

## 📚 Documentações Utilizadas

- [Spring Boot 4.0 Reference Documentation](https://docs.spring.io/spring-boot/index.html)
- [Spring Data MongoDB 5 Reference](https://docs.spring.io/spring-data/mongodb/reference/)
- [MongoDB Atlas Documentation](https://www.mongodb.com/docs/atlas/)
- [React 19 Documentation](https://react.dev/)
- [Vite Documentation](https://vite.dev/)
- [Repositório da disciplina DIAW — Prof. João Paulo Carneiro Aramuni](https://github.com/joaopauloaramuni/desenvolvimento-e-integracao-de-aplicacoes-web)

---

## 👨‍💻 Autor

- **Victor Cândido Leite** — [GitHub (@thevictorcandido)](https://github.com/thevictorcandido)
