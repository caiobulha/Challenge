#Arquivo de Utilizacao de IA

Pedi para o ChatGPT analisar o arquivo .MD do desafio tecnico e gerar um prompt solicitando a criacao de um roadmap nao-tecnico do que deve ser feito, segue o prompt gerado pelo chat gpt:

##Prompt gerado pelo chat gpt:
<!-- #region Prompt gerado -->

    Preciso que você monte um roadmap completo de implementação para um desafio técnico de sistema financeiro.

    Quero um roadmap pragmático, organizado por fases, priorizando ordem correta de construção, dependências entre etapas e foco em entrega incremental.

    O roadmap NÃO deve focar em código detalhado nem implementação específica de classes.
    O objetivo é planejamento arquitetural e execução do projeto.

    Quero que o roadmap considere:

    * Backend API
    * Frontend SPA
    * Banco relacional
    * Dockerização
    * Sistema de cálculo financeiro
    * Histórico/relatórios
    * Documentação
    * Organização de arquitetura
    * Integridade financeira
    * Critérios técnicos normalmente avaliados em processos seletivos senior/pleno

    Quero que o roadmap explique:

    * o que deve ser feito primeiro
    * o que depende de outra etapa
    * o que pode ser simplificado
    * o que é essencial
    * o que é diferencial
    * o que provavelmente seria overengineering para esse contexto

    Também quero estimativa de complexidade por etapa:

    * baixa
    * média
    * alta

    E estimativa de impacto na avaliação técnica:

    * baixo
    * médio
    * alto

    O roadmap deve considerar os seguintes requisitos do desafio:

    # Backend

    ## Infraestrutura

    * Criar docker-compose
    * Subir backend
    * Subir banco relacional
    * Possivelmente subir frontend
    * Setup simples com um comando

    ## API REST

    Criar endpoints para:

    * cadastrar recebíveis
    * calcular precificação
    * listar transações
    * consultar extratos
    * atualizar câmbio

    Usar:

    * GET
    * POST
    * PUT
    * status codes corretos
    * Swagger/OpenAPI

    ## Sistema de câmbio

    * armazenar taxa USD/BRL
    * consultar taxa atual
    * atualizar taxa manualmente
    * mockar integração externa se necessário

    ## Motor de precificação

    * calcular valor presente
    * aplicar taxa base
    * aplicar spread por risco
    * aplicar prazo
    * suportar tipos diferentes de recebível

    Exemplo:

    * duplicata → spread menor
    * cheque → spread maior

    O desafio explicitamente pede Strategy Pattern para desacoplar regras de cálculo.

    ## Conversão cambial

    * calcular valor
    * converter moeda ao final quando necessário

    ## Persistência

    Salvar:

    * recebíveis
    * liquidações
    * taxas de câmbio
    * histórico

    Banco preferencialmente relacional.

    ## Integridade financeira

    Garantir:

    * transações atômicas
    * evitar estado inconsistente
    * evitar race condition
    * uso correto de transactions

    ## Arquitetura em camadas

    Separar:

    * apresentação/API
    * negócio
    * persistência

    Exemplo:

    * controller
    * service/business
    * repository/data access

    ## Relatórios

    Criar endpoint de extrato:

    * filtro por período
    * filtro por cedente
    * filtro por moeda
    * paginação
    * foco em performance

    O desafio sugere:

    * query builder
    * SQL otimizado
    * evitar ORM puro para consultas pesadas

    # Frontend

    ## Tela operacional

    Formulário para:

    * valor
    * vencimento
    * tipo do recebível
    * moeda

    Mostrar:

    * cálculo em tempo real
    * valor líquido simulado

    ## Grid de transações

    * histórico
    * paginação server-side
    * filtros

    ## Arquitetura frontend

    Separar:

    * UI
    * estado
    * chamadas API
    * lógica

    # Tratamento de erros

    Cobrir:

    * erro inesperado
    * validação
    * falha de banco
    * falha de cálculo
    * entrada inválida

    # O que provavelmente será avaliado

    ## Backend

    * arquitetura
    * modelagem
    * clareza
    * separação de responsabilidades
    * transações
    * concorrência
    * REST bem feito

    ## Frontend

    * organização
    * UX mínima
    * componentização
    * gerenciamento de estado

    ## DevOps

    * docker
    * setup simples
    * variáveis de ambiente

    ## Engenharia

    * commits Git organizados
    * código legível
    * documentação
    * decisões técnicas coerentes

    # Arquivos importantes esperados

    * README
    * docker-compose
    * Swagger/OpenAPI
    * .env.example
    * AI_USAGE.md

    Quero que o roadmap seja extremamente prático.

    Evite:

    * teoria excessiva
    * explicações acadêmicas
    * overengineering

    Foque em:

    * sequência ideal de implementação
    * tomada de decisão
    * prioridade
    * risco técnico
    * entregabilidade em 1 semana
    * visão de alguém construindo isso sozinho

    Também quero uma seção final com:

    * “mínimo viável para passar bem”
    * “diferenciais que impressionam”
    * “coisas que provavelmente não valem o tempo”
