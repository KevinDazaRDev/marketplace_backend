-- ============================================================
-- Initial seed data
-- Model: Item -> Pictures / Attributes / Variations
--        Variation -> Attributes / Picture mappings
-- ============================================================

-- ----------------------------
-- ITEM
-- ----------------------------
INSERT INTO items (
    id,
    site_id,
    status,
    domain_id,
    category_id,
    product_identifier,
    title,
    condition_value,
    sold_quantity,
    available_quantity,
    price_amount,
    currency_id,
    original_price_amount,
    discount_percent,
    seller_id,
    seller_nickname,
    seller_reputation,
    description_plain_text
) VALUES (
    'MLA-ITEM-0001',
    'MLA',
    'ACTIVE',
    'MLA-CELLPHONES',
    'MLA1055',
    'IPHONE-15-128-BLK',
    'iPhone 15 128GB Black',
    'NEW',
    24,
    150,
    1299.99,
    'USD',
    1499.99,
    13.33,
    'SELLER-001',
    'tech_store_ar',
    4.9,
    'Latest generation smartphone with high performance and premium camera system.'
);

-- ----------------------------
-- ITEM ATTRIBUTES (global)
-- ----------------------------
INSERT INTO item_attributes (attribute_order, name, value_name, item_id) VALUES
(0, 'BRAND', 'Apple', 'MLA-ITEM-0001'),
(1, 'MODEL', 'iPhone 15', 'MLA-ITEM-0001'),
(2, 'INTERNAL_STORAGE', '128 GB', 'MLA-ITEM-0001');

-- ----------------------------
-- ITEM PICTURES
-- ----------------------------
INSERT INTO item_pictures (picture_code, url, position, item_id) VALUES
('PIC-ITEM-0001-FRONT', 'https://cdn.example.com/items/MLA-ITEM-0001/front.jpg', 1, 'MLA-ITEM-0001'),
('PIC-ITEM-0001-BACK',  'https://cdn.example.com/items/MLA-ITEM-0001/back.jpg',  2, 'MLA-ITEM-0001'),
('PIC-ITEM-0001-SIDE',  'https://cdn.example.com/items/MLA-ITEM-0001/side.jpg',  3, 'MLA-ITEM-0001');

-- ----------------------------
-- ITEM VARIATIONS
-- ----------------------------
INSERT INTO item_variations (
    variation_order,
    variation_code,
    available_quantity,
    price_amount,
    original_price_amount,
    discount_percent,
    currency_id,
    title_override,
    product_identifier_override,
    description_plain_text_override,
    item_id
) VALUES
(0, 'VAR-ITEM-0001-BLACK-128', 80, 1299.99, 1499.99, 13.33, 'USD', 'iPhone 15 128GB Black', 'IPHONE-15-128-BLK', 'Latest generation smartphone in black with 128 GB storage.', 'MLA-ITEM-0001'),
(1, 'VAR-ITEM-0001-BLUE-256',  70, 1399.99, 1599.99, 12.51, 'USD', 'iPhone 15 256GB Blue', 'IPHONE-15-256-BLUE', 'Latest generation smartphone in blue with 256 GB storage.', 'MLA-ITEM-0001');

-- ----------------------------
-- VARIATION ATTRIBUTES
-- ----------------------------
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Apple', v.id
FROM item_variations v
WHERE v.variation_code = 'VAR-ITEM-0001-BLACK-128';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'iPhone 15', v.id
FROM item_variations v
WHERE v.variation_code = 'VAR-ITEM-0001-BLACK-128';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Black', v.id
FROM item_variations v
WHERE v.variation_code = 'VAR-ITEM-0001-BLACK-128';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'INTERNAL_STORAGE', '128 GB', v.id
FROM item_variations v
WHERE v.variation_code = 'VAR-ITEM-0001-BLACK-128';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Apple', v.id
FROM item_variations v
WHERE v.variation_code = 'VAR-ITEM-0001-BLUE-256';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'iPhone 15', v.id
FROM item_variations v
WHERE v.variation_code = 'VAR-ITEM-0001-BLUE-256';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Blue', v.id
FROM item_variations v
WHERE v.variation_code = 'VAR-ITEM-0001-BLUE-256';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'INTERNAL_STORAGE', '256 GB', v.id
FROM item_variations v
WHERE v.variation_code = 'VAR-ITEM-0001-BLUE-256';
-- ----------------------------
-- VARIATION PICTURES (bridge)
-- ----------------------------
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id
FROM item_variations v
JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0001-FRONT'
WHERE v.variation_code = 'VAR-ITEM-0001-BLACK-128';

INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id
FROM item_variations v
JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0001-SIDE'
WHERE v.variation_code = 'VAR-ITEM-0001-BLACK-128';

INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id
FROM item_variations v
JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0001-FRONT'
WHERE v.variation_code = 'VAR-ITEM-0001-BLUE-256';

INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id
FROM item_variations v
JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0001-BACK'
WHERE v.variation_code = 'VAR-ITEM-0001-BLUE-256';
-- ============================================================
-- Additional sample products (to reach 10 total items)
-- ============================================================

INSERT INTO items (
    id,
    site_id,
    status,
    domain_id,
    category_id,
    product_identifier,
    title,
    condition_value,
    sold_quantity,
    available_quantity,
    price_amount,
    currency_id,
    original_price_amount,
    discount_percent,
    seller_id,
    seller_nickname,
    seller_reputation,
    description_plain_text
) VALUES
('MLA-ITEM-0002','MLA','ACTIVE','MLA-LAPTOPS','MLA1648','LAPTOP-14-I5-16-512','Laptop 14" i5 16GB 512GB SSD','NEW',12,45,999.99,'USD',1149.99,13.04,'SELLER-002','digital_hub_ar',4.7,'Ultralight laptop for work and study with SSD and 16GB RAM.'),
('MLA-ITEM-0003','MLA','ACTIVE','MLA-HEADPHONES','MLA3697','HEADPHONES-WL-ANC-BLK','Wireless Headphones ANC Black','NEW',63,120,179.90,'USD',219.90,18.19,'SELLER-003','audio_world_ar',4.8,'Over-ear wireless headphones with active noise cancellation.'),
('MLA-ITEM-0004','MLA','ACTIVE','MLA-SMARTWATCHES','MLA1276','SMARTWATCH-AMOLED-42','Smartwatch AMOLED 42mm','NEW',31,80,249.50,'USD',299.50,16.69,'SELLER-004','wearables_store',4.6,'Smartwatch with AMOLED display, GPS, and health tracking.'),
('MLA-ITEM-0005','MLA','ACTIVE','MLA-TABLETS','MLA82085','TABLET-10-128-WIFI','Tablet 10" 128GB WiFi','NEW',18,55,429.00,'USD',499.00,14.03,'SELLER-005','mobile_center_ar',4.5,'10-inch tablet ideal for multimedia and note-taking.'),
('MLA-ITEM-0006','MLA','ACTIVE','MLA-GAMING-CONSOLES','MLA438566','CONSOLE-NEXTGEN-1TB','Next Gen Console 1TB','NEW',44,35,699.00,'USD',749.00,6.68,'SELLER-006','gaming_house_ar',4.9,'Next generation gaming console with ultra-fast storage.'),
('MLA-ITEM-0007','MLA','ACTIVE','MLA-MONITORS','MLA14407','MONITOR-27-QHD-165','Monitor 27" QHD 165Hz','NEW',27,70,389.00,'USD',449.00,13.36,'SELLER-007','display_pro_ar',4.7,'High refresh-rate QHD monitor for gaming and productivity.'),
('MLA-ITEM-0008','MLA','ACTIVE','MLA-KEYBOARDS','MLA418448','KEYBOARD-MECH-RGB-SP','Mechanical Keyboard RGB ES','NEW',56,140,89.99,'USD',109.99,18.18,'SELLER-008','peripherals_lab',4.6,'Mechanical keyboard with RGB lighting and Spanish layout.'),
('MLA-ITEM-0009','MLA','ACTIVE','MLA-MICE','MLA1714','MOUSE-WL-GAMING-26K','Wireless Gaming Mouse 26K DPI','NEW',74,160,79.90,'USD',99.90,20.02,'SELLER-009','pro_input_ar',4.8,'Ergonomic wireless gaming mouse with high-precision sensor.'),
('MLA-ITEM-0010','MLA','ACTIVE','MLA-CAMERAS','MLA1747','CAMERA-MIRRORLESS-24MP','Mirrorless Camera 24MP','NEW',9,22,1199.00,'USD',1399.00,14.30,'SELLER-010','photo_market_ar',4.9,'Mirrorless camera with interchangeable lens and 4K video.');

