# FastFood Network

Учебный проект по DDD. Реализованы контексты `Purchasing`, `Inventory`, `Orders`, аналитическое чтение завершённых заказов из ClickHouse и единый веб-интерфейс.

Подробное обоснование архитектуры, паттернов и проверок: `docs/architecture.md`.

## Архитектура

- Модульный монолит Spring Boot. Контексты `purchasing`, `inventory`, `orders` и `analytics` разделены по пакетам.
- Контексты построены на Ports & Adapters: домен и прикладной слой не зависят от Spring, JPA, HTTP и внешних адаптеров.
- В каждом контексте JPA-сущности и CRUD-репозитории расположены в `infrastructure.repository`; REST-контроллеры обращаются только к входящим портам прикладного слоя.
- Приёмка продукции вызывает исходящий порт `StockReceptionPort`, реализованный в Inventory адаптером `InventoryStockReceptionAdapter`. Purchasing не обращается к внутренним классам Inventory.
- Взаимодействие с поставщиком инкапсулировано в `SupplierGatewayPort` и реализовано in-memory имитатором.
- Для отчёта по завершённым заказам применён CQRS: PostgreSQL остаётся источником истины для записи, ClickHouse хранит производную витрину `completed_orders` для чтения.
- Событие `CustomerOrderCompleted` записывается в `orders_outbox` в той же транзакции, что и завершение заказа. Планировщик `OrderOutboxRelay` доставляет события в ClickHouse с повторами и идемпотентной записью через `ReplacingMergeTree`.

## База данных

Для запуска нужны PostgreSQL и ClickHouse. PostgreSQL используется как основная база, база по умолчанию `fastfoodnetwork` (по умолчанию сервер `localhost:5432`, пользователь и пароль `fastfood`). Параметры переопределяются переменными:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `CLICKHOUSE_URL` — JDBC URL, по умолчанию `jdbc:clickhouse://localhost:8123/default`.
- `CLICKHOUSE_USERNAME`, `CLICKHOUSE_PASSWORD` — учётные данные ClickHouse.
- `APP_ANALYTICS_CLICKHOUSE_SCHEMA` — создавать ли таблицу `completed_orders` при старте (по умолчанию `true`).

Схема PostgreSQL и демонстрационные справочники создаются Flyway-миграциями из `src/main/resources/db/migration`. DDL аналитической витрины ClickHouse находится в `src/main/resources/db/clickhouse/V1__create_completed_orders.sql`; если ClickHouse недоступен при старте, приложение продолжает работать, а схема создаётся перед первой доставкой outbox-сообщения.

## Запуск через Docker Compose

В каталоге `fastfoodnetwork`:

```bash
docker compose up -d --build
```

Будут запущены PostgreSQL, pgAdmin, ClickHouse и приложение:

- приложение и веб-интерфейс — `http://localhost:8080/`;
- pgAdmin — `http://localhost:5050/`, email `admin@fastfood.com`, пароль `admin`; сервер PostgreSQL: host `postgres`, port `5432`, database `fastfoodnetwork`, user/password `fastfood`;
- ClickHouse HTTP — `http://localhost:8123/`.

Если запускать приложение локально без compose, сначала поднимите только базы:

```bash
docker compose up -d postgres clickhouse
```

Остановка: `docker compose down`, полное удаление данных: `docker compose down -v`.

## Веб-интерфейс

После запуска приложения интерфейс доступен в браузере:

- `http://localhost:8080/` — единое веб-приложение FastFood Network.

Интерфейс реализован как статическое SPA без сборщика и внешних CDN: `src/main/resources/static/index.html`, `css/app.css`, `js/app.js`. Навигация вынесена в боковую панель с SVG-иконками, а заказы поставщикам, поставки и заказы гостей выводятся от новых к старым. Доступны разделы:

- «Закупки»: заказы поставщикам, строки, отправка, ответ поставщика, поставки, отгрузка, прибытие, проверка, приёмка на склад, отклонение и возврат; из критического уведомления склада можно сразу перейти к черновику закупки с выбранным продуктом;
- «Склад»: поиск по названию продукта, остатки, партии, FEFO-расход, списание просрочки, критические уведомления, инвентаризация и список сохранённых подсчётов с возможностью применить актуальный подсчёт; устаревшие подсчёты помечаются отдельно;
- «Заказы»: черновики, меню, позиции, кухонная доска, приготовление, готовность и выдача;
- «Аналитика»: отчёт по количеству и сумме выданных заказов за период из ClickHouse.

