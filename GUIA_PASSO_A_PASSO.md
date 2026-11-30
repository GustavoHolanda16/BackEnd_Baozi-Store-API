# 🥟 Guia Passo a Passo – Atividade Prática API REST Baozi Store (UNINTER)

> Este .zip **já traz o projeto inteiro pronto**. As fases abaixo explicam o que cada parte faz e o que **você** precisa fazer (rodar, testar, tirar os prints, montar o PDF, subir no GitHub).

**Seus dados (troque em 3 lugares):** variável `nomeCliente` no Postman · `README.md` · `docs/MODELO_PDF_ENTREGA.txt`
Produto: **Baozi Tradicional** · Preço: **8.50** · Quantidade: **3**

---

## Fase 1 – Pré-requisitos

☐ **JDK 17 ou 21** → `java -version`
☐ **IDE**: IntelliJ IDEA Community (recomendado, já vem com Maven) ou VS Code + "Extension Pack for Java"
☐ **Postman** → https://www.postman.com/downloads/
☐ **Git** → `git --version`
☐ **MySQL 8** (só para a entrega final) → MySQL Installer / XAMPP / Docker

---

## Fase 2 – Criar / abrir o projeto

**Opção A – usar o projeto deste .zip (mais rápido)**
1. Descompacte `baozi-store-api.zip`.
2. IntelliJ → *File > Open* → selecione a pasta `baozi-store-api` → *Trust Project*.
3. Aguarde o Maven baixar as dependências (barra inferior).

**Opção B – criar do zero no Spring Initializr (se o professor pedir para mostrar)**
Acesse https://start.spring.io e preencha:

| Campo | Valor |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | a versão 3.x estável mais recente |
| Group | `br.com.uninter` |
| Artifact | `baozi-store-api` |
| Package name | `br.com.uninter.baozistore` |
| Packaging | Jar |
| Java | 17 |
| **Dependências** | Spring Web · Spring Data JPA · Validation · H2 Database · MySQL Driver · Lombok |

Clique em **GENERATE**, descompacte e copie para dentro as pastas `src/main/java/...` e o `application.yml` deste .zip (apague o `application.properties` gerado).

⚠️ No IntelliJ, se o Lombok der erro: *Settings > Build > Compiler > Annotation Processors > Enable annotation processing*.

---

## Fase 3 – Estrutura do projeto (MVC)

```
baozi-store-api/
├── pom.xml
├── src/main/resources/application.yml
└── src/main/java/br/com/uninter/baozistore/
    ├── BaoziStoreApiApplication.java
    ├── model/        Cliente, Produto, Pedido
    ├── repository/   ClienteRepository, ProdutoRepository, PedidoRepository
    ├── controller/   ClienteController, ProdutoController, PedidoController
    ├── dto/          PedidoDTO
    └── exception/    ResourceNotFoundException, BusinessException,
                      ErrorResponse, GlobalExceptionHandler
```

---

## Fase 4 – Banco de dados (`application.yml`)

O arquivo tem **dois perfis**:

- **`h2`** (padrão): banco em memória, zero configuração. Os dados somem quando a aplicação para.
- **`mysql`**: banco `baozi_store`, criado sozinho (`createDatabaseIfNotExist=true`).

Para usar MySQL na entrega:
1. Abra `application.yml` e troque `SUA_SENHA_AQUI` pela senha do seu usuário `root`.
2. Troque `active: h2` por `active: mysql` **ou** rode com `-Dspring-boot.run.profiles=mysql`.

Console do H2 (para ver as tabelas): http://localhost:8080/h2-console
JDBC URL `jdbc:h2:mem:baozidb` · User `sa` · senha em branco.

---

## Fase 5 – Entidades, Repositories e DTO (o que cada um faz)

**Entidades (`model`)**
- `Cliente`: `id`, `nome` (@NotBlank), `clienteDesde` (LocalDate; se não for enviada, recebe a data de hoje).
- `Produto`: `id`, `nome` (@NotBlank), `preco` (BigDecimal, mínimo 0.01), `estoque` (≥ 0).
- `Pedido`: `id`, `cliente` (@ManyToOne → coluna `cliente_id`), `produto` (@ManyToOne → coluna `produto_id`), `quantidade`.

**Repositories**: interfaces que estendem `JpaRepository<Entidade, Long>`. O Spring gera `save`, `findAll`, `findById`, `delete` sozinho.

**PedidoDTO**: o JSON de pedido usa só `clienteId` e `produtoId`. Isso:
- atende o enunciado (Pedido com `clienteId`, `produtoId`);
- evita **serialização circular** e `LazyInitializationException` (o Jackson não tenta transformar o objeto Cliente/Produto inteiro em JSON).

---

