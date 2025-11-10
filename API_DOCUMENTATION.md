# Documentação da API Foursale

## Autenticação

Se importada a base padrão, todo usuário irá conter as senha "senha@123".

### Login

**POST** `/api/user/auth/login`

Realiza o login do usuário e retorna um token JWT para autenticação.

**Request Body:**

Por username e senha
```json
{
    "username": "string",
    "password": "string"
}
```

Por email e senha
```json
{
    "email": "string",
    "password": "string"
}
```

Por refreshToken
```json
{
    "refreshToken": "string"
}
```


**Response (200 OK):**
```json
{
    "token": "string",
    "refreshToken": "string"
}
```

### Registrar Usuário

**POST** `/api/user/auth/register`

Registra um novo usuário no sistema.

**Request Body:**
```json
{
    "name": "string",
    "username": "string",
    "email": "string",
    "password": "string"
}
```

**Regras de Validação:**
- Nome: obrigatório
- Username: obrigatório
- Email: obrigatório
- Senha: obrigatória

## Usuários

### Obter Dados do Usuário Logado

**GET** `/api/user/me`

Retorna os dados do usuário atualmente autenticado.

**Headers:**
- `Authorization: Bearer {token}`

**Response (200 OK):**
```json
{
    "name": "string",
    "username": "string",
    "email": "string"
}
```

### Buscar Usuários

**GET** `/api/user/search`

Lista usuários com paginação.

Somente usuarios com role ADMIN podem buscar os usuários.

**Query Params:**
- `searchTerm`: Termo de busca (opcional)
- `role`: Role do usuário (opcional)
- `page`: Número da página

**Headers:**
- `Authorization: Bearer {token}`

### Alterar Role do Usuário

**PUT** `/api/user/alter-role`

Altera a role de um usuário.

Somente usuarios com role ADMIN podem alterar as roles dos usuários.

**Query Params:**
- `username`: Usuário
- `role`: Role do usuário

**Headers:**
- `Authorization: Bearer {token}`

## Produtos

### Criar Produto

**POST** `/api/product`

Cria um novo produto no sistema.

Somente usuarios com role ADMIN podem criar produtos.

**Headers:**
- `Authorization: Bearer {token}`
- `Content-Type: application/json`

**Request Body:**
```json
{
    "name": "string",
    "description": "string",
    "category": "string",
    "price": "double"
}
```

**Regras de Validação:**
- Nome: obrigatório
- Preço: obrigatório
- Categoria: obrigatória
- Descrição: obrigatória
- Preço: obrigatório

### Atualizar Produto

**PUT** `/api/product/:id`

Atualiza um produto no sistema.

Somente usuarios com role ADMIN podem atualizar produtos.

**Headers:**
- `Authorization: Bearer {token}`
- `Content-Type: application/json`

**Path Variables:**
- `id` (obrigatório): ID do produto a ser atualizado

**Request Body:**
```json
{
    "name": "string",
    "description": "string",
    "category": "string",
    "price": "double"
}
```

**Regras de Validação:**
- Nome: obrigatório
- Preço: obrigatório
- Categoria: obrigatória
- Descrição: obrigatória
- Preço: obrigatório

### Deletar Produto

**DELETE** `/api/product/:id`

Deleta um produto no sistema.

Somente usuarios com role ADMIN podem deletar produtos.

**Path Variables:**
- `id` (obrigatório): ID do produto a ser deletado

**Headers:**
- `Authorization: Bearer {token}`

**Regras de Validação:**
- Não pode ser deletado um produto que esteja em um pedido

## Pedidos

### Criar Pedido de Entrada

**POST** `/api/order/inbound`

Registra uma entrada de produtos no estoque.

Somente usuarios com role ADMIN podem criar pedidos de entrada.

**Headers:**
- `Authorization: Bearer {token}`
- `Content-Type: application/json`

**Request Body:**
```json
{
    "description": "string",
    "products": [
      {
        "product": {
          "id": "int"
        },
        "quantity": "int",
        "price": "double"
      }
    ]
}
```