INSERT INTO item_attributes (attribute_order, name, value_name, item_id) VALUES
(0,'BRAND','Lenovo','MLA-ITEM-0002'),(1,'MODEL','IdeaBook Pro 14','MLA-ITEM-0002'),(2,'RAM','16 GB','MLA-ITEM-0002'),
(0,'BRAND','Sony','MLA-ITEM-0003'),(1,'MODEL','WH-1000X Series','MLA-ITEM-0003'),(2,'CONNECTIVITY','Bluetooth','MLA-ITEM-0003'),
(0,'BRAND','Samsung','MLA-ITEM-0004'),(1,'MODEL','Galaxy Watch','MLA-ITEM-0004'),(2,'SCREEN','AMOLED','MLA-ITEM-0004'),
(0,'BRAND','Xiaomi','MLA-ITEM-0005'),(1,'MODEL','Pad 10','MLA-ITEM-0005'),(2,'STORAGE','128 GB','MLA-ITEM-0005'),
(0,'BRAND','Microsoft','MLA-ITEM-0006'),(1,'MODEL','Xbox Series','MLA-ITEM-0006'),(2,'STORAGE','1 TB','MLA-ITEM-0006'),
(0,'BRAND','LG','MLA-ITEM-0007'),(1,'MODEL','UltraGear 27','MLA-ITEM-0007'),(2,'RESOLUTION','QHD','MLA-ITEM-0007'),
(0,'BRAND','Redragon','MLA-ITEM-0008'),(1,'MODEL','K552 RGB','MLA-ITEM-0008'),(2,'LAYOUT','Spanish','MLA-ITEM-0008'),
(0,'BRAND','Logitech','MLA-ITEM-0009'),(1,'MODEL','G Pro X Superlight','MLA-ITEM-0009'),(2,'DPI','26000','MLA-ITEM-0009'),
(0,'BRAND','Canon','MLA-ITEM-0010'),(1,'MODEL','EOS R50','MLA-ITEM-0010'),(2,'SENSOR','24 MP','MLA-ITEM-0010');

INSERT INTO item_pictures (picture_code, url, position, item_id) VALUES
('PIC-ITEM-0002-FRONT','https://cdn.example.com/items/MLA-ITEM-0002/front.jpg',1,'MLA-ITEM-0002'),
('PIC-ITEM-0002-ANGLE','https://cdn.example.com/items/MLA-ITEM-0002/angle.jpg',2,'MLA-ITEM-0002'),
('PIC-ITEM-0003-FRONT','https://cdn.example.com/items/MLA-ITEM-0003/front.jpg',1,'MLA-ITEM-0003'),
('PIC-ITEM-0003-SIDE','https://cdn.example.com/items/MLA-ITEM-0003/side.jpg',2,'MLA-ITEM-0003'),
('PIC-ITEM-0004-FRONT','https://cdn.example.com/items/MLA-ITEM-0004/front.jpg',1,'MLA-ITEM-0004'),
('PIC-ITEM-0004-BAND','https://cdn.example.com/items/MLA-ITEM-0004/band.jpg',2,'MLA-ITEM-0004'),
('PIC-ITEM-0005-FRONT','https://cdn.example.com/items/MLA-ITEM-0005/front.jpg',1,'MLA-ITEM-0005'),
('PIC-ITEM-0005-BACK','https://cdn.example.com/items/MLA-ITEM-0005/back.jpg',2,'MLA-ITEM-0005'),
('PIC-ITEM-0006-FRONT','https://cdn.example.com/items/MLA-ITEM-0006/front.jpg',1,'MLA-ITEM-0006'),
('PIC-ITEM-0006-PACK','https://cdn.example.com/items/MLA-ITEM-0006/pack.jpg',2,'MLA-ITEM-0006'),
('PIC-ITEM-0007-FRONT','https://cdn.example.com/items/MLA-ITEM-0007/front.jpg',1,'MLA-ITEM-0007'),
('PIC-ITEM-0007-SIDE','https://cdn.example.com/items/MLA-ITEM-0007/side.jpg',2,'MLA-ITEM-0007'),
('PIC-ITEM-0008-FRONT','https://cdn.example.com/items/MLA-ITEM-0008/front.jpg',1,'MLA-ITEM-0008'),
('PIC-ITEM-0008-KEYS','https://cdn.example.com/items/MLA-ITEM-0008/keys.jpg',2,'MLA-ITEM-0008'),
('PIC-ITEM-0009-FRONT','https://cdn.example.com/items/MLA-ITEM-0009/front.jpg',1,'MLA-ITEM-0009'),
('PIC-ITEM-0009-SIDE','https://cdn.example.com/items/MLA-ITEM-0009/side.jpg',2,'MLA-ITEM-0009'),
('PIC-ITEM-0010-FRONT','https://cdn.example.com/items/MLA-ITEM-0010/front.jpg',1,'MLA-ITEM-0010'),
('PIC-ITEM-0010-LENS','https://cdn.example.com/items/MLA-ITEM-0010/lens.jpg',2,'MLA-ITEM-0010');

