# Plataforma — SaaS com autenticação e assinaturas

Plataforma base (boilerplate) de **SaaS com assinatura recorrente**, em Java + Spring Boot.
Inclui cadastro/login com **JWT**, catálogo de **planos** e **checkout de assinatura via Mercado Pago**
— com um **gateway simulado** que permite rodar o fluxo completo sem credenciais reais.

## Stack

- Java 21 + Spring Boot 3.5.3
- Spring Security (JWT) + BCrypt
- Spring Data JPA + PostgreSQL 16 + Flyway
- Mercado Pago (API de *preapproval* / assinaturas) com fallback simulado
- Docker / docker-compose
- Erros no padrão RFC 7807 (ProblemDetail)

App na porta **8081**; Postgres exposto na **5433** (db/user/senha = `plataforma`).

## Como rodar (Docker)

> Esta máquina não tem `docker compose` v2 nem `buildx`. Buildar a imagem com o builder
> clássico e subir com o compose standalone usando a imagem pronta.

```powershell
# 1. Garanta o Docker Desktop rodando, então builde a imagem da API
$env:DOCKER_BUILDKIT=0
docker build -t plataforma:1.0.0 .

# 2. Suba o banco + API (sem rebuildar — usa a imagem já criada)
docker-compose up -d --no-build

# Logs
docker logs -f plataforma-api
```

Health check: <http://localhost:8081/actuator/health>

## Fluxo de uso (cURL)

```bash
# 1) Cadastro -> retorna accessToken
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Luis","email":"luis@teste.com","password":"123456"}'

# 2) Login (alternativa ao cadastro)
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"luis@teste.com","password":"123456"}'

# 3) Listar planos (público)
curl http://localhost:8081/api/plans

# 4) Iniciar assinatura (precisa do token) -> retorna checkoutUrl
curl -X POST http://localhost:8081/api/subscriptions/checkout \
  -H "Authorization: Bearer SEU_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"planId":2}'

# 5) No modo simulado, abra o checkoutUrl no navegador para ativar a assinatura.
#    (ele aponta para /api/payments/simulate?ref=...)

# 6) Conferir assinatura atual
curl http://localhost:8081/api/subscriptions/me -H "Authorization: Bearer SEU_TOKEN"
```

## Endpoints

| Método | Rota                              | Acesso        | Descrição                              |
|--------|-----------------------------------|---------------|----------------------------------------|
| POST   | `/api/auth/register`              | público       | Cadastra usuário, devolve JWT          |
| POST   | `/api/auth/login`                 | público       | Autentica, devolve JWT                 |
| GET    | `/api/auth/me`                    | autenticado   | Dados do usuário logado                |
| GET    | `/api/plans`                      | público       | Lista planos ativos                    |
| GET    | `/api/plans/{id}`                 | público       | Detalhe de um plano                    |
| POST   | `/api/subscriptions/checkout`     | autenticado   | Inicia assinatura, devolve checkoutUrl |
| GET    | `/api/subscriptions`              | autenticado   | Histórico de assinaturas               |
| GET    | `/api/subscriptions/me`           | autenticado   | Assinatura atual                       |
| POST   | `/api/subscriptions/cancel`       | autenticado   | Cancela a assinatura                   |
| POST   | `/api/webhooks/mercadopago`       | público       | Webhook de notificações do MP          |
| GET    | `/api/payments/simulate`          | público       | Confirma pagamento (modo simulado)     |

## Mercado Pago (modo real)

Por padrão a aplicação roda em **modo simulado** (variável `MP_ACCESS_TOKEN` vazia).
Para usar o Mercado Pago de verdade:

1. Crie uma aplicação no [painel de desenvolvedores](https://www.mercadopago.com.br/developers).
2. Pegue o **Access Token** (de teste ou produção).
3. Defina no `.env`: `MP_ACCESS_TOKEN=APP_USR-...` e `APP_BASE_URL=https://sua-url-publica`.
4. Configure o webhook do MP apontando para `APP_BASE_URL/api/webhooks/mercadopago`.

No modo real, o `checkoutUrl` será o `init_point` do Mercado Pago e a assinatura
é ativada pelo webhook quando o pagamento é autorizado.

## Notas de build

- A imagem usa **JDK 21** (Spring Boot 3.5 não builda com JDK 25 local).
- Schema versionado via Flyway (`V1`, `V2`); `ddl-auto=validate`.
- Planos iniciais (Starter/Pro/Business) são semeados na migration `V1`.
