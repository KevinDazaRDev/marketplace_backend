# Database Design

## Overview
This document describes the relational model used by the Item Detail API.

- Persistence: JPA/Hibernate
- Database: H2 in-memory
- Schema strategy: generated from entities (`spring.jpa.hibernate.ddl-auto=create`)
- Seed strategy: loaded from `src/main/resources/data.sql`

## Scope
Tables covered:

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
        int attribute_order
        string name
        string value_name
        string item_id FK
    }

    ITEM_VARIATION {
        long id PK
        int variation_order
        string variation_code UK
        int available_quantity
        decimal price_amount
        decimal original_price_amount
        decimal discount_percent
        string currency_id
        string title_override
        string product_identifier_override
        string description_plain_text_override
        string item_id FK
    }

    ITEM_VARIATION_ATTRIBUTE {
        long id PK
        int attribute_order
        string name
        string value_name
        long variation_id FK
    }

    ITEM_VARIATION_PICTURE {
        long id PK
        int picture_order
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

### 1) Global vs Variation Attributes
- `item_attributes`: product-level metadata (for example: brand, model).
- `item_variation_attributes`: variant-specific values and selectable dimensions.

This allows the API to represent base product info and variant combinations without mixing concerns.

### 2) Variation-Picture Bridge
`item_variation_pictures` avoids picture duplication and enables reusing picture rows across variants while preserving order.

### 3) Variation Override Model
`item_variations` stores optional override fields:

- `title_override`
- `product_identifier_override`
- `description_plain_text_override`
- `price_amount`
- `original_price_amount`
- `discount_percent`
- `currency_id`

These values are resolved in service/mapper logic when a variation is selected.

### 4) Ordering Columns
Order is persisted with dedicated columns:

- `item_attributes.attribute_order`
- `item_variations.variation_order`
- `item_variation_attributes.attribute_order`
- `item_variation_pictures.picture_order`

This supports deterministic response ordering.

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
- Core identity, quantity, status, condition, and seller fields are non-null.
- Commercial override fields in variations are optional.

## Runtime Business Rules (outside DB)
Implemented at service/mapper level:

- Variations of the same item must expose a consistent attribute schema (same field names/cardinality).
- Variation response attributes are normalized to a common schema in API output.
- Price/currency fallback from variation -> item when variation values are absent.

## Notes
- This schema is normalized and designed for deterministic local development, maintainability, and testability.
- H2 in-memory keeps setup deterministic for tests and local runs.
- Documented fields are aligned with current JPA entities and seed data.