## REST API Purchasing

### Заказы поставщикам

- `GET /api/purchasing/supply-orders` — список заказов.
- `POST /api/purchasing/supply-orders` — создать черновик: `{"supplierId": "..."}`.
- `GET /api/purchasing/supply-orders/{id}` — получить заказ.
- `POST /api/purchasing/supply-orders/{id}/lines` — добавить строку: `{"productId": "...", "quantity": 10}`.
- `PUT /api/purchasing/supply-orders/{id}/lines/{lineId}` — изменить строку: `{"quantity": 12.5}`.
- `DELETE /api/purchasing/supply-orders/{id}/lines/{lineId}` — удалить строку.
- `POST /api/purchasing/supply-orders/{id}/send` — отправить непустой черновик и создать ожидаемую поставку.
- `POST /api/purchasing/supply-orders/{id}/supplier-response` — ответ поставщика: `{"decision": "CONFIRMED|REJECTED", "comment": "..."}`.

### Поставки

- `GET /api/purchasing/deliveries` — список поставок.
- `GET /api/purchasing/deliveries/{id}` — получить поставку.
- `POST /api/purchasing/deliveries/{id}/dispatch` — зарегистрировать отгрузку: `{"externalReference": "..."}`.
- `POST /api/purchasing/deliveries/{id}/arrival` — зарегистрировать прибытие.
- `POST /api/purchasing/deliveries/{id}/check` — проверить продукцию: `{"result": "PASSED|FAILED", "comment": "..."}`.
- `POST /api/purchasing/deliveries/{id}/accept` — принять продукцию и передать строки в Inventory: `{"expiryDates": {"<lineId>": "2026-12-31"}}`. Для каждой строки поставки обязателен срок годности.
- `POST /api/purchasing/deliveries/{id}/reject` — отклонить поставку: `{"reason": "..."}`.
- `POST /api/purchasing/deliveries/{id}/return` — запросить возврат.
- `POST /api/purchasing/deliveries/{id}/confirm-return` — подтвердить возврат.
- `POST /api/purchasing/deliveries/{id}/cancel` — отменить ожидаемую поставку.

### Справочники

- `GET /api/reference/suppliers` — демонстрационные поставщики.
- `GET /api/reference/products` — демонстрационные продукты.

Ошибки возвращаются в формате `ApiErrorResponse`: `400` — некорректные данные, `404` — объект не найден, `409` — нарушение бизнес-правила или конкурентное изменение.

## REST API Inventory

- `GET /api/inventory/stock` — список запасов с партиями и доступными остатками.
- `GET /api/inventory/stock/{productId}` — запас продукта.
- `POST /api/inventory/stock/{productId}/consume` — расход по FEFO: `{"quantity": 2.5}`.
- `POST /api/inventory/stock/{productId}/write-off-expired` — списать просроченные партии продукта.
- `POST /api/inventory/stock/write-off-expired` — списать просрочку по всем продуктам.
- `GET /api/inventory/stock/{productId}/movements` — журнал движений продукта.
- `POST /api/inventory/stock/{productId}/inventory-counts` — зафиксировать подсчёт: `{"countedQuantities": {"<batchId>": 7}}`.
- `GET /api/inventory/stock/{productId}/inventory-counts` — список инвентаризаций продукта.
- `GET /api/inventory/inventory-counts/{id}` — получить инвентаризацию.
- `POST /api/inventory/inventory-counts/{id}/adjust` — применить корректировку, если версия запаса не изменилась.
- `GET /api/inventory/critical-alerts` — уведомления о переходе остатка ниже критического порога.

Приёмка из Purchasing создаёт партии и движения `RECEIPT`. Повторная обработка той же строки поставки защищена уникальным ключом `(product_id, source_key)` и не удваивает запас. Расход и списание просрочки проверяют пригодные партии по дате ресторана `Europe/Moscow`; срок годности включительно. Доменная версия запаса (`version`) увеличивается при изменении партий и используется для проверки актуальности подсчёта; отдельная JPA-версия `lock_version` защищает строку `inventory_stock_item` от конкурентной перезаписи.

