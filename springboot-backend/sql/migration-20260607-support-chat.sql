USE pearl_shop;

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
