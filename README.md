# Plataforma de Mobilidade Partilhada

Projeto final da unidade curricular de Aplicacoes Distribuidas (IPCB).
Aplicacao de mobilidade construida com uma arquitetura de microservicos em
Spring Boot, que combina duas vertentes: **car sharing** (alugar veiculos ao
minuto) e **car pooling** (oferecer e reservar boleias).

## Arquitetura

O sistema e composto por servicos independentes registados num servidor de
descoberta (Eureka) e expostos atraves de um unico ponto de entrada (API
Gateway). Cada servico tem a sua propria base de dados PostgreSQL.

```
                          +------------------+
   Browser  ---- 8090 --> |   frontend       |  (nginx + HTML/CSS/JS)
                          +------------------+
                                   |
                                   v  8080
                          +------------------+
                          |   api-gateway    |
                          +------------------+
                                   |
        +----------------+---------+---------+----------------+
        v                v                   v                v
   auth-service    vehicle-service     trip-service     payment-service   location-service
      8082             8081               8083              8084               8085
        |                |                   |                |                  |
        +----------------+---------+---------+----------------+------------------+
                                   v
                          +------------------+        +------------------+
                          | service-discovery|        |   PostgreSQL     |
                          |   (Eureka) 8761  |        |      5432        |
                          +------------------+        +------------------+
```

### Servicos

| Servico            | Porta | Responsabilidade                                             |
|--------------------|-------|--------------------------------------------------------------|
| service-discovery  | 8761  | Registo e descoberta de servicos (Eureka Server)             |
| api-gateway        | 8080  | Ponto de entrada unico e encaminhamento de pedidos           |
| auth-service       | 8082  | Utilizadores, autenticacao, papeis e preferencias            |
| vehicle-service    | 8081  | Gestao de veiculos e estados (car sharing)                   |
| trip-service       | 8083  | Alugueres e boleias (car pooling)                            |
| payment-service    | 8084  | Saldos, transacoes e simulacao de precos                     |
| location-service   | 8085  | Geocodificacao e rotas (Mapbox)                              |
| frontend           | 8090  | Interface web servida por nginx                              |
| database           | 5432  | PostgreSQL (uma base de dados por servico)                   |

## Tecnologias

- Java 17, Spring Boot 3.3.4
- Spring Cloud 2023.0.3: Eureka, Gateway (MVC) e OpenFeign
- Spring Security (hashing de passwords com BCrypt)
- Spring Data JPA / Hibernate
- PostgreSQL 15
- Docker e Docker Compose
- Frontend: HTML, CSS e JavaScript (sem framework), Leaflet e Chart.js

## Como executar

Pre-requisitos: Docker e Docker Compose instalados.

1. Copia o ficheiro de exemplo de variaveis de ambiente e preenche os valores:

   ```bash
   cp .env.example .env
   # editar .env e definir MAPBOX_TOKEN
   ```

2. Constroi e arranca todos os servicos:

   ```bash
   docker compose up --build
   ```

3. Abre a aplicacao no browser:

   ```
   http://localhost:8090
   ```

O painel do Eureka fica disponivel em `http://localhost:8761` e a API e
acessivel atraves do gateway em `http://localhost:8080`.

## Variaveis de ambiente

| Variavel       | Servico          | Descricao                                  |
|----------------|------------------|--------------------------------------------|
| MAPBOX_TOKEN   | location-service | Token de acesso ao Mapbox (rotas/geocode)  |

As credenciais da base de dados estao definidas no `docker-compose.yml` para
ambiente de desenvolvimento local.

## Estrutura do projeto

```
.
├── api-gateway/         Encaminhamento e CORS
├── auth-service/        Utilizadores e autenticacao
├── vehicle-service/     Veiculos (car sharing)
├── trip-service/        Alugueres e boleias (car pooling)
├── payment-service/     Pagamentos e transacoes
├── location-service/    Localizacao e rotas
├── service-discovery/   Eureka Server
├── frontend-service/    Interface web (nginx)
├── docker-init/         Script de criacao das bases de dados
└── docker-compose.yml   Orquestracao de todos os servicos
```

### Frontend (JavaScript modular)

O JavaScript do frontend esta organizado por dominio, espelhando os
microservicos do backend. Os ficheiros estao em
`frontend-service/src/main/resources/static/js/`:

| Ficheiro      | Ambito                                                       |
|---------------|--------------------------------------------------------------|
| config.js     | Configuracao da API e estado partilhado                      |
| ui.js         | Sessao e navegacao (helpers transversais)                    |
| auth.js       | Login, registo e gestao de conta (auth-service)              |
| vehicles.js   | Listagem e gestao de veiculos (vehicle-service)              |
| trips.js      | Alugueres e boleias (trip-service)                           |
| payments.js   | Atividade, transacoes e saldo (payment-service)              |
| admin.js      | Painel de administracao                                      |
| home.js       | Pagina principal (mapa e alternancia de modos)               |

Cada pagina HTML carrega apenas os modulos de que necessita.

## Seguranca

- As passwords sao guardadas com hash BCrypt e nunca em texto simples.
- O hash da password nunca e devolvido nas respostas da API.
- Segredos (como o token do Mapbox) sao lidos de variaveis de ambiente e
  nao ficam no codigo.
