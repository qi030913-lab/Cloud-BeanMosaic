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
VALUES ('admin', '$2a$10$bg0F7lCT8VEQfJ5yl4jX6uNiG99nmCaTKtyfO3O5OVwOB1p5MNDoS', '系统管理员', 'SUPER_ADMIN', 1)
ON DUPLICATE KEY UPDATE
  password = VALUES(password),
  display_name = VALUES(display_name),
  role_code = VALUES(role_code),
  status = VALUES(status);

INSERT INTO ums_user (id, nickname, phone, city, order_count, level)
VALUES
  (1, '豆豆手作用户', '13800001234', '上海', 12, '普通会员'),
  (2, '拼豆小屋', '13900005555', '杭州', 8, '高频复购'),
  (3, '像素创作社', '13712344321', '苏州', 18, '核心客户')
ON DUPLICATE KEY UPDATE
  nickname = VALUES(nickname),
  phone = VALUES(phone),
  city = VALUES(city),
  order_count = VALUES(order_count),
  level = VALUES(level);

INSERT INTO pms_category (category_code, name, description, sort_order)
VALUES
  ('must', '必选商品', '新手推荐', 1),
  ('tools', '豆针工具', '辅助工具', 2),
  ('sorted', '已收纳拼豆', '即拿即用', 3),
  ('unsorted', '未收纳拼豆', '补货常用', 4),
  ('labels', '纯豆+色号贴', '单色补充', 5),
  ('tones', '9大色系补装', '热门色卡', 6),
  ('special', '黑白透肤补装', '特殊色系', 7)
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  description = VALUES(description),
  sort_order = VALUES(sort_order);

INSERT INTO pms_product (product_code, category_code, name, description, detail_image_url, detail_content, price, stock, sales, tag, on_sale)
VALUES
  ('must-1', 'must', 'B色系补装（32包）', '基础配色覆盖高，适合补库存', 'https://images.unsplash.com/photo-1513475382585-d06e58bcb0e0?auto=format&fit=crop&w=1200&q=80', 'B色系 32 包，每包约 10g，适合做绿色与青色系作品的主力补货。\n\n色系跨度大，适合人物服饰、植物、湖水和像素背景搭配。', 32.00, 128, 316, '热销组合', 1),
  ('must-2', 'must', 'C色系补装（29包）', '常用冷色系，新手搭配更轻松', 'https://images.unsplash.com/photo-1521572267360-ee0c2909d518?auto=format&fit=crop&w=1200&q=80', 'C色系偏冷色调，适合天空、海洋、玻璃和科技感拼豆作品。\n\n新手搭配压力小，做渐变也更顺手。', 29.00, 76, 188, '新手友好', 1),
  ('must-3', 'must', 'D色系补装（26包）', '深色系集中补充，适合细节阴影', 'https://images.unsplash.com/photo-1515377905703-c4788e51af15?auto=format&fit=crop&w=1200&q=80', 'D色系以深色和过渡色为主，适合轮廓、阴影和立体细节补充。\n\n角色发丝、建筑边缘和夜景题材都很常用。', 26.00, 53, 146, '活动推荐', 1),
  ('must-4', 'must', 'E色系补装（24包）', '粉紫色系常用套组，少女系作品高频', 'https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=1200&q=80', 'E色系偏粉紫，适合甜品、花束、头像和梦幻风格作品。\n\n适合做高频少女配色库存。', 24.00, 31, 94, '粉系热卖', 1),
  ('tool-1', 'tools', '豆针基础装', '常规点豆工具，一套可长期使用', 'https://images.unsplash.com/photo-1581547848533-4fcff8aa20e4?auto=format&fit=crop&w=1200&q=80', '基础豆针工具，适合铺豆、微调和局部补位。\n\n新手入门和日常补工具都很合适。', 6.50, 9, 520, '工具', 1),
  ('tool-2', 'tools', '镊子精细装', '适合精细挪豆与局部修正', 'https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=1200&q=80', '尖头镊子更适合细节调整、局部修正和成品检查。\n\n处理小面积错位时会轻松很多。', 8.80, 12, 204, '细节必备', 1),
  ('sorted-1', 'sorted', '已收纳暖色拼豆套装', '按色号分装完成，拿到即可直接创作', 'https://images.unsplash.com/photo-1511988617509-a57c8a288659?auto=format&fit=crop&w=1200&q=80', '暖色拼豆已经按色号完成收纳，开盒即可创作。\n\n适合赶单、上课和线下活动现场使用。', 45.00, 25, 60, '收纳完成', 1),
  ('unsorted-1', 'unsorted', '未收纳基础拼豆混装', '适合一次性补货，性价比高', 'https://images.unsplash.com/photo-1526721940322-10fb6e3ae94a?auto=format&fit=crop&w=1200&q=80', '基础混装适合一次性补大量库存。\n\n适合有自有收纳体系的老用户。', 28.00, 56, 121, '补货装', 1),
  ('labels-1', 'labels', '纯豆+色号贴基础包', '单色补充，适合色号管理', 'https://images.unsplash.com/photo-1512436991641-6745cdb1723f?auto=format&fit=crop&w=1200&q=80', '单色补充搭配色号贴，适合整理现有库存和做补货标记。\n\n方便工作室做长期色号管理。', 18.00, 18, 278, '常备', 1),
  ('tones-1', 'tones', '9大色系综合补装', '覆盖高频创作场景，适合做主力库存', 'https://images.unsplash.com/photo-1517292987719-0369a794ec0f?auto=format&fit=crop&w=1200&q=80', '9大色系统一打包，覆盖高频创作所需的主力颜色。\n\n适合工作室和高频复购用户做核心备货。', 69.00, 46, 154, '高复购', 1),
  ('special-1', 'special', '黑白透肤色补装', '用于人物高光、肤色和边缘勾勒', 'https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?auto=format&fit=crop&w=1200&q=80', '黑白透肤色适合人物高光、肤色过渡和边缘勾勒。\n\n做头像、Q版人物和插画风拼豆时非常实用。', 21.00, 22, 78, '特殊色', 1)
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
  (1, 1, '张三', '13800001234', '上海市', '上海市', '浦东新区', '张江高科技园区 XX 路 88 号 5 楼', 1);