<!-- #endregion -->

##Validacao do Roadmap (gerado pelo Claude)

Apos comparar o roadmap com o arquivo do desafio tecnico manualmente, solicitei a revisao de outra IA (Claude) para validar se o roadmap estava de acordo com o desafio, e sim, estava!

##Roadmap versao final
Apos validar duas vezes a veracidade do roadmap, eu enviei o prompt gerado pelo Chat GPT para o Claude, com o intuito de gerar o roadmap.
<!-- #region Roadmap -->
# Roadmap de Implementação — Desafio Técnico: Sistema Financeiro

> **Contexto:** Sistema de precificação de recebíveis com backend API, frontend SPA, banco relacional e Dockerização.

---

## Índice

- [Legenda](#legenda)
- [Fase 0 — Fundação](#fase-0--fundação-dia-1-manhã)
- [Fase 1 — Backend Core](#fase-1--backend-core-dia-1-tarde--dia-2)
- [Fase 2 — Integridade Financeira](#fase-2--integridade-financeira-dia-2-final--dia-3-manhã)
- [Fase 3 — Relatórios e Extratos](#fase-3--relatórios-e-extratos-dia-3)
- [Fase 4 — API Documentation](#fase-4--api-documentation-dia-3-tarde)
- [Fase 5 — Frontend SPA](#fase-5--frontend-spa-dia-4--dia-5)
- [Fase 6 — Polimento Final](#fase-6--polimento-final-dia-6)
- [Grafo de Dependências](#grafo-de-dependências)
- [Estimativas por Fase](#estimativas-por-fase)
- [O que Não Vale o Tempo](#o-que-provavelmente-não-vale-o-tempo-)
- [Mínimo Viável para Passar Bem](#mínimo-viável-para-passar-bem)
- [Diferenciais que Impressionam](#diferenciais-que-impressionam)
- [Armadilhas Comuns](#armadilhas-comuns-a-evitar)
- [Sequência de Dias](#sequência-de-dias-sugerida)

---

## Legenda

| Símbolo | Significado |
|---|---|
| 🔴 **Essencial** | Sem isso, o desafio falha |
| 🟡 **Diferencial** | Impressiona, mas não é bloqueante |
| ⚪ **Overengineering** | Provavelmente não vale o tempo |
| **Complexidade:** B / M / A | Baixa / Média / Alta |
| **Impacto:** B / M / A | Baixo / Médio / Alto na avaliação |

---

## Fase 0 — Fundação (Dia 1, manhã)

> **Objetivo:** Ter o projeto rodando com um comando antes de escrever qualquer regra de negócio.

### 0.1 — Estrutura de pastas e repositório Git 🔴

**Complexidade:** B | **Impacto:** M

- Criar o monorepo com pastas separadas `backend/` e `frontend/`
- Inicializar Git com `.gitignore` adequado
- Criar `README.md` inicial (esboço — preencher depois)
- Criar `.env.example` com todas as variáveis que o sistema vai precisar

> **Por que primeiro:** Commits limpos desde o início são avaliados. Um `git log` bonito conta pontos.  
> **Decisão:** Monorepo (um repositório, pastas separadas) é mais fácil de entregar e mostrar.

---

### 0.2 — docker-compose funcional 🔴

**Complexidade:** M | **Impacto:** A

- Subir: `db` (Postgres), `backend`, `frontend`
- Configurar volumes para persistência do banco
- Configurar `healthcheck` no Postgres para o backend esperar
- Expor portas corretas
- Garantir que `docker-compose up` sobe tudo sem intervenção manual

> **O que simplificar:** Não precisa de múltiplos ambientes (dev/prod). Um `docker-compose.yml` com variáveis via `.env` é suficiente.  
> **Diferencial:** `docker-compose up --build` funcionar na primeira tentativa numa máquina limpa.

---

### 0.3 — Schema inicial do banco 🔴

**Complexidade:** M | **Impacto:** A

- Criar as tabelas: `receivables`, `exchange_rates`, `transactions`
- Executar via script SQL no entrypoint do Docker (Flyway/Liquibase é overengineering aqui)
- Usar `DECIMAL(15,4)` para valores monetários — **nunca `FLOAT`**
- Usar `created_at`, `updated_at` em todas as tabelas

> **Decisão crítica:** Evitar `FLOAT` para dinheiro é um teste clássico de sênior. Use `NUMERIC`/`DECIMAL`.

**Modelo mínimo de tabelas:**

```
receivables     → id, type (DUPLICATA|CHEQUE|...), face_value, currency,
                  due_date, assignor, status, created_at

exchange_rates  → id, from_currency, to_currency, rate, recorded_at

transactions    → id, receivable_id (FK), present_value, base_rate, spread,
                  exchange_rate_used, net_value_brl, calculated_at
```

---

## Fase 1 — Backend Core (Dia 1 tarde + Dia 2)

> **Objetivo:** API funcional com os endpoints principais, sem frontend ainda.

### 1.1 — Setup da aplicação backend 🔴

**Complexidade:** B | **Impacto:** M

- Escolher stack (Node/Express, Java/Spring, Python/FastAPI — qualquer um que você domine)
- Configurar conexão com banco via variáveis de ambiente
- Estrutura de pastas em camadas:

```
src/
  controllers/   ← recebe HTTP, valida entrada, chama service
  services/      ← lógica de negócio
  repositories/  ← acesso ao banco
  models/        ← tipos/entidades
  routes/        ← mapeamento de rotas
```

> **Regra de ouro:** Controller → Service → Repository. Nunca misturar SQL no controller.

---

### 1.2 — CRUD de recebíveis 🔴

**Complexidade:** B | **Impacto:** M | **Depende de:** 0.3, 1.1

- `POST /receivables` — cadastrar recebível
- `GET /receivables` — listar com paginação básica
- `GET /receivables/:id` — consultar um
- Validação de entrada no controller (tipo, valor positivo, data futura)
- Status codes corretos: `201`, `200`, `400`, `404`, `422`

---

### 1.3 — Sistema de câmbio 🔴

**Complexidade:** B | **Impacto:** M | **Depende de:** 1.1, 0.3

- `GET /exchange-rates/current` — taxa atual USD/BRL
- `PUT /exchange-rates` — atualizar taxa manualmente
- Salvar histórico de taxas (não apenas a atual)
- Seed inicial com uma taxa padrão para o sistema não iniciar quebrado

> **O que simplificar:** Mock de integração externa é explicitamente aceito pelo desafio. Não implemente integração real com API de câmbio — é overengineering aqui.

---

### 1.4 — Motor de precificação com Strategy Pattern 🔴

**Complexidade:** A | **Impacto:** A | **Depende de:** 1.1

Este é **o coração do desafio** e o avaliador vai olhar com atenção.

- Implementar Strategy desacoplado por tipo de recebível
- Cada tipo (DUPLICATA, CHEQUE, etc.) tem sua própria estratégia de spread
- O motor recebe: `valor_face`, `prazo_em_dias`, `taxa_base`, `spread`, `tipo`
- O motor devolve: `valor_presente`

**Fórmula de valor presente:**
```
VP = VF / (1 + (taxa_base + spread) × prazo / 360)
```

- Spreads diferenciados por tipo — ex: duplicata 2%, cheque 4%
- Conversão cambial aplicada **após** o cálculo em moeda original

> **Diferencial:** Testes unitários **apenas** no motor de precificação (isolar e testar a lógica pura).  
> **O que NÃO fazer:** Não coloque lógica de cálculo no controller ou no repository.

---

### 1.5 — Endpoint de precificação e persistência da transação 🔴

**Complexidade:** M | **Impacto:** A | **Depende de:** 1.2, 1.3, 1.4

- `POST /receivables/:id/price` — calcula e persiste a precificação
- Salvar na tabela `transactions` com **snapshot completo**: taxa, spread, prazo, câmbio usados
- Usar transaction de banco — ou salva tudo ou não salva nada

> **Por que snapshot:** O câmbio muda. Se você só salvar o ID da taxa, o histórico fica inconsistente ao recalcular.

---

## Fase 2 — Integridade Financeira (Dia 2 final + Dia 3 manhã)

> **Objetivo:** Garantir que o sistema não produz estado inconsistente sob carga ou erros.

### 2.1 — Transações atômicas no banco 🔴

**Complexidade:** M | **Impacto:** A | **Depende de:** 1.5

- Envolver em `BEGIN` / `COMMIT` / `ROLLBACK` todas as operações que tocam múltiplas tabelas
- Cenário crítico: calcular precificação → salvar transação → atualizar status do recebível (tudo ou nada)

> **O que avaliam:** Se você faz `INSERT` em duas tabelas sem transaction, um sênior vai riscar esse ponto.

---

### 2.2 — Controle de concorrência básico 🔴

**Complexidade:** M | **Impacto:** M | **Depende de:** 2.1

- Evitar que dois requests simultâneos calculem o mesmo recebível duas vezes
- Solução simples: `SELECT ... FOR UPDATE` no recebível antes de calcular (pessimistic lock)
- Alternativa: campo `status` com transição `PENDING → PROCESSING → PRICED` e constraint de unicidade

> **O que simplificar:** Não implemente Redis, filas ou distributed locks. O `FOR UPDATE` resolve e mostra conhecimento.

---

### 2.3 — Tratamento de erros estruturado 🔴

**Complexidade:** B | **Impacto:** M | **Depende de:** 1.1

- Middleware/handler global de erros
- Erros devem retornar JSON com estrutura consistente:

```json
{
  "error": "VALIDATION_ERROR",
  "message": "campo X inválido",
  "statusCode": 422
}
```

- Nunca expor stack trace na resposta de produção
- Logar erros internos no servidor

---

## Fase 3 — Relatórios e Extratos (Dia 3)

> **Objetivo:** Endpoint de extrato com filtros, paginação e performance.

### 3.1 — Endpoint de extrato 🔴

**Complexidade:** M | **Impacto:** A | **Depende de:** 1.5

`GET /statements` com query params:

| Parâmetro | Tipo |
|---|---|
| `start_date` | date |
| `end_date` | date |
| `assignor` | string |
| `currency` | string |
| `page` | integer |
| `page_size` | integer |

- Retornar lista de transações com dados do recebível associado (JOIN)
- Retornar metadados de paginação: `total`, `page`, `total_pages`

---

### 3.2 — Query otimizada (sem ORM puro) 🟡

**Complexidade:** M | **Impacto:** A | **Depende de:** 3.1

O desafio **explicitamente** sugere query builder ou SQL otimizado.

- Evitar N+1: um único `SELECT` com `JOIN`, não buscar recebível separado para cada transação
- Criar índice em `calculated_at`, `assignor`, `currency`
- Filtros em colunas sem índice = full table scan

> **O que simplificar:** Não precisa de cache, Redis ou materialized views. SQL bem escrito é suficiente.

---

## Fase 4 — API Documentation (Dia 3 tarde)

### 4.1 — Swagger / OpenAPI 🔴

**Complexidade:** B | **Impacto:** M | **Depende de:** Fases 1–3

- Documentar todos os endpoints com request/response de exemplo
- A maioria dos frameworks gera Swagger automaticamente via anotação/decorador
- **Mínimo aceitável:** Swagger UI acessível em `/docs` ou `/swagger`

> **Diferencial:** Exemplos de request com dados reais do domínio — não `"string"`, mas `"DUPLICATA"`.

---

## Fase 5 — Frontend SPA (Dia 4 + Dia 5)

> **Objetivo:** Interface funcional que consome a API. Não precisa ser bonita — precisa funcionar e estar organizada.

### 5.1 — Setup frontend 🔴

**Complexidade:** B | **Impacto:** B

- React + Vite (ou Vue, mas React é mais esperado)
- Axios ou fetch para chamadas API
- Variável de ambiente `VITE_API_URL` para apontar pro backend

```
src/
  components/    ← UI pura, sem lógica de negócio
  pages/         ← composição de componentes por rota
  services/      ← chamadas à API (isolar aqui)
  hooks/         ← estado e lógica reutilizável
  store/         ← estado global (se necessário)
```

---

### 5.2 — Formulário de cadastro e simulação 🔴

**Complexidade:** M | **Impacto:** M

- Campos: valor, vencimento, tipo do recebível, moeda
- Ao submeter: `POST /receivables` → `POST /receivables/:id/price`
- Mostrar resultado: valor presente, spread aplicado, valor líquido em BRL
- Mostrar loading state durante as chamadas

> **O que simplificar:** Não precisa de cálculo em tempo real no frontend. Cálculo local seria duplicação de regra de negócio.

---

### 5.3 — Grid de transações 🔴

**Complexidade:** M | **Impacto:** M

- Listar transações via `GET /statements`
- Paginação server-side (botões anterior/próximo, passar `page` e `page_size`)
- Filtros: período, cedente, moeda

> **O que simplificar:** Não precisa de AG Grid ou similar. Uma tabela HTML estilizada com CSS básico resolve.

---

### 5.4 — Tratamento de erros no frontend 🔴

**Complexidade:** B | **Impacto:** M

- Exibir mensagem amigável quando API retorna erro
- Validação de campos obrigatórios antes de submeter
- Não deixar o usuário olhando para tela em branco sem feedback

---

### 5.5 — Atualização de câmbio na UI 🟡

**Complexidade:** B | **Impacto:** B

- Campo simples para chamar `PUT /exchange-rates`
- Mostrar taxa atual na tela

> É diferencial, não essencial. Avaliador entende que a UI é secundária nesse desafio.

---

## Fase 6 — Polimento Final (Dia 6)

### 6.1 — README completo 🔴

**Complexidade:** B | **Impacto:** A

Seções obrigatórias:

- Como rodar (`docker-compose up --build`)
- Variáveis de ambiente (referenciar `.env.example`)
- Decisões técnicas e por quê
- Arquitetura em alto nível (pode ser texto, não precisa de diagrama)
- Endpoints disponíveis (pode referenciar o Swagger)

> **Dica:** Escreva o README como se fosse para um dev que nunca viu o projeto. Se ele não conseguir subir em 5 minutos, o README falhou.

---

### 6.2 — AI_USAGE.md 🔴

**Complexidade:** B | **Impacto:** M

- Documentar onde e como IA foi usada
- Ser honesto: boilerplate, revisão, geração de SQL, etc.
- Mostra maturidade profissional — não esconder, mas contextualizar

---

### 6.3 — Revisão de commits 🟡

**Complexidade:** B | **Impacto:** M

- Commits atômicos com mensagens descritivas
- Prefixos Conventional Commits: `feat:`, `fix:`, `chore:`
- Não fazer um commit gigante no final

---

### 6.4 — Testes unitários no motor de precificação 🟡

**Complexidade:** B | **Impacto:** A

- Testar casos: DUPLICATA vs CHEQUE, prazo curto vs longo, câmbio aplicado
- 5–10 casos bem escolhidos valem mais que 50 testes de controller
- Não precisa de 100% de coverage

---

### 6.5 — Health check endpoint 🟡

**Complexidade:** B | **Impacto:** B

- `GET /health` retornando `{ "status": "ok" }` com status do banco
- Útil pro `healthcheck` do docker-compose

---

## Grafo de Dependências

```
0.1 (Git/estrutura)
  └─► 0.2 (Docker)
        └─► 0.3 (Schema DB)
              └─► 1.1 (Setup backend)
                    ├─► 1.2 (CRUD recebíveis)
                    ├─► 1.3 (Câmbio)
                    └─► 1.4 (Motor precificação)  ← Strategy Pattern
                          └─► 1.5 (Endpoint precificação + persistência)
                                ├─► 2.1 (Transações atômicas)
                                │     └─► 2.2 (Concorrência)
                                └─► 3.1 (Extrato)
                                      └─► 3.2 (Query otimizada)

1.1 ──► 2.3 (Tratamento de erros)  ← pode ser feito em paralelo

3.1 + 1.5 ──► 4.1 (Swagger)

4.1 ──► 5.x (Frontend consome API estável)

Tudo ──► 6.x (Polimento)
```

---

## Estimativas por Fase

| Fase | O que é | Complexidade | Impacto | Tempo estimado |
|---|---|:---:|:---:|---|
| 0.1 | Estrutura e Git | B | M | 30 min |
| 0.2 | docker-compose | M | A | 2h |
| 0.3 | Schema do banco | M | A | 1h |
| 1.1 | Setup backend | B | M | 1h |
| 1.2 | CRUD recebíveis | B | M | 2h |
| 1.3 | Sistema câmbio | B | M | 1h |
| 1.4 | Motor precificação (Strategy) | A | A | 3h |
| 1.5 | Endpoint precificação + persistência | M | A | 2h |
| 2.1 | Transações atômicas | M | A | 1h |
| 2.2 | Controle concorrência | M | M | 1h |
| 2.3 | Tratamento de erros | B | M | 1h |
| 3.1 | Endpoint extrato | M | A | 2h |
| 3.2 | Query otimizada | M | A | 1h |
| 4.1 | Swagger/OpenAPI | B | M | 1h |
| 5.1 | Setup frontend | B | B | 1h |
| 5.2 | Formulário + simulação | M | M | 3h |
| 5.3 | Grid de transações | M | M | 2h |
| 5.4 | Erros no frontend | B | M | 1h |
| 5.5 | UI câmbio | B | B | 30 min |
| 6.1 | README | B | A | 1h |
| 6.2 | AI_USAGE.md | B | M | 20 min |
| 6.3 | Commits organizados | B | M | contínuo |
| 6.4 | Testes unitários | B | A | 2h |
| 6.5 | Health check | B | B | 20 min |

**Total estimado: ~33h de trabalho efetivo** (1 semana normal com folga para imprevistos)

---

## O que Provavelmente Não Vale o Tempo ⚪

| Item | Por quê overengineering |
|---|---|
| Integração real com API de câmbio externa | O desafio aceita mock. Integração real adiciona auth, rate limiting, fallback — 2h por 0 pontos extras |
| Cache com Redis | Aumenta a infraestrutura sem ganho real para o volume de dados do desafio |
| Filas (RabbitMQ, Kafka) | Nenhum requisito de processamento assíncrono foi pedido |
| Event sourcing / CQRS | Padrões válidos em larga escala, mas aqui sinaliza que você não sabe priorizar |
| Autenticação JWT/OAuth | Não foi pedido. Implementar cria complexidade e bugs sem requisito |
| Múltiplos ambientes Docker | Um `.env` com defaults razoáveis resolve |
| 100% de cobertura de testes | Testar o motor de cálculo é o que importa — o resto é diminishing returns |
| Diagrama ER gerado automaticamente | README bem escrito bate qualquer diagrama vazio |
| WebSockets para cálculo em tempo real | Chamada API no submit resolve com menos complexidade |
| Migrations versionadas (Flyway/Liquibase) | Script SQL no init do Postgres é suficiente para o contexto |

---

## Mínimo Viável para Passar Bem

Se o tempo acabar, garanta isso nessa ordem de prioridade:

1. ✅ `docker-compose up --build` funciona sem intervenção manual
2. ✅ Motor de precificação com Strategy Pattern implementado e funcionando
3. ✅ `POST /receivables` + `POST /receivables/:id/price` persistem com transaction atômica
4. ✅ `GET /statements` com filtro de período e paginação
5. ✅ Swagger acessível com todos os endpoints documentados
6. ✅ README com instruções claras de como rodar
7. ✅ `.env.example` com todas as variáveis
8. ✅ Arquitetura em camadas visível na estrutura de pastas
9. ✅ `DECIMAL`/`NUMERIC` para dinheiro — nunca `FLOAT`
10. ✅ Status codes HTTP corretos (não retornar 200 pra tudo)

---

## Diferenciais que Impressionam

- **Strategy Pattern implementado de forma limpa** — não apenas comentado no README, mas refletido no código com classes/funções desacopladas por tipo de recebível
- **Snapshot dos parâmetros de cálculo na transação** — salvar a taxa e o spread usados, não apenas a referência. Mostra entendimento de integridade histórica
- **Testes unitários no motor de precificação** — 5–10 casos bem escolhidos valem mais que 50 testes de controller
- **`SELECT ... FOR UPDATE` para evitar race condition** — mostra conhecimento de banco além do básico
- **Commits atômicos com mensagens semânticas** — `feat: add pricing engine with strategy pattern` diz mais que `update`
- **Índices nas colunas de filtro do extrato** — `CREATE INDEX` em `calculated_at`, `currency`, `assignor`
- **`DECIMAL(15,4)` para valores monetários em vez de `FLOAT`** — clássico diferencial de sênior
- **Decisões técnicas documentadas no README** — "Escolhi X em vez de Y porque Z" mostra maturidade
- **AI_USAGE.md honesto e bem escrito** — transparência conta pontos
- **Frontend com `services/` isolado das páginas** — mostra que sabe organizar React

---

## Armadilhas Comuns a Evitar

| Armadilha | Consequência | Como evitar |
|---|---|---|
| Lógica de cálculo no controller | Arquitetura reprovada | Controller chama service, nunca calcula |
| `FLOAT` para valores monetários | Erro de precisão silencioso | `DECIMAL(15,4)` ou `NUMERIC` |
| Sem transaction ao persistir cálculo | Estado inconsistente | `BEGIN`/`COMMIT` obrigatório |
| Câmbio calculado antes do VP | Resultado financeiro errado | Converter moeda **após** calcular VP em moeda original |
| ORM gerando N+1 no extrato | Performance ruim, avaliador nota | JOIN explícito no SQL |
| Docker que não sobe sem intervenção | Primeira impressão destruída | `healthcheck` no Postgres + `depends_on` com condition |
| README vazio ou genérico | Desclassificação imediata | Escrever no último dia com calma |
| Commitar `.env` com secrets | Falha de segurança básica | `.gitignore` inclui `.env`; apenas `.env.example` vai pro repo |

---

## Sequência de Dias Sugerida

| Dia | Foco | Entrega ao final do dia |
|---|---|---|
| Dia 1 | Fases 0 + Fase 1 até 1.3 | Docker funcionando, banco com schema, CRUD de recebíveis, câmbio |
| Dia 2 | Fase 1 completa (1.4 + 1.5) + Fase 2 | Motor de precificação com Strategy, persistência atômica, integridade |
| Dia 3 | Fase 3 + Fase 4 | Extrato com filtros e paginação, Swagger completo |
| Dia 4 | Fase 5 início | Frontend setup, formulário de cadastro funcional |
| Dia 5 | Fase 5 conclusão | Grid de transações, tratamento de erros no frontend |
| Dia 6 | Fase 6 | README, testes, polimento, revisão final |
| Dia 7 | Buffer | Correções, testes manuais end-to-end, entrega |
<!-- #endregion -->

##Implementei os seguintes steps do roadmap com ajuda de IA:

### 1.1 — Setup da aplicação backend 🔴

### 1.2 — CRUD de recebíveis 🔴

##Validei manualmente, revisando e alterando o codigo, e realziei testes manuais na aplicacao. Pedi para a IA gerar e contextualziar diversos cenarios de testes com o cURL e o resultado esperado (tanto o que deve aparecer no banco quanto a resposta que deve ser retornada pela API).

##Apos realizar manualmente todos os testes criados anteriormente, notei alguns comportamentos inesperados e os corrigi

### 1.3 — Sistema de câmbio 🔴

##Pedi novamente para a IA criar cenarios de testes com contextos para eu validar manualmente. Em um dos testes (listagem de exchange rate) percebi que uma rota utilizava query parameters obrigatorios, o que NA MINHA VISAO nao faz muito sentido. A solucao que implementei foi: se nao for enviado nenhum query parameter, retorna as taxas mais recentes da tabela para cada par de moeda (ex: retorna USD -> BRL mais recente, EUR -> BRL mais recente, etc...)

##Quando o roadmap foi criado, foi utilizado taxas aleatorias diferentes das do arquivo, por mais que seja apenas um exemplo, preferi alterar as taxas que o roadmap sugeriu para ficar iguais a do arquivo de desafio:
Variações de Risco (Exemplo):*
        * Duplicata Mercantil: Spread de 1.5% a.m.
        * Cheque Pré-datado: Spread de 2.5% a.m.

### 1.4 — Motor de precificação com Strategy Pattern 🔴

### 1.5 — Endpoint de precificação e persistência da transação 🔴

##Novamente, depois de implementar o 1.4 e 1.5, pedi para a IA gerar diversos testes e validacoes. Acabei encontrando algumas coisas que passaram despercebidas na hora do desenvolvimento e as corrigi. (por exemplo: um dos DTOs estava validando se a moeda era BRL ou USD na criacao de um receivable, qualquer coisa fora disso dava erro, foi uma alteracao bem simples, porem se eu nao tivesse testado diversos cenarios, isso poderia ter passado despercebido)