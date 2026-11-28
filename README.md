# Microshop

O Microshop é um projeto de estudos baseado em microsserviços Java e Spring Boot. Ele foi criado para praticar APIs REST, Clean Architecture, persistência JPA, Docker Compose, segurança com Spring Security e integração entre serviços.

## Visão geral

```text
Cliente
  |
  v
API Gateway (:8080)
  |
  +--> User Service (:8081)
  +--> Product Service (em desenvolvimento)

User Service --> H2 local / MySQL via Docker Compose
Product Service --> H2 em desenvolvimento e testes
```

## Serviços do projeto

| Serviço | Responsabilidade | Porta local | Estado |
|---|---|---:|---|
| `api-gateway` | Ponto de entrada HTTP e roteamento para os microsserviços | `8080` | Implementado |
| `user-service` | CRUD de usuários e autenticação Basic | `8081` | Implementado |
| `product-service` | CRUD de produtos | A definir | Implementado internamente; integração Docker/Gateway pendente |

## Funcionalidades implementadas

### User Service

- Criar usuário.
- Consultar usuário por ID.
- Consultar e listar usuários.
- Atualizar usuário.
- Remover usuário.
- Persistência JPA.
- H2 no ambiente local.
- MySQL no Docker Compose.
- Segurança com autenticação Basic e proteção CSRF.

### API Gateway

- Publicação em `http://localhost:8080`.
- Encaminhamento de `/api/users/**` para o User Service.
- Encaminhamento de `/api/csrf` para o User Service.
- Encaminhamento do cabeçalho `Authorization` e dos cookies necessários.

### Product Service

- Domínio `Product` com validações de nome, descrição, preço, categoria e estoque.
- Casos de uso:
  - `CreateProduct`
  - `ListProducts`
  - `FindProductById`
  - `UpdateProduct`
  - `DeleteProduct`
- Persistência JPA com ID gerado pelo banco.
- DTOs de entrada e resposta separados do domínio.
- Testes unitários, testes de integração JPA e testes MockMvc.

Endpoints disponíveis no módulo:

| Método | Endpoint | Resposta esperada |
|---|---|---|
| `POST` | `/api/products` | `201 Created` |
| `GET` | `/api/products` | `200 OK` |
| `GET` | `/api/products/{id}` | `200 OK` ou `404 Not Found` |
| `PUT` | `/api/products/{id}` | `200 OK` ou `404 Not Found` |
| `DELETE` | `/api/products/{id}` | `204 No Content` ou `404 Not Found` |

Produto não encontrado recebe uma resposta HTTP 404 centralizada por um handler REST.

## Estrutura do repositório

```text
microshop/
├── api-gateway/
├── user-service/
├── product-service/
├── scripts/
├── compose.yaml
├── compose.integration.yaml
├── HANDOFF.md
└── README.md
```

Cada serviço é um projeto Maven independente.

## Requisitos

- Java 21 ou superior.
- Maven, ou os wrappers `mvnw` e `mvnw.cmd` incluídos nos serviços.
- Docker e Docker Compose para execução em containers.
- IntelliJ IDEA ou outra IDE Java, opcional.

## Executar os testes

Teste cada módulo separadamente.

### Product Service

```powershell
cd "D:\Projetos JAVA\microshop\product-service"
.\mvnw.cmd test
```

### User Service

```powershell
cd "D:\Projetos JAVA\microshop\user-service"
.\mvnw.cmd test
```

### API Gateway

```powershell
cd "D:\Projetos JAVA\microshop\api-gateway"
.\mvnw.cmd test
```

## Executar localmente com Docker Compose

No diretório raiz, crie um arquivo `.env` local a partir do exemplo:

```powershell
cd "D:\Projetos JAVA\microshop"
Copy-Item .env.example .env
notepad .env
```

Preencha as variáveis necessárias sem compartilhar o arquivo `.env`.

Inicie o ambiente atual:

```powershell
docker compose up --build -d
docker compose ps
```

O MySQL só será considerado disponível depois do healthcheck. O Gateway publica a aplicação em `http://localhost:8080`; o MySQL e o User Service não publicam portas diretamente no host.

## Consultar usuários pelo Gateway

Use as credenciais configuradas localmente no `.env`:

```powershell
curl.exe -u "<usuario>:<senha>" http://localhost:8080/api/users
```

Substitua os marcadores sem registrar as credenciais em arquivos versionados.

## Operações de escrita e CSRF

O Gateway encaminha o cabeçalho `Authorization` para o User Service, mantendo a autenticação Basic. Operações de escrita continuam protegidas por CSRF.

Para usar `POST`, `PUT`, `PATCH` ou `DELETE`:

1. Faça uma chamada autenticada para `GET /api/csrf`.
2. Mantenha o cookie de sessão recebido.
3. Envie o token no cabeçalho indicado pela resposta, normalmente `X-CSRF-TOKEN`.

Não desative autenticação, autorização ou CSRF para facilitar testes.

## Persistência local do MySQL

Os dados do Compose são armazenados no volume nomeado `mysql_data`.

Para parar os containers sem apagar os dados:

```powershell
docker compose down
```

Para iniciar novamente:

```powershell
docker compose up -d
```

Não use `docker compose down -v` se quiser preservar o banco.

## Próximas etapas

1. Integrar o `product-service` ao Docker Compose e ao API Gateway.
2. Implementar carrinho e pedidos.
3. Validar estoque, pagamentos e transições de estado do pedido.
4. Garantir consistência transacional em operações concorrentes.
5. Avaliar migrações Flyway para o MySQL.
6. Documentar os endpoints com OpenAPI/Swagger UI.
7. Avaliar healthchecks para todos os microsserviços.

## Segurança e arquivos sensíveis

Não adicione ao Git:

- `.env`.
- Senhas, tokens, certificados ou credenciais reais.
- Pastas `target/` e arquivos `.jar` gerados pelo Maven.
- Configurações locais da IDE, como `.idea/` e `*.iml`.
- Logs e arquivos temporários.

Use `.env.example` para documentar apenas os nomes das variáveis e valores fictícios.
