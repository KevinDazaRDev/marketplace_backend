# Item Detail API (MercadoLibre-Inspired)

## Purpose
Provide a single backend endpoint that returns all data required by an Item Detail Page, following a clean layered architecture and backend-for-frontend (BFF) principles.

## Scope
This service focuses on:
- Backend design and domain modeling.
- A single read endpoint for item detail.
- H2 in-memory persistence with seed data.

## Tech Stack
- Java 21
- Spring Boot
- Spring Data JPA
- H2 (in-memory)
- Maven
- OpenAPI (springdoc)

## Architecture
Layered architecture:
- Controller -> Service -> Repository -> H2 Database

Primary module:
- `src/main/java/com/hackerrank/sample/item`

Package layout:
- `controller` REST endpoints
- `service` business logic
- `repository` data access
- `entity` JPA entities
- `dto` API response contracts
- `exception` error handling

## API Endpoint
`GET /api/items/{id}`

Returns a complete item detail representation in a single response.

## Response Contract
Example:

```json
{
  "id": "MCO1825876189",
  "site_id": "MCO",
  "status": "active",
  "domain_id": "MCO-SMARTWATCHES",
  "category_id": "MCO1234",
  "product_identifier": "7501234567890",
  "permalink": "https://www.mercadolibre.com.co/...",
  "title": "Reloj Inteligente Redmi Watch 5 Active HyperOS Xiaomi",
  "condition": "new",
  "sold_quantity": 10,
  "available_quantity": 25,
  "price": {
    "amount": 136307,
    "currency_id": "COP",
    "original_amount": 144728,
    "discount_percent": 5
  },
  "seller": {
    "id": "SELLER-123",
    "nickname": "Tech Store",
    "reputation": 4.8
  },
  "pictures": [
    { "id": "PIC-1", "url": "https://..." }
  ],
  "attributes": [
    { "name": "Marca", "value_name": "Xiaomi" }
  ],
  "description": {
    "plain_text": "Long product description..."
  },
  "variation_definitions": [
    {
      "name": "Color de la caja",
      "values": ["Gris", "Negro"]
    }
  ],
  "variations": [
    {
      "code": "VAR-MCO-0001",
      "available_quantity": 12,
      "price": { "amount": 136307, "currency_id": "COP" },
      "attributes": [
        { "name": "Color de la caja", "value_name": "Negro" }
      ],
      "picture_ids": ["PIC-1"]
    }
  ],
  "default_variation_code": "VAR-MCO-0001",
  "related_items": [
    {
      "id": "MCO111",
      "title": "Smartwatch Xiaomi X",
      "price": { "amount": 129900, "currency_id": "COP" },
      "picture_url": "https://..."
    }
  ]
}
```

## Variations Modeling
Variations are modeled as purchasable combinations within a single item.

Each variation contains:
- A unique variation code.
- Independent stock.
- Optional price override.
- Attribute combinations (e.g., color, size).
- Associated picture references.

`variation_definitions` provides the frontend with selectable options (e.g., color selectors).

This design avoids full parent/child catalog complexity while maintaining realistic e-commerce behavior.

## Error Handling
Consistent error responses:
- 404 Not Found: item does not exist.
- 400 Bad Request: invalid request input.
- 500 Internal Server Error: unexpected failures.

Custom exception handling prevents leaking internal implementation details.

## Persistence
- H2 in-memory database.
- Seed data loaded via `data.sql` at startup.
- No external database required.

## How to Run
Build:

```bash
mvn clean install
```

Run:

```bash
mvn spring-boot:run
```

Swagger UI:
- `http://localhost:8080/swagger-ui/index.html`

## Architectural Decisions
- Single-endpoint BFF design for item detail.
- Explicit variation modeling instead of full parent/child catalog.
- Clear separation between entities and DTOs.
- In-memory persistence for simplicity and isolation.
- Domain modularization under the `item` package.

## Future Improvements
- Search endpoint with filters (site_id, status, q, product_identifier).
- Caching layer for item detail.
- Integration with MercadoLibre public API.
- Pagination for related items.
- Versioned API (e.g., `/api/v1/items`).

---

## Author

Kevin Daza Ramirez
kevindazar.dev@gmail.com
Backend Developer AI
Date: March 2026