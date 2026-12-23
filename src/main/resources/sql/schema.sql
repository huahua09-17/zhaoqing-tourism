-- =============================================================================
-- 肇庆文旅 · 山水砚都 —— 数据库建表脚本 (schema.sql)
-- 兼容 H2 (MySQL 模式) 与 MySQL 8.0
-- 作者：何宇华 | 《Web应用开发综合实践》课程考查作品
-- =============================================================================

DROP TABLE IF EXISTS shop_order_item;
DROP TABLE IF EXISTS shop_order;
DROP TABLE IF EXISTS shop_cart;
DROP TABLE IF EXISTS shop_product;
DROP TABLE IF EXISTS visit_log;
DROP TABLE IF EXISTS notification;
DROP TABLE IF EXISTS sys_message_log;
DROP TABLE IF EXISTS guide_conversation;
DROP TABLE IF EXISTS guide_knowledge;
DROP TABLE IF EXISTS tour_booking;
DROP TABLE IF EXISTS attraction_comment;
DROP TABLE IF EXISTS user_favorite;
DROP TABLE IF EXISTS route_spot;
DROP TABLE IF EXISTS travel_route;
DROP TABLE IF EXISTS attraction;
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role_permission;
DROP TABLE IF EXISTS sys_permission;
DROP TABLE IF EXISTS sys_role;

-- 1. 角色表：ADMIN / CURATOR / TOURIST
CREATE TABLE sys_role (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(32)  NOT NULL UNIQUE,
    name        VARCHAR(64)  NOT NULL,
    description VARCHAR(255)
);

-- 2. 权限表（细粒度权限点）
CREATE TABLE sys_permission (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    code        VARCHAR(64)  NOT NULL UNIQUE,
    name        VARCHAR(64)  NOT NULL,
    group_name  VARCHAR(64)  NOT NULL,
    description VARCHAR(255)
);

-- 3. 角色-权限关联表（多对多）
CREATE TABLE sys_role_permission (
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES sys_role(id),
    CONSTRAINT fk_rp_perm FOREIGN KEY (permission_id) REFERENCES sys_permission(id)
);

-- 4. 用户表（password 为 BCrypt 密文）
CREATE TABLE sys_user (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(64)  NOT NULL UNIQUE,
    password      VARCHAR(120) NOT NULL,
    real_name     VARCHAR(64)  NOT NULL,
    email         VARCHAR(120),
    phone         VARCHAR(32),
    avatar        VARCHAR(255),
    bio           VARCHAR(255),
    status        VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE',
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_at DATETIME
);

-- 5. 用户-角色关联表（多对多）
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_ur_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_ur_role FOREIGN KEY (role_id) REFERENCES sys_role(id)
);

-- 6. 景点表
CREATE TABLE attraction (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(120) NOT NULL UNIQUE,
    district        VARCHAR(64)  NOT NULL,
    category        VARCHAR(64)  NOT NULL,
    level           VARCHAR(32)  NOT NULL DEFAULT 'AAA',
    summary         VARCHAR(500) NOT NULL,
    description     TEXT         NOT NULL,
    highlight       VARCHAR(500),
    address         VARCHAR(255) NOT NULL,
    open_time       VARCHAR(120) NOT NULL,
    ticket_price    DECIMAL(10,2) NOT NULL DEFAULT 0,
    duration_minutes INT          NOT NULL DEFAULT 120,
    best_season     VARCHAR(120),
    tags            VARCHAR(255),
    image_url       VARCHAR(255),
    rating          DECIMAL(2,1) NOT NULL DEFAULT 4.8,
    view_count      INT          NOT NULL DEFAULT 0,
    featured        BOOLEAN      NOT NULL DEFAULT FALSE,
    created_by      BIGINT,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_attraction_creator FOREIGN KEY (created_by) REFERENCES sys_user(id)
);

-- 7. 旅游线路表
CREATE TABLE travel_route (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(160) NOT NULL,
    subtitle       VARCHAR(255),
    days           INT          NOT NULL DEFAULT 1,
    theme          VARCHAR(64)  NOT NULL,
    difficulty     VARCHAR(32)  NOT NULL DEFAULT '轻松',
    price          DECIMAL(10,2) NOT NULL DEFAULT 0,
    description    TEXT,
    highlights     VARCHAR(500),
    cover_url      VARCHAR(255),
    created_by     BIGINT,
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_route_creator FOREIGN KEY (created_by) REFERENCES sys_user(id)
);

-- 8. 线路-景点关联表
CREATE TABLE route_spot (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    route_id      BIGINT NOT NULL,
    attraction_id BIGINT NOT NULL,
    day_no        INT    NOT NULL DEFAULT 1,
    sort_no       INT    NOT NULL DEFAULT 1,
    note          VARCHAR(255),
    CONSTRAINT fk_rs_route FOREIGN KEY (route_id) REFERENCES travel_route(id),
    CONSTRAINT fk_rs_spot  FOREIGN KEY (attraction_id) REFERENCES attraction(id)
);

-- 9. 用户收藏表
CREATE TABLE user_favorite (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       BIGINT NOT NULL,
    attraction_id BIGINT NOT NULL,
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_favorite UNIQUE (user_id, attraction_id),
    CONSTRAINT fk_fav_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_fav_spot FOREIGN KEY (attraction_id) REFERENCES attraction(id)
);

