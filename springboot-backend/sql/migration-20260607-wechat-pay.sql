USE pearl_shop;

ALTER TABLE ums_user
  ADD COLUMN IF NOT EXISTS openid VARCHAR(64) NOT NULL DEFAULT '' AFTER id,
  ADD COLUMN IF NOT EXISTS unionid VARCHAR(64) NULL AFTER openid;

ALTER TABLE ums_user
  ADD UNIQUE KEY IF NOT EXISTS uk_ums_user_openid (openid);

ALTER TABLE pay_transaction
  MODIFY COLUMN prepay_id VARCHAR(128) NULL,
  ADD COLUMN IF NOT EXISTS openid VARCHAR(64) NULL AFTER order_no,
  ADD COLUMN IF NOT EXISTS trade_state VARCHAR(32) NULL AFTER pay_status,
  ADD COLUMN IF NOT EXISTS success_time DATETIME NULL AFTER trade_state,
  ADD COLUMN IF NOT EXISTS notify_time DATETIME NULL AFTER success_time,
  ADD COLUMN IF NOT EXISTS notify_raw LONGTEXT NULL AFTER notify_time;

ALTER TABLE pay_transaction
  ADD UNIQUE KEY IF NOT EXISTS uk_pay_transaction_transaction_no (transaction_no),
  ADD KEY IF NOT EXISTS idx_pay_transaction_openid (openid);

UPDATE ums_user
SET openid = CONCAT('legacy-openid-', id)
WHERE openid = '' OR openid IS NULL;