## REST API Orders

### Меню

- `GET /api/menu/dishes` — демонстрационные блюда и их доступность.

### Заказы гостей

- `GET /api/orders` — список заказов.
- `POST /api/orders` — создать черновик заказа.
- `GET /api/orders/{id}` — получить заказ.
- `GET /api/orders/history` — завершённые и отменённые заказы.
- `POST /api/orders/{id}/items` — добавить блюдо: `{"dishId": "...", "quantity": 2}`.
- `PUT /api/orders/{id}/items/{itemId}` — изменить количество: `{"quantity": 3}`.
- `DELETE /api/orders/{id}/items/{itemId}` — удалить позицию.
- `POST /api/orders/{id}/place` — передать непустой черновик на кухню.
- `POST /api/orders/{id}/start-cooking` — начать приготовление.
- `POST /api/orders/{id}/items/{itemId}/prepared` — отметить позицию готовой; после готовности всех позиций заказ становится `READY`.
- `POST /api/orders/{id}/complete` — выдать готовый заказ и записать событие в outbox.
- `POST /api/orders/{id}/cancel` — отменить заказ в статусах `DRAFT` или `PLACED`.
- `GET /api/kitchen/board` — заказы на кухне в статусах `PLACED`, `COOKING`, `READY`.

Состав заказа фиксируется при передаче на кухню. Позиции хранят снимок названия и цены блюда. Недопустимые переходы статусов возвращают `409`.

## CQRS-аналитика и Transactional Outbox

Завершение заказа в одной транзакции изменяет `orders_customer_order` и добавляет событие в `orders_outbox`. Фоновый `OrderOutboxRelay` периодически выбирает необработанные сообщения, блокирует их через `FOR UPDATE SKIP LOCKED`, записывает агрегат в ClickHouse и помечает сообщение обработанным. При ошибке сохраняются текст ошибки и время экспоненциального повтора.

- `GET /api/analytics/completed-orders?from=YYYY-MM-DD&to=YYYY-MM-DD` — количество и сумма завершённых заказов за период ресторанного времени `Europe/Moscow` (границы дат включительно).

Повторная доставка не создаёт логический дубль в ClickHouse: строки идемпотентны по `(order_id, event_id)`, а чтение выполняется по `completed_orders FINAL`.

## Проверки

- `SupplyOrderTest`, `DeliveryTest` — инварианты составного заказа и переходы поставки.
- `SupplyOrderServiceTest`, `DeliveryServiceTest` — сценарии приложения и однократный вызов `StockReceptionPort`.
- `SupplyOrderControllerTest` — REST-контракт и обработка ошибок.
- `PurchasingPersistenceIntegrationTest` — сквозной сценарий с PostgreSQL и Testcontainers.
- `PurchasingArchitectureTest` — независимость домена и прикладного слоя от инфраструктуры.
- `StockItemTest`, `InventoryServiceTest` — FEFO, идемпотентность приёмки, просрочка, версия инвентаризации и критический остаток.
- `InventoryControllerTest` — REST-контракт Inventory.
- `CustomerOrderTest`, `CustomerOrderServiceTest` — переходы статусов, фиксация состава, снимок цены и создание outbox-события.
- `CustomerOrderControllerTest` — REST-контракт Orders и обработка ошибок.
- `CompletedOrdersReportServiceTest` — границы периода отчёта в часовом поясе ресторана.
- `OutboxMessageProcessorTest` — успешная доставка, планирование повтора при ошибке и восстановление доставки после восстановления ClickHouse.
- `OrdersOutboxIntegrationTest` — сохранение заказа и outbox-события в PostgreSQL, защита от повторной выдачи.

Testcontainers-тесты автоматически пропускаются, если Docker недоступен. Для их выполнения нужен запущенный Docker.

Команда запуска тестов и сборки (выполняется вручную): `./mvnw test` и `./mvnw package`. Локальный запуск после старта PostgreSQL и ClickHouse: `./mvnw spring-boot:run`.
