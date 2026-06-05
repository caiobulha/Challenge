# Sistema de Precificação de Recebíveis

API REST + SPA para cadastro e precificação de recebíveis (DUPLICATA e CHEQUE) com suporte a múltiplas moedas.

---

## Como rodar

**Pré-requisito:** Docker instalado (Compose já vem incluído).

```bash
# Clone o repositório
git clone https://github.com/caiobulha/SRM-Desafio.git
cd SRM-Desafio

# Suba todos os serviços (banco, backend e frontend)
docker-compose up --build
```

| Serviço  | URL                          |
|----------|------------------------------|
| Frontend | http://localhost:5173        |
| Backend  | http://localhost:8080        |
| Swagger  | http://localhost:8080/swagger |

Para parar:
```bash
docker-compose down
```

Para parar e apagar os dados do banco:
```bash
docker-compose down -v
```

---

## Variáveis de ambiente

Crie um arquivo `.env` na raiz do projeto (onde está o `docker-compose.yml`) caso queira sobrescrever os valores padrão:

```env
DB_NAME=receivables
DB_USER=postgres
DB_PASSWORD=postgres
BACKEND_PORT=8080
FRONTEND_PORT=5173
```

> Os valores acima já são os padrões — o sistema funciona sem `.env`.

Para desenvolvimento local do frontend sem Docker, configure `frontend/.env` (veja `frontend/.env.example`):

```env
VITE_API_URL=http://localhost:8080
```

---

## Arquitetura

```
┌─────────────┐     HTTP      ┌──────────────────┐     JDBC     ┌──────────────┐
│   Frontend  │ ───────────▶ │     Backend      │ ──────────▶ │  PostgreSQL  │
│  React/Vite │              │  Spring Boot 4.x │              │  (porta 5432)│
│ (porta 5173)│              │  (porta 8080)    │              └──────────────┘
└─────────────┘               └──────────────────┘
```

**Backend — pacotes principais:**

```
controller/   ← recebe as requisições HTTP, delega para o service
service/      ← orquestra a lógica de negócio
repository/   ← acesso ao banco via Spring Data JPA
pricing/      ← motor de precificação (Strategy Pattern)
dto/          ← objetos de entrada (request) e saída (response)
config/       ← CORS, OpenAPI
exception/    ← tratamento global de erros
```

**Frontend — estrutura de pastas:**

```
pages/      ← uma página por rota (Recebíveis, Extrato, Câmbio)
services/   ← todas as chamadas à API isoladas aqui
components/ ← componentes reutilizáveis (a crescer)
hooks/      ← lógica de estado reutilizável (a crescer)
```

---

## Decisões técnicas

### Fórmula de precificação (juros compostos, taxa a.m.)
```
VP = VF / (1 + Taxa Base + Spread)^(prazo_em_meses)
```
- `Taxa Base`: configurada via `application.properties` (`pricing.base-rate=0.0100` = 1% a.m.)
- `Spread`: varia por tipo — DUPLICATA 1,5% a.m., CHEQUE 2,5% a.m.
- `prazo_em_meses`: `termInDays / 30`
- `Math.pow` é usado no lugar de `BigDecimal.pow()` pois o expoente pode ser fracionário

### Strategy Pattern no motor de precificação
Cada tipo de recebível tem sua própria classe de estratégia (`DuplicataPricingStrategy`, `ChequePricingStrategy`) implementando `PricingStrategy`. O `PricingEngine` recebe a lista de estratégias via injeção de dependência e constrói um `Map<ReceivableType, PricingStrategy>` — adicionar um novo tipo não exige tocar no engine.

### SQL nativo no repositório de transações
O `TransactionRepository.findAllWithFilters` usa `nativeQuery = true` com SQL PostgreSQL puro, evitando o overhead do parser JPQL e do mapeamento ORM para queries de leitura. O padrão `CAST(:param AS TYPE) IS NULL OR coluna = CAST(:param AS TYPE)` resolve a ambiguidade de tipo quando o parâmetro é `null` — sem o CAST o driver JDBC não consegue inferir o tipo e o PostgreSQL lança erro. Como a query nativa não suporta `JOIN FETCH`, `@BatchSize(size = 25)` na relação `Transaction.receivable` evita N+1 carregando os recebíveis em lotes de 25 com `IN (...)`.

### Snapshot de transações
A tabela `transactions` armazena todos os parâmetros usados no cálculo no momento em que ele ocorreu (`base_rate`, `spread`, `exchange_rate_used`). Isso garante que o histórico seja imutável: mesmo que a taxa Selic ou o câmbio mudem, os registros antigos continuam corretos.

### Taxas de câmbio append-only
Nunca atualizamos um registro de câmbio — sempre inserimos um novo. O endpoint `GET /exchange-rates/current` retorna a taxa mais recente por par usando `DISTINCT ON` do PostgreSQL. Isso preserva o histórico completo de variação cambial.

### Controle de concorrência (SELECT FOR UPDATE)
O endpoint `POST /receivables/{id}/price` usa lock pessimista (`@Lock(PESSIMISTIC_WRITE)`) para evitar que dois requests simultâneos precifiquem o mesmo recebível. O segundo request lê o status `PRICED` e retorna `409 Conflict`.

### `@Transactional(readOnly = true)` nas consultas
Desabilita o dirty checking do JPA nas queries de leitura, reduzindo overhead. O dirty checking verifica a cada flush se algum objeto gerenciado foi alterado — desnecessário para consultas puras.

### JPQL com `CAST` para parâmetros nullable
O PostgreSQL não consegue inferir o tipo de um parâmetro `null` em queries JPQL. A solução é usar `CAST(:param AS Type)` explicitamente, o que permite escrever `IS NULL OR coluna = :param` sem erros de tipo no driver.

### `BigDecimal` para todos os valores financeiros
`float` e `double` têm erro de representação binária (ex: `0.1 + 0.2 ≠ 0.3`). `BigDecimal` garante precisão decimal exata, obrigatória em sistemas financeiros. Escala usada: 10 casas para taxas, 4 casas para valores monetários.

---

## Endpoints

A documentação completa com exemplos de request/response está no Swagger:

**http://localhost:8080/swagger**

Resumo:

| Método | Endpoint                      | Descrição                                      |
|--------|-------------------------------|------------------------------------------------|
| POST   | `/receivables`                | Cadastrar recebível                            |
| GET    | `/receivables`                | Listar recebíveis (paginado)                   |
| GET    | `/receivables/{id}`           | Buscar recebível por ID                        |
| POST   | `/receivables/{id}/price`     | Precificar recebível                           |
| GET    | `/exchange-rates/current`     | Taxas de câmbio mais recentes                  |
| PUT    | `/exchange-rates`             | Registrar nova taxa de câmbio                  |
| GET    | `/statements`                 | Extrato de transações (filtros + paginação)    |

---

## Banco de dados

O schema é criado automaticamente pelo arquivo `db/init.sql` na primeira inicialização do container. Também inclui um seed com a taxa USD→BRL inicial (`5.70`).

Tabelas:

| Tabela           | Descrição                                                  |
|------------------|------------------------------------------------------------|
| `receivables`    | Recebíveis cadastrados (PENDING ou PRICED)                 |
| `transactions`   | Snapshot imutável de cada precificação                     |
| `exchange_rates` | Histórico append-only de taxas de câmbio                   |
