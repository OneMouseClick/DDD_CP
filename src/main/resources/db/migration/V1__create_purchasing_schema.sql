CREATE TABLE purchasing_supplier (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE purchasing_product (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    unit VARCHAR(32) NOT NULL
);

CREATE TABLE purchasing_supply_order (
    id UUID PRIMARY KEY,
    supplier_id UUID NOT NULL REFERENCES purchasing_supplier (id),
    supplier_name VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL,
    supplier_response_comment VARCHAR(1000),
    created_at TIMESTAMPTZ NOT NULL,
    sent_at TIMESTAMPTZ,
    responded_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE purchasing_supply_order_line (
    id UUID PRIMARY KEY,
    supply_order_id UUID NOT NULL REFERENCES purchasing_supply_order (id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES purchasing_product (id),
    product_name VARCHAR(255) NOT NULL,
    unit VARCHAR(32) NOT NULL,
    quantity NUMERIC(19, 3) NOT NULL CHECK (quantity > 0),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_purchasing_supply_order_line_order
    ON purchasing_supply_order_line (supply_order_id);

CREATE TABLE purchasing_delivery (
    id UUID PRIMARY KEY,
    supply_order_id UUID NOT NULL UNIQUE REFERENCES purchasing_supply_order (id),
    supplier_id UUID NOT NULL REFERENCES purchasing_supplier (id),
    status VARCHAR(32) NOT NULL,
    inspection_result VARCHAR(32),
    inspection_comment VARCHAR(1000),
    rejection_reason VARCHAR(1000),
    external_dispatch_reference VARCHAR(255),
    stock_reception_id UUID,
    created_at TIMESTAMPTZ NOT NULL,
    dispatched_at TIMESTAMPTZ,
    arrived_at TIMESTAMPTZ,
    checked_at TIMESTAMPTZ,
    accepted_at TIMESTAMPTZ,
    rejected_at TIMESTAMPTZ,
    return_requested_at TIMESTAMPTZ,
    returned_at TIMESTAMPTZ,
    cancelled_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE purchasing_delivery_line (
    id UUID PRIMARY KEY,
    delivery_id UUID NOT NULL REFERENCES purchasing_delivery (id) ON DELETE CASCADE,
    product_id UUID NOT NULL REFERENCES purchasing_product (id),
    product_name VARCHAR(255) NOT NULL,
    unit VARCHAR(32) NOT NULL,
    quantity NUMERIC(19, 3) NOT NULL CHECK (quantity > 0),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_purchasing_delivery_line_delivery
    ON purchasing_delivery_line (delivery_id);
