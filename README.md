# Projeto Spring Boot 3.2.4 - Usuário Login App

Este projeto utiliza:
- Java 21
- Spring Boot 3.2.4
- Spring JDBC
- Flyway
- Thymeleaf
- PostgreSQL
- Bootstrap 5.3.8

Funcionalidades:
- Tela de login
- Cadastro de usuários
- Tela home após login

## Postgres local
```
docker pull postgres

docker run --name my-postgres \
  -e POSTGRES_USER=admin \
  -e POSTGRES_PASSWORD=Teste1234 \
  -e POSTGRES_DB=ula \
  -p 5432:5432 \
  -d postgres
```

## Como rodar
1. Configure o banco PostgreSQL e ajuste o `application.properties`.
2. Rode o projeto com `./mvnw spring-boot:run` ou via sua IDE.
