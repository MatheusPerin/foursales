# Foursale API

API para o sistema de e-commerce Foursale.

## Pré-requisitos

- Java 21
- Maven
- Docker e Docker Compose
- MySQL 8.0 (opcional, pode ser executado via Docker)

## Configuração do Ambiente

### 1. Banco de Dados

O projeto utiliza o MySQL 8.0. Você pode executar o banco de dados via Docker usando o arquivo `docker-compose.yml`:

```bash
docker-compose up -d
```

Este comando irá:
- Iniciar um container MySQL 8.0
- Criar o banco de dados `foursale_db`
- Configurar um usuário com as seguintes credenciais:
  - Usuário: foursales
  - Senha: foursales
  - Banco de dados: foursale_db

### 2. Configuração da Aplicação

As configurações da aplicação estão no arquivo `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/foursale_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: foursales
    password: foursales

jwt:
  secret: mySecretKey
  expiration: 20  # minutos
```

### 3. Restaurando o Banco de Dados

Dentro do repositório existe um arquivo dump.sql que pode ser restaurado para o banco de dados. Faz parte do volume do container docker. Após subir o serviço é apenas executar o comando abaixo:

```bash
Get-Content .\dump\dump.sql | docker exec -i my-sql mysql -u root -proot foursale_db
```

Para fazer backup do banco de dados:

```bash
docker exec -i my-sql mysqldump -u root -proot foursale_db > dump/dump.sql
```

## Executando a Aplicação

1. Construa o projeto com Maven:

```bash
.\mvnw clean install
```

2. Execute a aplicação:

```bash
.\mvnw spring-boot:run
```

A aplicação estará disponível em: `http://localhost:8080`

## Variáveis de Ambiente

Você pode sobrescrever as configurações padrão usando variáveis de ambiente:

- `SPRING_DATASOURCE_URL`: URL de conexão com o banco de dados
- `SPRING_DATASOURCE_USERNAME`: Nome de usuário do banco de dados
- `SPRING_DATASOURCE_PASSWORD`: Senha do banco de dados
- `JWT_SECRET`: Chave secreta para geração de tokens JWT
- `JWT_EXPIRATION`: Tempo de expiração do token em minutos

## Testando a API com Postman

O projeto inclui um arquivo `foursales.postman_collection.json` que contém uma coleção do Postman com todos os endpoints da API. Esta coleção inclui exemplos de requisições para:

- Autenticação (login/registro)
- Gerenciamento de produtos
- Pedidos
- Relatórios

### Como importar a coleção:

1. Abra o Postman
2. Clique em "Import" no canto superior esquerdo
3. Selecione o arquivo `foursales.postman_collection.json` da raiz do projeto
4. A coleção estará disponível no painel esquerdo do Postman

### Configuração do Ambiente no Postman:

1. Crie um novo ambiente no Postman
2. Adicione as seguintes variáveis:
   - `host`: `http://localhost:8080` (ou a URL da sua API)

### Usando a coleção:

1. Execute primeiro o endpoint `user/login` ou `user/register` para obter o token de autenticação
2. Após o login bem-sucedido, copie o token retornado no campo `token` da resposta
3. No Postman, vá para a aba "Authorization" do seu ambiente
4. Selecione o tipo "Bearer Token"
5. Cole o token copiado no campo de token
6. Agora você pode acessar os demais endpoints que requerem autenticação

### Exemplo de Requisição de Login:

```json
POST {{host}}/api/user/auth/login
Content-Type: application/json

{
    "username": "seu.usuario",
    "password": "sua.senha"
}
```

## Documentação da API

Para obter informações detalhadas sobre todos os endpoints da API, incluindo:
- Métodos HTTP suportados
- Parâmetros de rota e query
- Corpos de requisição e resposta
- Regras de validação

Consulte o arquivo [API_DOCUMENTATION.md](API_DOCUMENTATION.md) neste repositório.

## Solução de Problemas

### Erro de Conexão com o Banco de Dados

Verifique se o container do MySQL está em execução:

```bash
docker ps | grep my-sql
```

Se necessário, reinicie o container:

```bash
docker-compose restart my-sql
```

### Erros de Migração

O projeto utiliza Flyway para gerenciamento de migrações de banco de dados. Se ocorrerem erros de migração, você pode limpar o banco de dados e executar as migrações novamente:

```bash
mvn flyway:clean flyway:migrate
```
