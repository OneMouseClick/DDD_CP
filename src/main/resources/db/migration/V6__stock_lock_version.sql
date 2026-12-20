ALTER TABLE inventory_stock_item
    ADD COLUMN lock_version BIGINT NOT NULL DEFAULT 0;

-- Старые подсчёты могли не учитывать расход внутри партии.
UPDATE inventory_stock_item SET version = version + 1;
