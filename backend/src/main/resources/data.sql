-- 默认数据（每次启动执行，INSERT IGNORE 保证幂等，不覆盖已有数据）

INSERT IGNORE INTO storage_area (id, area_name) VALUES (1, '器具暂存区');

INSERT IGNORE INTO inventory_item (area_id, item_code, item_name, system_quantity) VALUES
    (1, 'BIN-001', '小型周转箱', 100),
    (1, 'BIN-002', '标准托盘', 40),
    (1, 'BIN-003', '可折叠容器', 0);
