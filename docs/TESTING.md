# Testing Strategy

This document explains the testing approach used in this project and why each layer is tested differently.

## Goals

- Validate API contract stability.
- Enforce business rules in the service layer.
- Verify mapper behavior for variation resolution and response shaping.
- Ensure repository queries load the required object graph efficiently.

---

## 1) Test Pyramid in This Project

### Unit Tests
Fast, isolated tests with mocked dependencies.

- `ItemServiceImplTest`
- `ItemMapperImplTest`

What they validate:
- Service orchestration and domain guards.
- Mapper transformation logic and resolved-view behavior.
- Variation override behavior and fallback rules.

### Integration Tests
Spring context + persistence wiring.

- `ItemRepositoryIntegrationTest`
- `ItemControllerContractTest` (slice integration at web layer)

What they validate:
- Repository query correctness with real JPA mappings.
- HTTP contract shape, status codes, and error payload consistency.

---

## 2) Why `@WebMvcTest` for Controller Contract Tests

`@WebMvcTest(ItemController.class)` is used intentionally to test the web contract without loading the full application stack.

Benefits:

- Fast execution compared to full `@SpringBootTest`.
- Focus on request/response behavior (routing, JSON, status codes).
- Allows mocking `ItemService`, so controller behavior is tested in isolation.
- Keeps contract tests deterministic and easier to maintain.

What is covered:

- `GET /items/{id}`
- `GET /items/{id}?variationCode=...`
- `GET /items/variations/{variationCode}`
- Error responses via `GlobalExceptionHandler`.

---

## 3) Why EntityGraph Repository Tests Matter

The API requires a fully hydrated item detail graph (item + pictures + attributes + variations + variation attributes + variation pictures).

Repository methods use `@EntityGraph` to guarantee this loading strategy.

`ItemRepositoryIntegrationTest` verifies:

- List query (`findAllDetail`) loads the detail graph used by `GET /items`.
- Query by item id loads required associations.
- Query by variation code returns the owner item with full detail graph.
- Missing ids/codes return empty optionals.

Why this is important:

- Prevents lazy-loading surprises in mapper/service layers.
- Protects performance expectations for detail endpoints.
- Ensures data needed by BFF composition is always present.

---

## 4) Critical Business Rules Covered

### Variation selection and resolved view
- Selected variation can override title, product identifier, description, quantity, price, and pictures.
- Response includes `selected_variation` and `variation_resolved`.

### Variation attribute schema consistency
- Service rejects malformed data if variations of the same item do not share a consistent attribute schema.
- This is validated with a negative unit test (`BadResourceRequestException`).

### Response normalization for frontend consistency
- Mapper normalizes variation attribute schema so each variation exposes the same attribute field set.
- Missing values are represented as `null`.

### Error payload consistency
- Controller advice response shape is verified in contract tests (`timestamp`, `status`, `error`, `message`, `path`).

---

## 5) TDD Approach Used in This Project

The implementation followed an incremental TDD-oriented flow for critical behavior:

1. Define or adjust expected behavior in tests first (contract, service rule, mapper output).
2. Run tests and observe failure (Red).
3. Implement minimal production changes to satisfy behavior (Green).
4. Refactor while keeping tests green (Refactor).

How this appeared in practice:

- Controller contract tests (`@WebMvcTest`) were used to lock endpoint behavior and payload/error shape.
- Service unit tests were used to codify domain guards (for example, variation attribute schema consistency).
- Mapper unit tests were used to drive resolved-view output and normalization behavior.
- Repository integration tests validated fetch graph/query semantics required by upper layers.

This approach reduced regression risk while evolving from a persistence-shaped API to a product-experience-oriented contract.

---