## Fase 6 – Exceções e Controllers

**GlobalExceptionHandler** (`@RestControllerAdvice`) devolve JSON padronizado:

| Situação | Status |
|---|---|
| Campo inválido (nome vazio, preço 0, quantidade 0) | **400** |
| JSON mal formatado / id não numérico | **400** |
| Id inexistente | **404** |
| Excluir cliente/produto que tem pedido | **409** |

**Controllers** – 5 endpoints cada = **15 endpoints**:

| Método | Rota | Sucesso |
|---|---|---|
| POST | `/clientes` `/produtos` `/pedidos` | 201 Created |
| GET | `/clientes` `/produtos` `/pedidos` | 200 OK |
| GET | `/{recurso}/{id}` | 200 OK |
| PUT | `/{recurso}/{id}` | 200 OK |
| DELETE | `/{recurso}/{id}` | 204 No Content |

---

## Fase 7 – Compilar e rodar

**IntelliJ**: abra `BaoziStoreApiApplication.java` → botão ▶ verde.

**Terminal** (com Maven instalado):
```bash
cd baozi-store-api
mvn clean package
mvn spring-boot:run
```

Sucesso = aparece no console:
```
Tomcat started on port 8080 (http)
Started BaoziStoreApiApplication in X seconds
```

Teste rápido no navegador: http://localhost:8080/clientes → deve mostrar `[ ]`.

---

## Fase 8 – Testes no Postman + 12 prints

1. Postman → **Import** → arraste `postman/Baozi_Store_API.postman_collection.json`.
2. Clique na collection **Baozi Store API - UNINTER** → aba **Variables** → em `nomeCliente` coloque **SEU NOME COMPLETO - RU 1234567** → **Save** (Ctrl+S).
3. Com a API rodando, execute **na ordem**: pasta 1 → pasta 2 → pasta 3 → pasta 5.
   Os IDs são salvos automaticamente pelos scripts de teste.
4. Tire **um print por requisição** (Windows: `Win + Shift + S`). Em cada print devem aparecer:
   - método e URL;
   - o **Body** enviado (nos POST);
   - o **status** (201 / 200 / 204) no canto direito;
   - o JSON de resposta.

| Figura | Requisição | Status esperado |
|---|---|---|
| 2 | POST /clientes | 201 |
| 3 | POST /produtos | 201 |
| 4 | POST /pedidos | 201 |
| 5 | GET /clientes | 200 |
| 6 | GET /produtos | 200 |
| 7 | GET /pedidos | 200 |
| 8 | GET /clientes/1 | 200 |
| 9 | GET /produtos/1 | 200 |
| 10 | GET /pedidos/1 | 200 |
| 11 | DELETE /clientes/1 | 204 |
| 12 | DELETE /produtos/1 | 204 |
| 13 | DELETE /pedidos/1 | 204 |

⚠️ **Ordem dos DELETEs**: a API não deixa excluir um cliente ou produto que ainda tem pedido (responde 409 – isso é correto, protege a integridade do banco). Por isso **execute** Pedido → Produto → Cliente (a pasta 5 já está nessa ordem), mas **no PDF** cole os prints na ordem do enunciado (Fig. 11 cliente, 12 produto, 13 pedido).

⚠️ Se reiniciar a aplicação no H2, o banco zera e os IDs voltam a 1. Tire todos os prints na mesma execução.

💡 Dica: faça os prints com o **perfil MySQL ativo** – assim o critério "Banco configurado" fica evidente. Se quiser, inclua um print extra do MySQL Workbench mostrando as tabelas `clientes`, `produtos`, `pedidos`.

---

## Fase 9 – Diagrama de Caso de Uso

Já está pronto em `docs/diagrama-caso-uso.png` (pode colar direto no Word).

