# Microshop

O Microshop é uma aplicação de comércio eletrônico desenvolvida com Java e Spring Boot. O projeto está sendo construído gradualmente para praticar APIs REST, microsserviços, persistência de dados e integração entre serviços.

## Estado atual

O repositório contém dois serviços Maven independentes:

- `user-service`: API de usuários com operações de cadastro, consulta, atualização e remoção.
- `api-gateway`: ponto de entrada HTTP na porta `8080`, que encaminha `/api/users/**` e `/api/csrf` para o serviço de usuários, executado na porta `8081`.

No ambiente local, o User Service usa H2 em memória. Com Docker Compose, usa MySQL e mantém os dados no volume nomeado `mysql_data`.

## Próximas etapas planejadas

A evolução do projeto está planejada em etapas:

1. **Catálogo de produtos:** cadastrar e consultar produtos com informações como nome, descrição, preço, categoria e quantidade em estoque.
2. **Carrinho e pedidos:** permitir que usuários organizem produtos em um carrinho e criem pedidos.
3. **Estoque e status do pedido:** controlar a disponibilidade dos produtos e acompanhar estados como `CRIADO`, `PAGO`, `ENVIADO`, `ENTREGUE` e `CANCELADO`.
4. **Testes e documentação:** cobrir as principais regras de negócio com testes e documentar os endpoints da API.

A implementação começará pelo catálogo e avançará depois para o fluxo de pedidos. Cada serviço será responsável pelos próprios dados; as integrações poderão começar com chamadas HTTP entre serviços.

## Desenvolvimento local com H2

O perfil `local` do User Service usa H2 em memória e habilita o H2 Console em `/h2-console`.

O arquivo `.env` da raiz é importado pelo User Service quando ele é iniciado com `user-service` como diretório de trabalho.

## Executar com Docker Compose e MySQL

O Compose usa o perfil `docker` do User Service. As credenciais ficam apenas no arquivo `.env` local, ignorado pelo Git. Não coloque senhas no Compose, no README ou em outros arquivos versionados.

Se ainda não existir um `.env` na raiz, crie-o e edite-o no PowerShell:

```powershell
Copy-Item .env.example .env
notepad .env
```

Preencha os campos vazios de `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `USER_SERVICE_USERNAME` e `USER_SERVICE_PASSWORD` com valores locais.

`SPRING_DATASOURCE_URL` já aponta para o host interno `mysql` e o banco `microshop`. Se alterar `MYSQL_DATABASE`, ajuste também o nome do banco na URL. Se o `.env` já existir, edite-o sem substituí-lo e acrescente as variáveis que estiverem faltando. Não compartilhe o conteúdo desse arquivo.

Inicie os serviços a partir da raiz do repositório:

```powershell
docker compose up --build -d
docker compose ps
```

O MySQL só é considerado pronto depois do healthcheck; o User Service aguarda essa condição antes de iniciar. O Gateway publica a API em `http://localhost:8080` e encaminha as chamadas para `http://user-service:8081` dentro da rede do Compose. O User Service e o MySQL não publicam portas no host.

### Consultar usuários

Use as credenciais Basic configuradas no `.env`:

```powershell
curl.exe -u "<usuario>:<senha>" http://localhost:8080/api/users
```

Substitua os marcadores localmente; não grave as credenciais em arquivos versionados.

### Operações de escrita e CSRF

O Gateway encaminha o cabeçalho `Authorization` para o User Service, que mantém a autenticação Basic. As operações de escrita continuam protegidas por CSRF.

Para enviar `POST`, `PUT`, `PATCH` ou `DELETE`:

1. Faça uma chamada autenticada para `GET /api/csrf`.
2. Mantenha o cookie de sessão recebido.
3. Envie o token no cabeçalho indicado pela resposta, `X-CSRF-TOKEN`, junto com a operação.

Não desative a proteção CSRF para testar pelo Gateway.

### Logs

```powershell
docker compose logs -f user-service
docker compose logs -f api-gateway
docker compose logs -f mysql
```

### Parar os serviços

Para parar e remover os containers sem apagar os dados:

```powershell
docker compose down
```

### Verificar a persistência

Crie um usuário pela API e execute `docker compose down` (sem `-v`). Depois, inicie os serviços novamente:

```powershell
docker compose up -d
```

Consulte `GET /api/users`; o registro deve continuar disponível no volume `mysql_data`. Não use `docker compose down -v` se quiser preservar o banco.