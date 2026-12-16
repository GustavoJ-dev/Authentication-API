# Auth Service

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

API REST responsável pela autenticação e pelo gerenciamento de usuários da plataforma ShiftFlow.

Desenvolvida com Java e Spring Boot, a API centraliza o cadastro de colaboradores, a autenticação de usuários, o controle de acesso baseado em papéis (ADMIN e EMPLOYEE) e o gerenciamento de tokens JWT. Também disponibiliza mecanismos de autenticação e consulta interna para integração com os demais serviços da plataforma.

## Arquitetura

A aplicação utiliza arquitetura em camadas, organizando as responsabilidades entre controllers, services, repositories, entidades e componentes de segurança.

A infraestrutura utiliza MySQL para persistência dos dados e Redis para armazenamento e gerenciamento de Refresh Tokens.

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
- JWT com assinatura RSA.
- Controle de acesso baseado em papéis (RBAC).
- Perfis ADMIN e EMPLOYEE.
- Autenticação entre serviços por Client ID e Client Secret.
- Codificação de senhas.
- Validação de credenciais e tokens.

### Persistência e tokens

- MySQL para persistência dos usuários.
- Spring Data JPA para acesso aos dados.
- Flyway para versionamento do banco de dados.
- Redis para gerenciamento de Refresh Tokens.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 25 | Linguagem principal |
| Spring Boot 4.1.2 | Framework da aplicação |
| Spring Web MVC | Construção da API REST |
| Spring Security | Autenticação e autorização |
| Spring OAuth2 Resource Server | Segurança baseada em JWT |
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

## Estrutura do projeto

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

## Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/auth-service/v1/auth/register` | Cadastro de colaborador |
| POST | `/auth-service/v1/auth/login` | Autenticação de usuário |
| POST | `/auth-service/v1/auth/refresh` | Renovação dos tokens |
| POST | `/auth-service/v1/auth/change-password` | Alteração de senha temporária |
| POST | `/auth-service/v1/admins` | Cadastro de administrador |
| GET | `/auth-service/v1/internal/employees/{employeeId}/status` | Consulta do status do colaborador |
| POST | `/auth-service/v1/internal/token` | Autenticação entre serviços |

Os endpoints possuem regras de autorização específicas. O cadastro de administradores, por exemplo, exige autenticação e perfil ADMIN.

## Documentação da API

A documentação interativa é disponibilizada pelo SpringDoc OpenAPI. Com a aplicação em execução, acesse:

```text
http://localhost:8081/swagger-ui/index.html
```

## Executando com Docker Compose

O Docker Compose inicia a API, o MySQL e o Redis.

### Pré-requisitos

- Docker Desktop.
- Docker Compose.
- OpenSSL para geração das chaves RSA.

### 1. Clone o repositório

```bash
git clone https://github.com/GustavoJ-dev/Authentication-API.git
cd Authentication-API
```

### 2. Configure as variáveis de ambiente

No PowerShell, copie o arquivo de exemplo:

```powershell
Copy-Item .env.example .env
```

Configure no arquivo `.env` as credenciais do MySQL e Redis, os dados do administrador inicial, as credenciais de autenticação entre serviços e os caminhos das chaves RSA.

### 3. Gere as chaves RSA

Exemplo utilizando OpenSSL:

```bash
openssl genpkey -algorithm RSA -out private.pem -pkeyopt rsa_keygen_bits:2048
openssl rsa -pubout -in private.pem -out public.pem
```

Configure `JWT_PRIVATE_KEY_PATH` e `JWT_PUBLIC_KEY_PATH` no `.env`, apontando para os arquivos gerados.

**Importante:** não versione nem publique a chave privada.

### 4. Inicie os serviços

```bash
docker compose up -d --build
```

Verifique os containers:

```bash
docker compose ps
```

Para acompanhar os logs da API:

```bash
docker compose logs -f auth-service
```

A API ficará disponível na porta `8081`.

## Kubernetes

O projeto contém manifestos para execução em clusters Kubernetes locais, como Docker Desktop Kubernetes, Minikube ou Kind.

Os manifestos provisionam:

- Namespace dedicado.
- Deployments da API, MySQL e Redis.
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

Substitua os caminhos pelos locais onde as chaves RSA foram armazenadas. Os arquivos de credenciais e as chaves privadas devem permanecer fora do controle de versão.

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

A API ficará disponível em `http://localhost:8081`.

## CI/CD

O projeto utiliza GitHub Actions para automatizar a integração contínua e a publicação de imagens Docker.

O workflow está em `.github/workflows/ci-cd.yaml` e executa:

1. Checkout do repositório.
2. Configuração do Java 25 e cache Maven.
3. Execução dos testes com `mvn -B clean verify`.
4. Configuração do Docker Buildx.
5. Autenticação no Docker Hub.
6. Build e publicação da imagem Docker.

Pull Requests executam os testes, sem publicar imagens. Pushes na branch `master` executam os testes e, se concluídos com sucesso, publicam a imagem.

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

## Testes automatizados

O projeto utiliza JUnit 5, Mockito, Spring Boot Test e Testcontainers.

Para executar a suíte de testes:

```bash
mvn clean verify
```

## Monitoramento e Health Checks

A aplicação utiliza Spring Boot Actuator para disponibilizar informações de saúde:

```text
/actuator/health
/actuator/health/liveness
/actuator/health/readiness
```

Os endpoints de Liveness e Readiness são utilizados pelo Kubernetes para verificar a saúde e a disponibilidade da aplicação.

## Segurança e configuração

As informações sensíveis são fornecidas por variáveis de ambiente e Kubernetes Secrets.

Não devem ser versionados:

- Arquivos `.env` e `.k8s.env`.
- Chaves privadas RSA.
- Senhas e credenciais de serviços.
- Tokens de autenticação.

Os arquivos `.env.example` e `.k8s.env.example` contêm somente modelos de configuração, sem credenciais reais.

---

Desenvolvido por **Gustavo Jesus**

[GitHub](https://github.com/GustavoJ-dev) · [Repositório](https://github.com/GustavoJ-dev/Authentication-API)
