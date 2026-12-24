# Authentication API — Auth Service

<div align="left">

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.4-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-8-DC382D?style=for-the-badge&logo=redis&logoColor=white)

![Spring Security](https://img.shields.io/badge/Spring_Security-Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-Authentication-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Containerization-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Kubernetes](https://img.shields.io/badge/Kubernetes-Orchestration-326CE5?style=for-the-badge&logo=kubernetes&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-CI%2FCD-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)

</div>

API REST responsável pela autenticação e pelo gerenciamento de usuários da plataforma de gestão de escalas.

Desenvolvida com Java 25 e Spring Boot 4.1.2, centraliza o cadastro de colaboradores, a autenticação de usuários, o controle de acesso baseado em papéis (ADMIN e EMPLOYEE) e o gerenciamento de tokens JWT.

Também disponibiliza autenticação Machine-to-Machine (M2M), permitindo que outros microsserviços obtenham tokens próprios para acessar recursos internos protegidos.

---

## Arquitetura

A aplicação utiliza arquitetura em camadas, organizando as responsabilidades entre controllers, services, repositories, entidades, DTOs e componentes de segurança.

A infraestrutura utiliza:

- **MySQL:** persistência dos dados dos colaboradores e credenciais.
- **Redis:** armazenamento e gerenciamento de Refresh Tokens.
- **JWT com RSA:** autenticação e autorização dos usuários e serviços.
- **Flyway:** versionamento e evolução do banco de dados.

## Funcionalidades

### Autenticação e gerenciamento de usuários

- Cadastro de colaboradores.
- Cadastro de administradores.
- Autenticação de usuários por credenciais.
- Emissão de Access Tokens JWT.
- Renovação de Access Tokens e Refresh Tokens.
- Alteração obrigatória de senha temporária.
- Consulta do status de colaboradores.
- Validação de dados e regras de negócio.

### Segurança

- Spring Security para autenticação e autorização.
- JWT com assinatura RSA utilizando RS256.
- Controle de acesso baseado em papéis (RBAC).
- Perfis ADMIN e EMPLOYEE.
- Autenticação Machine-to-Machine (M2M).
- Controle de acesso específico para tokens de serviço.
- Codificação de senhas.
- Validação de credenciais e tokens.

### Persistência e tokens

- MySQL para persistência dos usuários.
- Spring Data JPA para acesso aos dados.
- Flyway para versionamento do banco.
- Redis para gerenciamento de Refresh Tokens.

---

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 25 | Linguagem principal |
| Spring Boot 4.1.2 | Framework da aplicação |
| Spring Web MVC | Construção da API REST |
| Spring Security | Autenticação e autorização |
| Spring OAuth2 Resource Server | Validação de JWT |
| Spring Data JPA | Persistência de dados |
| Spring Data Redis | Integração com Redis |
| MySQL 8.4 | Banco de dados relacional |
| Redis 8 | Gerenciamento de Refresh Tokens |
| Flyway | Versionamento do banco |
| Spring Validation | Validação de entradas |
| Spring Actuator | Health checks |
| SpringDoc OpenAPI | Documentação da API |
| Maven | Gerenciamento de dependências |
| JUnit 5 e Mockito | Testes automatizados |
| Testcontainers | Testes com containers |
| Docker | Containerização |
| Kubernetes | Orquestração |
| GitHub Actions | CI/CD |

---

# Segurança e autenticação

## 1. Autenticação de usuários

A autenticação de colaboradores é realizada por meio do endpoint:

`POST /auth-service/v1/auth/login`

O usuário informa seu e-mail e senha:

**Requisição:**

```json
{
  "email": "admin@empresa.com",
  "password": "SenhaTemporaria123"
}
```

Após validar as credenciais, a aplicação emite um Access Token JWT assinado com RSA.

Quando o usuário não possui nenhuma pendência de troca obrigatória de senha, também recebe um Refresh Token armazenado e gerenciado pelo Redis.

### Access Token

O Access Token é utilizado para acessar os endpoints protegidos da API.

Deve ser enviado no cabeçalho HTTP:

```http
Authorization: Bearer SEU_ACCESS_TOKEN
```

O token contém informações de identificação e autorização, como:

- Identificador do colaborador (`sub`).
- E-mail.
- Papel de acesso (`role`).
- Indicador de troca obrigatória de senha (`must_change_password`).
- Emissor e período de validade.

### Refresh Token

O Refresh Token permite renovar a autenticação sem exigir que o usuário informe novamente suas credenciais.

A renovação é realizada por:

`POST /auth-service/v1/auth/refresh`

**Requisição:**

```json
{
  "refreshToken": "SEU_REFRESH_TOKEN"
}
```

A aplicação consome o token anterior e emite um novo Access Token e um novo Refresh Token.

O gerenciamento dos Refresh Tokens é realizado pelo Redis.

---

## 2. Troca obrigatória de senha temporária

O Auth Service possui um mecanismo de troca obrigatória de senha para o administrador inicial.

### Como funciona?

Durante a inicialização da aplicação, o `InitialAdminConfig` verifica se já existe um administrador com o e-mail configurado nas variáveis de ambiente.

Caso não exista, um novo administrador é criado com:

- Perfil `ADMIN`.
- Senha armazenada de forma codificada.
- Conta ativa.
- Indicador `mustChangePassword = true`.

Caso o administrador já exista, suas informações não são modificadas durante novas inicializações.

### Primeiro login

O administrador realiza o login utilizando as credenciais configuradas na inicialização:

`POST /auth-service/v1/auth/login`

Como existe uma troca obrigatória pendente, a resposta contém um Access Token especial:

```json
{
  "accessToken": "JWT_COM_TROCA_OBRIGATORIA",
  "tokenType": "Bearer",
  "expiresIn": 900,
  "mustChangePassword": true,
  "refreshToken": null,
  "refreshTokenExpiresIn": 0
}
```

Observe que:

- `mustChangePassword` indica que a troca é obrigatória.
- O Refresh Token não é emitido.
- O token recebe uma autoridade específica: `ROLE_PASSWORD_CHANGE_REQUIRED`.

Esse token permite que o usuário acesse o endpoint destinado exclusivamente à conclusão da troca de senha.

### Alterando a senha

Endpoint:

`POST /auth-service/v1/auth/change-password`

A requisição exige o Access Token recebido no primeiro login.

**Cabeçalho:**

```http
Authorization: Bearer JWT_COM_TROCA_OBRIGATORIA
```

**Corpo da requisição:**

```json
{
  "currentPassword": "SenhaTemporaria123",
  "newPassword": "MinhaNovaSenha123"
}
```

A aplicação realiza as seguintes validações:

1. Verifica se o colaborador existe.
2. Confirma se a troca obrigatória ainda está pendente.
3. Valida a senha atual.
4. Impede que a nova senha seja igual à senha anterior.
5. Verifica se a nova senha possui entre 12 e 72 caracteres.
6. Codifica e persiste a nova senha.

Após a alteração, o indicador `mustChangePassword` é desativado.

<blockquote>
  **Resposta esperada:** HTTP `204 No Content`.

A operação não retorna um novo token.
</blockquote>

### Após a alteração

O administrador deve realizar login novamente utilizando a nova senha.

Dessa vez, a aplicação reconhecerá que não existe mais uma troca obrigatória pendente e emitirá:

- Access Token com as permissões normais de ADMIN.
- Refresh Token para renovação da autenticação.

**Importante:** o fluxo de troca obrigatória descrito acima é aplicado ao administrador inicial criado pela configuração da aplicação. Os cadastros comuns de colaboradores não ativam automaticamente essa exigência.

---

## 3. Autenticação Machine-to-Machine (M2M)

O Auth Service disponibiliza autenticação entre microsserviços por meio de Client ID e Client Secret.

Esse mecanismo permite que serviços internos, como o `schedule-service`, obtenham um JWT próprio para realizar chamadas autenticadas ao Auth Service, sem utilizar credenciais de usuários.

### Como funciona?

O fluxo de autenticação acontece em quatro etapas:

1. O microsserviço solicitante possui um `clientId` e um `clientSecret` configurados.
2. O serviço envia essas credenciais ao endpoint interno de emissão de tokens.
3. O Auth Service valida as credenciais e gera um JWT assinado com RSA.
4. O microsserviço utiliza o JWT recebido nas requisições aos endpoints internos protegidos.

### Configuração das credenciais

No Auth Service, as credenciais são definidas pelas variáveis:

```env
SERVICE_CLIENT_ID=schedule-service
SERVICE_CLIENT_SECRET=seu_segredo_compartilhado
```

O microsserviço consumidor deve possuir exatamente o mesmo identificador e segredo em sua própria configuração.

**Atenção:** essas credenciais são compartilhadas entre os dois serviços e devem ser mantidas em variáveis de ambiente ou Secrets. Nunca devem ser publicadas no código-fonte.

### Obtendo um token de serviço

Endpoint:

`POST /auth-service/v1/internal/token`

Esse endpoint não exige um JWT anterior, pois sua finalidade é justamente autenticar o serviço e emitir o token.

**Requisição:**

```json
{
  "clientId": "schedule-service",
  "clientSecret": "seu_segredo_compartilhado"
}
```

**Resposta:**

```json
{
  "access_token": "JWT_DO_SERVICO"
}
```

O token emitido possui:

- Tipo de token: `service`.
- Identificação do cliente na claim `client_id`.
- Identificação do serviço na claim `sub`.
- Validade de 300 segundos (5 minutos).
- Assinatura RSA utilizando RS256.

### Utilizando o token

Depois de receber o JWT, o microsserviço deve enviá-lo no cabeçalho Authorization:

```http
Authorization: Bearer JWT_DO_SERVICO
```

Por exemplo, para consultar o status de um colaborador:

`GET /auth-service/v1/internal/employees/{employeeId}/status`

**Exemplo:**

```http
GET /auth-service/v1/internal/employees/15/status
Authorization: Bearer JWT_DO_SERVICO
```

**Resposta:**

```json
{
  "active": true
}
```

O Auth Service valida a assinatura, a validade e as claims do token.

O `SecurityConfig` identifica os tokens com `token_type = service` e verifica se o `client_id` corresponde ao cliente configurado.

Quando válido, o token recebe a autoridade:

`ROLE_SCHEDULE_SERVICE`

Essa autoridade permite acessar os endpoints internos protegidos por essa permissão.

### Responsabilidades de cada serviço

| Serviço | Responsabilidade |
|---|---|
| Auth Service | Validar Client ID e Client Secret e emitir JWT |
| Schedule Service | Armazenar as credenciais com segurança, solicitar o JWT e utilizá-lo nas chamadas internas |

### Observações importantes

- O Client Secret não deve ser enviado em todas as requisições internas.
- As credenciais são utilizadas somente para obter o token.
- O JWT é enviado nas chamadas subsequentes.
- O token expira após 5 minutos.
- Após a expiração, o serviço deve solicitar outro token.
- O token M2M não representa um colaborador e não possui papel ADMIN ou EMPLOYEE.
- A implementação atual utiliza um único par de credenciais de serviço configurado no Auth Service.

---

# Endpoints

| Método | Endpoint | Descrição | Autenticação |
|---|---|---|---|
| POST | `/auth-service/v1/auth/register` | Cadastro de colaborador | ADMIN |
| POST | `/auth-service/v1/auth/login` | Autenticação de usuário | Pública |
| POST | `/auth-service/v1/auth/refresh` | Renovação dos tokens | Pública + Refresh Token |
| POST | `/auth-service/v1/auth/change-password` | Troca obrigatória de senha | JWT de troca obrigatória |
| POST | `/auth-service/v1/admins` | Cadastro de administrador | ADMIN |
| GET | `/auth-service/v1/internal/employees/{employeeId}/status` | Consulta do status do colaborador | Token M2M |
| POST | `/auth-service/v1/internal/token` | Emissão de token para serviço | Client ID e Client Secret |

Os endpoints possuem regras específicas de autorização. O cadastro de colaboradores exige perfil ADMIN, assim como o cadastro de outros administradores.

---

# Estrutura do projeto

```text
Authentication-API/
├── .github/
│   └── workflows/
│       └── ci-cd.yaml
├── k8s/
│   ├── namespace.yaml
│   ├── configmap.yaml
│   ├── deployment.yaml
│   ├── service.yaml
│   ├── mysql.yaml
│   └── redis.yaml
├── src/
│   ├── main/
│   │   ├── java/com/gestaoescalas/auth/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   └── resources/
│   │       ├── db/migration/
│   │       ├── application.yaml
│   │       └── application-prod.yaml
│   └── test/
│       └── java/com/gestaoescalas/auth/
├── .dockerignore
├── .env.example
├── .k8s.env.example
├── .gitignore
├── Dockerfile
├── compose.yaml
└── pom.xml
```

---

# Executando a aplicação

## Pré-requisitos

- Java 25.
- Maven.
- Docker Desktop.
- Docker Compose.
- OpenSSL para geração das chaves RSA.

## Docker Compose

O projeto disponibiliza um ambiente completo com Docker Compose, responsável por iniciar a aplicação, o MySQL e o Redis.

### 1. Clone o repositório

```bash
git clone https://github.com/GustavoJ-dev/Authentication-API.git
cd Authentication-API
```

### 2. Configure as variáveis de ambiente

No PowerShell:

```powershell
Copy-Item .env.example .env
```

Configure as credenciais do MySQL e Redis, os dados do administrador inicial, as credenciais de autenticação entre serviços e os caminhos das chaves RSA.

### 3. Gere as chaves RSA

Crie a pasta:

```bash
mkdir secrets
```

Gere as chaves:

```bash
openssl genpkey -algorithm RSA -out secrets/private.pem -pkeyopt rsa_keygen_bits:2048
openssl rsa -pubout -in secrets/private.pem -out secrets/public.pem
```

Configure `JWT_PRIVATE_KEY_PATH` e `JWT_PUBLIC_KEY_PATH` no `.env`, apontando para os arquivos gerados.

**Importante:** não versione nem publique a chave privada.

### 4. Inicie os serviços

```bash
docker compose up -d --build
```

O Compose irá:

- Construir a imagem local do Auth Service.
- Baixar a imagem do MySQL.
- Baixar a imagem do Redis.
- Criar a rede compartilhada.
- Criar os volumes persistentes.
- Aguardar MySQL e Redis ficarem saudáveis antes de iniciar o Auth Service.

### 5. Verifique os containers

```bash
docker compose ps
```

Para acompanhar os logs da API:

```bash
docker compose logs -f auth-service
```

A aplicação ficará disponível na porta `8081`.

---

## Executando pela imagem Docker publicada

A imagem também está disponível publicamente no Docker Hub.

**Imagem:** `gustavodevdck/auth-service`

```bash
docker pull gustavodevdck/auth-service:latest
```

A imagem contém a aplicação Java empacotada, incluindo os arquivos de configuração YAML.

O perfil `prod` já é definido como padrão pela aplicação. Portanto, não é necessário informar `SPRING_PROFILES_ACTIVE=prod` durante a execução.

Para executar a imagem sem clonar o repositório, o usuário deve fornecer as dependências externas, as credenciais e as chaves RSA.

Consulte o [README do Docker Hub](https://hub.docker.com/r/gustavodevdck/auth-service) para o procedimento completo utilizando `docker run`, incluindo a criação da rede e a conexão dos containers MySQL, Redis e Auth Service.

---

# Kubernetes

O projeto contém manifestos para execução em clusters Kubernetes locais, como Docker Desktop Kubernetes, Minikube ou Kind.

Os manifestos provisionam:

- Namespace dedicado.
- Deployment da API, MySQL e Redis.
- Services internos do tipo ClusterIP.
- ConfigMap para configurações não sensíveis.
- Secrets para credenciais e chaves RSA.
- PersistentVolumeClaims para MySQL e Redis.
- Readiness e Liveness Probes com Spring Actuator.

### 1. Configure as credenciais

Copie o arquivo de exemplo:

```powershell
Copy-Item .k8s.env.example .k8s.env
```

Preencha as variáveis necessárias no arquivo `.k8s.env`.

### 2. Crie o namespace

```bash
kubectl apply -f k8s/namespace.yaml
```

### 3. Crie os Secrets

Secret de credenciais:

```bash
kubectl create secret generic auth-credentials --from-env-file=.k8s.env -n auth
```

Secret das chaves JWT:

```bash
kubectl create secret generic auth-jwt-keys --from-file=private.pem="CAMINHO_DA_CHAVE_PRIVADA" --from-file=public.pem="CAMINHO_DA_CHAVE_PUBLICA" -n auth
```

Substitua os caminhos pelos locais onde as chaves RSA foram armazenadas.

Os arquivos de credenciais e as chaves privadas devem permanecer fora do controle de versão.

### 4. Aplique os manifestos

Depois de criar os Secrets e disponibilizar a imagem no Docker Hub:

```bash
kubectl apply -f k8s/
```

### 5. Verifique os recursos

```bash
kubectl get pods -n auth
kubectl get services -n auth
kubectl get pvc -n auth
```

### 6. Acesse a API

```bash
kubectl port-forward service/auth-service 8081:8081 -n auth
```

A API ficará disponível em:

`http://localhost:8081`

---

# CI/CD

O projeto utiliza GitHub Actions para automatizar a integração contínua e a publicação de imagens Docker.

O workflow está em `.github/workflows/ci-cd.yaml`.

### Etapas do pipeline

1. Checkout do repositório.
2. Configuração do Java 25 e cache Maven.
3. Execução dos testes com `mvn -B clean verify`.
4. Configuração do Docker Buildx.
5. Autenticação no Docker Hub.
6. Build e publicação da imagem Docker.

Pull Requests executam os testes, sem publicar imagens.

Pushes na branch `master` executam os testes e, se concluídos com sucesso, publicam a imagem.

### Docker Hub

Imagem: [gustavodevdck/auth-service](https://hub.docker.com/r/gustavodevdck/auth-service)

Tags configuradas no pipeline:

| Tag | Finalidade |
|---|---|
| `0.0.1-SNAPSHOT` | Versão utilizada pelo manifesto Kubernetes |
| `latest` | Versão mais recente publicada |
| SHA do commit | Identificação da imagem pelo commit |

As credenciais do Docker Hub são armazenadas nos GitHub Actions Secrets:

- `DOCKERHUB_USERNAME`
- `DOCKERHUB_TOKEN`

---

# Testes automatizados

O projeto utiliza JUnit 5, Mockito, Spring Boot Test e Testcontainers.

Os testes contemplam componentes de configuração, controllers, DTOs, entidades, exceções, repositories, segurança e regras de negócio.

Para executar a suíte de testes:

```bash
mvn clean verify
```

---

# Monitoramento e Health Checks

A aplicação utiliza Spring Boot Actuator para disponibilizar informações de saúde:

| Endpoint | Finalidade |
|---|---|
| `/actuator/health` | Estado geral da aplicação |
| `/actuator/health/liveness` | Verificação de vida |
| `/actuator/health/readiness` | Verificação de disponibilidade |

Os endpoints de Liveness e Readiness são utilizados pelo Kubernetes para verificar a saúde e a disponibilidade da aplicação.

## Documentação da API

A documentação interativa é disponibilizada pelo SpringDoc OpenAPI.

Com a aplicação em execução, acesse:

`http://localhost:8081/swagger-ui/index.html`

---

# Segurança e configuração

As informações sensíveis são fornecidas por variáveis de ambiente e Kubernetes Secrets.

Não devem ser versionados:

- Arquivos `.env` e `.k8s.env`.
- Chaves privadas RSA.
- Senhas e credenciais de serviços.
- Tokens de autenticação.

Os arquivos `.env.example` e `.k8s.env.example` contêm somente modelos de configuração, sem credenciais reais.

---

## Docker Hub

[gustavodevdck/auth-service](https://hub.docker.com/r/gustavodevdck/auth-service)

## Repositório

[GitHub — Authentication API](https://github.com/GustavoJ-dev/Authentication-API)

---

Desenvolvido por **Gustavo Jesus**

[GitHub](https://github.com/GustavoJ-dev) · [Portfolio](https://gustavoj.pages.dev/)