-- ----------------------------
-- ITEM VARIATIONS (MLA-ITEM-0002 .. MLA-ITEM-0010)
-- ----------------------------
INSERT INTO item_variations (variation_order, variation_code, available_quantity, price_amount, currency_id, item_id) VALUES
(0, 'VAR-ITEM-0002-GRAY-16-512', 20, 999.99, 'USD', 'MLA-ITEM-0002'),
(1, 'VAR-ITEM-0002-BLUE-16-512', 25, 1049.99, 'USD', 'MLA-ITEM-0002'),
(0, 'VAR-ITEM-0003-BLACK-ANC', 60, 179.90, 'USD', 'MLA-ITEM-0003'),
(1, 'VAR-ITEM-0003-SILVER-ANC', 58, 189.90, 'USD', 'MLA-ITEM-0003'),
(0, 'VAR-ITEM-0004-BLACK-42', 40, 249.50, 'USD', 'MLA-ITEM-0004'),
(1, 'VAR-ITEM-0004-PINK-42', 40, 249.50, 'USD', 'MLA-ITEM-0004'),
(0, 'VAR-ITEM-0005-GRAY-128', 30, 429.00, 'USD', 'MLA-ITEM-0005'),
(1, 'VAR-ITEM-0005-BLUE-256', 25, 499.00, 'USD', 'MLA-ITEM-0005'),
(0, 'VAR-ITEM-0006-BLACK-1TB', 18, 699.00, 'USD', 'MLA-ITEM-0006'),
(1, 'VAR-ITEM-0006-WHITE-1TB', 17, 719.00, 'USD', 'MLA-ITEM-0006'),
(0, 'VAR-ITEM-0007-BLACK-165HZ', 35, 389.00, 'USD', 'MLA-ITEM-0007'),
(1, 'VAR-ITEM-0007-WHITE-165HZ', 35, 399.00, 'USD', 'MLA-ITEM-0007'),
(0, 'VAR-ITEM-0008-BLACK-BLUE', 80, 89.99, 'USD', 'MLA-ITEM-0008'),
(1, 'VAR-ITEM-0008-WHITE-RGB', 60, 94.99, 'USD', 'MLA-ITEM-0008'),
(0, 'VAR-ITEM-0009-BLACK-26K', 90, 79.90, 'USD', 'MLA-ITEM-0009'),
(1, 'VAR-ITEM-0009-WHITE-26K', 70, 84.90, 'USD', 'MLA-ITEM-0009'),
(0, 'VAR-ITEM-0010-BLACK-BODY', 12, 1199.00, 'USD', 'MLA-ITEM-0010'),
(1, 'VAR-ITEM-0010-SILVER-BODY', 10, 1249.00, 'USD', 'MLA-ITEM-0010');

