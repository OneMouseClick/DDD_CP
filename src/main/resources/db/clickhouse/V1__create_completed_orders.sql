CREATE TABLE IF NOT EXISTS completed_orders (
    event_id UUID,
    order_id UUID,
    restaurant_id String,
    total_amount Decimal(19, 2),
    completed_at DateTime64(3, 'Europe/Moscow'),
    updated_at DateTime64(3, 'Europe/Moscow')
) ENGINE = ReplacingMergeTree(updated_at)
ORDER BY (order_id, event_id);
