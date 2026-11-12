## Melhorias futuras planejadas

Estas ideias são possibilidades para evolução do Microshop, não tarefas autorizadas automaticamente. Não implemente nem altere arquivos para realizá-las sem solicitação explícita. Ao trabalhar em uma delas, explique o escopo e preserve as decisões de segurança existentes.

### Qualidade e testes

- **Isolamento dos testes de integração:** separar os dados e as credenciais de teste do ambiente local de desenvolvimento, evitando que os testes alterem o banco usado pelo Workbench.
- **Cobertura do User Service:** testar criação, consulta, atualização e exclusão, incluindo dados inválidos, e-mail duplicado e usuário inexistente.
- **Paginação e filtros:** avaliar paginação, ordenação e busca por nome ou e-mail na listagem de usuários.

### Evolução do domínio de comércio

- **Catálogo de produtos:** cadastrar e consultar produtos com nome, descrição, preço, categoria e quantidade disponível.
- **Estoque:** controlar entradas e saídas e impedir quantidades negativas ou vendas acima do estoque disponível.
- **Carrinho:** permitir adicionar, consultar, alterar quantidade e remover produtos.
- **Pedidos:** criar pedidos com itens e totais, validando disponibilidade de estoque.
- **Estados do pedido:** avaliar estados como `CRIADO`, `PAGO`, `ENVIADO`, `ENTREGUE` e `CANCELADO`, definindo transições válidas.
- **Consistência transacional:** preservar a consistência entre pedidos e estoque, especialmente quando há requisições concorrentes.

### Gateway e segurança

- **Rate limiting:** avaliar limites de requisições e como identificar cada cliente, inclusive quando houver múltiplas instâncias do Gateway.
- **Autenticação no Gateway:** avaliar autenticação centralizada, por exemplo com OAuth2/JWT. Antes de alterar a autenticação dos serviços, definir como impedir acessos diretos não autorizados a eles.
- Não desativar Basic Auth ou CSRF para facilitar testes.
- Considerar autenticação, autorização e CSRF em todo o fluxo antes de mudar a estratégia de segurança.

### Banco de dados, documentação e operação

- **Migrações com Flyway:** avaliar migrações versionadas para controlar alterações no esquema, preservando H2 no desenvolvimento local e MySQL no Docker.
- **Documentação da API:** avaliar OpenAPI/Swagger UI para documentar endpoints e permitir explorá-los visualmente.
- **Healthchecks dos serviços:** avaliar verificações de disponibilidade para o User Service e o Gateway, considerando a inicialização no Docker Compose.