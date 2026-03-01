# Database Design

## Overview
This document describes the relational model for the Item Detail backend API.

- Persistence: JPA/Hibernate
- Database: H2 in-memory
- Goal: represent items, their attributes, pictures, and variations with relational integrity

## Scope
The model includes:

- `items`
- `item_pictures`
- `item_attributes`
- `item_variations`
- `item_variation_attributes`
- `item_variation_pictures` (bridge table)

## Entity Relationship Diagram (ER)
```mermaid
erDiagram
    ITEM {
        string id PK
        string site_id
        string status
        string domain_id
        string category_id
        string product_identifier
        string title
        string condition_value
        int sold_quantity
        int available_quantity
        decimal price_amount
        string currency_id
        decimal original_price_amount
        decimal discount_percent
        string seller_id
        string seller_nickname
        double seller_reputation
        text description_plain_text
    }

    ITEM_PICTURE {
        long id PK
        string picture_code UK
        string url
        int position
        string item_id FK
    }

    ITEM_ATTRIBUTE {
        long id PK
        string name
        string value_name
        string item_id FK
    }

    ITEM_VARIATION {
        long id PK
        string variation_code UK
        int available_quantity
        decimal price_amount
        string currency_id
        string item_id FK
    }

    ITEM_VARIATION_ATTRIBUTE {
        long id PK
        string name
        string value_name
        long variation_id FK
    }

    ITEM_VARIATION_PICTURE {
        long id PK
        long variation_id FK
        long picture_id FK
    }

    ITEM ||--o{ ITEM_PICTURE : has
    ITEM ||--o{ ITEM_ATTRIBUTE : has
    ITEM ||--o{ ITEM_VARIATION : has
    ITEM_VARIATION ||--o{ ITEM_VARIATION_ATTRIBUTE : has
    ITEM_VARIATION ||--o{ ITEM_VARIATION_PICTURE : maps
    ITEM_PICTURE ||--o{ ITEM_VARIATION_PICTURE : maps
```

## Relationship Summary
- One `item` has many `item_pictures`.
- One `item` has many `item_attributes`.
- One `item` has many `item_variations`.
- One `item_variation` has many `item_variation_attributes`.
- `item_variation_pictures` maps many variations to many pictures.

## Design Decisions
### 1. Item vs Variation Attributes
`item_attributes` stores global metadata for the product.

Examples:
- Brand
- Material

`item_variation_attributes` stores configuration-specific values.

Examples:
- Color
- Size

This separation avoids mixing global and per-variation semantics.

### 2. Variation-Picture Bridge Table
`item_variation_pictures` is modeled as a bridge table instead of duplicating picture rows.

Benefits:
- No duplicated pictures
- Referential integrity through foreign keys
- Better normalization
- Reuse of the same picture by multiple variations

### 3. Pricing Strategy
- `items.price_amount` is the base price.
- `item_variations.price_amount` is an optional override.
- If variation price is `NULL`, service logic should use item base price.

Pricing fallback belongs in the service layer, not the database.

## Constraints
### Primary Keys
- `items.id`
- `item_pictures.id`
- `item_attributes.id`
- `item_variations.id`
- `item_variation_attributes.id`
- `item_variation_pictures.id`

### Foreign Keys
- `item_pictures.item_id -> items.id`
- `item_attributes.item_id -> items.id`
- `item_variations.item_id -> items.id`
- `item_variation_attributes.variation_id -> item_variations.id`
- `item_variation_pictures.variation_id -> item_variations.id`
- `item_variation_pictures.picture_id -> item_pictures.id`

### Uniqueness
- `item_pictures.picture_code` is unique.
- `item_variations.variation_code` is unique.

### Nullability
- Critical business fields are `NOT NULL` (status, condition, quantities, seller and core identity fields).
- Optional commercial values (`original_price_amount`, variation `price_amount`) may be `NULL`.

## Suggested Indexes
For query efficiency, add indexes on foreign keys:

- `item_pictures(item_id)`
- `item_attributes(item_id)`
- `item_variations(item_id)`
- `item_variation_attributes(variation_id)`
- `item_variation_pictures(variation_id)`
- `item_variation_pictures(picture_id)`

## Notes
- This schema is normalized and interview-friendly.
- H2 in-memory keeps setup simple and tests isolated.
- Table and field names in this document are aligned with the JPA model.