**Regras de Validação:**
- É obrigatório informar pelo menos um produto
- A descrição do pedido deve ser informada
- O produto deve existir
- A quantidade do produto deve ser informada
- O preço do produto deve ser informado
- Ainda não cria a movimentação do estoque de entrada
- Deve informar o preço do produto

### Aprovar Pedido de Entrada

**POST** `/api/order/inbound/approve/:id`

Aprova um pedido de entrada.

Somente usuarios com role ADMIN podem aprovar pedidos de entrada.

**Path Variables:**
- `id` (obrigatório): ID do pedido a ser aprovado

**Headers:**
- `Authorization: Bearer {token}`

**Regras de Validação:**
- O pedido deve existir
- Usuário do pedido não pode aprovar seu próprio pedido
- O pedido deve estar em estado PENDING
- Após aprovar o pedido, é gerada a movimentação do estoque de entrada para os produtos do pedido

### Listar Meus Pedidos

**GET** `/api/order/my`

Lista os pedidos do usuário autenticado.

Usurios com role ADMIN podem listar todos os pedidos de entrada pendentes, para serem aprovados.

**Headers:**
- `Authorization: Bearer {token}`

**Query Params:**
- `description`: Descrição do pedido (opcional)
- `status`: Status do pedido (opcional)
- `page`: Número da página

### Criar Pedido de Saída

**POST** `/api/order/outbound`

Registra uma saída de produtos no estoque.

Qualquer usuario autenticado pode criar um pedido de saída.

**Headers:**
- `Authorization: Bearer {token}`
- `Content-Type: application/json`

**Request Body:**
```json
{
    "description": "string",
    "products": [
      {
        "product": {
          "id": "int"
        },
        "quantity": "int"
      }
    ]
}
```

**Regras de Validação:**
- É obrigatório informar pelo menos um produto
- A descrição do pedido deve ser informada
- O produto deve existir
- A quantidade do produto deve ser informada
- O valor do produto é de acordo com o cadastro do produto

### Pagamento Pedido de Saída

**POST** `/api/order/outbound/payment/:id`

Realiza o pagamento de um pedido de saída.

Qualquer usuario autenticado pode realizar o pagamento de um pedido de saída.

**Path Variables:**
- `id` (obrigatório): ID do pedido a ser pago

**Headers:**
- `Authorization: Bearer {token}`

**Regras de Validação:**
- O pedido deve existir
- Apenas o usuário do pedido pode realizar o pagamento
- O pedido deve estar em estado PENDING
- Após aprovar o pedido, é gerada a movimentação do estoque de saída para os produtos do pedido
- É verificado se o produto possui saldo suficiente no estoque, caso não tenha saldo suficiente o pedido é cancelado automaticamente

### Deletar Pedido

**DELETE** `/api/order/:id`

Deleta um pedido.

Qualquer usuario autenticado pode deletar um pedido.

**Path Variables:**
- `id` (obrigatório): ID do pedido a ser deletado

**Headers:**
- `Authorization: Bearer {token}`

**Regras de Validação:**
- O pedido deve existir
- Apenas o usuário do pedido pode deletar o pedido
- Somente é permitido deletar pedidos pendentes

## Relatórios

### Top 5 usuários com mais dinheiro gasto

**GET** `/api/report/top-five-spenders`

Gera um relatório com os top 5 usuários com mais dinheiro gasto.

Somente usuarios com role ADMIN podem gerar relatórios.

**Headers:**
- `Authorization: Bearer {token}`

### Resumo financeiro

**GET** `/api/report/financial-summary`

Gera um relatório com o resumo financeiro.

Somente usuarios com role ADMIN podem gerar relatórios.

**Headers:**
- `Authorization: Bearer {token}`

### Média de valor do pedido por usuário

**GET** `/api/report/average-order-value-per-user`

Gera um relatório com a média de valor do pedido por usuário.

Somente usuarios com role ADMIN podem gerar relatórios.

**Headers:**
- `Authorization: Bearer {token}`

## Autenticação

A maioria dos endpoints requer autenticação via token JWT. Inclua o token no cabeçalho das requisições:

```
Authorization: Bearer seu_token_aqui
```
