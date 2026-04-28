DROP DATABASE IF EXISTS massage_cashier;
CREATE DATABASE massage_cashier DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE massage_cashier;

CREATE TABLE service_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL,
  category VARCHAR(40) NOT NULL,
  price DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  duration_minutes INT NOT NULL DEFAULT 60,
  status TINYINT NOT NULL DEFAULT 1,
  description VARCHAR(255),
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE room (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(60) NOT NULL,
  type VARCHAR(40) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'FREE',
  current_order_id BIGINT NULL,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE technician (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(40) NOT NULL,
  phone VARCHAR(30),
  skill VARCHAR(120),
  status VARCHAR(20) NOT NULL DEFAULT 'ON_DUTY',
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE member_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  member_no VARCHAR(40) NOT NULL,
  name VARCHAR(40) NOT NULL,
  phone VARCHAR(30) NOT NULL,
  level_name VARCHAR(40) NOT NULL DEFAULT '普通会员',
  balance DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  total_recharge DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  total_consume DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  status TINYINT NOT NULL DEFAULT 1,
  remark VARCHAR(255),
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  UNIQUE KEY uk_member_no (member_no),
  KEY idx_member_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE cashier_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(40) NOT NULL,
  member_id BIGINT NULL,
  member_name VARCHAR(40),
  room_id BIGINT NOT NULL,
  room_name VARCHAR(60) NOT NULL,
  technician_id BIGINT NOT NULL,
  technician_name VARCHAR(40) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
  total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  payable_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  paid_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  payment_method VARCHAR(30),
  remark VARCHAR(255),
  created_at DATETIME NOT NULL,
  paid_at DATETIME NULL,
  create_time DATETIME NOT NULL,
  update_time DATETIME NOT NULL,
  UNIQUE KEY uk_order_no (order_no),
  KEY idx_order_status (status),
  KEY idx_order_paid_at (paid_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE cashier_order_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  service_item_id BIGINT NOT NULL,
  service_name VARCHAR(80) NOT NULL,
  unit_price DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  quantity INT NOT NULL DEFAULT 1,
  duration_minutes INT NOT NULL DEFAULT 60,
  line_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  create_time DATETIME NOT NULL,
  KEY idx_item_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE payment_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  order_no VARCHAR(40) NOT NULL,
  member_id BIGINT NULL,
  amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  payment_method VARCHAR(30) NOT NULL,
  operator_name VARCHAR(40),
  paid_at DATETIME NOT NULL,
  remark VARCHAR(255),
  KEY idx_payment_order (order_id),
  KEY idx_payment_paid_at (paid_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE member_balance_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  member_id BIGINT NOT NULL,
  change_type VARCHAR(30) NOT NULL,
  amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  balance_after DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  related_order_id BIGINT NULL,
  remark VARCHAR(255),
  create_time DATETIME NOT NULL,
  KEY idx_balance_member (member_id),
  KEY idx_balance_order (related_order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO service_item (name, category, price, duration_minutes, status, description, create_time, update_time) VALUES
('中式全身按摩', '全身按摩', 168.00, 60, 1, '基础放松护理', NOW(), NOW()),
('经络疏通', '理疗调理', 238.00, 90, 1, '肩颈腰背重点护理', NOW(), NOW()),
('足底按摩', '足疗', 98.00, 45, 1, '足底放松', NOW(), NOW()),
('精油SPA', 'SPA', 298.00, 90, 1, '精油护理', NOW(), NOW()),
('肩颈护理', '局部护理', 128.00, 45, 1, '肩颈重点放松', NOW(), NOW());

INSERT INTO room (name, type, status, current_order_id, create_time, update_time) VALUES
('101', '足疗房', 'FREE', NULL, NOW(), NOW()),
('102', '足疗房', 'FREE', NULL, NOW(), NOW()),
('201', 'SPA房', 'FREE', NULL, NOW(), NOW()),
('202', '理疗房', 'FREE', NULL, NOW(), NOW());

INSERT INTO technician (name, phone, skill, status, create_time, update_time) VALUES
('张师傅', '13800000001', '经络疏通,肩颈护理', 'ON_DUTY', NOW(), NOW()),
('李师傅', '13800000002', '足底按摩,中式按摩', 'ON_DUTY', NOW(), NOW()),
('王师傅', '13800000003', '精油SPA,全身按摩', 'ON_DUTY', NOW(), NOW());

INSERT INTO member_user (member_no, name, phone, level_name, balance, total_recharge, total_consume, status, remark, create_time, update_time) VALUES
('MB10001', '陈女士', '13900000001', '银卡会员', 500.00, 500.00, 0.00, 1, '常做肩颈', NOW(), NOW()),
('MB10002', '刘先生', '13900000002', '普通会员', 200.00, 200.00, 0.00, 1, '', NOW(), NOW());
