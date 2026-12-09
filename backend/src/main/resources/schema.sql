-- 表结构（每次启动执行，幂等）

CREATE TABLE IF NOT EXISTS storage_area (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    area_name VARCHAR(64)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_storage_area_name (area_name)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS inventory_item (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    area_id         BIGINT      NOT NULL,
    item_code       VARCHAR(32) NOT NULL,
    item_name       VARCHAR(64) NOT NULL,
    system_quantity INT         NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_inventory_item_code (item_code),
    KEY idx_inventory_item_area (area_id),
    CONSTRAINT fk_inventory_item_area FOREIGN KEY (area_id) REFERENCES storage_area (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;
