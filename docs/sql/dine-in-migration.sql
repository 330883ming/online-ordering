-- 堂食功能数据库变更
-- 为 orders 表添加 order_type（订单类型）和 table_number（餐桌编号）字段

ALTER TABLE orders
    ADD COLUMN order_type INT DEFAULT 0 COMMENT '订单类型 0外卖 1堂食',
    ADD COLUMN table_number VARCHAR(50) DEFAULT NULL COMMENT '餐桌编号(堂食订单)';

-- 更新已有订单的 order_type 为 0（外卖），确保数据一致性
UPDATE orders SET order_type = 0 WHERE order_type IS NULL;
