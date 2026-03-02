# Architecture

This document describes the architectural decisions, modeling strategy, and evolution of the backend API built for the technical challenge.

The goal of this implementation is not only to expose product data, but to model a realistic e-commerce product detail API aligned with Mercado Libre and ready to be consumed by a frontend.

For simplicity, this implementation models terminal (purchasable) items only. A parent/child catalog structure could be introduced as a future enhancement.

---

# 1. High-Level Design

## 1.1 Layered Architecture

The project follows a classic 3-layer architecture:

- Controller -> HTTP contract, parameter parsing, status codes.
- Service -> business logic, orchestration, domain rules.
- Repository -> data access using JPA/Hibernate.

This separation ensures:

- Controllers remain thin.
- Business rules are centralized.
- Persistence details are isolated.
- The API contract is decoupled from the database model.

---

# 2. From Persistence API to Product Experience API

## 2.1 Initial Approach

The initial implementation returned:

- Base item
- List of variations

This approach models persistence structure but does not fully reflect real-world e-commerce behavior.

## 2.2 Evolution: Resolved Product View (BFF Strategy)

The API evolved into a Backend for Frontend (BFF) style design.

Instead of returning raw structural data, the backend now returns a resolved product view, where:

- A selected variation determines effective title, price, stock, images, and attributes.
- The frontend receives a ready-to-render response.
- Business rules are centralized in backend logic.

This prevents the frontend from recalculating pricing, stock, and override rules.

In short: we migrated from a persistence-oriented API to a product-experience-oriented API.

---

# 3. Variant Resolution Strategy

## 3.1 Supported Access Patterns

Two valid entry points are supported:

1. `GET /items/{id}`
2. `GET /items/variations/{variationCode}`

And `GET /items/{id}` also supports:

- `variationCode` query param (`GET /items/{id}?variationCode=...`)

## 3.2 Why Both Endpoints Exist

- `/items/{id}` is natural for product-page navigation.
- `/items/variations/{variationCode}` is natural when only a variation code is known (deeplink, cart/session state, tracking links).

Both produce the same API shape (`ItemResponse`) to keep frontend consumption consistent.

## 3.3 Default Variation Rule

If no `variationCode` is provided, the service resolves the default variation as the first available one (`availableQuantity > 0`), falling back to the first valid variation if all are out of stock.

If `variationCode` is blank (empty or whitespace), it is treated as not provided.

## 3.4 Service-Level Resolution

When a variation is selected, the service/mapper resolves an effective view by applying override rules from `ItemVariation` over base `Item` fields.

Resolved fields include:

- title
- product identifier
- description
- available quantity
- price/original price/discount/currency
- pictures
- selected variation markers

---

# 4. Domain Model and Relationships

## 4.1 Core Entities

- `Item`
- `ItemAttribute`
- `ItemPicture`
- `ItemVariation`
- `ItemVariationAttribute`
- `ItemVariationPicture`

## 4.2 Relationship Structure

- One `Item` -> many `ItemAttribute`
- One `Item` -> many `ItemPicture`
- One `Item` -> many `ItemVariation`
- One `ItemVariation` -> many `ItemVariationAttribute`
- One `ItemVariation` -> many `ItemVariationPicture`
- `ItemVariationPicture` -> one `ItemPicture`

This structure separates global product data from variation-specific data and preserves relational integrity.

## 4.3 Variation Overrides in the Model

`ItemVariation` includes optional override fields such as:

- `titleOverride`
- `productIdentifierOverride`
- `descriptionPlainTextOverride`
- `priceAmount`
- `originalPriceAmount`
- `discountPercent`
- `currencyId`

These are applied only when a variation is selected.

---

# 5. DTO and API Contract Design

The API does not expose JPA entities directly.

> We split the response into small DTOs to avoid exposing JPA entities, keep strong typing, and separate API contract from persistence model. This makes tests easier and allows contract evolution without breaking the database model.

Main contract:

- `ItemResponse`

Composed DTOs:

- `ItemAttributeResponse`
- `ItemPictureResponse`
- `ItemVariationResponse`
- `ItemVariationAttributeResponse`
- `VariationDefinitionResponse`

