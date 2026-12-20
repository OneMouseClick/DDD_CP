CREATE TABLE inventory_stock_item (
    product_id UUID PRIMARY KEY,
    product_name VARCHAR(255) NOT NULL,
    unit VARCHAR(32) NOT NULL,
    critical_threshold NUMERIC(19, 3) NOT NULL CHECK (critical_threshold >= 0),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE inventory_stock_batch (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES inventory_stock_item (product_id),
    reception_id UUID NOT NULL,
    source_key VARCHAR(255) NOT NULL,
    expiry_date DATE NOT NULL,
    quantity NUMERIC(19, 3) NOT NULL CHECK (quantity >= 0),
    received_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(32) NOT NULL,
    UNIQUE (product_id, source_key)
);

CREATE INDEX idx_inventory_stock_batch_product
    ON inventory_stock_batch (product_id);

CREATE INDEX idx_inventory_stock_batch_fefo
    ON inventory_stock_batch (product_id, expiry_date, received_at);

CREATE TABLE inventory_inventory_count (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL REFERENCES inventory_stock_item (product_id),
    stock_version BIGINT NOT NULL,
    status VARCHAR(32) NOT NULL,
    taken_at TIMESTAMPTZ NOT NULL,
    adjusted_at TIMESTAMPTZ
);

CREATE INDEX idx_inventory_count_product
    ON inventory_inventory_count (product_id);

CREATE TABLE inventory_inventory_count_line (
    id UUID PRIMARY KEY,
    inventory_count_id UUID NOT NULL REFERENCES inventory_inventory_count (id) ON DELETE CASCADE,
    batch_id UUID NOT NULL REFERENCES inventory_stock_batch (id),
    counted_quantity NUMERIC(19, 3) NOT NULL CHECK (counted_quantity >= 0)
);

CREATE INDEX idx_inventory_count_line_count
    ON inventory_inventory_count_line (inventory_count_id);

CREATE TABLE inventory_stock_movement (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL,
    batch_id UUID,
    movement_type VARCHAR(32) NOT NULL,
    quantity NUMERIC(19, 3) NOT NULL CHECK (quantity >= 0),
    reference VARCHAR(255) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_inventory_movement_product_time
    ON inventory_stock_movement (product_id, occurred_at);

CREATE TABLE inventory_critical_alert (
    id UUID PRIMARY KEY,
    product_id UUID NOT NULL,
    available_quantity NUMERIC(19, 3) NOT NULL,
    threshold NUMERIC(19, 3) NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_inventory_critical_alert_time
    ON inventory_critical_alert (occurred_at);
