# Microshop

Este repositório contém dois serviços Maven independentes:

- `user-service`: API de usuários e persistência, na porta `8081`.
- `api-gateway`: entrada HTTP na porta `8080`, que encaminha `/api/users/**` e `/api/csrf` para o User Service.

## Desenvolvimento local com H2

O perfil `local` do User Service continua usando H2 em memória e habilitando o H2 Console em `/h2-console`. O arquivo `.env` da raiz é importado pelo User Service quando ele é iniciado com `user-service` como diretório de trabalho.

## Executar com Docker Compose e MySQL

O Compose usa o perfil `docker` do User Service e mantém os dados MySQL no volume nomeado `mysql_data`. As credenciais ficam apenas no `.env` local, ignorado pelo Git; não coloque senhas no Compose, no README ou em outros arquivos versionados.

Se ainda não existir um `.env` na raiz, crie-o e edite-o no PowerShell:

```powershell
Copy-Item .env.example .env
notepad .env
```

Preencha os campos vazios de `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `USER_SERVICE_USERNAME` e `USER_SERVICE_PASSWORD` com valores locais. `SPRING_DATASOURCE_URL` já aponta para o host interno `mysql` e o banco `microshop`; ajuste o nome do banco na URL se também alterar `MYSQL_DATABASE`. Se o `.env` já existir, edite-o sem substituí-lo e acrescente as variáveis que faltarem. Não compartilhe o conteúdo desse arquivo.

Inicie os três serviços a partir da raiz do repositório:

```powershell
docker compose up --build -d
docker compose ps
```

O MySQL só é considerado pronto depois do healthcheck; o User Service aguarda essa condição antes de iniciar. O Gateway publica a API em `http://localhost:8080` e, dentro da rede Compose, encaminha as chamadas para `http://user-service:8081`. O User Service e o MySQL não publicam portas no host.

Consulte usuários pelo Gateway usando as credenciais Basic configuradas no `.env` (substitua os marcadores localmente; não os grave em arquivos versionados):

```powershell
curl.exe -u "<usuario>:<senha>" http://localhost:8080/api/users
```

O Gateway encaminha o cabeçalho `Authorization` sem remover a autenticação Basic do User Service. Operações de escrita continuam protegidas por CSRF: primeiro obtenha um token autenticado em `GET /api/csrf`, mantenha o cookie de sessão recebido e envie o token no cabeçalho indicado pela resposta (`X-CSRF-TOKEN`) junto com `POST`, `PUT`, `PATCH` ou `DELETE`. Não desative CSRF para testar pelo Gateway.

Para acompanhar logs:

```powershell
docker compose logs -f user-service
docker compose logs -f api-gateway
docker compose logs -f mysql
```

Para parar e remover os containers sem apagar os dados:

```powershell
docker compose down
```

Para verificar a persistência, crie um usuário pela API, execute `docker compose down` (sem `-v`), inicie novamente com `docker compose up -d` e consulte `GET /api/users`; o registro deve continuar disponível no volume `mysql_data`. Não use `docker compose down -v` se quiser preservar o banco.
