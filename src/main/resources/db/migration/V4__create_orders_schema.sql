CREATE TABLE orders_menu_dish (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    price NUMERIC(19, 2) NOT NULL CHECK (price >= 0),
    available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE orders_customer_order (
    id UUID PRIMARY KEY,
    status VARCHAR(32) NOT NULL,
    total_amount NUMERIC(19, 2) NOT NULL DEFAULT 0 CHECK (total_amount >= 0),
    created_at TIMESTAMPTZ NOT NULL,
    placed_at TIMESTAMPTZ,
    cooking_started_at TIMESTAMPTZ,
    ready_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    cancelled_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE orders_order_item (
    id UUID PRIMARY KEY,
    order_id UUID NOT NULL REFERENCES orders_customer_order (id) ON DELETE CASCADE,
    dish_id UUID NOT NULL REFERENCES orders_menu_dish (id),
    dish_name VARCHAR(255) NOT NULL,
    unit_price NUMERIC(19, 2) NOT NULL CHECK (unit_price >= 0),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    prepared BOOLEAN NOT NULL DEFAULT FALSE,
    prepared_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_orders_order_item_order
    ON orders_order_item (order_id);

CREATE TABLE orders_outbox (
    id UUID PRIMARY KEY,
    aggregate_id UUID NOT NULL,
    event_type VARCHAR(255) NOT NULL,
    order_id UUID NOT NULL,
    total_amount NUMERIC(19, 2) NOT NULL CHECK (total_amount >= 0),
    occurred_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    processed_at TIMESTAMPTZ,
    attempts INTEGER NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMPTZ NOT NULL,
    last_error TEXT
);

CREATE INDEX idx_orders_outbox_pending
    ON orders_outbox (next_attempt_at, created_at)
    WHERE processed_at IS NULL;
