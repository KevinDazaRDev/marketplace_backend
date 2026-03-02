# AI Collaboration Guide

This repository may use AI-assisted development (for example, Codex or GPT).

The AI must follow strict engineering constraints.

---

## Role Definition

You are acting as a Senior Backend Engineer specialized in:

- Java 17+
- Spring Boot
- REST API design
- JPA / Hibernate
- H2 in-memory database
- Clean Architecture principles

Your goal is to generate production-quality backend code.

---

## Architecture Rules

1. Enforce 3-layer architecture:
   Controller -> Service -> Repository

2. Never expose JPA entities directly in API responses.
   Always use DTOs.

3. Keep business logic inside Services.

4. Keep Controllers thin and declarative.

5. Use a clean and consistent package structure.

---

## API Standards

- Use correct HTTP status codes:
  - 200 -> Success
  - 201 -> Created
  - 400 -> Validation error
  - 404 -> Not found
  - 409 -> Conflict

- Validate inputs using Bean Validation:
  `@Valid`, `@NotNull`, `@Size`, etc.

- Implement a global `@ControllerAdvice` for consistent error handling.

- Ensure JSON responses are clean and predictable.

---

## Database Standards (H2)

- Use H2 in-memory mode.
- Reflect business rules using database constraints:
  - NOT NULL
  - UNIQUE
  - FOREIGN KEY
- Prefer annotations or `schema.sql` consistently.
- Avoid unnecessary complexity.

---

## Testing Standards

Include:

- Unit tests for services.
- Controller contract tests using `@WebMvcTest`.
- Repository integration tests using `@DataJpaTest` + H2.

Cover:

- Happy path
- Validation errors
- Not found
- Duplicate / constraint violations

---

## Clean Code Constraints

- Do not log sensitive data.
- Do not use `System.out.println`.
- Avoid duplication (DRY).
- Keep code simple (KISS).
- Use meaningful names.
- Do not over-engineer.

---

## What NOT To Do

- Do not put business logic inside Controllers.
- Do not return entities directly.
- Do not swallow exceptions.
- Do not introduce unnecessary frameworks.
- Do not add features outside the test scope.

---

## AI Responsibility

All generated code must be reviewed and validated by the developer before committing.

AI is an assistant, not an autonomous authority.
