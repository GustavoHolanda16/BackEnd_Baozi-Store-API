# 🥟 Baozi Store API

API REST desenvolvida para a **Atividade Prática da disciplina Desenvolvimento Web Back-End – UNINTER**.

Sistema simples para a Baozi Store, uma pequena loja de pão chinês, controlar **clientes**, **produtos** e **pedidos**.

**Aluno:** Gustavo Holanda de Sousa – RU: 3697413

## Tecnologias

- Java 17
- Spring Boot 3 (Web, Data JPA, Validation)
- H2 Database (desenvolvimento) / MySQL (produção)
- Lombok
- Maven
- Postman (testes)

## Arquitetura (MVC)

```
src/main/java/br/com/uninter/baozistore
├── model/        → entidades JPA (Cliente, Produto, Pedido)
├── repository/   → interfaces JpaRepository
├── controller/   → endpoints REST
├── dto/          → PedidoDTO (entrada/saída de pedidos)
└── exception/    → tratamento global de erros
```

## Entidades

| Entidade | Campos |
|---|---|
| Cliente | id, nome, clienteDesde |
| Produto | id, nome, preco, estoque |
| Pedido  | id, clienteId, produtoId, quantidade |

## Endpoints (15)

| Método | Rota | Descrição | Sucesso |
|---|---|---|---|
| POST | `/clientes` | Cadastra cliente | 201 |
| GET | `/clientes` | Lista clientes | 200 |
| GET | `/clientes/{id}` | Busca cliente | 200 |
| PUT | `/clientes/{id}` | Atualiza cliente | 200 |
| DELETE | `/clientes/{id}` | Exclui cliente | 204 |
| POST | `/produtos` | Cadastra produto | 201 |
| GET | `/produtos` | Lista produtos | 200 |
| GET | `/produtos/{id}` | Busca produto | 200 |
| PUT | `/produtos/{id}` | Atualiza produto | 200 |
| DELETE | `/produtos/{id}` | Exclui produto | 204 |
| POST | `/pedidos` | Registra pedido | 201 |
| GET | `/pedidos` | Lista pedidos | 200 |
| GET | `/pedidos/{id}` | Busca pedido | 200 |
| PUT | `/pedidos/{id}` | Atualiza pedido | 200 |
| DELETE | `/pedidos/{id}` | Exclui pedido | 204 |

Erros: **400** (dados inválidos), **404** (não encontrado), **409** (excluir cliente/produto que tem pedido).

## Como executar

```bash
# H2 em memória (padrão)
mvn spring-boot:run

# MySQL (ajuste usuário/senha em application.yml)
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

API disponível em `http://localhost:8080`.
Console do H2: `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:baozidb`, usuário `sa`, senha vazia).

## Testes

Importe `postman/Baozi_Store_API.postman_collection.json` no Postman.

## Exemplos de requisição

```json
POST /clientes
{ "nome": "SEU NOME COMPLETO - RU 0000000" }

POST /produtos
{ "nome": "Baozi Tradicional", "preco": 8.50, "estoque": 100 }

POST /pedidos
{ "clienteId": 1, "produtoId": 1, "quantidade": 3 }
```
