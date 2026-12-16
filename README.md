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
  +--> Product Service (:8082 interno)

User Service --> H2 local / MySQL via Docker Compose
Product Service --> H2 em desenvolvimento e testes / MySQL via Docker Compose
```

## Serviços do projeto

| Serviço | Responsabilidade | Porta local | Estado |
|---|---|---:|---|
| `api-gateway` | Ponto de entrada HTTP e roteamento para os microsserviços | `8080` | Implementado |
| `user-service` | CRUD de usuários e autenticação Basic | `8081` | Implementado |
| `product-service` | CRUD de produtos, paginação, filtros e conflitos de nome | Porta interna `8082` | Implementado e integrado ao Docker Compose/Gateway |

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
- Encaminhamento de `/api/products/**` para o Product Service.
- Encaminhamento de `/api/csrf` para o User Service.
- Encaminhamento de `/api/products/csrf` para o Product Service.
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
- Listagem paginada, ordenada e com filtros por nome e categoria.
- Rejeição de nomes duplicados sem diferenciar maiúsculas e minúsculas na criação e atualização.
- Respostas padronizadas `400`, `404` e `409` com `ErrorResponse`.
- Testes unitários, testes de integração JPA e testes MockMvc.
- Basic Auth e CSRF próprios ativos.
- Healthcheck protegido disponível em `/actuator/health`.

Endpoints disponíveis no módulo:

| Método | Endpoint | Resposta esperada |
|---|---|---|
| `POST` | `/api/products` | `201 Created` ou `409 Conflict` |
| `GET` | `/api/products` | `200 OK`, com paginação e filtros |
| `GET` | `/api/products/{id}` | `200 OK` ou `404 Not Found` |
| `PUT` | `/api/products/{id}` | `200 OK`, `404 Not Found` ou `409 Conflict` |
| `DELETE` | `/api/products/{id}` | `204 No Content` ou `404 Not Found` |

A listagem aceita `page`, `size`, `sort`, `direction`, `name` e `category`. Parâmetros inválidos recebem `400 Bad Request` com resposta centralizada.

## Estrutura do repositório

```text
microshop/
├── api-gateway/
├── user-service/
├── product-service/
├── scripts/
├── compose.yaml
├── compose.integration.yaml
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

Cada microsserviço com escrita protegida possui seu próprio cookie e token CSRF:

- User Service: `GET /api/csrf`.
- Product Service: `GET /api/products/csrf` pelo Gateway.

Para usar `POST`, `PUT`, `PATCH` ou `DELETE`:

1. Autentique a requisição com Basic Auth.
2. Faça uma chamada autenticada ao endpoint CSRF correspondente ao serviço.
3. Mantenha o cookie de sessão recebido.
4. Envie o token no cabeçalho indicado pela resposta.

Não desative autenticação, autorização ou CSRF para facilitar testes.

## Integração Docker

A stack principal pode ser iniciada com:

```powershell
docker compose up --build -d
docker compose ps
```

O MySQL e o User Service não são publicados diretamente no host. O Gateway publica em `http://localhost:8080`, enquanto o Product Service permanece acessível apenas na rede interna em `8082`.

Para validar a integração em banco e credenciais isolados:

```powershell
.\scripts\test-gateway.ps1
```

O script cria uma stack temporária com credenciais aleatórias, verifica autenticação e CSRF, testa o CRUD de produtos, confirma persistência do usuário após recriar os containers e executa os testes Maven do API Gateway.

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

1. Implementar carrinho com adicionar, consultar, alterar quantidade e remover produtos.
2. Implementar controle de estoque e impedir quantidade negativa.
3. Impedir vendas acima da quantidade disponível.
4. Implementar pedidos com itens e totais.
5. Avaliar estados do pedido e transições válidas.
6. Garantir consistência transacional entre pedidos e estoque em concorrência.
7. Avaliar migrações Flyway para o MySQL.
8. Documentar os endpoints com OpenAPI/Swagger UI.

## Segurança e arquivos sensíveis

Não adicione ao Git:

- `.env`.
- Senhas, tokens, certificados ou credenciais reais.
- Pastas `target/` e arquivos `.jar` gerados pelo Maven.
- Configurações locais da IDE, como `.idea/` e `*.iml`.
- Logs e arquivos temporários.

Use `.env.example` para documentar apenas os nomes das variáveis e valores fictícios.
