# FastFood Network

Учебный проект по DDD. Сейчас реализован контекст `Purchasing`; аналитика в ClickHouse и веб-интерфейс будут добавлены отдельными этапами.

## Архитектура

- Модульный монолит Spring Boot.
- Контекст `purchasing` разделён на слои `domain`, `application`, `infrastructure`.
- Домен не зависит от Spring, JPA и HTTP. JPA-сущности и CRUD-репозитории расположены в `purchasing.infrastructure.repository`.
- Приёмка продукции вызывает исходящий порт `StockReceptionPort`. До реализации Inventory используется временный `InMemoryStockReceptionAdapter`; замена адаптера не потребует изменений домена и application-слоя.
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
- `POST /api/purchasing/deliveries/{id}/accept` — принять продукцию и передать строки в штабной порт Inventory.
- `POST /api/purchasing/deliveries/{id}/reject` — отклонить поставку: `{"reason": "..."}`.
- `POST /api/purchasing/deliveries/{id}/return` — запросить возврат.
- `POST /api/purchasing/deliveries/{id}/confirm-return` — подтвердить возврат.
- `POST /api/purchasing/deliveries/{id}/cancel` — отменить ожидаемую поставку.

### Справочники

- `GET /api/reference/suppliers` — демонстрационные поставщики.
- `GET /api/reference/products` — демонстрационные продукты.

Ошибки возвращаются в формате `ApiErrorResponse`: `400` — некорректные данные, `404` — объект не найден, `409` — нарушение бизнес-правила или конкурентное изменение.

## Проверки

- `SupplyOrderTest`, `DeliveryTest` — инварианты составного заказа и переходы поставки.
- `SupplyOrderServiceTest`, `DeliveryServiceTest` — сценарии приложения и однократный вызов `StockReceptionPort`.
- `SupplyOrderControllerTest` — REST-контракт и обработка ошибок.
- `PurchasingPersistenceIntegrationTest` — сквозной сценарий с PostgreSQL и Testcontainers.
- `PurchasingArchitectureTest` — независимость домена и прикладного слоя от инфраструктуры.

Команда запуска тестов и сборки (выполняется вручную): `./mvnw test` и `./mvnw package`.
