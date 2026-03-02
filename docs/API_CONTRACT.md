# API Contract

This document defines the final HTTP contract for the Item Detail BFF.

## Base URL
Assume local runtime base URL:

`http://localhost:8080`

---

## 1) Get Item Detail by Item Id

### Endpoint
`GET /items/{id}`

### Purpose
Return product detail for a given item id.

### Example
`GET /items/MLA-ITEM-0001`

### Notes
- Returns an effective item detail resolved by default variation when variations exist.
- Default variation selection rule: first variation with `availableQuantity > 0`; if none has stock, first valid variation by order.
- Includes `variations` and `variation_definitions`.
- If a variation is resolved by default, `selected_variation` is populated and `variation_resolved` is `true`.

---

## 2) Get Item Detail by Item Id + Selected Variation

### Endpoint
`GET /items/{id}?variationCode={variationCode}`

### Purpose
Return an effective product view resolved for a selected variation while keeping a canonical product URL.

### Example
`GET /items/MLA-ITEM-0001?variationCode=VAR-ITEM-0001-BLUE-256`

### Behavior Rules
- If `variationCode` is blank (empty or whitespace), it is treated as not provided and default variation resolution applies.
- If `variationCode` does not belong to `{id}`, API returns `400 Bad Request`.

### Typical Use Cases
- User is already on PDP (`/items/{id}`) and changes color/storage.
- Shareable link that preserves product context + selected variation.

### Why use this instead of `/items/variations/{variationCode}`?
- Keeps a stable product-centric URL.
- Better for product-page context, analytics, and canonical linking.

---

## 3) Get Item Detail by Variation Code

### Endpoint
`GET /items/variations/{variationCode}`

### Purpose
Return the owning item detail resolved by variation code when item id is not available.

### Example
`GET /items/variations/VAR-ITEM-0001-BLUE-256`

### Typical Use Cases
- Cart/session stores only variation code.
- Campaign/deeplink provides only variation code.
- Integration events reference variation code without item id.

---

## Success Response (Resolved View Example)

```json
{
  "id": "MLA-ITEM-0001",
  "siteId": "MLA",
  "status": "ACTIVE",
  "domainId": "MLA-CELLPHONES",
  "categoryId": "MLA1055",
  "productIdentifier": "IPHONE-15-256-BLUE",
  "title": "iPhone 15 256GB Blue",
  "condition": "NEW",
  "soldQuantity": 24,
  "availableQuantity": 70,
  "priceAmount": 1399.99,
  "currencyId": "USD",
  "originalPriceAmount": 1599.99,
  "discountPercent": 12.51,
  "sellerId": "SELLER-001",
  "sellerNickname": "tech_store_ar",
  "sellerReputation": 4.9,
  "descriptionPlainText": "Latest generation smartphone in blue with 256 GB storage.",
  "pictures": [
    {
      "pictureCode": "PIC-ITEM-0001-FRONT",
      "url": "https://cdn.example.com/items/MLA-ITEM-0001/front.jpg",
      "position": 1
    },
    {
      "pictureCode": "PIC-ITEM-0001-BACK",
      "url": "https://cdn.example.com/items/MLA-ITEM-0001/back.jpg",
      "position": 2
    }
  ],
  "attributes": [
    { "technical_name": "BRAND", "name": "Brand", "value_name": "Apple" },
    { "technical_name": "MODEL", "name": "Model", "value_name": "iPhone 15" },
    { "technical_name": "INTERNAL_STORAGE", "name": "Internal Storage", "value_name": "256 GB" },
    { "technical_name": "COLOR", "name": "Color", "value_name": "Blue" }
  ],
  "variations": [
    {
      "variationCode": "VAR-ITEM-0001-BLUE-256",
      "availableQuantity": 70,
      "priceAmount": 1399.99,
      "currencyId": "USD",
      "attributes": [
        { "technical_name": "BRAND", "name": "Brand", "value_name": "Apple" },
        { "technical_name": "MODEL", "name": "Model", "value_name": "iPhone 15" },
        { "technical_name": "COLOR", "name": "Color", "value_name": "Blue" },
        { "technical_name": "INTERNAL_STORAGE", "name": "Internal Storage", "value_name": "256 GB" }
      ],
      "picture_ids": ["PIC-ITEM-0001-FRONT", "PIC-ITEM-0001-BACK"]
    }
  ],
  "variation_definitions": [
    { "technical_name": "BRAND", "name": "Brand", "value_names": ["Apple"] },
    { "technical_name": "MODEL", "name": "Model", "value_names": ["iPhone 15"] },
    { "technical_name": "COLOR", "name": "Color", "value_names": ["Black", "Blue"] },
    { "technical_name": "INTERNAL_STORAGE", "name": "Internal Storage", "value_names": ["128 GB", "256 GB"] }
  ],
  "selected_variation": "VAR-ITEM-0001-BLUE-256",
  "variation_resolved": true
}
```

---

## Error Response Example

### Not Found (`404`)
```json
{
  "timestamp": "2026-03-02T10:22:01.123Z",
  "status": 404,
  "error": "Not Found",
  "message": "No item with given id found.",
  "path": "/items/MLA-ITEM-9999"
}
```

### Bad Request (`400`) - Inconsistent Variation Schema
```json
{
  "timestamp": "2026-03-02T10:24:33.456Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid item data: all variations for item MLA-ITEM-0001 must expose the same attribute fields.",
  "path": "/items/MLA-ITEM-0001"
}
```

### Bad Request (`400`) - variationCode Does Not Belong to Item
```json
{
  "timestamp": "2026-03-02T10:25:44.789Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Variation code VAR-ITEM-9999-UNKNOWN does not belong to item MLA-ITEM-0001.",
  "path": "/items/MLA-ITEM-0001"
}
```

---

## Contract Guarantees

- Response shape is stable and DTO-based (entities are never exposed directly).
- Variation resolution is backend-driven.
- Variation attribute schema is normalized for frontend consistency.
- Service validation protects against malformed persistence/seed data.
