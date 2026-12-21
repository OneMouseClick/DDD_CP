# Архитектура FastFood Network

## 1. Требования и ограничения

Обязательный объём проекта:

- `Purchasing`: закупка, ответ поставщика, движение поставки, проверка и приёмка/возврат продукции.
- `Inventory`: партии и сроки годности, оприходование, расход по FEFO, списание просрочки, инвентаризация и критический запас.
- `Orders`: черновик заказа, изменение позиций, передача на кухню, приготовление, готовность, выдача и допустимая отмена.
- Единое веб-приложение на Java с доступом к операциям через браузер.
- PostgreSQL — операционная модель, ClickHouse — аналитическая витрина и источник отчёта по выданным заказам.

Принятые ограничения:

- оплата, бухгалтерия и доставка заказа не моделируются;
- поставщик и меню предоставляются демонстрационными данными и имитаторами;
- приёмка выполняется для поставки целиком;
- автоматическое списание ингредиентов по заказу и рецептурное резервирование не входят в основной объём;
- аутентификация и разграничение ролей не требуются для демонстрации обязательных сценариев.

## 2. Выбор архитектуры

Рассмотренные варианты:

| Вариант | Плюсы | Ограничения для проекта |
| --- | --- | --- |
| Монолит без явных границ | Быстрый старт | Смешиваются контексты и бизнес-правила, сложно показать архитектурные паттерны |
| Микросервисы | Независимое развёртывание контекстов | Избыточная инфраструктура, сетевые транзакции, сложность для учебного объёма |
| Модульный монолит с Ports & Adapters | Явные границы контекстов, независимость домена, единый процесс и одна БД для операций | Требует дисциплины пакетов и контроля зависимостей |

Выбран **модульный монолит Spring Boot**. Контексты разделены пакетами `purchasing`, `inventory`, `orders`, `analytics`. Внутри контекстов применяется **Ports & Adapters**: домен и прикладной слой не зависят от Spring, JPA, HTTP и ClickHouse; инфраструктурные адаптеры реализуют порты.

Направление зависимостей:

```text
infrastructure.web  -> application.port.in -> application.service -> domain
infrastructure.repo -> application.port.out <- application.service
```

ArchUnit-правила `PurchasingArchitectureTest` запрещают домену зависеть от Spring/JPA/инфраструктуры, прикладному слою — от инфраструктуры, а веб-контроллерам — обращаться к репозиториям напрямую.

## 3. Архитектурные паттерны

### 3.1. Ports & Adapters

Паттерн применён во всех обязательных контекстах:

- `Purchasing`: `SupplyOrderUseCase`, `DeliveryUseCase`, `StockReceptionPort`, `SupplierGatewayPort`;
- `Inventory`: `InventoryUseCase`, `StockItemRepository`, `StockMovementRepository`, `InventoryCountRepository`;
- `Orders`: `CustomerOrderUseCase`, `CustomerOrderRepository`, `MenuCatalogPort`, `OrderOutboxPort`;
- `Analytics`: `CompletedOrdersReportUseCase`, `CompletedOrdersQueryPort`, `CompletedOrdersProjectionPort`, `EventOutboxPort`.

Домен содержит инварианты и не знает о способе хранения или транспорта. JPA-сущности и Spring Data репозитории находятся в `infrastructure.repository`, REST-контроллеры — в `infrastructure.web`. Для склада разделены доменная версия запаса (`version`), которую проверяет инвентаризация, и JPA-версия строки (`lock_version`) для optimistic locking; это позволяет фиксировать изменения дочерних партий, не смешивая бизнес-смысл версии с механизмом хранения.

### 3.2. CQRS

CQRS применён для отчёта по выданным заказам:

- **Write side**: `orders` и PostgreSQL. Команды меняют агрегат `CustomerOrder` и сохраняют его в `orders_customer_order`.
- **Read side**: `analytics` и ClickHouse. Витрина `completed_orders` хранит только факты выдачи: `event_id`, `order_id`, `restaurant_id`, `total_amount`, `completed_at`, `updated_at`.
- Разделение обработчиков: команды идут через `CustomerOrderService`, аналитический запрос — через `CompletedOrdersReportService` и `CompletedOrdersQueryPort`.
- Отчёт `GET /api/analytics/completed-orders?from=...&to=...` считает количество и сумму за период в часовом поясе ресторана `Europe/Moscow`; границы дат включительны.

Витрина является производной: PostgreSQL остаётся источником истины для операционного состояния заказа. Обычные операционные запросы (текущий заказ, остаток, поставка) читают PostgreSQL.

### 3.3. Transactional Outbox

Синхронизация PostgreSQL → ClickHouse выполнена через **Transactional Outbox**:

