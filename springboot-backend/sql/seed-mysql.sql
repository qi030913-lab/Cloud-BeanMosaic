USE pearl_shop;

DELETE FROM pay_transaction
WHERE order_no IN ('202606060001', '202606060002', '202606060003', '202606060004');

DELETE FROM oms_order_item
WHERE order_no IN ('202606060001', '202606060002', '202606060003', '202606060004');

DELETE FROM oms_order
WHERE order_no IN ('202606060001', '202606060002', '202606060003', '202606060004');

DELETE FROM oms_cart
WHERE user_id IN (1, 2, 3);

INSERT INTO sys_admin (username, password, display_name, role_code, status)
VALUES ('admin', '$2a$10$bg0F7lCT8VEQfJ5yl4jX6uNiG99nmCaTKtyfO3O5OVwOB1p5MNDoS', 'System Admin', 'SUPER_ADMIN', 1)
ON DUPLICATE KEY UPDATE
  password = VALUES(password),
  display_name = VALUES(display_name),
  role_code = VALUES(role_code),
  status = VALUES(status);

INSERT INTO ums_user (id, openid, unionid, nickname, phone, city, order_count, level)
VALUES
  (1, 'legacy-openid-1', NULL, 'Bean Craft User', '13800001234', 'Shanghai', 12, 'Standard Member'),
  (2, 'legacy-openid-2', NULL, 'Pixel Studio', '13900005555', 'Hangzhou', 8, 'Repeat Buyer'),
  (3, 'legacy-openid-3', NULL, 'Color Workshop', '13712344321', 'Suzhou', 18, 'Key Account')
ON DUPLICATE KEY UPDATE
  openid = VALUES(openid),
  unionid = VALUES(unionid),
  nickname = VALUES(nickname),
  phone = VALUES(phone),
  city = VALUES(city),
  order_count = VALUES(order_count),
  level = VALUES(level);

INSERT INTO pms_category (category_code, name, description, sort_order)
VALUES
  ('must', 'Must Have', 'Starter recommendations', 1),
  ('tools', 'Tools', 'Helper tools', 2),
  ('sorted', 'Sorted Beads', 'Ready to use', 3),
  ('unsorted', 'Unsorted Beads', 'Common restock set', 4),
  ('labels', 'Labels', 'Single-color supplements', 5),
  ('tones', 'Tone Packs', 'Popular palettes', 6),
  ('special', 'Special Colors', 'Special color system', 7)
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  description = VALUES(description),
  sort_order = VALUES(sort_order);

INSERT INTO pms_product (product_code, category_code, name, description, detail_image_url, detail_content, price, stock, sales, tag, on_sale)
VALUES
  ('must-1', 'must', 'B Tone Pack (32 bags)', 'Core coverage for common combinations.', 'https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?auto=format&fit=crop&w=1200&q=80', 'B tone pack with 32 bags, suitable for frequent green and cyan projects.', 32.00, 128, 316, 'Best Seller', 1),
  ('must-2', 'must', 'C Tone Pack (29 bags)', 'Cold-tone pack friendly for starters.', 'https://images.unsplash.com/photo-1521572267360-ee0c2909d518?auto=format&fit=crop&w=1200&q=80', 'Balanced cold-tone pack for sky, sea and glass works.', 29.00, 76, 188, 'Starter Friendly', 1),
  ('must-3', 'must', 'D Tone Pack (26 bags)', 'Deep-tone refill for shadow details.', 'https://images.unsplash.com/photo-1515377905703-c4788e51af15?auto=format&fit=crop&w=1200&q=80', 'Useful for shadows, outlines and night-scene projects.', 26.00, 53, 146, 'Campaign Pick', 1),
  ('must-4', 'must', 'E Tone Pack (24 bags)', 'Pink-purple set for sweet themed work.', 'https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=1200&q=80', 'High-frequency palette for bouquet, dessert and portrait work.', 24.00, 31, 94, 'Pink Favorite', 1),
  ('tool-1', 'tools', 'Basic Pen Tool Set', 'Standard bead placement toolset.', 'https://images.unsplash.com/photo-1581547848533-4fcff8aa20e4?auto=format&fit=crop&w=1200&q=80', 'Useful for placement, micro adjustment and daily bead work.', 6.50, 9, 520, 'Tooling', 1),
  ('tool-2', 'tools', 'Precision Tweezer Set', 'Fine-tune tiny pieces and details.', 'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=1200&q=80', 'Helps with precise adjustments and final quality checks.', 8.80, 12, 204, 'Detail Essential', 1),
  ('sorted-1', 'sorted', 'Sorted Warm Palette Kit', 'Pre-sorted warm beads ready to use.', 'https://images.unsplash.com/photo-1511988617509-a57c8a288659?auto=format&fit=crop&w=1200&q=80', 'Open and start immediately for classes, rush jobs and workshops.', 45.00, 25, 60, 'Ready Stock', 1),
  ('unsorted-1', 'unsorted', 'Bulk Basic Mixed Beads', 'High value mixed refill option.', 'https://images.unsplash.com/photo-1526721940322-10fb6e3ae94a?auto=format&fit=crop&w=1200&q=80', 'Fits studios that already have their own sorting workflow.', 28.00, 56, 121, 'Restock Pack', 1),
  ('labels-1', 'labels', 'Label and Color Card Kit', 'Single-color refill with label cards.', 'https://images.unsplash.com/photo-1512436991641-6745cdb1723f?auto=format&fit=crop&w=1200&q=80', 'Good for organizing long-term color inventory.', 18.00, 18, 278, 'Always Needed', 1),
  ('tones-1', 'tones', 'Nine Tone Bundle', 'Popular all-in-one restock bundle.', 'https://images.unsplash.com/photo-1517292987719-0369a794ec0f?auto=format&fit=crop&w=1200&q=80', 'Covers the most common production color ranges.', 69.00, 46, 154, 'High Repeat', 1),
  ('special-1', 'special', 'Skin and Contrast Pack', 'Useful for highlights, skin and outlines.', 'https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=1200&q=80', 'Great for portraits and illustration style projects.', 21.00, 22, 78, 'Special Pick', 1)
