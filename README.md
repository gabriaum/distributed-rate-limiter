# Distributed Rate Limiter

Serviço Quarkus para controle de requisições por `X-API-Key`, usando Redis para manter o estado do rate limit entre múltiplas instâncias.

## Visão geral

- Cada `X-API-Key` identifica um cliente.
- O limite padrão é de `3` requisições por `60` segundos.
- O estado é persistido no Redis, com chave no formato `rate_limit:<X-API-Key>`.

## Endpoints

### `GET /api/resource`

Retorna o estado atual do rate limit em JSON.

Exemplo de resposta:

```json
{
  "userId": "cliente-01",
  "limit": 3,
  "remaining": 2
}
```

Se ainda não existir registro para a chave informada, o serviço responde `404`.

### `GET /api/resource/limited`

Valida se o cliente ainda pode fazer requisições.

- `200 OK` se a requisição for permitida.
- `429 Too Many Requests` se o limite tiver sido excedido.

## Configuração

Os principais parâmetros ficam em `src/main/resources/application.properties`:

- `quarkus.redis.hosts` - endereço do Redis.
- `rate_limiter.amount` - número máximo de requisições por janela.
- `rate_limiter.limit_duration` - duração da janela em segundos.

## Como executar localmente

1. Suba um Redis local na porta `6379`.
2. Ajuste `quarkus.redis.hosts` se necessário.
3. Execute a aplicação:

```powershell
./gradlew quarkusDev
```

## Usando Docker Compose

O arquivo `compose.yaml` sobe a API e um Redis na mesma rede.

```powershell
docker compose up --build
```

No container da API, o Redis é acessado por `redis://redis:6379`.

## Exemplos de uso

```powershell
curl -H "X-API-Key: cliente-01" http://localhost:8080/api/resource
curl -H "X-API-Key: cliente-01" http://localhost:8080/api/resource/limited
```

## Tecnologias

- Java 21
- Quarkus
- Redis
- Jackson


