# Guia Passo a Passo — Conectar ao MongoDB Atlas

Este guia leva cerca de **5 minutos** e usa o plano **100% gratuito (M0 Sandbox)** do MongoDB Atlas, sem necessidade de cartão de crédito.

---

## Passo 1: Criar conta e cluster gratuito (M0)

1. Acesse [https://www.mongodb.com/cloud/atlas/register](https://www.mongodb.com/cloud/atlas/register) e crie sua conta (pode entrar com Google ou GitHub).
2. Clique em **+ Create** (ou **Build a Database**).
3. Escolha o plano **M0 (Free)** — ele já roda em Replica Set de 3 nós, com TLS e suporte a transações multi-documento.
4. Em **Provider / Region**, selecione **AWS** e a região mais próxima (ex.: **São Paulo — `sa-east-1`** ou **N. Virginia — `us-east-1`**).
5. Dê um nome ao cluster (ex.: `ClusterMatriculas`) e clique em **Create Deployment**.

---

## Passo 2: Criar usuário exclusivo do banco (menor privilégio)

1. No menu lateral esquerdo, vá em **SECURITY → Database & Network Access** (ou **Database Access** na interface anterior).
2. Clique em **+ Add New Database User**.
3. Escolha **Password**:
   - **Username:** `matriculas_app`
   - **Password:** clique em **Autogenerate Secure Password** e copie a senha (evite caracteres especiais como `@`, `:`, `/` ou `#` que exigem URL-encoding na URI; se gerar algum, troque por letras e números).
4. Em **Database User Privileges**, escolha **Specific Privileges**:
   - Role: **`readWrite`**
   - Database: **`matriculas`**
   *(Nunca dê permissão `atlasAdmin` para a aplicação.)*
5. Clique em **Add User**.

---

## Passo 3: Liberar seu IP em Network Access

1. No mesmo menu **SECURITY → Database & Network Access**, abra a aba de acesso de rede (**IP Access List** / **Network Access**).
2. Clique em **+ Add IP Address**.
3. Clique em **Add Current IP Address** (para liberar o seu computador atual) e salve em **Confirm**.
   - *Dica para a apresentação na faculdade:* se apresentar no Wi-Fi da PUC Minas, adicione o IP da rede da sala antes de subir a API (ou, apenas durante a apresentação, libere temporariamente `0.0.0.0/0` e remova logo depois).

---

## Passo 4: Copiar a Connection String (URI)

1. No menu lateral esquerdo, vá em **DATABASE → Clusters** e clique no botão **Connect** do seu cluster.
2. Escolha **Drivers** → Driver **Java** (versão mais recente).
3. Copie a string parecida com:
   ```text
   mongodb+srv://matriculas_app:<db_password>@clustermatriculas.xxxxx.mongodb.net/?retryWrites=true&w=majority&appName=ClusterMatriculas
   ```
4. Substitua `<db_password>` pela senha do Passo 2 e inclua `/matriculas` antes do `?`:
   ```text
   mongodb+srv://matriculas_app:SUA_SENHA@clustermatriculas.xxxxx.mongodb.net/matriculas?retryWrites=true&w=majority&appName=ClusterMatriculas
   ```

---

## Passo 5: Configurar `backend/.env` e subir a API

1. Na pasta `backend/`, copie `.env.example` para `.env` (este arquivo já está no `.gitignore` e nunca vai para o GitHub):
   ```properties
   spring.profiles.active=atlas
   MONGODB_URI=mongodb+srv://matriculas_app:SUA_SENHA@clustermatriculas.xxxxx.mongodb.net/matriculas?retryWrites=true&w=majority&appName=ClusterMatriculas
   MONGODB_DATABASE=matriculas
   JWT_SECRET=coloque-aqui-uma-frase-secreta-aleatoria-com-mais-de-32-caracteres
   ```
   > **Atenção:** dentro de `backend/.env`, use exatamente `spring.profiles.active=atlas` (em minúsculas com pontos). O nome `SPRING_PROFILES_ACTIVE` só funciona como variável do sistema operacional.
2. Suba o back-end no terminal:
   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```
3. Confira nos logs:
   - `The following 1 profile is active: "atlas"`
   - `Started MatriculasApplication`
4. Abra `http://127.0.0.1:8080/api/health` no navegador e confirme:
   ```json
   {"status":"UP","perfil":"atlas","banco":"matriculas"}
   ```

---

## Passo 6: Conferir as coleções reais no MongoDB Atlas

No painel do Atlas, clique em **DATABASE → Data Explorer** e depois clique no botão **CONNECT** (ou na setinha `▸`) ao lado de `ClusterMatriculas` para expandir o banco `matriculas`. Você verá automaticamente criadas pela API:

- `usuarios` (8 documentos iniciais com `_class`: `secretaria`, `professor`, `aluno` e `senhaHash` BCrypt)
- `cursos` (`ESW` e `CCO`)
- `disciplinas` (8 disciplinas com `valorMatricula` em `Decimal128`)
- `semestres` (`2027-1` com `MATRICULAS_ABERTAS`)
- `ofertas_disciplina` (8 turmas com `totalMatriculados` e `versao`)
- `inscricoes` (4 inscrições com `itens` embutidos e índice multikey `idx_multikey_itens_oferta_status`)
- `notificacoes_cobranca` (4 notificações Outbox iniciais com protocolos `COB-20271-*`)

> **Segurança nos testes:** mesmo com `backend/.env` apontando para o Atlas, rodar `.\mvnw.cmd verify` ou `npm run e2e` continua usando **sempre** o perfil `local` em memória (travado no `pom.xml` e no `playwright.config.js`), sem nunca apagar ou sujar seu cluster na nuvem.
