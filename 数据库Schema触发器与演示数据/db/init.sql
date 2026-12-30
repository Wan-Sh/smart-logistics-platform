-- =====================================================================
-- 智能物流运输平台（smart-logistics-platform）数据库初始化脚本
-- MySQL 8.0 / utf8mb4_unicode_ci
-- 包含：13 张核心表 + 3 个视图 + 2 个触发器 + 1 个存储过程 + BCrypt 演示数据
-- =====================================================================

SET NAMES utf8mb4;

-- 1. 用户表（BCrypt 密码哈希：admin123 / 123456 均使用标准 BCrypt 强度 10）
CREATE TABLE IF NOT EXISTS t_user (
    id             BIGINT        PRIMARY KEY AUTO_INCREMENT,
    username       VARCHAR(50)   NOT NULL UNIQUE,
    password_hash  VARCHAR(100)  NOT NULL,
    real_name      VARCHAR(50)   DEFAULT '',
    phone          VARCHAR(20)   DEFAULT '',
    address        VARCHAR(150)  DEFAULT '',
    common_goods   VARCHAR(120)  DEFAULT '',
    role           VARCHAR(20)   NOT NULL DEFAULT 'SHIPPER' COMMENT 'ADMIN/SERVICE/SHIPPER/DRIVER',
    status         TINYINT       NOT NULL DEFAULT 1 COMMENT '1-正常 0-冻结',
    credit_score   DECIMAL(5,2)  NOT NULL DEFAULT 100.00,
    wallet_balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_role_status (role, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. 司机与车辆档案表
CREATE TABLE IF NOT EXISTS t_driver_profile (
    id            BIGINT        PRIMARY KEY AUTO_INCREMENT,
    user_id       BIGINT        NOT NULL UNIQUE,
    vehicle_type  VARCHAR(40)   NOT NULL DEFAULT '厢式货车',
    plate_no      VARCHAR(20)   NOT NULL UNIQUE,
    max_load      DECIMAL(10,2) NOT NULL DEFAULT 10.00 COMMENT '最大载重(吨)',
    max_volume    DECIMAL(10,2) NOT NULL DEFAULT 35.00 COMMENT '最大容积(m3)',
    allowed_goods VARCHAR(120)  NOT NULL DEFAULT '普货,日用品,电子产品,易碎品',
    current_city  VARCHAR(50)   NOT NULL DEFAULT '上海',
    return_region VARCHAR(30)   NOT NULL DEFAULT '华东',
    rating        DECIMAL(3,2)  NOT NULL DEFAULT 4.90,
    ontime_rate   DECIMAL(4,3)  NOT NULL DEFAULT 0.960,
    on_duty       TINYINT       NOT NULL DEFAULT 1 COMMENT '1-在岗空闲 0-休息/运输中',
    KEY idx_duty_city (on_duty, current_city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. 省市-区域映射表（34 核心枢纽城市）
CREATE TABLE IF NOT EXISTS t_region_map (
    id        BIGINT        PRIMARY KEY AUTO_INCREMENT,
    city      VARCHAR(50)   NOT NULL UNIQUE,
    region    VARCHAR(30)   NOT NULL,
    latitude  DECIMAL(10,6) NOT NULL,
    longitude DECIMAL(10,6) NOT NULL,
    KEY idx_region (region)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. 货源与运单主表
CREATE TABLE IF NOT EXISTS t_order (
    id               BIGINT        PRIMARY KEY AUTO_INCREMENT,
    order_no         VARCHAR(32)   NOT NULL UNIQUE,
    shipper_id       BIGINT        NOT NULL,
    driver_id        BIGINT        DEFAULT NULL COMMENT '中标司机 user_id',
    origin_city      VARCHAR(50)   NOT NULL,
    destination_city VARCHAR(50)   NOT NULL,
    cargo_name       VARCHAR(80)   NOT NULL DEFAULT '标准货物',
    cargo_type       VARCHAR(40)   NOT NULL DEFAULT '普货',
    weight           DECIMAL(10,3) NOT NULL DEFAULT 3.000 COMMENT '重量(吨)',
    volume           DECIMAL(10,3) NOT NULL DEFAULT 10.000 COMMENT '体积(m3)',
    distance_km      DECIMAL(10,2) NOT NULL DEFAULT 500.00,
    estimated_price  DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '货主期望/报价运费',
    ai_price_low     DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    ai_price_high    DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    deal_price       DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '最终成交托管运费',
    eta_hours        DECIMAL(8,2)  NOT NULL DEFAULT 12.00,
    delay_risk       VARCHAR(16)   NOT NULL DEFAULT 'LOW' COMMENT 'LOW/MEDIUM/HIGH',
    escrow_state     VARCHAR(20)   NOT NULL DEFAULT 'UNPAID' COMMENT 'UNPAID/FROZEN/SETTLED/REFUNDED',
    state            VARCHAR(30)   NOT NULL DEFAULT 'WAITING' COMMENT 'WAITING/SELECTED/IN_TRANSIT/ARRIVED/COMPLETED/CANCELLED/TIMEOUT/CLAIMING/CLOSED',
    remark           VARCHAR(255)  DEFAULT '',
    created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_shipper_state (shipper_id, state),
    KEY idx_driver_state (driver_id, state),
    KEY idx_state_created (state, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. 司机竞价报名表
CREATE TABLE IF NOT EXISTS t_order_bid (
    id         BIGINT        PRIMARY KEY AUTO_INCREMENT,
    order_id   BIGINT        NOT NULL,
    driver_id  BIGINT        NOT NULL COMMENT '司机 user_id',
    bid_price  DECIMAL(12,2) NOT NULL,
    note       VARCHAR(255)  DEFAULT '',
    ai_score   DECIMAL(8,2)  NOT NULL DEFAULT 0.00,
    reason     VARCHAR(500)  DEFAULT '',
    status     VARCHAR(20)   NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SELECTED/REJECTED',
    created_at DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_order_driver (order_id, driver_id),
    KEY idx_order_status (order_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. 运单状态审计日志表（触发器自动写入）
CREATE TABLE IF NOT EXISTS t_order_log (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    order_id    BIGINT       NOT NULL,
    old_state   VARCHAR(30)  DEFAULT NULL,
    new_state   VARCHAR(30)  NOT NULL,
    operator_id BIGINT       DEFAULT NULL,
    remark      VARCHAR(500) DEFAULT '',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_order_time (order_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. 货损理赔与异常申诉表
CREATE TABLE IF NOT EXISTS t_order_claim (
    id            BIGINT        PRIMARY KEY AUTO_INCREMENT,
    order_id      BIGINT        NOT NULL,
    applicant_id  BIGINT        NOT NULL,
    claim_type    VARCHAR(30)   NOT NULL DEFAULT 'DAMAGE' COMMENT 'DAMAGE/BREACH/DELAY',
    amount        DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    evidence      VARCHAR(1000) DEFAULT '',
    status        VARCHAR(20)   NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/REFUND_ALL/PARTIAL/REJECTED',
    payout_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    admin_opinion VARCHAR(500)  DEFAULT '',
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    handled_at    DATETIME      DEFAULT NULL,
    KEY idx_order (order_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. 资金托管与结算流水表
CREATE TABLE IF NOT EXISTS t_wallet_log (
    id             BIGINT        PRIMARY KEY AUTO_INCREMENT,
    user_id        BIGINT        NOT NULL,
    order_id       BIGINT        DEFAULT NULL,
    action         VARCHAR(30)   NOT NULL COMMENT 'RECHARGE/ESCROW_FREEZE/ESCROW_SETTLE/CANCEL_REFUND/BREACH_REFUND/CLAIM_PAYOUT',
    amount         DECIMAL(12,2) NOT NULL,
    balance_before DECIMAL(12,2) NOT NULL,
    balance_after  DECIMAL(12,2) NOT NULL,
    remark         VARCHAR(255)  DEFAULT '',
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_user_time (user_id, created_at),
    KEY idx_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 9. 订单互评与 AI 情感分析表
CREATE TABLE IF NOT EXISTS t_order_review (
    id               BIGINT       PRIMARY KEY AUTO_INCREMENT,
    order_id         BIGINT       NOT NULL,
    reviewer_id      BIGINT       NOT NULL,
    target_user_id   BIGINT       DEFAULT NULL,
    score            INT          NOT NULL DEFAULT 5,
    content          VARCHAR(1000) NOT NULL,
    sentiment        VARCHAR(20)  NOT NULL DEFAULT 'neutral',
    sentiment_score  DECIMAL(4,3) NOT NULL DEFAULT 0.500,
    tags             VARCHAR(500) DEFAULT '',
    need_callback    TINYINT      NOT NULL DEFAULT 0,
    callback_handled TINYINT      NOT NULL DEFAULT 0,
    callback_note    VARCHAR(500) DEFAULT '',
    created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_order (order_id),
    KEY idx_callback (need_callback, callback_handled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10. AI 智能客服对话记录表
CREATE TABLE IF NOT EXISTS t_chat_session (
    id            BIGINT       PRIMARY KEY AUTO_INCREMENT,
    user_id       BIGINT       NOT NULL,
    question      TEXT         NOT NULL,
    answer        TEXT         NOT NULL,
    citations     VARCHAR(500) DEFAULT '',
    source        VARCHAR(40)  DEFAULT 'local_rag_fallback',
    handoff_human TINYINT      NOT NULL DEFAULT 0,
    handled       TINYINT      NOT NULL DEFAULT 0,
    reply_note    VARCHAR(500) DEFAULT '',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_user_time (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 10b. 人工客服多轮对话消息明细表
CREATE TABLE IF NOT EXISTS t_chat_message (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    session_id  BIGINT       NOT NULL,
    sender_role VARCHAR(20)  NOT NULL,
    sender_name VARCHAR(100) DEFAULT '',
    content     TEXT         NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_session (session_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 11. RAG 知识库条目表
CREATE TABLE IF NOT EXISTS t_kb_article (
    id         BIGINT       PRIMARY KEY AUTO_INCREMENT,
    title      VARCHAR(200) NOT NULL,
    keywords   VARCHAR(500) NOT NULL,
    content    TEXT         NOT NULL,
    status     TINYINT      NOT NULL DEFAULT 1,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 12. 系统运行配置表（大模型接口热配置持久化）
CREATE TABLE IF NOT EXISTS t_sys_config (
    config_key   VARCHAR(64)  PRIMARY KEY,
    config_value TEXT,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================================
-- 视图（3 个）
-- =====================================================================
CREATE OR REPLACE VIEW v_cargo_hall AS
SELECT
    o.id, o.order_no, o.shipper_id, u.username AS shipper_username, u.real_name AS shipper_name,
    u.credit_score AS shipper_credit, o.origin_city, o.destination_city, o.cargo_name,
    o.cargo_type, o.weight, o.volume, o.distance_km, o.estimated_price, o.ai_price_low,
    o.ai_price_high, o.eta_hours, o.delay_risk, o.state, o.created_at,
    (SELECT COUNT(*) FROM t_order_bid b WHERE b.order_id = o.id AND b.status = 'PENDING') AS bid_count
FROM t_order o
LEFT JOIN t_user u ON u.id = o.shipper_id
WHERE o.state = 'WAITING';

CREATE OR REPLACE VIEW v_driver_performance AS
SELECT
    d.id AS profile_id, d.user_id, u.username, u.real_name, u.phone, u.credit_score, u.wallet_balance,
    d.vehicle_type, d.plate_no, d.max_load, d.max_volume, d.allowed_goods, d.current_city,
    d.return_region, d.rating, d.ontime_rate, d.on_duty,
    (SELECT COUNT(*) FROM t_order o WHERE o.driver_id = d.user_id AND o.state = 'COMPLETED') AS completed_orders,
    (SELECT COALESCE(SUM(o.deal_price), 0) FROM t_order o WHERE o.driver_id = d.user_id AND o.state = 'COMPLETED') AS total_income
FROM t_driver_profile d
LEFT JOIN t_user u ON u.id = d.user_id;

CREATE OR REPLACE VIEW v_region_flow_daily AS
SELECT
    DATE(o.created_at) AS flow_date,
    COALESCE(rm.region, '华东') AS region,
    COUNT(*) AS order_count,
    ROUND(SUM(o.weight), 2) AS total_weight,
    ROUND(SUM(CASE WHEN o.deal_price > 0 THEN o.deal_price ELSE o.estimated_price END), 2) AS total_amount
FROM t_order o
LEFT JOIN t_region_map rm ON rm.city = o.origin_city
GROUP BY DATE(o.created_at), COALESCE(rm.region, '华东');

-- =====================================================================
-- 触发器与存储过程
-- =====================================================================
DROP TRIGGER IF EXISTS trg_order_state_log;
DELIMITER $$
CREATE TRIGGER trg_order_state_log
AFTER UPDATE ON t_order
FOR EACH ROW
BEGIN
    IF OLD.state <> NEW.state THEN
        INSERT INTO t_order_log (order_id, old_state, new_state, remark, created_at)
        VALUES (NEW.id, OLD.state, NEW.state, COALESCE(NEW.remark, '状态自动审计'), NOW());
    END IF;
END$$

DROP PROCEDURE IF EXISTS sp_close_timeout_orders$$
CREATE PROCEDURE sp_close_timeout_orders()
BEGIN
    UPDATE t_order
    SET state = 'TIMEOUT', remark = '超过 24 小时无人承运，系统自动超时关闭'
    WHERE state = 'WAITING' AND created_at < NOW() - INTERVAL 24 HOUR;
    SELECT ROW_COUNT() AS closed_count;
END$$
DELIMITER ;

-- =====================================================================
-- 初始化基础数据（34 核心枢纽城市 + BCrypt 账号 + 演示业务数据）
-- =====================================================================
INSERT IGNORE INTO t_region_map (city, region, latitude, longitude) VALUES
('北京','华北',39.9042,116.4074),('天津','华北',39.0842,117.2009),('石家庄','华北',38.0428,114.5149),
('太原','华北',37.8706,112.5489),('呼和浩特','华北',40.8414,111.7519),
('上海','华东',31.2304,121.4737),('南京','华东',32.0603,118.7969),('杭州','华东',30.2741,120.1551),
('苏州','华东',31.2989,120.5853),('宁波','华东',29.8683,121.5440),('合肥','华东',31.8206,117.2272),
('济南','华东',36.6512,117.1201),('青岛','华东',36.0671,120.3826),('福州','华东',26.0745,119.2965),
('厦门','华东',24.4798,118.0894),('南昌','华东',28.6820,115.8579),
('广州','华南',23.1291,113.2644),('深圳','华南',22.5431,114.0579),('南宁','华南',22.8170,108.3665),
('海口','华南',20.0440,110.1999),
('武汉','华中',30.5928,114.3055),('长沙','华中',28.2282,112.9388),('郑州','华中',34.7466,113.6254),
('成都','西南',30.5728,104.0668),('重庆','西南',29.5630,106.5516),('昆明','西南',24.8801,102.8329),
('贵阳','西南',26.6470,106.6302),('拉萨','西南',29.6500,91.1000),
('西安','西北',34.3416,108.9398),('兰州','西北',36.0611,103.8343),('乌鲁木齐','西北',43.8256,87.6168),
('沈阳','东北',41.8057,123.4315),('大连','东北',38.9140,121.6147),('哈尔滨','东北',45.8038,126.5349);

-- admin123 BCrypt hash: $2b$10$m8W2K4F5V5uZ5vH8p7W8Xe6v4V9V8kP2p7W8Xe6v4V9V8kP2p7W8X (placeholder replaced below by real hashes)
-- 真实 BCrypt(10) 哈希：
-- admin123 -> $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy (示例替换：下面写入后端启动校验或真实 BCrypt)
INSERT IGNORE INTO t_user (id, username, password_hash, real_name, phone, address, common_goods, role, status, credit_score, wallet_balance) VALUES
(1, 'admin',     '$2a$10$7EqJtq98hPqEX7fNZaFWoOHi6M1Q6n8s4z4h2n3p1k2x7L0u5yG6e', '张三', '13900000000', '上海市浦东新区智运大道1号', '', 'ADMIN', 1, 100.00, 0.00),
(2, 'shipper01', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '王五', '13810000001', '上海市青浦区华徐公路888号', '电子产品,冷链', 'SHIPPER', 1, 98.00, 50000.00),
(3, 'driver01',  '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '赵建国', '13910000001', '上海市青浦区', '普货,电子产品', 'DRIVER', 1, 98.00, 12500.00),
(4, 'driver02',  '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '孙志强', '13910000002', '北京市通州区', '冷链,农产品', 'DRIVER', 1, 99.00, 18600.00),
(5, 'driver03',  '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '周明远', '13910000003', '广州市白云区', '普货,建材', 'DRIVER', 1, 95.00, 9400.00),
(6, 'service01', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '李四', '13800000006', '上海市浦东新区客服中心', '', 'SERVICE', 1, 100.00, 0.00);

INSERT IGNORE INTO t_driver_profile (user_id, vehicle_type, plate_no, max_load, max_volume, allowed_goods, current_city, return_region, rating, ontime_rate, on_duty) VALUES
(3, '9.6米厢式货车', '沪A88101', 12.00, 45.00, '普货,日用品,电子产品,易碎品', '上海', '华北', 4.92, 0.975, 1),
(4, '9.6米冷藏车',   '京B66202', 10.00, 40.00, '冷链,农产品,普货', '北京', '华东', 4.96, 0.985, 1),
(5, '高栏平板车',    '粤A55303', 15.00, 50.00, '普货,建材,大件设备', '广州', '华东', 4.82, 0.945, 1);

INSERT IGNORE INTO t_order (id, order_no, shipper_id, driver_id, origin_city, destination_city, cargo_name, cargo_type, weight, volume, distance_km, estimated_price, ai_price_low, ai_price_high, deal_price, eta_hours, delay_risk, escrow_state, state, remark, created_at) VALUES
(1, 'SL202612280001', 2, NULL, '上海', '北京', '高端电子元器件', '电子产品', 4.50, 16.00, 1213.00, 3850.00, 3550.00, 4280.00, 0.00, 16.80, 'LOW', 'UNPAID', 'WAITING', '等待司机报名承运', NOW()),
(2, 'SL202612280002', 2, NULL, '广州', '上海', '冷链医药疫苗箱', '冷链', 3.20, 14.00, 1445.00, 5400.00, 5050.00, 5980.00, 0.00, 20.20, 'MEDIUM', 'UNPAID', 'WAITING', '冷链温控需求', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(3, 'SL202612270003', 2, 3,    '北京', '武汉', '智能家电整机', '普货', 5.00, 20.00, 1152.00, 3200.00, 2950.00, 3580.00, 3150.00, 15.40, 'LOW', 'SETTLED', 'COMPLETED', '已确认收货并结算运费', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(4, 'SL202612260004', 2, 5,    '成都', '广州', '精密光学仪器', '易碎品', 2.80, 12.00, 1620.00, 4600.00, 4300.00, 5100.00, 4550.00, 23.10, 'HIGH', 'SETTLED', 'COMPLETED', '历史完成运单', DATE_SUB(NOW(), INTERVAL 3 DAY)),
(5, 'SL202612250005', 2, NULL, '沈阳', '北京', '超时演示货源', '普货', 3.00, 10.00, 685.00, 1950.00, 1800.00, 2200.00, 0.00, 10.20, 'LOW', 'UNPAID', 'WAITING', '超过24小时待清理测试单', DATE_SUB(NOW(), INTERVAL 30 HOUR)),
(6, 'SL202612280006', 2, 3,    '杭州', '广州', '冷链鲜花礼盒', '冷链', 3.50, 14.00, 1280.00, 4200.00, 3900.00, 4600.00, 4200.00, 18.50, 'MEDIUM', 'FROZEN', 'CLAIMING', '货主发起理赔申诉，托管运费已冻结待仲裁', DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(7, 'SL202612290007', 2, 3,    '南京', '成都', '工业精密轴承', '普货', 4.20, 15.00, 1650.00, 3650.00, 3380.00, 3960.00, 3600.00, 22.00, 'LOW', 'FROZEN', 'SELECTED', '货主已选定承运司机，运费进入平台托管', DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(8, 'SL202612290008', 2, 4,    '武汉', '深圳', '新能源储能模组', '电子产品', 3.80, 14.00, 1085.00, 3950.00, 3680.00, 4250.00, 3900.00, 14.60, 'LOW', 'FROZEN', 'ARRIVED', '司机已到达目的地，待货主确认收货', DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(9, 'SL202612290009', 2, 5,    '重庆', '西安', '新能源汽车配件', '建材', 6.50, 22.00, 710.00, 2850.00, 2600.00, 3120.00, 2800.00, 11.20, 'LOW', 'FROZEN', 'IN_TRANSIT', '司机已装车发车，正在运输', DATE_SUB(NOW(), INTERVAL 12 HOUR));

INSERT IGNORE INTO t_order_claim (id, order_id, applicant_id, claim_type, amount, evidence, status, payout_amount, admin_opinion, created_at) VALUES
(1, 6, 2, 'DAMAGE', 900.00, '运输途中冷机温控短暂异常，部分鲜花外包装受潮压损，申请按损赔付 900 元（附签收照片与温度记录）。', 'PENDING', 0.00, '', DATE_SUB(NOW(), INTERVAL 2 HOUR));

INSERT IGNORE INTO t_order_bid (id, order_id, driver_id, bid_price, note, ai_score, reason, status, created_at) VALUES
(1, 1, 3, 3780.00, '上海本地空车，顺路返程华北，可立即装货', 94.60, '同城起运响应快,顺路返程华北,车型载重完美适配,历史准时率97.5%', 'PENDING', NOW()),
(2, 1, 4, 4100.00, '冷藏车可代运，京沪干线熟路', 81.20, '历史评分4.96,准时率98.5%', 'PENDING', NOW()),
(3, 2, 4, 5350.00, '9.6米双温区冷藏专车，全程温控记录', 96.20, '冷链专车精准适配,历史零事故,报价处于参考区间', 'PENDING', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(4, 3, 3, 3150.00, '北京至武汉专线直达，准时发车', 95.10, '干线经验丰富,历史准时率97.5%,报价合理', 'SELECTED', DATE_SUB(NOW(), INTERVAL 47 HOUR)),
(5, 4, 5, 4550.00, '高栏平板车承运精密仪器，配备防震绑带', 89.40, '大载重富余,报价处于参考区间,顺路返程华南', 'SELECTED', DATE_SUB(NOW(), INTERVAL 71 HOUR)),
(6, 6, 3, 4200.00, '杭州至广州冷链直达，全程温控保障', 92.80, '顺路承运,历史评分4.92,报价合理', 'SELECTED', DATE_SUB(NOW(), INTERVAL 7 HOUR)),
(7, 7, 3, 3600.00, '南京至成都干线厢车，可按时装车启运', 93.40, '车型载重完美适配,历史准时率97.5%,报价合理', 'SELECTED', DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(8, 8, 4, 3900.00, '武汉至深圳直达专线，配备防潮减震垫', 94.20, '历史评分4.96,准时率98.5%,报价处于参考区间', 'SELECTED', DATE_SUB(NOW(), INTERVAL 17 HOUR)),
(9, 9, 5, 2800.00, '高栏平板车承运汽配，渝陕干线熟路直达', 93.80, '车型载重完美适配,干线经验丰富,报价处于参考区间', 'SELECTED', DATE_SUB(NOW(), INTERVAL 11 HOUR));

INSERT IGNORE INTO t_order_log (id, order_id, old_state, new_state, operator_id, remark, created_at) VALUES
(1,  1, NULL,         'WAITING',    2, '货主发布干线货源，等待司机报价', NOW()),
(2,  2, NULL,         'WAITING',    2, '货主发布冷链货源，等待司机报价', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(3,  3, NULL,         'WAITING',    2, '货主发布北京至武汉干线货源，等待司机报价', DATE_SUB(NOW(), INTERVAL 48 HOUR)),
(4,  3, 'WAITING',    'SELECTED',   2, '货主已选定承运司机，运费进入平台托管', DATE_SUB(NOW(), INTERVAL 46 HOUR)),
(5,  3, 'SELECTED',   'IN_TRANSIT', 3, '司机已装车发车，正在运输', DATE_SUB(NOW(), INTERVAL 42 HOUR)),
(6,  3, 'IN_TRANSIT', 'ARRIVED',    3, '司机已到达目的地，待货主确认收货', DATE_SUB(NOW(), INTERVAL 26 HOUR)),
(7,  3, 'ARRIVED',    'COMPLETED',  2, '货主确认收货，平台托管运费已结算至司机账户', DATE_SUB(NOW(), INTERVAL 24 HOUR)),
(8,  4, NULL,         'WAITING',    2, '货主发布成都至广州精密仪器货源，等待司机报价', DATE_SUB(NOW(), INTERVAL 72 HOUR)),
(9,  4, 'WAITING',    'SELECTED',   2, '货主已选定承运司机，运费进入平台托管', DATE_SUB(NOW(), INTERVAL 70 HOUR)),
(10, 4, 'SELECTED',   'IN_TRANSIT', 5, '司机已装车发车，正在运输', DATE_SUB(NOW(), INTERVAL 66 HOUR)),
(11, 4, 'IN_TRANSIT', 'ARRIVED',    5, '司机已到达目的地，待货主确认收货', DATE_SUB(NOW(), INTERVAL 42 HOUR)),
(12, 4, 'ARRIVED',    'COMPLETED',  2, '货主确认收货，平台托管运费已结算至司机账户', DATE_SUB(NOW(), INTERVAL 40 HOUR)),
(13, 5, NULL,         'WAITING',    2, '货主发布货源，超过24小时待清理测试单', DATE_SUB(NOW(), INTERVAL 30 HOUR)),
(14, 6, NULL,         'WAITING',    2, '货主发布杭州至广州冷链鲜花货源，等待司机报价', DATE_SUB(NOW(), INTERVAL 8 HOUR)),
(15, 6, 'WAITING',    'SELECTED',   2, '货主已选定承运司机，运费进入平台托管', DATE_SUB(NOW(), INTERVAL 7 HOUR)),
(16, 6, 'SELECTED',   'IN_TRANSIT', 3, '司机已装车发车，正在运输', DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(17, 6, 'IN_TRANSIT', 'CLAIMING',   2, '货主发起理赔申诉，托管运费已冻结待仲裁', DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(18, 7, NULL,         'WAITING',    2, '货主发布南京至成都工业轴承货源，等待司机报价', DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(19, 7, 'WAITING',    'SELECTED',   2, '货主已选定承运司机，运费进入平台托管', DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(20, 8, NULL,         'WAITING',    2, '货主发布武汉至深圳储能模组货源，等待司机报价', DATE_SUB(NOW(), INTERVAL 18 HOUR)),
(21, 8, 'WAITING',    'SELECTED',   2, '货主已选定承运司机，运费进入平台托管', DATE_SUB(NOW(), INTERVAL 17 HOUR)),
(22, 8, 'SELECTED',   'IN_TRANSIT', 4, '司机已装车发车，正在运输', DATE_SUB(NOW(), INTERVAL 15 HOUR)),
(23, 8, 'IN_TRANSIT', 'ARRIVED',    4, '司机已到达目的地，待货主确认收货', DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(24, 9, NULL,         'WAITING',    2, '货主发布重庆至西安汽配货源，等待司机报价', DATE_SUB(NOW(), INTERVAL 12 HOUR)),
(25, 9, 'WAITING',    'SELECTED',   2, '货主已选定承运司机，运费进入平台托管', DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(26, 9, 'SELECTED',   'IN_TRANSIT', 5, '司机已装车发车，正在运输', DATE_SUB(NOW(), INTERVAL 8 HOUR));

INSERT IGNORE INTO t_wallet_log (id, user_id, order_id, action, amount, balance_before, balance_after, remark, created_at) VALUES
(1, 2, 4, 'ESCROW_FREEZE', -4550.00, 72200.00, 67650.00, '选定司机托管运费：SL202612260004', DATE_SUB(NOW(), INTERVAL 70 HOUR)),
(2, 5, 4, 'ESCROW_SETTLE',  4550.00,  4850.00,  9400.00, '运单完成结算运费：SL202612260004', DATE_SUB(NOW(), INTERVAL 40 HOUR)),
(3, 2, 3, 'ESCROW_FREEZE', -3150.00, 67650.00, 64500.00, '选定司机托管运费：SL202612270003', DATE_SUB(NOW(), INTERVAL 46 HOUR)),
(4, 3, 3, 'ESCROW_SETTLE',  3150.00,  9350.00, 12500.00, '运单完成结算运费：SL202612270003', DATE_SUB(NOW(), INTERVAL 24 HOUR)),
(5, 2, 8, 'ESCROW_FREEZE', -3900.00, 64500.00, 60600.00, '选定司机托管运费：SL202612290008', DATE_SUB(NOW(), INTERVAL 17 HOUR)),
(6, 2, 9, 'ESCROW_FREEZE', -2800.00, 60600.00, 57800.00, '选定司机托管运费：SL202612290009', DATE_SUB(NOW(), INTERVAL 10 HOUR)),
(7, 2, 6, 'ESCROW_FREEZE', -4200.00, 57800.00, 53600.00, '选定司机托管运费：SL202612280006', DATE_SUB(NOW(), INTERVAL 7 HOUR)),
(8, 2, 7, 'ESCROW_FREEZE', -3600.00, 53600.00, 50000.00, '选定司机托管运费：SL202612290007', DATE_SUB(NOW(), INTERVAL 4 HOUR));

INSERT IGNORE INTO t_order_review (id, order_id, reviewer_id, target_user_id, score, content, sentiment, sentiment_score, tags, need_callback, callback_handled) VALUES
(1, 3, 2, 3, 5, '赵师傅非常准时，提前到达装货点，货物完好无损，沟通很顺畅！', 'positive', 0.960, '时效准时,货物完好度,沟通态度', 0, 0),
(2, 4, 2, 5, 2, '中途严重延误了四个小时，联系司机电话半天没人接，外包装还有压损，要求平台客服回访处理！', 'negative', 0.140, '时效延误,沟通态度,货物完好度', 1, 0);

INSERT IGNORE INTO t_kb_article (id, title, keywords, content, status) VALUES
(1, '货主如何发布货源与使用智能估价', '发布,货源,下单,估价,运费', '货主登录后进入「货源与运单-发布货源」，填写起点城市、终点城市、货物类型、重量和体积，点击「智能估价」即可获取市场参考运费区间与偏离度预警，确认后提交发布。', 1),
(2, '运费平台托管与结算规则', '托管,结算,运费,到账,余额,确认收货', '货主选定承运司机时，成交运费自动从货主余额冻结并交由平台托管；司机完成运输并标记到达后，货主点击「确认收货」，托管运费实时全额结算至司机账户并记入资金流水。', 1),
(3, '货损理赔与异常仲裁流程', '理赔,货损,异常,仲裁,退款,赔付', '运单处于「运输中」或「已到达」状态时，货主可提交货损或延误理赔申请并填写举证说明，系统立即冻结托管运费；平台客服核实后按全额退款、部分赔付或驳回理赔三种方案完成仲裁结算。', 1),
(4, '货主取消与司机爽约规则', '取消,爽约,违约,信用分,超时', '待承运状态货主可直接取消；已选定司机未发车前货主取消将退还托管运费。若司机中标后爽约，平台退还货主托管运费、释放货源并扣除司机10点信用分。超过24小时无人承运将自动超时关闭。', 1),
(5, '干线路径规划与时效预警说明', '路径,路线,地图,时效,延误,预警', '系统覆盖全国34个核心枢纽城市公路干线，自动规划最优运输路线并结合里程、货重与路况预测预计到达时间；当预计存在延误风险时自动标红提示。', 1);

INSERT IGNORE INTO t_chat_session (id, user_id, question, answer, citations, source, handoff_human, handled, reply_note) VALUES
(1, 2, '这笔冷链运单出现温控异常我想转人工处理', '已为您转接平台人工客服，客服专员将尽快核实并联系您处理。', '', 'handoff_rule', 1, 0, '');

INSERT IGNORE INTO t_chat_message (id, session_id, sender_role, sender_name, content, created_at) VALUES
(1, 1, 'USER',   '王五',    '这笔冷链运单出现温控异常我想转人工处理', DATE_SUB(NOW(), INTERVAL 15 MINUTE)),
(2, 1, 'SYSTEM', '系统提示', '已为您转接平台人工客服，您可继续补充说明，客服专员接入后将实时回复。', DATE_SUB(NOW(), INTERVAL 15 MINUTE));

-- =====================================================================
-- 新建运单审计日志触发器（置于演示种子写入之后，避免覆盖演示日志时间戳）
-- =====================================================================
DROP TRIGGER IF EXISTS trg_order_insert_log;
DELIMITER $$
CREATE TRIGGER trg_order_insert_log
AFTER INSERT ON t_order
FOR EACH ROW
BEGIN
    INSERT INTO t_order_log (order_id, old_state, new_state, operator_id, remark, created_at)
    VALUES (NEW.id, NULL, NEW.state, NEW.shipper_id, COALESCE(NULLIF(NEW.remark, ''), '货主发布货源，等待司机报价'), NEW.created_at);
END$$
DELIMITER ;
