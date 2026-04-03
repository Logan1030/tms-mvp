-- TMS 跨境物流系统 - 数据库初始化脚本
-- 数据库名: tms_db

CREATE DATABASE IF NOT EXISTS tms_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE tms_db;

-- ----------------------------
-- 1. 用户表 (tms_user)
-- ----------------------------
CREATE TABLE IF NOT EXISTS tms_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(加密存储)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '电话',
    role VARCHAR(20) DEFAULT 'OPERATOR' COMMENT '角色: ADMIN/OPERATOR',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/DISABLED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 插入默认管理员
INSERT INTO tms_user (username, password, real_name, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 'ADMIN', 'ACTIVE');

-- ----------------------------
-- 2. 承运商表 (tms_carrier)
-- ----------------------------
CREATE TABLE IF NOT EXISTS tms_carrier (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '承运商名称',
    contact_name VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(255) COMMENT '地址',
    license_no VARCHAR(50) COMMENT '资质证照号',
    status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/DISABLED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='承运商表';

-- 插入示例承运商
INSERT INTO tms_carrier (name, contact_name, contact_phone, address, license_no, status) VALUES
('顺达物流', '张三', '13800138001', '上海市浦东新区物流园区', 'SD20240001', 'ACTIVE'),
('快捷货运', '李四', '13800138002', '北京市朝阳区货运中心', 'KJ20240002', 'ACTIVE');

-- ----------------------------
-- 3. 订单表 (tms_order)
-- ----------------------------
CREATE TABLE IF NOT EXISTS tms_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单号',
    shipper_name VARCHAR(100) NOT NULL COMMENT '发货人姓名',
    shipper_phone VARCHAR(20) COMMENT '发货人电话',
    shipper_address VARCHAR(255) COMMENT '发货人地址',
    consignee_name VARCHAR(100) NOT NULL COMMENT '收货人姓名',
    consignee_phone VARCHAR(20) COMMENT '收货人电话',
    consignee_address VARCHAR(255) COMMENT '收货人地址',
    goods_desc VARCHAR(500) COMMENT '货物描述',
    weight DECIMAL(10,2) COMMENT '重量(kg)',
    volume DECIMAL(10,3) COMMENT '体积(m³)',
    pieces INT DEFAULT 1 COMMENT '件数',
    status VARCHAR(20) DEFAULT 'CREATED' COMMENT '状态: CREATED/AUDITED/ASSIGNED/IN_TRANSIT/DELIVERED/REJECTED',
    carrier_id BIGINT COMMENT '承运商ID',
    carrier_name VARCHAR(100) COMMENT '承运商名称',
    vehicle_no VARCHAR(50) COMMENT '车牌号',
    driver_phone VARCHAR(20) COMMENT '司机电话',
    estimated_delivery DATETIME COMMENT '预计送达时间',
    actual_delivery DATETIME COMMENT '实际送达时间',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    created_by VARCHAR(50) COMMENT '创建人',
    INDEX idx_order_no (order_no),
    INDEX idx_status (status),
    INDEX idx_carrier_id (carrier_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 插入示例订单
INSERT INTO tms_order (order_no, shipper_name, shipper_phone, shipper_address, consignee_name, consignee_phone, consignee_address, goods_desc, weight, volume, pieces, status, created_by) VALUES
('TMS20260403001', '王五', '13900139001', '广州市天河区贸易中心', '赵六', '13900139002', '深圳市南山区科技园', '电子产品', 25.50, 0.500, 3, 'CREATED', 'admin'),
('TMS20260403002', '孙七', '13900139003', '杭州市西湖区仓库', '周八', '13900139004', '南京市玄武区商业街', '服装面料', 150.00, 2.000, 50, 'CREATED', 'admin');

-- ----------------------------
-- 4. 轨迹表 (tms_tracking)
-- ----------------------------
CREATE TABLE IF NOT EXISTS tms_tracking (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '订单ID',
    status VARCHAR(20) NOT NULL COMMENT '轨迹状态',
    location VARCHAR(200) COMMENT '位置',
    description VARCHAR(500) COMMENT '描述',
    operator VARCHAR(50) COMMENT '操作人',
    operate_time DATETIME NOT NULL COMMENT '操作时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id),
    INDEX idx_operate_time (operate_time),
    CONSTRAINT fk_tracking_order FOREIGN KEY (order_id) REFERENCES tms_order(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流轨迹表';

-- 插入示例轨迹
INSERT INTO tms_tracking (order_id, status, location, description, operator, operate_time) VALUES
(1, 'CREATED', '系统', '订单已创建', 'system', NOW()),
(2, 'CREATED', '系统', '订单已创建', 'system', NOW());

-- ----------------------------
-- 订单状态说明
-- ----------------------------
-- CREATED    - 已创建(待审核)
-- AUDITED    - 已审核(待分配)
-- ASSIGNED   - 已分配运力(待揽收)
-- IN_TRANSIT - 运输中
-- DELIVERED  - 已签收
-- REJECTED   - 已驳回

-- ----------------------------
-- 5. 异常表 (tms_order_exception)
-- ----------------------------
CREATE TABLE IF NOT EXISTS tms_order_exception (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL COMMENT '订单ID',
    exception_type VARCHAR(50) NOT NULL COMMENT '异常类型',
    description VARCHAR(500) COMMENT '异常描述',
    status VARCHAR(20) DEFAULT 'PENDING' COMMENT '处理状态: PENDING/RESOLVED',
    handler VARCHAR(50) COMMENT '处理人',
    handle_result VARCHAR(500) COMMENT '处理结果',
    handle_time DATETIME COMMENT '处理时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单异常表';

-- ----------------------------
-- 异常类型说明
-- ----------------------------
-- DAMAGE  - 货物损坏
-- RETAIN  - 滞留
-- REJECT  - 拒收
-- OTHER   - 其他

-- ----------------------------
-- 6. 操作日志表 (tms_operation_log)
-- ----------------------------
CREATE TABLE IF NOT EXISTS tms_operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '用户名',
    action VARCHAR(50) COMMENT '操作类型',
    target_type VARCHAR(50) COMMENT '目标类型',
    target_id BIGINT COMMENT '目标ID',
    detail TEXT COMMENT '操作详情',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_action (action),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ----------------------------
-- 角色说明
-- ----------------------------
-- ADMIN   - 管理员（全部权限）
-- OPERATOR - 运营（订单操作）
-- FINANCE - 财务（对账查看）

-- ----------------------------
-- 操作类型说明
-- ----------------------------
-- LOGIN        - 用户登录
-- LOGOUT       - 用户登出
-- CREATE_USER  - 创建用户
-- UPDATE_USER  - 更新用户
-- DELETE_USER  - 删除/禁用用户
-- CREATE_ORDER - 创建订单
-- UPDATE_ORDER - 更新订单
-- AUDIT_ORDER  - 审核订单
-- ASSIGN_ORDER - 分配运力
