ALTER TABLE pms_product
  ADD COLUMN detail_image_url VARCHAR(500) NULL AFTER description,
  ADD COLUMN detail_content VARCHAR(2000) NULL AFTER detail_image_url;
