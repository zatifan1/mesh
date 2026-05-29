# План и статус реализации

## Что уже реализовано

- Создан проект `mesh` на `Java 11 + Spring Boot + Maven`.
- Подготовлена структура слоев: `api`, `service`, `dao`.
- Добавлены JPA-сущности: `User`, `Account`, `EmailData`, `PhoneData`.
- Добавлены DAO-интерфейсы для сущностей.
- Реализованы API-контроллеры:
  - `GET /api/v1/health`
  - `POST /api/v1/auth/token`
  - `GET /api/v1/users/search`
  - `POST /api/v1/transfers`
  - CRUD по контактам `email/phone` в `GET/POST/PUT/DELETE /api/v1/users/me/...`
- Настроена БД-конфигурация через переменные окружения (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_SCHEMA`, `DB_USER`, `DB_PASSWORD`).
- Реализованы Flyway-миграции:
  - `V1__create_core_tables.sql` (схема, таблицы, ограничения, индексы)
  - `V2__seed_initial_users.sql` (начальные пользователи, аккаунты, email и phone)
  - `V3__add_identity_for_contact_ids.sql` (автогенерация id для email/phone)
- Реализован базовый CRUD для `email/phone`:
  - проверка уникальности контактов;
  - проверка прав владельца через JWT claim `USER_ID`;
  - запрет удаления последнего `email`/`phone`.
- Реализована JWT-аутентификация:
  - endpoint `POST /api/v1/auth/token` (по `email+password` или `phone+password`);
  - доступ к защищенным endpoint через `Authorization: Bearer <token>`.
- Реализованы утилиты нормализации:
  - `EmailUtils` (trim/lowercase/валидация формата);
  - `PhoneUtils` (форматы `+7` или `8` с нормализацией в `7XXXXXXXXXX`).
- Реализована логика денежных переводов:
  - перевод между пользователями через `POST /api/v1/transfers`;
  - валидации суммы и запрет перевода самому себе;
  - транзакционность + `PESSIMISTIC_WRITE` блокировки счетов.
- Реализовано периодическое начисление баланса:
  - каждые 30 секунд +10%;
  - ограничение сверху: не более 207% от `initial_balance`.
- Реализован поиск пользователей `GET /api/v1/users/search`:
  - фильтры: `dateOfBirth >`, `phone =`, `name like 'text%'`, `email =`;
  - пагинация через `page/size`.
- Добавлены Swagger/OpenAPI описания:
  - `@Tag`, `@Operation`, `@ApiResponses`, `@Schema`;
  - JWT security scheme (`bearerAuth`).
- Добавлен интеграционный тест через Testcontainers + MockMvc:
  - `ContactControllerIT` (JWT + доступ к контактам);
  - `TransferControllerIT` (security + перевод и проверка балансов).
- Добавлены юнит-тесты для бизнес-логики:
  - `TransferServiceImplTest` (4 сценария);
  - `BalanceAccrualServiceImplTest`;
  - `BalanceAccrualSchedulerTest`;
  - `UserServiceImplTest` (фильтрация и маппинг результатов поиска);
  - `AuthServiceImplTest` (валидация входа и выдача токена).
- Добавлено кэширование на `Caffeine`:
  - кэши `userEmails`/`userPhones` для чтения контактов;
  - инвалидация кэшей контактов при изменении email/phone.
- Добавлено значимое логгирование:
  - сервисные логи по `auth`, `contacts`, `transfer`, `users search`, `scheduler`;
  - логирование ошибок в `GlobalExceptionHandler`.
- Добавлен единый формат ошибок API:
  - `ApiErrorResponse` (`error`, `message`);
  - `GlobalExceptionHandler` возвращает унифицированное тело для 4xx/5xx.
- Добавлен Docker-стек:
  - `docker-compose.yml` (сервисы `db` и `app`)
  - `Dockerfile` для сборки/запуска приложения
  - init-скрипт `docker/postgres/init/01-init-schema.sql`

## Что пока не реализовано

- Полный набор тестов по переводам (в т.ч. конкурентные интеграционные сценарии).
- Финальная полировка логирования (корреляция requestId/MDC, единый формат).
- Интеграционный запуск Testcontainers в текущем окружении (локальная проблема Docker socket внутри Maven-контейнера).
- Публикация результата в публичный GitHub-репозиторий (требование выдачи).

## Ближайшие шаги

1. Закрыть запуск Testcontainers в локальном окружении и прогнать `ContactControllerIT`/`TransferControllerIT`.
2. Добавить request correlation (`requestId`/MDC) и выровнять формат лог-сообщений.
3. Доработать Swagger-схемы ошибок (`ApiErrorResponse`) для всех 4xx/5xx ответов.
4. Подготовить репозиторий к публикации (README/test-plan/checklist) и выложить на GitHub.