Para editar:
- **PlantUML**: cole `docs/diagrama-caso-uso.puml` em https://www.plantuml.com/plantuml e baixe o PNG; ou
- **Draw.io** (https://app.diagrams.net): *Arrange > Insert > Advanced > PlantUML* e cole o código.

Atores: **Atendente** (opera o sistema, faz todos os CRUDs) e **Cliente** (solicita o pedido). "Registrar pedido" tem `<<include>>` para consultar cliente e produto.

---

## Fase 10 – PDF no Word + GitHub

### 10.1 PDF
1. Baixe o **modelo oficial** no AVA (o .docx da atividade) e use-o como base.
2. Copie o conteúdo de `docs/MODELO_PDF_ENTREGA.txt` seção por seção.
3. Seção 1: o nome do cliente deve ser **idêntico** ao da Figura 2.
4. Seção 2: diagrama = **Figura 1**.
5. Seção 4: prints = **Figura 2 a Figura 13**, legenda embaixo de cada imagem (*Referências > Inserir Legenda*).
6. Seção 5: link do GitHub.
7. *Arquivo > Salvar como > PDF*.

### 10.2 GitHub
1. Crie conta em https://github.com → **New repository** → nome `baozi-store-api` → **Public** → *não* marque "Add README" → **Create**.
2. No terminal, dentro da pasta do projeto:

```bash
git init
git add .
git commit -m "API REST Baozi Store - Atividade Prática UNINTER"
git branch -M main
git remote add origin https://github.com/SEU-USUARIO/baozi-store-api.git
git push -u origin main
```

3. Abra o link numa **aba anônima** para confirmar que está público.

⚠️ Antes do `git add`, **apague sua senha do MySQL** do `application.yml` (volte para `SUA_SENHA_AQUI`). Nunca suba senhas.

---

## ✅ Checklist final (7 critérios – 10,0 pts)

**Entidades corretas (2,0)**
☐ Cliente (id, nome, clienteDesde) · Produto (id, nome, preco, estoque) · Pedido (id, clienteId, produtoId, quantidade)

**Endpoints funcionando (2,0)**
☐ 15 endpoints respondendo · POST=201 · GET=200 · PUT=200 · DELETE=204

**Banco configurado (1,0)**
☐ `application.yml` com H2 e MySQL · tabelas criadas automaticamente

**Postman com prints (2,0)**
☐ 12 prints · status visível em todos · legendas Figura 2 a 13

**PDF organizado (1,0)**
☐ Capa no padrão UNINTER · 5 seções na ordem · nome/RU/cidade/ano preenchidos · linha "MODELO" removida

**Clareza do estudo de caso (1,0)**
☐ Seção 1 com seu nome+RU, Baozi Tradicional, R$ 8,50, 3 unidades — **iguais aos prints**

**Diagrama UML (1,0)**
☐ Figura 1 na Seção 2 · atores + casos de uso + fronteira do sistema

**Extra**
☐ GitHub público, abre em aba anônima · README atualizado com seu nome · sem senha no código

---

## 💡 Dicas de ouro

1. **Dados idênticos**: o nome da Seção 1 deve bater letra por letra com o JSON da Figura 2. Mesma coisa para produto (Baozi Tradicional), preço (8.50) e quantidade (3).
2. **Status visível**: o avaliador procura o `201 Created` / `200 OK` / `204 No Content` no print. Não recorte essa parte.
3. **Sem prints = zero** no critério. Tire todos, mesmo os que parecem repetitivos.
4. **Um print por figura**, legenda abaixo, numeração contínua (o diagrama é a Figura 1).
5. **Repositório público**: teste deslogado antes de enviar.
6. **Ano da capa**: o modelo vem com 2025 — coloque o ano real da sua entrega.
7. **Entenda o código**: se houver defesa/questionamento, saiba explicar por que o PedidoDTO existe e por que DELETE retorna 204.

---

## 🛠️ Solução de problemas

| Problema | Solução |
|---|---|
| `Port 8080 was already in use` | Feche a outra instância. Windows: `netstat -ano \| findstr :8080` e `taskkill /PID <pid> /F`. Ou mude `server.port: 8081` (e o `baseUrl` no Postman). |
| `Access denied for user 'root'@'localhost'` | Senha errada no `application.yml`. Teste a mesma senha no MySQL Workbench. |
| `Communications link failure` | MySQL não está rodando. Inicie o serviço (Serviços do Windows → MySQL80, ou XAMPP → Start MySQL). |
| `Public Key Retrieval is not allowed` | Já resolvido na URL com `allowPublicKeyRetrieval=true`. Confira se copiou a URL inteira. |
| Erros `cannot find symbol getNome()` | Lombok não ativado: habilite *Annotation Processing* no IntelliJ e instale o plugin Lombok. |
| JSON infinito / `StackOverflowError` / `LazyInitializationException` em pedidos | É serialização circular — por isso os endpoints de pedido usam `PedidoDTO`. Não retorne a entidade `Pedido` direto. |
| POST pedido retorna **404** | `clienteId` ou `produtoId` não existe. Rode os POST de cliente e produto antes. |
| DELETE cliente/produto retorna **409** | Ainda existe pedido ligado a ele. Exclua o pedido primeiro. |
| POST retorna **400** | Veja o campo `campos` na resposta: diz exatamente qual dado está inválido. |
| GET retorna `[]` depois de reiniciar | Normal no H2 (memória). Refaça os POSTs ou use MySQL. |
| `Unsupported class file major version` | Versão do Java da IDE diferente da do projeto. Use JDK 17+ em *Project Structure > SDK*. |
| Postman: `Could not send request` | A API não está rodando ou a URL está errada (`http://`, não `https://`). |
