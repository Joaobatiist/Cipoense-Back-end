# Cipoense: back-end

API do clube Cipoense: atletas, equipe, eventos, presença, avaliações, comunicados, estoque e documentos.

O app que usa esta API é o [CipoenseFront](https://github.com/Joaobatiist/CipoenseFront).

## O que o sistema faz

- **Atletas:** cadastro com responsável, escola, saúde, medidas, foto e documentos.
- **Treinos:** agenda por subdivisão, escalação e lista de presença.
- **Desempenho:** avaliações técnicas e táticas de 1 a 5, com análise feita por IA.
- **Clube:** funcionários, comunicados, documentos internos e estoque.

## Tecnologias

Java 21, Spring Boot 3.4 (Web, Security, Data JPA, Validation), PostgreSQL, token JWT, Swagger, Google Gemini, Gradle e Docker.

## Como rodar

Precisa de Java 21 e PostgreSQL, ou só de Docker.

1. Copie `.env.example` para `.env` e preencha.
2. Crie o banco vazio com o nome que está em `DB_NAME`. As tabelas são criadas e atualizadas pelo JPA (`ddl-auto=update`), não há script SQL.
3. Rode `./gradlew bootRun`, ou `docker compose up --build` para subir a API e o banco juntos.

A API fica em `http://localhost:8080` e a lista de rotas em `http://localhost:8080/swagger-ui.html`. No Swagger, faça o login em `/auth/login` e cole o token em **Authorize**.

**Primeiro acesso:** só supervisor e coordenador cadastram usuários, então um banco vazio ainda não tem quem entre. O primeiro supervisor precisa ser inserido direto no banco: uma linha em `usuarios` (senha em BCrypt, `role` = `SUPERVISOR`) e uma em `funcionario` apontando para ela.

### Variáveis do `.env`

| Variável | Para que serve |
|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | conexão com o banco |
| `JWT_SECRET` | assina o token de login. Gere com `openssl rand -base64 48` |
| `GEMINI_API_KEY` | chave do Google Gemini. Sem uma chave válida, só a análise da IA não funciona |
| `CORS_ALLOWED_ORIGINS` | opcional: sites que podem chamar a API pelo navegador, separados por vírgula |

O `.env` não vai para o git. Nunca coloque senha ou chave em outro arquivo do projeto.

### Testes

`./gradlew test` usa um banco em memória. Não lê o `.env`, não toca no banco real e não chama a IA.

## Organização

```
com.br
├── Config       tratamento de erros, Swagger, utilitários de texto
├── Controller   rotas: recebe, chama o service e responde
├── Service      regras de negócio e quem pode ver cada registro
├── Repository   consultas ao banco
├── Entity       tabelas (as do atleta ficam em Entity/Atleta)
├── Dto          Request (o que entra) e Response (o que sai)
├── Enums        Role, Posicao, SubDivisao, StatusAtleta, CategoriaDocumento
└── Security     login, token e permissão por rota
```

### Padrões

- Arquivos e classes começam com maiúscula e no singular: `Evento`, `EventoRepository`, `EventoService`, `EventoController`.
- Métodos em português: `cadastrar`, `listar`, `buscarPorId`, `atualizar`, `deletar`. No atleta é `inativar`, porque ele não é apagado.
- DTO é sempre `record`. `Response` tem o método `de(entidade)`.
- Entidade nunca entra nem sai pela API. Campo novo na tabela só aparece no JSON se for colocado no DTO.
- Controller não tem `try/catch`. O service lança a exceção e o `ApiExceptionHandler` responde `{"message": "..."}`:

| Exceção | Resposta |
|---|---|
| `IllegalArgumentException` ou campo inválido | 400 |
| login inválido, sem token ou token vencido | 401 |
| `AccessDeniedException` | 403 |
| `EntityNotFoundException` | 404 |
| registro em uso ou dado repetido | 409 |

### Para criar uma rota

1. Crie o DTO, o método no service e a rota no controller.
2. Libere a rota em `SecurityConfig`. **Rota sem regra é bloqueada.**
3. Se nem todos que acessam a rota podem ver todos os registros, filtre no service pelo usuário logado.

## Quem vê o quê

| | Supervisor | Coordenador | Técnico | Atleta |
|---|---|---|---|---|
| Ficha do atleta | completa | completa | sem CPF, endereço, isenção e documentos | a própria |
| Cadastrar, alterar e inativar atleta | sim | sim | não | só nome, email, nascimento e contato do responsável, no próprio perfil |
| Foto do atleta | sim | sim | sim | a própria |
| PDF e documentos do atleta | sim | sim | não | os próprios |
| Apagar o PDF principal | não | sim | não | não |
| Funcionários | completo | completo | sem CPF e nascimento | não |
| Cadastrar, alterar e excluir funcionário | sim | sim, menos supervisor | não | não |
| Documentos internos | sim | sim | não | não |
| Eventos | todos | todos | todos | os da subdivisão e os em que foi escalado |
| Criar e alterar evento, escalar | sim | sim | sim | não |
| Excluir evento ou avaliação | sim | sim | não | não |
| Presença e estoque | sim | sim | sim | não |
| Avaliações | sim | sim | sim | não |
| Análise da IA | todas | todas | lê e exclui | a última, sem o prompt |
| Corrigir análise da IA | sim | sim | não | não |
| Ler comunicado | se enviou ou recebeu | se enviou ou recebeu | se enviou ou recebeu | se recebeu |
| Enviar comunicado | sim | sim | sim | não |
| Alterar comunicado | os que vê | os que vê | os que enviou | não |
| Excluir comunicado | os que vê | os que vê | não | não |

As regras por rota estão em `Security/SecurityConfig`; as por registro, nos services; os campos da ficha, em `Service/AtletaMapper`.

Quem pede um registro que não pode ver recebe 404, para não descobrir que ele existe.

## Segurança e dados pessoais

- Senha gravada com BCrypt. Ela nunca sai pela API.
- Toda rota exige token, menos o login e o Swagger. O token vale 7 dias.
- O cargo é conferido no servidor a cada chamada, não só na tela.
- O sistema guarda CPF, saúde e contato de menores. Não use dados reais em teste, print ou issue.

### Antes de colocar no ar

1. Use HTTPS e um `JWT_SECRET` diferente do de desenvolvimento.
2. Desligue o Swagger em `application.properties`: `springdoc.api-docs.enabled=false` e `springdoc.swagger-ui.enabled=false`.
3. Em `CORS_ALLOWED_ORIGINS`, deixe só o endereço do site.
4. Não exponha a porta do banco na internet.
5. Faça backup automático do banco e da pasta `uploads/`, e teste a restauração.
6. Tenha a autorização dos responsáveis e uma política de privacidade (LGPD).

## Bom saber

- **Atleta excluído** fica com status `INATIVO`: some das listas e não entra mais, mas o histórico continua.
- **Medidas:** mudar peso ou altura cria um registro novo por dia, sem perder os anteriores.
- **Arquivos dos atletas** ficam na pasta `uploads/` e só abrem por `/uploads/{arquivo}` com o token. Inclua essa pasta no backup.
- **Análise da IA** é gerada em segundo plano quando uma avaliação é gravada ou alterada. Se a IA falhar, a avaliação continua salva e o erro vai para o log. O nome do atleta, as notas e os comentários da avaliação são enviados ao Google Gemini.
- **Funcionário que já enviou ou recebeu comunicado** não pode ser excluído (409), porque o comunicado aponta para ele.
- **Logs** não registram senha, token nem valores gravados no banco. Mantenha assim: há dados de menores.