1. `CustomerOrderService.complete()` в одной транзакции сохраняет заказ со статусом `COMPLETED` и вызывает `OrderOutboxPort.appendCustomerOrderCompleted(...)`.
2. Адаптер `OrderOutboxRepositoryAdapter` пишет событие в таблицу `orders_outbox` в той же транзакции. При откате транзакции не остаётся ни завершённого заказа, ни события.
3. `OrderOutboxRelay` по расписанию выбирает due-сообщения: `processed_at IS NULL AND next_attempt_at <= now`.
4. `JdbcEventOutboxAdapter.lockById()` блокирует сообщение через `FOR UPDATE SKIP LOCKED`, чтобы параллельные экземпляры relay не обработали одно сообщение одновременно.
5. `OutboxMessageProcessor` создаёт схему ClickHouse при необходимости, вызывает `CompletedOrdersProjectionPort.upsertCompletedOrder(...)` и помечает сообщение обработанным.
6. При ошибке ClickHouse сообщение остаётся pending: увеличиваются `attempts`, сохраняются `last_error` и `next_attempt_at` с экспоненциальным backoff (до 60 секунд).

Допустимая задержка аналитики: до интервала polling relay (`app.outbox.poll-interval-ms`, по умолчанию 1 секунда) при доступном ClickHouse и до времени backoff при временной недоступности ClickHouse. Операции заказа при этом не блокируются недоступностью аналитической БД.

Повторная доставка идемпотентна:

- событие содержит уникальные `event_id` и `order_id`;
- ClickHouse-таблица использует `ReplacingMergeTree(updated_at)` с ключом `(order_id, event_id)`;
- чтение отчёта выполняется по `completed_orders FINAL`, поэтому повторная вставка не удваивает заказ.

## 4. Обработка ошибок и согласованность

- Доменные ошибки представлены `InvalidDataException`, `InvalidStateException`, `NotFoundException`.
- `GlobalExceptionHandler` преобразует их в `400`, `409`, `404` с единым форматом `ApiErrorResponse`.
- Конкурентные изменения JPA защищены `@Version` и обрабатываются как `409 CONCURRENT_MODIFICATION`; у `StockItemJpaEntity` для этого используется отдельное поле `lockVersion`, не совпадающее с доменной `version`.
- Приёмка продукции идемпотентна по `(product_id, source_key)` в `Inventory`, поэтому повторная обработка строки поставки не удваивает запас.
- Outbox гарантирует отсутствие потери события при успешной транзакции заказа; relay восстанавливает доставку после сбоя ClickHouse.

## 5. Проверки требований

| Требование | Архитектурное решение | Код и проверка |
| --- | --- | --- |
| Границы контекстов | Пакеты контекстов и Ports & Adapters | `PurchasingArchitectureTest` |
| Закупка и приёмка в Inventory | `InventoryStockReceptionAdapter`, порт `StockReceptionPort` | `SupplyOrderServiceTest`, `PurchasingPersistenceIntegrationTest` |
| FEFO, просрочка, инвентаризация | Домен `StockItem`, `StockBatch`, `InventoryCount`; доменная `version` и JPA `lock_version` | `StockItemTest`, `InventoryServiceTest`, миграция `V6__stock_lock_version.sql` |
| Жизненный цикл заказа | Агрегат `CustomerOrder` | `CustomerOrderTest`, `CustomerOrderServiceTest` |
| Выдача заказа создаёт outbox | `CustomerOrderService.complete()` и `OrderOutboxPort` | `CustomerOrderServiceTest`, `OrdersOutboxIntegrationTest` |
| CQRS-отчёт из ClickHouse | `CompletedOrdersReportService`, `ClickHouseCompletedOrdersQueryAdapter` | `CompletedOrdersReportServiceTest` |
| Повтор и восстановление outbox | `OutboxMessageProcessor`, backoff, `markFailed`/`markProcessed` | `OutboxMessageProcessorTest` |
| REST и ошибки | Контроллеры, DTO, `GlobalExceptionHandler` | `SupplyOrderControllerTest`, `InventoryControllerTest`, `CustomerOrderControllerTest` |

## 6. Ограничения учебной реализации

- ClickHouse обновляется асинхронно; отчёт может отставать на время polling/backoff.
- Демонстрационный поставщик и меню являются in-memory/демо-имитаторами.
- Аутентификация и авторизация отключены, все endpoint'ы доступны без входа.
- SQL-скрипт ClickHouse инициализируется приложением при старте и перед первой доставкой outbox-сообщения; отдельного оркестратора миграций ClickHouse нет.
- Relay находится в инфраструктурном пакете `analytics.infrastructure.outbox` как интеграционный механизм чтения `orders_outbox`; для продакшн-системы его следовало бы вынести в отдельный integration-компонент или владельцу контекста-источника.