INSERT INTO oms_order (id, order_no, user_id, total_amount, pay_amount, order_status, pay_status, source_type, receiver_name, receiver_phone, receiver_address, remark, pay_time, deliver_time, created_at, updated_at)
VALUES
  (1, '202606060001', 1, 45.00, 45.00, 0, 0, '首页分类页', '张三', '13800001234', '上海市浦东新区张江高科技园区 XX 路 88 号', '', NULL, NULL, '2026-06-06 21:20:00', NOW()),
  (2, '202606060002', 2, 58.00, 58.00, 2, 1, '老客复购', '李四', '13900005555', '上海市杨浦区国定东路 200 号', '', '2026-06-05 16:45:00', '2026-06-05 18:00:00', '2026-06-05 16:42:00', NOW()),
  (3, '202606060003', 3, 18.00, 18.00, 3, 1, '搜索入口', '王五', '13712344321', '上海市徐汇区桂平路 66 号', '', '2026-06-04 11:06:00', '2026-06-04 13:00:00', '2026-06-04 11:05:00', NOW()),
  (4, '202606060004', 1, 69.00, 69.00, 1, 1, '活动推荐', '赵六', '13699887766', '上海市长宁区天山路 168 号', '', '2026-06-06 18:22:00', NULL, '2026-06-06 18:20:00', NOW())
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
  (1, '202606060001', 'must-1', 'B色系补装（32包）', '热销组合', 32.00, 1),
  (1, '202606060001', 'tool-1', '豆针基础装', '工具', 6.50, 2),
  (2, '202606060002', 'must-2', 'C色系补装（29包）', '新手友好', 29.00, 2),
  (3, '202606060003', 'labels-1', '纯豆+色号贴基础包', '常备', 18.00, 1),
  (4, '202606060004', 'tones-1', '9大色系综合补装', '高复购', 69.00, 1);

INSERT INTO pay_transaction (order_no, prepay_id, transaction_no, pay_amount, pay_status)
VALUES
  ('202606060002', 'mock_prepay_202606060002', 'mock_txn_202606060002', 58.00, 1),
  ('202606060003', 'mock_prepay_202606060003', 'mock_txn_202606060003', 18.00, 1),
  ('202606060004', 'mock_prepay_202606060004', 'mock_txn_202606060004', 69.00, 1)
ON DUPLICATE KEY UPDATE
  prepay_id = VALUES(prepay_id),
  transaction_no = VALUES(transaction_no),
  pay_amount = VALUES(pay_amount),
  pay_status = VALUES(pay_status),
  updated_at = NOW();
