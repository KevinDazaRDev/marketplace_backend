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
INSERT INTO item_variations (variation_order, variation_code, available_quantity, price_amount, currency_id, item_id) VALUES
(0, 'VAR-ITEM-0001-BLACK-128', 80, 1299.99, 'USD', 'MLA-ITEM-0001'),
(1, 'VAR-ITEM-0001-BLUE-256',  70, 1399.99, 'USD', 'MLA-ITEM-0001');

-- ----------------------------
-- VARIATION ATTRIBUTES
-- ----------------------------
INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'COLOR', 'Black', v.id
FROM item_variations v
WHERE v.variation_code = 'VAR-ITEM-0001-BLACK-128';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'STORAGE', '128 GB', v.id
FROM item_variations v
WHERE v.variation_code = 'VAR-ITEM-0001-BLACK-128';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 0, 'COLOR', 'Blue', v.id
FROM item_variations v
WHERE v.variation_code = 'VAR-ITEM-0001-BLUE-256';

INSERT INTO item_variation_attributes (attribute_order, name, value_name, variation_id)
SELECT 1, 'STORAGE', '256 GB', v.id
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