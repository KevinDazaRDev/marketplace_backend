# Item Detail API (MercadoLibre-Inspired)

## Purpose
Backend API to serve a product detail experience with variation resolution logic in the backend (BFF style), not in the frontend.

## Scope
- Backend design and domain modeling.
- Item detail retrieval by item id or variation code.
- H2 in-memory persistence seeded with `data.sql`.

For simplicity, this implementation models terminal (purchasable) items only. A parent/child catalog structure could be introduced as a future enhancement.

## Tech Stack
- Java 17+ (tested on Java 21)
- Spring Boot 3
- Spring Data JPA (Hibernate)
- H2 (in-memory)
- Maven
- springdoc OpenAPI

## Architecture
Development approach: incremental TDD-oriented iterations for contract, service rules, and mapper output (red/green/refactor).

Layered architecture:
- Controller -> Service -> Repository -> Mapper -> DTO

Main module:
- `src/main/java/com/hackerrank/sample/item`

## API Endpoints
1. `GET /items`
Returns all items as detail responses.
Uses repository detail graph loading (`findAllDetail` + `@EntityGraph`) to avoid N+1 during mapping.

2. `GET /items/{id}`
Returns item detail by id.
If no `variationCode` is provided (or it is blank), the backend resolves a default variation: first with stock (`availableQuantity > 0`), fallback to first valid variation by order.
Optional query param:
- `variationCode` (example: `/items/{id}?variationCode=VAR-ITEM-0001-BLUE-256`)

3. `GET /items/variations/{variationCode}`
Returns item detail resolved by variation code.

### Quick usage examples
```bash
curl "http://localhost:8080/items"
curl "http://localhost:8080/items/MLA-ITEM-0001"
curl "http://localhost:8080/items/MLA-ITEM-0001?variationCode=VAR-ITEM-0001-BLUE-256"
curl "http://localhost:8080/items/variations/VAR-ITEM-0001-BLUE-256"
```

## Response Contract (current)
Response root (`ItemResponse`) fields:
- `id`, `siteId`, `status`, `domainId`, `categoryId`, `productIdentifier`, `title`, `condition`
- `soldQuantity`, `availableQuantity`
- `priceAmount`, `currencyId`, `originalPriceAmount`, `discountPercent`
- `sellerId`, `sellerNickname`, `sellerReputation`
- `descriptionPlainText`
- `pictures[]` (`pictureCode`, `url`, `position`)
- `attributes[]` (`technical_name`, `name`, `value_name`)
- `variations[]` (`variationCode`, `availableQuantity`, `priceAmount`, `currencyId`, `attributes[]`, `picture_ids[]`)
- `variation_definitions[]` (`technical_name`, `name`, `value_names[]`)
- `selected_variation`, `variation_resolved`

Example (variation resolved):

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
  "attributes": [
    { "technical_name": "BRAND", "name": "Brand", "value_name": "Apple" },
    { "technical_name": "MODEL", "name": "Model", "value_name": "iPhone 15" },
    { "technical_name": "INTERNAL_STORAGE", "name": "Internal Storage", "value_name": "256 GB" },
    { "technical_name": "COLOR", "name": "Color", "value_name": "Blue" }
  ],
  "pictures": [
    { "pictureCode": "PIC-ITEM-0001-FRONT", "url": "https://cdn.example.com/items/MLA-ITEM-0001/front.jpg", "position": 1 },
    { "pictureCode": "PIC-ITEM-0001-BACK", "url": "https://cdn.example.com/items/MLA-ITEM-0001/back.jpg", "position": 2 }
  ],
  "variations": [
    {
      "variationCode": "VAR-ITEM-0001-BLACK-128",
      "availableQuantity": 80,
      "priceAmount": 1299.99,
      "currencyId": "USD",
      "attributes": [
        { "technical_name": "BRAND", "name": "Brand", "value_name": "Apple" },
        { "technical_name": "MODEL", "name": "Model", "value_name": "iPhone 15" },
        { "technical_name": "COLOR", "name": "Color", "value_name": "Black" },
        { "technical_name": "INTERNAL_STORAGE", "name": "Internal Storage", "value_name": "128 GB" }
      ],
      "picture_ids": ["PIC-ITEM-0001-FRONT", "PIC-ITEM-0001-SIDE"]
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

## BFF and Variation Resolution
The API provides a product-experience-oriented response:
- Backend resolves selected variation overrides (title, pricing, stock, description, pictures).
- Frontend receives ready-to-render state.
- Variation schema is normalized in response so all variations of the same item expose the same attribute fields.

## Business Rules
- `variation_code` must be unique.
- Variations of the same item must expose the same attribute field set (`name`).
- If `variationCode` is provided for `/items/{id}`, it must belong to that item; otherwise API returns `400 Bad Request`.
- If variation-level values are missing (e.g., price/currency), fallback to base item values.

## Persistence Strategy
- H2 in-memory DB.
- Schema is generated from JPA entities (`spring.jpa.hibernate.ddl-auto=create`).
- Seed loaded from `src/main/resources/data.sql`.

## Error Handling
Global `@ControllerAdvice` returns consistent error payloads:
- 404 Not Found (`NoSuchResourceFoundException`)
- 400 Bad Request (`BadResourceRequestException`)
- 500 Internal Server Error (fallback)

## Run
### Prerequisites
- JDK 17+ installed and available in `PATH` (`java -version`)
- Maven 3.9+ installed and available in `PATH` (`mvn -version`)

Note: this repository currently does **not** include Maven Wrapper files (`mvnw`, `mvnw.cmd`), so Maven must be installed locally.

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

Useful URLs:
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- H2 console: `http://localhost:8080/h2-console`

## Related Docs
- [Architecture](./docs/ARCHITECTURE.md)
- [API Contract](./docs/API_CONTRACT.md)
- [Database Design](./docs/DATABASE.md)
- [Testing Strategy](./docs/TESTING.md)
- [AI Collaboration Guide](./AI_GUIDE.md)