ON DUPLICATE KEY UPDATE
  category_code = VALUES(category_code),
  name = VALUES(name),
  description = VALUES(description),
  detail_image_url = VALUES(detail_image_url),
  detail_content = VALUES(detail_content),
  price = VALUES(price),
  stock = VALUES(stock),
  sales = VALUES(sales),
  tag = VALUES(tag),
  on_sale = VALUES(on_sale);

DELETE FROM ums_address
WHERE id = 1;

INSERT INTO ums_address (id, user_id, receiver_name, receiver_phone, province, city, district, detail_address, is_default)
VALUES
  (1, 1, 'Zhang San', '13800001234', 'Shanghai', 'Shanghai', 'Pudong', 'Zhangjiang Road 88, Building 5', 1);

INSERT INTO oms_order (id, order_no, user_id, total_amount, pay_amount, order_status, pay_status, source_type, receiver_name, receiver_phone, receiver_address, remark, pay_time, deliver_time, created_at, updated_at)
VALUES
  (1, '202606060001', 1, 45.00, 45.00, 0, 0, 'home', 'Zhang San', '13800001234', 'Shanghai Pudong Zhangjiang Road 88, Building 5', '', NULL, NULL, '2026-06-06 21:20:00', NOW()),
  (2, '202606060002', 2, 58.00, 58.00, 2, 1, 'repeat', 'Li Si', '13900005555', 'Shanghai Yangpu Guoding East Road 200', '', '2026-06-05 16:45:00', '2026-06-05 18:00:00', '2026-06-05 16:42:00', NOW()),
  (3, '202606060003', 3, 18.00, 18.00, 3, 1, 'search', 'Wang Wu', '13712344321', 'Shanghai Xuhui Guiping Road 66', '', '2026-06-04 11:06:00', '2026-06-04 13:00:00', '2026-06-04 11:05:00', NOW()),
  (4, '202606060004', 1, 69.00, 69.00, 1, 1, 'campaign', 'Zhao Liu', '13699887766', 'Shanghai Changning Tianshan Road 168', '', '2026-06-06 18:22:00', NULL, '2026-06-06 18:20:00', NOW())
ON DUPLICATE KEY UPDATE
  user_id = VALUES(user_id),
  total_amount = VALUES(total_amount),
  pay_amount = VALUES(pay_amount),
  order_status = VALUES(order_status),
  pay_status = VALUES(pay_status),
  source_type = VALUES(source_type),
  receiver_name = VALUES(receiver_name),
  receiver_phone = VALUES(receiver_phone),
  receiver_address = VALUES(receiver_address),
  remark = VALUES(remark),
  pay_time = VALUES(pay_time),
  deliver_time = VALUES(deliver_time),
  updated_at = NOW();

INSERT INTO oms_order_item (order_id, order_no, product_code, product_name, product_tag, price, quantity)
VALUES
  (1, '202606060001', 'must-1', 'B Tone Pack (32 bags)', 'Best Seller', 32.00, 1),
  (1, '202606060001', 'tool-1', 'Basic Pen Tool Set', 'Tooling', 6.50, 2),
  (2, '202606060002', 'must-2', 'C Tone Pack (29 bags)', 'Starter Friendly', 29.00, 2),
  (3, '202606060003', 'labels-1', 'Label and Color Card Kit', 'Always Needed', 18.00, 1),
  (4, '202606060004', 'tones-1', 'Nine Tone Bundle', 'High Repeat', 69.00, 1);

INSERT INTO pay_transaction (order_no, openid, prepay_id, transaction_no, pay_amount, pay_status, trade_state, success_time, notify_time, notify_raw)
VALUES
  ('202606060002', 'legacy-openid-2', 'mock_prepay_202606060002', 'mock_txn_202606060002', 58.00, 1, 'SUCCESS', '2026-06-05 16:45:00', '2026-06-05 16:45:05', NULL),
  ('202606060003', 'legacy-openid-3', 'mock_prepay_202606060003', 'mock_txn_202606060003', 18.00, 1, 'SUCCESS', '2026-06-04 11:06:00', '2026-06-04 11:06:04', NULL),
  ('202606060004', 'legacy-openid-1', 'mock_prepay_202606060004', 'mock_txn_202606060004', 69.00, 1, 'SUCCESS', '2026-06-06 18:22:00', '2026-06-06 18:22:06', NULL)
ON DUPLICATE KEY UPDATE
  openid = VALUES(openid),
  prepay_id = VALUES(prepay_id),
  transaction_no = VALUES(transaction_no),
  pay_amount = VALUES(pay_amount),
  pay_status = VALUES(pay_status),
  trade_state = VALUES(trade_state),
  success_time = VALUES(success_time),
  notify_time = VALUES(notify_time),
  notify_raw = VALUES(notify_raw),
  updated_at = NOW();
