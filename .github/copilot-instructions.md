## Melhorias futuras planejadas

Estas ideias são possibilidades para evolução do Microshop.

## Leitura Automática de Contexto (HANDOFF.md)
- Ao iniciar qualquer nova conversa ou quando o usuário pedir para continuar o trabalho, leia obrigatoriamente o arquivo `HANDOFF.md` na raiz do projeto antes de responder ou propor mudanças.
- Baseie o ponto de partida, o escopo e o próximo passo técnico no que estiver registrado em `HANDOFF.md`.
- Quando o usuário pedir para atualizar o handoff ou encerrar a sessão, atualize `HANDOFF.md` com o status atual, pendências e próximo passo.

## Diretrizes de arquitetura e desenvolvimento

### Colaboração e alteração de arquivos

- Não altere arquivos da aplicação sem autorização explícita do usuário para a tarefa atual.
- Mesmo após o usuário autorizar uma implementação, mantenha o mesmo padrão para soluções propostas: envie o código completo ou os trechos necessários e explique detalhadamente o que eles fazem e em quais arquivos o usuário deve colocá-los.
- Mostre os próximos passos que o usuário pode executar manualmente para aplicar e verificar a mudança.
- Não automatize criação, edição, remoção ou formatação de arquivos do projeto quando o usuário tiver solicitado implementação manual.
- Use a diferença entre "proposta" e "implementação autorizada": explique o que seria feito antes de ampliar o escopo e só altere arquivos quando houver pedido explícito e específico.
- Ao fornecer código, identifique o pacote, o caminho esperado e a responsabilidade de cada classe, interface ou trecho.
- Diferencie instruções de terminal, código a criar e código a substituir; informe se algum arquivo novo deve substituir outro existente ou ser criado separado.
- Em alterações incrementais sobre arquivos existentes, forneça somente os novos trechos ou métodos a adicionar e as mudanças indispensáveis em imports; não repita nem peça para substituir o arquivo inteiro, a menos que o usuário solicite. Preserve os testes existentes; só proponha alterá-los quando a nova funcionalidade mudar ou tornar obsoleto o comportamento que eles verificam.
- Valide mentalmente o código com o padrão do projeto e liste o teste específico e o comando Maven para a aplicação manual, mas não execute nem altere o projeto a menos que autorizado.
- Explique o código novo de forma didática, como para um estudante: apresente o objetivo geral, o papel de cada classe e método, as decisões relevantes e como os testes verificam o comportamento, sem presumir conhecimento prévio.
- Ao explicar testes, detalhe o cenário, a preparação, a ação exercitada, as asserções e o que significa um resultado aprovado ou falho; relacione os testes às regras de negócio e ao ciclo Red-Green-Refactor.
- Use explicações claras e completas, mas organize-as por conceitos e arquivos em vez de comentar linha por linha quando isso não trouxer valor.

### Clean Architecture

- Preserve a separação entre domínio, aplicação, adaptadores de entrada (como controllers) e infraestrutura (como repositórios e integrações externas), seguindo a estrutura existente do serviço.
- Mantenha as dependências apontando para dentro: domínio e casos de uso não devem depender de Spring, HTTP, banco de dados ou detalhes de infraestrutura.
- Coloque regras de negócio no domínio ou nos casos de uso; mantenha controllers focados em traduzir requisições e respostas e a infraestrutura focada em detalhes técnicos.
- Use portas e interfaces nos limites quando isso ajudar a manter o núcleo independente. Evite abstrações sem necessidade e não introduza mudanças arquiteturais amplas sem solicitação.
- Faça testes de unidade para regras de domínio e casos de uso sem infraestrutura; use testes de integração para verificar adaptadores e integrações reais nos limites apropriados.

### TDD

- Para mudanças de comportamento, siga o ciclo Red-Green-Refactor: escreva primeiro um teste que descreva o comportamento esperado e falhe; implemente a menor mudança que o faça passar; depois refatore sem alterar o comportamento.
- Execute primeiro o teste mais específico da mudança e, quando aplicável, a suíte relevante para verificar regressões.
- Mantenha cada teste focado em um comportamento observável, com preparação e limpeza explícitas. Evite dependência de ordem entre testes e dados compartilhados.
- Em testes de integração, use ambientes e credenciais isolados; não desative autenticação, autorização ou CSRF para facilitar a execução.
- Não altere arquivos nem amplie o escopo além do solicitado. Quando uma decisão de comportamento ou arquitetura não estiver clara, peça confirmação antes de implementá-la.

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

### Evolução de autenticação e autorização

- Não alterar Basic Auth, CSRF ou políticas de autorização sem pedido explícito e específico.
- Não desativar autenticação, autorização ou CSRF para executar testes ou resolver falhas localmente.
- Basic Auth deve ser mantido como implementação temporária enquanto não houver migração definida para OAuth2/JWT.
- Antes de migrar para OAuth2/JWT:
  - registrar testes que descrevam o comportamento atual;
  - definir papéis, scopes e quais rotas são públicas ou protegidas;
  - definir como impedir acesso direto aos microsserviços;
  - implementar primeiro o comportamento mínimo no Gateway ou no serviço selecionado;
  - validar o fluxo completo com testes unitários e de integração.
- Para autenticação centralizada com token:
  - o API Gateway deverá validar Access Tokens ou delegar a validação a uma implementação documentada;
  - validar emissor, assinatura, expiração e reivindicações necessárias;
  - não confiar em cabeçalhos manipuláveis enviados diretamente por clientes externos;
  - propagar identidade e autorização entre Gateway e microsserviços por uma interface explícita e confiável;
  - proteger as redes internas e os pontos de entrada dos serviços;
  - não compartilhar credenciais administrativas de banco ou variáveis de ambiente entre identidade e infraestrutura.
- Para APIs stateless usando Bearer Token, avaliar CSRF separadamente do modelo baseado em cookies.
- Não remover CSRF automaticamente durante a migração para token; documentar o modelo escolhido e cobri-lo com testes.
- Após uma migração concluída, atualizar os testes, os scripts PowerShell, a documentação da API e o `HANDOFF.md`.
- Substituir Basic Auth por OAuth2/JWT somente como migração para outra autenticação equivalente ou mais segura; nunca remover autenticação para facilitar desenvolvimento ou testes.
