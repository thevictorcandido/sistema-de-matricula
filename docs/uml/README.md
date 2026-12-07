# Modelos UML

Cada revisão fica em uma pasta própria, sem sobrescrever as anteriores. Os arquivos `.puml` são a fonte em PlantUML, e os `.svg` são gerados a partir deles.

## Versões

| Versão | Data | Mudanças |
|---|---|---|
| [v1](v1) | 2026-12-07 | Modelos iniciais elaborados a partir do enunciado, orientados à persistência de documentos no MongoDB Atlas e à organização de pacotes da disciplina |
| [v2](v2) | 2026-12-07 | Diagrama de classes alinhado ao modelo persistido da tarefa 2: atributo explícito `perfil` indexado em `Usuario`, métodos de atualização em `Curso`, `Disciplina`, `Professor` e `Aluno`, consolidação em `InscricaoSemestre` e geração de snapshot de cobrança |
| [v3](v3) | 2026-12-07 | Revisão final alinhada ao código entregue: caso de uso `UC14` (auditoria de cobranças pela secretaria), pacotes `utils` e `styles` no front-end, detalhamento dos componentes de configuração MongoDB (`MongoLocalConfig`, `MongoAtlasConfig`, `MongoSchemaInitializer`, `DadosIniciaisRunner`) e histórias de usuário finais |

## v3

- [Histórias de usuário (v3)](v3/historias-de-usuario.md)

### Casos de uso

![Diagrama de casos de uso v3](v3/casos-de-uso.svg)

### Classes

![Diagrama de classes v3](v3/classes.svg)

### Pacotes

![Diagrama de pacotes v3](v3/pacotes.svg)

## v2

Mudou o diagrama de classes. Casos de uso, histórias de usuário e pacotes permaneceram os da `v1`.

### Classes

![Diagrama de classes v2](v2/classes.svg)

## v1

- [Histórias de usuário (v1)](v1/historias-de-usuario.md)

### Casos de uso

![Diagrama de casos de uso v1](v1/casos-de-uso.svg)

### Classes

![Diagrama de classes v1](v1/classes.svg)

### Pacotes

![Diagrama de pacotes v1](v1/pacotes.svg)