-- 10. 景点评论表
CREATE TABLE attraction_comment (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    attraction_id BIGINT NOT NULL,
    user_id       BIGINT NOT NULL,
    content       VARCHAR(1000) NOT NULL,
    rating        INT NOT NULL DEFAULT 5,
    status        VARCHAR(16) NOT NULL DEFAULT 'APPROVED',
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comment_spot FOREIGN KEY (attraction_id) REFERENCES attraction(id),
    CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
);

-- 11. 行程预约表
CREATE TABLE tour_booking (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_no    VARCHAR(40) NOT NULL UNIQUE,
    user_id       BIGINT NOT NULL,
    route_id      BIGINT NOT NULL,
    travel_date   DATE NOT NULL,
    people_count  INT NOT NULL DEFAULT 1,
    contact_name  VARCHAR(64) NOT NULL,
    contact_phone VARCHAR(32) NOT NULL,
    remark        VARCHAR(500),
    status        VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_booking_user  FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_booking_route FOREIGN KEY (route_id) REFERENCES travel_route(id)
);

-- 12. 智能导游「小庆」知识库表
CREATE TABLE guide_knowledge (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    category     VARCHAR(64)  NOT NULL,
    keywords     VARCHAR(255) NOT NULL,
    std_question VARCHAR(255) NOT NULL,
    answer       TEXT NOT NULL,
    attraction_id BIGINT,
    hit_count    INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_gk_spot FOREIGN KEY (attraction_id) REFERENCES attraction(id)
);

-- 13. 智能导游对话记录表
CREATE TABLE guide_conversation (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT,
    session_id      VARCHAR(80) NOT NULL,
    question        VARCHAR(1000) NOT NULL,
    answer          TEXT NOT NULL,
    intent          VARCHAR(64),
    matched_spot_id BIGINT,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_gc_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
);

-- 14. 消息中间件日志表（消息队列投递与消费可观测）
CREATE TABLE sys_message_log (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    message_id   VARCHAR(80) NOT NULL UNIQUE,
    topic        VARCHAR(80) NOT NULL,
    payload      VARCHAR(2000) NOT NULL,
    status       VARCHAR(16) NOT NULL DEFAULT 'SENT',
    consumer     VARCHAR(120),
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at DATETIME
);

-- 15. 站内通知表（异步消息消费结果）
CREATE TABLE notification (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL,
    title      VARCHAR(160) NOT NULL,
    content    VARCHAR(1000) NOT NULL,
    type       VARCHAR(32) NOT NULL DEFAULT 'SYSTEM',
    is_read    BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notice_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
);

-- 16. 浏览足迹表（个性化推荐依据）
CREATE TABLE visit_log (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id       BIGINT,
    attraction_id BIGINT NOT NULL,
    session_id    VARCHAR(80),
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_visit_spot FOREIGN KEY (attraction_id) REFERENCES attraction(id)
);

-- 17. 文旅商城商品表
CREATE TABLE shop_product (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(160) NOT NULL UNIQUE,
    category       VARCHAR(64)  NOT NULL,
    origin         VARCHAR(120) NOT NULL,
    summary        VARCHAR(500) NOT NULL,
    description    TEXT,
    price          DECIMAL(10,2) NOT NULL DEFAULT 0,
    original_price DECIMAL(10,2),
    stock          INT          NOT NULL DEFAULT 0,
    sales          INT          NOT NULL DEFAULT 0,
    image_url      VARCHAR(255),
    featured       BOOLEAN      NOT NULL DEFAULT FALSE,
    status         VARCHAR(16)  NOT NULL DEFAULT 'ACTIVE',
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 18. 购物车表
CREATE TABLE shop_cart (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity   INT    NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_cart_user_product UNIQUE (user_id, product_id),
    CONSTRAINT fk_cart_user    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES shop_product(id)
);

-- 19. 商城订单表
CREATE TABLE shop_order (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no       VARCHAR(40) NOT NULL UNIQUE,
    user_id        BIGINT NOT NULL,
    total_amount   DECIMAL(10,2) NOT NULL DEFAULT 0,
    receiver_name  VARCHAR(64)  NOT NULL,
    receiver_phone VARCHAR(32)  NOT NULL,
    address        VARCHAR(255) NOT NULL,
    remark         VARCHAR(500),
    status         VARCHAR(16)  NOT NULL DEFAULT 'PAID',
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_shop_order_user FOREIGN KEY (user_id) REFERENCES sys_user(id)
);

-- 20. 订单明细表
CREATE TABLE shop_order_item (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id      BIGINT NOT NULL,
    product_id    BIGINT NOT NULL,
    product_name  VARCHAR(160) NOT NULL,
    unit_price    DECIMAL(10,2) NOT NULL,
    quantity      INT NOT NULL,
    subtotal      DECIMAL(10,2) NOT NULL,
    image_url     VARCHAR(255),
    CONSTRAINT fk_oi_order   FOREIGN KEY (order_id) REFERENCES shop_order(id),
    CONSTRAINT fk_oi_product FOREIGN KEY (product_id) REFERENCES shop_product(id)
);

CREATE INDEX idx_attraction_category ON attraction(category);
CREATE INDEX idx_attraction_district ON attraction(district);
CREATE INDEX idx_comment_spot ON attraction_comment(attraction_id);
CREATE INDEX idx_booking_user ON tour_booking(user_id);
CREATE INDEX idx_guide_session ON guide_conversation(session_id);
CREATE INDEX idx_message_topic ON sys_message_log(topic);
CREATE INDEX idx_product_category ON shop_product(category);
CREATE INDEX idx_cart_user ON shop_cart(user_id);
CREATE INDEX idx_shop_order_user ON shop_order(user_id);
CREATE INDEX idx_order_item_order ON shop_order_item(order_id);