Resolution metadata added to the contract:

- `selected_variation`
- `variation_resolved`

This gives the frontend explicit context about whether the response is variant-resolved.

---

# 6. Mapper Responsibilities

`ItemMapperImpl` acts as a composition and transformation layer between domain and API contract.

It does not contain domain decision-making (which lives in the service), but it is responsible for shaping the final response representation.

Responsibilities:

- Map entities to DTOs.
- Build `variation_definitions` from variation attributes.
- Resolve selected variation into an effective item view.
- Merge base and selected attributes for resolved responses.
- Resolve selected variation pictures.
- Normalize variation attribute schema across all variations in the response.

Normalization rule:

- Every variation of the same item exposes the same set of `technical_name` fields.
- Missing values are represented as `null`.

This improves frontend consistency and avoids conditional rendering complexity.

---

# 7. Service and Domain Rules

`ItemServiceImpl` enforces core business rules before returning responses.

Service-level validation ensures domain consistency even if seed or persistence data becomes malformed, protecting the integrity of the product experience layer.

## 7.1 Attribute Schema Consistency Rule

For a given item, all variations must expose the same attribute field names (`name`) and same cardinality.

If inconsistent variation schemas are detected, service throws `BadResourceRequestException`.

Strict hardening option: in addition to set equality, validate `distinctCount == totalCount` per variation to reject duplicated attribute fields explicitly.

## 7.2 Request Validation Rules

- Missing item id -> `NoSuchResourceFoundException`
- Missing variation code in `/items/variations/{variationCode}` -> `NoSuchResourceFoundException`
- `variationCode` that does not belong to the requested item id -> `BadResourceRequestException` (HTTP 400)

This keeps behavior explicit and predictable.

---

# 8. Repository and Fetching Strategy

Repository methods load full detail graphs with `@EntityGraph` to avoid partial lazy state in detail use cases.

Implemented lookups:

- list detail (`findAllDetail`) for `GET /items` to prevent N+1 during DTO mapping.
- by item id (`findItemDetailById`)
- by variation code (`findItemDetailByVariationCode`)

The variation-code query returns the owning item with full relationships needed for mapping.

---

# 9. Persistence and Seed Strategy

The project uses H2 in-memory persistence with deterministic startup data.

- Schema is generated from JPA entities (`spring.jpa.hibernate.ddl-auto=create`).
- `data.sql` seeds item, variation, attribute, and picture data.

Seed decisions implemented:

- Unique `variation_code` values.
- Consistent variation attribute schemas per product.
- Rich sample inventory for realistic detail scenarios.

---

# 10. Error Handling

A global `@ControllerAdvice` provides consistent error payloads for:

- 404 Not Found
- 400 Bad Request
- 500 Internal Server Error

This avoids leaking internal exceptions and simplifies frontend error handling.

---

# 11. Testing Strategy

Testing is aligned by layer responsibility:

- Controller contract tests: endpoint behavior and JSON contract.
- Service unit tests: orchestration and business-rule enforcement.
- Mapper unit tests: transformation and variant-resolution correctness.
- Repository integration tests: real query/fetch behavior in H2.

This test layout supports safe evolution of both behavior and contract.

Testing was executed in incremental TDD-style cycles (red/green/refactor) for contract changes, service rules, and mapper behavior.

---

# 12. Why `AI_GUIDE.md` Was Created

`AI_GUIDE.md` was introduced as an engineering governance document for AI-assisted development.

Reasons:

1. Define non-negotiable architecture constraints (Controller -> Service -> Repository).
2. Enforce DTO-only API exposure (never return entities directly).
3. Keep business logic out of controllers.
4. Standardize validation, error-handling, and testing expectations.
5. Reduce low-quality or inconsistent AI-generated changes.
6. Preserve human ownership: AI assists, developers review and decide.

It acts as a quality contract so AI collaboration remains reliable, auditable, and aligned with backend best practices.

---

# 13. Future Evolution

Potential next improvements:

- Parent/child catalog model for grouped products.
- Stronger DB-level invariants for variation schema consistency.
- Search/filter endpoints.
- API versioning.
- Caching for high-read detail endpoints.
