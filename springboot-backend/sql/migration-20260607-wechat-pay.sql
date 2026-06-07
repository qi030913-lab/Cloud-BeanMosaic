USE pearl_shop;

SET @schema_name = DATABASE();

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'ums_user'
      AND column_name = 'openid'
  ),
  'SELECT 1',
  'ALTER TABLE ums_user ADD COLUMN openid VARCHAR(64) NOT NULL DEFAULT '''' AFTER id'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'ums_user'
      AND column_name = 'unionid'
  ),
  'SELECT 1',
  'ALTER TABLE ums_user ADD COLUMN unionid VARCHAR(64) NULL AFTER openid'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE ums_user
SET openid = CONCAT('legacy-openid-', id)
WHERE openid = '' OR openid IS NULL;

UPDATE ums_user u
JOIN (
  SELECT openid
  FROM ums_user
  WHERE openid IS NOT NULL AND openid <> ''
  GROUP BY openid
  HAVING COUNT(*) > 1
) dup ON dup.openid = u.openid
SET u.openid = CONCAT('legacy-openid-', u.id);

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.statistics
    WHERE table_schema = @schema_name
      AND table_name = 'ums_user'
      AND index_name = 'uk_ums_user_openid'
  ),
  'SELECT 1',
  'ALTER TABLE ums_user ADD UNIQUE KEY uk_ums_user_openid (openid)'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'pay_transaction'
      AND column_name = 'prepay_id'
      AND is_nullable = 'YES'
  ),
  'SELECT 1',
  'ALTER TABLE pay_transaction MODIFY COLUMN prepay_id VARCHAR(128) NULL'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'pay_transaction'
      AND column_name = 'openid'
  ),
  'SELECT 1',
  'ALTER TABLE pay_transaction ADD COLUMN openid VARCHAR(64) NULL AFTER order_no'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'pay_transaction'
      AND column_name = 'trade_state'
  ),
  'SELECT 1',
  'ALTER TABLE pay_transaction ADD COLUMN trade_state VARCHAR(32) NULL AFTER pay_status'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'pay_transaction'
      AND column_name = 'success_time'
  ),
  'SELECT 1',
  'ALTER TABLE pay_transaction ADD COLUMN success_time DATETIME NULL AFTER trade_state'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'pay_transaction'
      AND column_name = 'notify_time'
  ),
  'SELECT 1',
  'ALTER TABLE pay_transaction ADD COLUMN notify_time DATETIME NULL AFTER success_time'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.columns
    WHERE table_schema = @schema_name
      AND table_name = 'pay_transaction'
      AND column_name = 'notify_raw'
  ),
  'SELECT 1',
  'ALTER TABLE pay_transaction ADD COLUMN notify_raw LONGTEXT NULL AFTER notify_time'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.statistics
    WHERE table_schema = @schema_name
      AND table_name = 'pay_transaction'
      AND index_name = 'uk_pay_transaction_transaction_no'
  ),
  'SELECT 1',
  'ALTER TABLE pay_transaction ADD UNIQUE KEY uk_pay_transaction_transaction_no (transaction_no)'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
  EXISTS (
    SELECT 1
    FROM information_schema.statistics
    WHERE table_schema = @schema_name
      AND table_name = 'pay_transaction'
      AND index_name = 'idx_pay_transaction_openid'
  ),
  'SELECT 1',
  'ALTER TABLE pay_transaction ADD KEY idx_pay_transaction_openid (openid)'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
