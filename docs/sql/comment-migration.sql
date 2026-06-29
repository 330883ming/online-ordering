-- 评论功能数据库变更
CREATE TABLE IF NOT EXISTS comment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '评论ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    rating INT NOT NULL DEFAULT 5 COMMENT '评分 1-5',
    content VARCHAR(500) DEFAULT '' COMMENT '评论内容',
    create_time DATETIME DEFAULT NULL COMMENT '评论时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    INDEX idx_order_id (order_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户评论表';
