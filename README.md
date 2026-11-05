# Microshop

Este repositório contém projetos independentes:

- `user-service`: API de usuários e persistência, na porta `8081`.
- `api-gateway`: entrada HTTP que encaminha `/api/users/**` para o User Service, na porta `8080`.
- `microshop`: projeto Gradle existente, mantido separado.

Cada aplicação Maven possui seu próprio `pom.xml` e Maven Wrapper. Execute `mvnw.cmd spring-boot:run` dentro da pasta de cada serviço. Para acessar o User Service pelo Gateway, inicie os dois serviços; as credenciais Basic configuradas no User Service devem ser enviadas na requisição ao Gateway.

O arquivo `.env` permanece na raiz e não é versionado. Ao executar o User Service, use `user-service` como diretório de trabalho para que ele possa importar `../.env`. O profile `local` do User Service habilita o H2 Console; o Gateway não inclui dependências de banco de dados ou H2.
