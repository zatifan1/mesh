# mesh

Приложение для тестового задания (Java 11 + Spring Boot + PostgreSQL + Flyway + JWT + Swagger).

## Технологии

- Java 11
- Spring Boot 2.7.x
- Maven
- PostgreSQL 15
- Flyway
- Spring Security + JWT
- OpenAPI (Swagger UI)
- Docker / Docker Compose

## Быстрый старт для тестирования

1. Убедиться, что порты свободны:

```bash
lsof -nP -iTCP:8080 -sTCP:LISTEN
lsof -nP -iTCP:5433 -sTCP:LISTEN
```

2. Запустить приложение и БД:

```bash
docker compose up -d --build
```

3. Проверить, что контейнеры поднялись:

```bash
docker compose ps
```

4. Открыть Swagger:

- [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- [http://localhost:8080/api-docs](http://localhost:8080/api-docs)

5. Остановить стенд после проверки:

```bash
docker compose down
```

Если нужен полностью чистый прогон с нуля (новая БД и повторное применение миграций), используйте:

```bash
docker compose down -v
docker compose up -d --build
```

## Тестовые данные (Flyway seed)

- Пользователь 1:
  - `id`: `1001`
  - `name`: `Zakir Kuchukov`
  - `email`: `zakir.kuchukov@example.com`
  - `phone`: `79207865432`
  - `password`: `password01`
- Пользователь 2:
  - `id`: `1002`
  - `name`: `Ivan Petrov`
  - `email`: `ivan.petrov@example.com`
  - `phone`: `79201112233`
  - `password`: `password02`

## Сборка (без тестов)

```bash
mvn -DskipTests clean verify
```

## Тестовые запросы

### 1) Проверка health

```bash
curl -i http://localhost:8080/api/v1/health
```

### 2) Получение JWT (email + password)

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/token \
  -H "Content-Type: application/json" \
  -d '{"email":"zakir.kuchukov@example.com","password":"password01"}'
```

### 3) Получение JWT (phone + password)

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/token \
  -H "Content-Type: application/json" \
  -d '{"phone":"+79207865432","password":"password01"}'
```

Далее для защищенных методов подставьте токен:

```bash
TOKEN="<JWT_TOKEN>"
```

### 4) Поиск пользователей (публичный endpoint)

```bash
curl -s "http://localhost:8080/api/v1/users/search?page=0&size=10&name=Zakir"
```

Примечание: фильтр `name` сейчас регистрозависимый (`Zakir`, а не `zak`).

Проверка поиска по seed-телефону:

```bash
curl -s "http://localhost:8080/api/v1/users/search?page=0&size=10&phone=%2B79207865432"
```

### 5) Список email текущего пользователя

```bash
curl -s http://localhost:8080/api/v1/users/me/emails \
  -H "Authorization: Bearer $TOKEN"
```

### 6) Добавить email

```bash
TS=$(date +%s)
curl -s -X POST http://localhost:8080/api/v1/users/me/emails \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"value\":\"zakir.extra.${TS}@example.com\"}"
```

### 7) Список телефонов текущего пользователя

```bash
curl -s http://localhost:8080/api/v1/users/me/phones \
  -H "Authorization: Bearer $TOKEN"
```

### 8) Добавить телефон

```bash
SFX=$(date +%M%S)
curl -s -X POST http://localhost:8080/api/v1/users/me/phones \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"value\":\"+7920555${SFX}\"}"
```

### 9) Перевод денег от пользователя 1001 к 1002

```bash
curl -s -X POST http://localhost:8080/api/v1/transfers \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"toUserId":1002,"value":100.00}'
```
