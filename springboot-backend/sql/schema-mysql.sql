CREATE DATABASE IF NOT EXISTS pearl_shop
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE pearl_shop;

CREATE TABLE IF NOT EXISTS sys_admin (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password VARCHAR(128) NOT NULL,
  display_name VARCHAR(64) NOT NULL,
  role_code VARCHAR(64) NOT NULL,
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ums_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  openid VARCHAR(64) NOT NULL,
  unionid VARCHAR(64) NULL,
  nickname VARCHAR(64) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  city VARCHAR(64) NOT NULL,
  order_count INT NOT NULL DEFAULT 0,
  level VARCHAR(64) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_ums_user_openid (openid)
);

CREATE TABLE IF NOT EXISTS pms_category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_code VARCHAR(32) NOT NULL UNIQUE,
  name VARCHAR(64) NOT NULL,
  description VARCHAR(255) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pms_product (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_code VARCHAR(32) NOT NULL UNIQUE,
  category_code VARCHAR(32) NOT NULL,
  name VARCHAR(128) NOT NULL,
  description VARCHAR(255) NOT NULL,
  detail_image_url VARCHAR(500) NULL,
  detail_content VARCHAR(2000) NULL,
  price DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  sales INT NOT NULL DEFAULT 0,
  tag VARCHAR(64) NOT NULL,
  on_sale TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_pms_product_category_code (category_code),
  CONSTRAINT fk_pms_product_category_code FOREIGN KEY (category_code) REFERENCES pms_category(category_code)
);

CREATE TABLE IF NOT EXISTS ums_address (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  receiver_name VARCHAR(64) NOT NULL,
  receiver_phone VARCHAR(20) NOT NULL,
  province VARCHAR(64) NOT NULL,
  city VARCHAR(64) NOT NULL,
  district VARCHAR(64) NOT NULL,
  detail_address VARCHAR(255) NOT NULL,
  is_default TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_ums_address_user_id (user_id),
  CONSTRAINT fk_ums_address_user_id FOREIGN KEY (user_id) REFERENCES ums_user(id)
);

CREATE TABLE IF NOT EXISTS oms_cart (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  product_code VARCHAR(32) NOT NULL,
  quantity INT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_oms_cart_user_product (user_id, product_code),
  KEY idx_oms_cart_user_id (user_id),
  CONSTRAINT fk_oms_cart_user_id FOREIGN KEY (user_id) REFERENCES ums_user(id),
  CONSTRAINT fk_oms_cart_product_code FOREIGN KEY (product_code) REFERENCES pms_product(product_code)
);

CREATE TABLE IF NOT EXISTS oms_order (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL UNIQUE,
  user_id BIGINT NOT NULL,
  total_amount DECIMAL(10,2) NOT NULL,
  pay_amount DECIMAL(10,2) NOT NULL,
  order_status TINYINT NOT NULL,
  pay_status TINYINT NOT NULL,
  source_type VARCHAR(32) NOT NULL DEFAULT 'home',
  receiver_name VARCHAR(64) NOT NULL,
  receiver_phone VARCHAR(20) NOT NULL,
  receiver_address VARCHAR(255) NOT NULL,
  remark VARCHAR(255) NULL,
  logistics_company VARCHAR(64) NULL,
  logistics_no VARCHAR(64) NULL,
  pay_time DATETIME NULL,
  deliver_time DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_oms_order_user_id (user_id),
  KEY idx_oms_order_created_at (created_at),
  CONSTRAINT fk_oms_order_user_id FOREIGN KEY (user_id) REFERENCES ums_user(id)
);

CREATE TABLE IF NOT EXISTS oms_order_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  order_no VARCHAR(32) NOT NULL,
  product_code VARCHAR(32) NOT NULL,
  product_name VARCHAR(128) NOT NULL,
  product_tag VARCHAR(64) NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  quantity INT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_oms_order_item_order_id (order_id),
  KEY idx_oms_order_item_product_code (product_code),
  CONSTRAINT fk_oms_order_item_order_id FOREIGN KEY (order_id) REFERENCES oms_order(id),
  CONSTRAINT fk_oms_order_item_product_code FOREIGN KEY (product_code) REFERENCES pms_product(product_code)
);

CREATE TABLE IF NOT EXISTS pay_transaction (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL UNIQUE,
  openid VARCHAR(64) NULL,
  prepay_id VARCHAR(128) NULL,
  transaction_no VARCHAR(128) NULL,
  pay_amount DECIMAL(10,2) NOT NULL,
  pay_status TINYINT NOT NULL DEFAULT 0,
  trade_state VARCHAR(32) NULL,
  success_time DATETIME NULL,
  notify_time DATETIME NULL,
  notify_raw LONGTEXT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_pay_transaction_transaction_no (transaction_no),
  KEY idx_pay_transaction_openid (openid),
  CONSTRAINT fk_pay_transaction_order_no FOREIGN KEY (order_no) REFERENCES oms_order(order_no)
);

CREATE TABLE IF NOT EXISTS cs_conversation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  status VARCHAR(16) NOT NULL DEFAULT 'OPEN',
  last_message VARCHAR(1000) NOT NULL DEFAULT '',
  last_message_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  unread_user_count INT NOT NULL DEFAULT 0,
  unread_admin_count INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_cs_conversation_user_status (user_id, status),
  KEY idx_cs_conversation_last_message_at (last_message_at),
  CONSTRAINT fk_cs_conversation_user_id FOREIGN KEY (user_id) REFERENCES ums_user(id)
);

CREATE TABLE IF NOT EXISTS cs_message (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  conversation_id BIGINT NOT NULL,
  sender_type VARCHAR(16) NOT NULL,
  sender_id BIGINT NOT NULL,
  content VARCHAR(1000) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_cs_message_conversation_id_id (conversation_id, id),
  CONSTRAINT fk_cs_message_conversation_id FOREIGN KEY (conversation_id) REFERENCES cs_conversation(id)
);
