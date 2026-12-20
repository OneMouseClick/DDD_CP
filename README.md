# FastFood Network

Учебный проект по DDD. Сейчас реализованы контексты `Purchasing` и `Inventory`; аналитика в ClickHouse и веб-интерфейс будут добавлены отдельными этапами.

## Архитектура

- Модульный монолит Spring Boot.
- Контексты `purchasing` и `inventory` разделены на слои `domain`, `application`, `infrastructure`.
- Домен не зависит от Spring, JPA и HTTP. JPA-сущности и CRUD-репозитории расположены в `purchasing.infrastructure.repository`.
- Приёмка продукции вызывает исходящий порт `StockReceptionPort`, реализованный в Inventory адаптером `InventoryStockReceptionAdapter`. Purchasing не обращается к внутренним классам Inventory.
- Взаимодействие с поставщиком инкапсулировано в `SupplierGatewayPort` и реализовано in-memory имитатором.

## База данных

Для запуска нужна PostgreSQL с базой `fastfoodnetwork` (по умолчанию сервер `localhost:5432`, пользователь и пароль `fastfood`). Параметры переопределяются переменными:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`

Схема и демонстрационные справочники создаются Flyway-миграциями из `src/main/resources/db/migration`.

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

Приёмка из Purchasing создаёт партии и движения `RECEIPT`. Повторная обработка той же строки поставки защищена уникальным ключом `(product_id, source_key)` и не удваивает запас. Расход и списание просрочки проверяют пригодные партии по дате ресторана `Europe/Moscow`; срок годности включителен.

## Проверки

- `SupplyOrderTest`, `DeliveryTest` — инварианты составного заказа и переходы поставки.
- `SupplyOrderServiceTest`, `DeliveryServiceTest` — сценарии приложения и однократный вызов `StockReceptionPort`.
- `SupplyOrderControllerTest` — REST-контракт и обработка ошибок.
- `PurchasingPersistenceIntegrationTest` — сквозной сценарий с PostgreSQL и Testcontainers.
- `PurchasingArchitectureTest` — независимость домена и прикладного слоя от инфраструктуры.
- `StockItemTest`, `InventoryServiceTest` — FEFO, идемпотентность приёмки, просрочка, версия инвентаризации и критический остаток.
- `InventoryControllerTest` — REST-контракт Inventory.

Testcontainers-тесты автоматически пропускаются, если Docker недоступен. Для их выполнения нужен запущенный Docker.

Команда запуска тестов и сборки (выполняется вручную): `./mvnw test` и `./mvnw package`.
