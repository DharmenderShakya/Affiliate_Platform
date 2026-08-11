# Category Module (Phase 3)

CMS category management with hierarchical (parent/child) organization.

## Data model

`categories` table (`V3__create_category_schema.sql`), entity `com.affiliate.service.entity.Category`:

| Column          | Type          | Notes                                             |
|-----------------|---------------|----------------------------------------------------|
| id              | UUID          | PK                                                  |
| name            | VARCHAR(150)  | required                                            |
| slug            | VARCHAR(180)  | unique, auto-generated from name if omitted         |
| description     | VARCHAR(1000) | optional                                            |
| image_url       | VARCHAR(500)  | optional                                            |
| parent_id       | UUID          | optional, self-referencing FK, `ON DELETE SET NULL` |
| display_order   | INTEGER       | default 0                                           |
| is_active       | BOOLEAN       | default true                                        |
| created_at / updated_at | TIMESTAMP | audit fields (`BaseEntity`)                  |

Deleting a category orphans its children (they become top-level) rather than cascading the delete.

## Endpoints

All routes are under `/api/categories` (context path `/api`). All require authentication; write operations additionally require an elevated role.

| Method | Path                  | Roles                                 | Description                                  |
|--------|-----------------------|----------------------------------------|-----------------------------------------------|
| POST   | `/categories`         | SUPER_ADMIN, ADMIN, EDITOR             | Create a category                             |
| PUT    | `/categories/{id}`    | SUPER_ADMIN, ADMIN, EDITOR             | Replace a category's details                  |
| DELETE | `/categories/{id}`    | SUPER_ADMIN, ADMIN, EDITOR             | Delete a category (children are orphaned)     |
| GET    | `/categories/{id}`    | SUPER_ADMIN, ADMIN, EDITOR, VIEWER     | Get a single category                         |
| GET    | `/categories`         | SUPER_ADMIN, ADMIN, EDITOR, VIEWER     | Flat list, ordered by `displayOrder`          |
| GET    | `/categories/tree`    | SUPER_ADMIN, ADMIN, EDITOR, VIEWER     | Top-level categories with nested `children`   |

Swagger/OpenAPI docs (including these operations) are served at `/api/swagger-ui.html`.

## Request / response shape

**Request** (`CategoryRequest`, used for both create and update):

```json
{
  "name": "Electronics",
  "slug": "electronics",
  "description": "All electronics",
  "imageUrl": "https://cdn.example.com/electronics.png",
  "parentId": null,
  "displayOrder": 1,
  "active": true
}
```

- `name` is required; everything else is optional.
- `slug` may be omitted — see slug generation below.
- Update is a full replace: omitted/`null` `parentId` clears the parent (moves the category to top level); `displayOrder`/`active` are the exceptions — `null` there means "leave unchanged".

**Response** (`CategoryResponse`):

```json
{
  "id": "...",
  "name": "Electronics",
  "slug": "electronics",
  "description": "All electronics",
  "imageUrl": null,
  "parentId": null,
  "parentName": null,
  "displayOrder": 1,
  "active": true,
  "createdAt": "...",
  "updatedAt": "...",
  "children": []
}
```

`children` is only populated on `GET /categories/tree`; it's an empty list on every other endpoint.

## Business rules

- **Slug generation**: if `slug` is omitted, it's derived from `name` (lowercased, diacritics stripped, non-alphanumeric runs collapsed to a single hyphen) and auto-uniquified with a `-2`, `-3`, … suffix on collision. An explicitly-supplied slug that collides with an existing category instead fails with `409 Conflict`.
- **Hierarchy validation**: a category cannot be set as its own parent, and cannot be re-parented under one of its own descendants (cycle detection walks the ancestor chain) — both cases return `400 Bad Request`.
- **Not found**: an unknown category id, or an unknown `parentId`, returns `404 Not Found`.

## Error responses

Handled centrally by `GlobalExceptionHandler`:

| Status | Cause                                              |
|--------|-----------------------------------------------------|
| 400    | Validation failure, invalid hierarchy, malformed UUID path variable |
| 401    | Missing/invalid JWT                                |
| 403    | Authenticated but role not permitted                |
| 404    | Category or parent not found                        |
| 409    | Slug already in use                                  |

## Testing

- **Unit tests**: `CategoryServiceImplTest` (business rules, slug generation, tree building — Mockito, no DB) and `SlugUtilTest` (pure slugify logic).
- **Integration tests**: `CategoryControllerIntegrationTest` — full Spring context, real security filter chain, real Postgres-backed repository via `@SpringBootTest` + `@AutoConfigureMockMvc`. Requires a running Postgres instance matching `application.yml` (same prerequisite as `AffiliateServiceApplicationTests`); role-based access is simulated with `@WithMockUser` rather than real JWTs.

Run everything:

```bash
mvn test
```

Run just the DB-free unit tests:

```bash
mvn test -Dtest=CategoryServiceImplTest,SlugUtilTest
```

## Postman

See `postman/Category-Module.postman_collection.json`. Run **Auth > Login** first (update the email/password in the request body to a real seeded admin account) to populate the `accessToken` collection variable used by every Category request. `categoryId` and `childCategoryId` are captured automatically from the create responses.