-- ----------------------------
-- VARIATION ATTRIBUTES (MLA-ITEM-0002 .. MLA-ITEM-0010)
-- ----------------------------
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Lenovo', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0002-GRAY-16-512';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'IdeaBook Pro 14', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0002-GRAY-16-512';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Gray', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0002-GRAY-16-512';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'RAM', '16 GB', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0002-GRAY-16-512';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 4, 'STORAGE', '512 GB', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0002-GRAY-16-512';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Lenovo', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0002-BLUE-16-512';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'IdeaBook Pro 14', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0002-BLUE-16-512';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Blue', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0002-BLUE-16-512';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'RAM', '16 GB', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0002-BLUE-16-512';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 4, 'STORAGE', '512 GB', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0002-BLUE-16-512';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Sony', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0003-BLACK-ANC';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'WH-1000X Series', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0003-BLACK-ANC';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Black', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0003-BLACK-ANC';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'FEATURE', 'ANC', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0003-BLACK-ANC';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Sony', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0003-SILVER-ANC';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'WH-1000X Series', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0003-SILVER-ANC';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Silver', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0003-SILVER-ANC';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'FEATURE', 'ANC', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0003-SILVER-ANC';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Samsung', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0004-BLACK-42';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'Galaxy Watch', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0004-BLACK-42';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Black', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0004-BLACK-42';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'SIZE', '42 mm', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0004-BLACK-42';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Samsung', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0004-PINK-42';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'Galaxy Watch', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0004-PINK-42';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Pink', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0004-PINK-42';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'SIZE', '42 mm', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0004-PINK-42';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Xiaomi', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0005-GRAY-128';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'Pad 10', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0005-GRAY-128';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Gray', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0005-GRAY-128';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'STORAGE', '128 GB', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0005-GRAY-128';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Xiaomi', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0005-BLUE-256';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'Pad 10', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0005-BLUE-256';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Blue', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0005-BLUE-256';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'STORAGE', '256 GB', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0005-BLUE-256';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Microsoft', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0006-BLACK-1TB';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'Xbox Series', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0006-BLACK-1TB';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Black', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0006-BLACK-1TB';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'STORAGE', '1 TB', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0006-BLACK-1TB';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Microsoft', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0006-WHITE-1TB';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'Xbox Series', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0006-WHITE-1TB';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'White', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0006-WHITE-1TB';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'STORAGE', '1 TB', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0006-WHITE-1TB';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'LG', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0007-BLACK-165HZ';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'UltraGear 27', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0007-BLACK-165HZ';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Black', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0007-BLACK-165HZ';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'REFRESH_RATE', '165 Hz', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0007-BLACK-165HZ';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'LG', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0007-WHITE-165HZ';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'UltraGear 27', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0007-WHITE-165HZ';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'White', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0007-WHITE-165HZ';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'REFRESH_RATE', '165 Hz', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0007-WHITE-165HZ';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Redragon', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0008-BLACK-BLUE';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'K552 RGB', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0008-BLACK-BLUE';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Black', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0008-BLACK-BLUE';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'SWITCH', 'Blue', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0008-BLACK-BLUE';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Redragon', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0008-WHITE-RGB';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'K552 RGB', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0008-WHITE-RGB';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'White', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0008-WHITE-RGB';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'SWITCH', 'Red', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0008-WHITE-RGB';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Logitech', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0009-BLACK-26K';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'G Pro X Superlight', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0009-BLACK-26K';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Black', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0009-BLACK-26K';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'DPI', '26000', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0009-BLACK-26K';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Logitech', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0009-WHITE-26K';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'G Pro X Superlight', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0009-WHITE-26K';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'White', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0009-WHITE-26K';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'DPI', '26000', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0009-WHITE-26K';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Canon', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0010-BLACK-BODY';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'EOS R50', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0010-BLACK-BODY';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Black', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0010-BLACK-BODY';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'BODY', 'Body Only', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0010-BLACK-BODY';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'BRAND', 'Canon', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0010-SILVER-BODY';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'MODEL', 'EOS R50', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0010-SILVER-BODY';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 2, 'COLOR', 'Silver', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0010-SILVER-BODY';
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 3, 'BODY', 'Body Only', v.id FROM item_variations v WHERE v.variation_code = 'VAR-ITEM-0010-SILVER-BODY';
-- ----------------------------
-- VARIATION PICTURES (MLA-ITEM-0002 .. MLA-ITEM-0010)
-- ----------------------------
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0002-FRONT' WHERE v.variation_code = 'VAR-ITEM-0002-GRAY-16-512';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0002-ANGLE' WHERE v.variation_code = 'VAR-ITEM-0002-GRAY-16-512';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0002-FRONT' WHERE v.variation_code = 'VAR-ITEM-0002-BLUE-16-512';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0002-ANGLE' WHERE v.variation_code = 'VAR-ITEM-0002-BLUE-16-512';

INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0003-FRONT' WHERE v.variation_code = 'VAR-ITEM-0003-BLACK-ANC';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0003-SIDE' WHERE v.variation_code = 'VAR-ITEM-0003-BLACK-ANC';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0003-FRONT' WHERE v.variation_code = 'VAR-ITEM-0003-SILVER-ANC';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0003-SIDE' WHERE v.variation_code = 'VAR-ITEM-0003-SILVER-ANC';

INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0004-FRONT' WHERE v.variation_code = 'VAR-ITEM-0004-BLACK-42';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0004-BAND' WHERE v.variation_code = 'VAR-ITEM-0004-BLACK-42';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0004-FRONT' WHERE v.variation_code = 'VAR-ITEM-0004-PINK-42';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0004-BAND' WHERE v.variation_code = 'VAR-ITEM-0004-PINK-42';

INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0005-FRONT' WHERE v.variation_code = 'VAR-ITEM-0005-GRAY-128';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0005-BACK' WHERE v.variation_code = 'VAR-ITEM-0005-GRAY-128';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0005-FRONT' WHERE v.variation_code = 'VAR-ITEM-0005-BLUE-256';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0005-BACK' WHERE v.variation_code = 'VAR-ITEM-0005-BLUE-256';

INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0006-FRONT' WHERE v.variation_code = 'VAR-ITEM-0006-BLACK-1TB';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0006-PACK' WHERE v.variation_code = 'VAR-ITEM-0006-BLACK-1TB';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0006-FRONT' WHERE v.variation_code = 'VAR-ITEM-0006-WHITE-1TB';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0006-PACK' WHERE v.variation_code = 'VAR-ITEM-0006-WHITE-1TB';

INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0007-FRONT' WHERE v.variation_code = 'VAR-ITEM-0007-BLACK-165HZ';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0007-SIDE' WHERE v.variation_code = 'VAR-ITEM-0007-BLACK-165HZ';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0007-FRONT' WHERE v.variation_code = 'VAR-ITEM-0007-WHITE-165HZ';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0007-SIDE' WHERE v.variation_code = 'VAR-ITEM-0007-WHITE-165HZ';

INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0008-FRONT' WHERE v.variation_code = 'VAR-ITEM-0008-BLACK-BLUE';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0008-KEYS' WHERE v.variation_code = 'VAR-ITEM-0008-BLACK-BLUE';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0008-FRONT' WHERE v.variation_code = 'VAR-ITEM-0008-WHITE-RGB';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0008-KEYS' WHERE v.variation_code = 'VAR-ITEM-0008-WHITE-RGB';

INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0009-FRONT' WHERE v.variation_code = 'VAR-ITEM-0009-BLACK-26K';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0009-SIDE' WHERE v.variation_code = 'VAR-ITEM-0009-BLACK-26K';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0009-FRONT' WHERE v.variation_code = 'VAR-ITEM-0009-WHITE-26K';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0009-SIDE' WHERE v.variation_code = 'VAR-ITEM-0009-WHITE-26K';

INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0010-FRONT' WHERE v.variation_code = 'VAR-ITEM-0010-BLACK-BODY';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0010-LENS' WHERE v.variation_code = 'VAR-ITEM-0010-BLACK-BODY';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 0, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0010-FRONT' WHERE v.variation_code = 'VAR-ITEM-0010-SILVER-BODY';
INSERT INTO item_variation_pictures (picture_order, variation_id, picture_id)
SELECT 1, v.id, p.id FROM item_variations v JOIN item_pictures p ON p.picture_code = 'PIC-ITEM-0010-LENS' WHERE v.variation_code = 'VAR-ITEM-0010-SILVER-BODY';
