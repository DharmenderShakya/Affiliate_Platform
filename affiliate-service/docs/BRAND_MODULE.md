# Brand Module (Phase 4)

CMS brand management (logos, banners, and website links for product/affiliate brands). Unlike categories, brands are flat — no parent/child hierarchy.

## Data model

`brands` table (`V4__create_brand_schema.sql`), entity `com.affiliate.service.entity.Brand`:

| Column          | Type          | Notes                                    |
|-----------------|---------------|-------------------------------------------|
| id              | UUID          | PK                                         |
| name            | VARCHAR(150)  | required                                   |
| slug            | VARCHAR(180)  | unique, auto-generated from name if omitted |
| description     | VARCHAR(1000) | optional                                   |
| logo_url        | VARCHAR(500)  | optional, must be an image URL             |
| banner_url      | VARCHAR(500)  | optional, must be an image URL             |
| website_url     | VARCHAR(500)  | optional, must be a well-formed URL        |
| display_order   | INTEGER       | default 0                                  |
| is_active       | BOOLEAN       | default true                               |
| created_at / updated_at | TIMESTAMP | audit fields (`BaseEntity`)         |

## Endpoints

All routes are under `/api/brands` (context path `/api`). All require authentication; write operations additionally require an elevated role.

| Method | Path             | Roles                               | Description                          |
|--------|------------------|--------------------------------------|----------------------------------------|
| POST   | `/brands`        | SUPER_ADMIN, ADMIN, EDITOR           | Create a brand                         |
| PUT    | `/brands/{id}`   | SUPER_ADMIN, ADMIN, EDITOR           | Replace a brand's details              |
| DELETE | `/brands/{id}`   | SUPER_ADMIN, ADMIN, EDITOR           | Delete a brand                         |
| GET    | `/brands/{id}`   | SUPER_ADMIN, ADMIN, EDITOR, VIEWER   | Get a single brand                     |
| GET    | `/brands`        | SUPER_ADMIN, ADMIN, EDITOR, VIEWER   | Flat list, ordered by `displayOrder`   |

Swagger/OpenAPI docs (including these operations) are served at `/api/swagger-ui.html`.

## Request / response shape

**Request** (`BrandRequest`, used for both create and update):

```json
{
  "name": "Nike",
  "slug": "nike",
  "description": "Just Do It",
  "logoUrl": "https://cdn.example.com/nike/logo.png",
  "bannerUrl": "https://cdn.example.com/nike/banner.webp",
  "websiteUrl": "https://nike.com",
  "displayOrder": 1,
  "active": true
}
```

- `name` is required; everything else is optional.
- `slug` may be omitted — see slug generation below.
- `logoUrl`/`bannerUrl`/`websiteUrl` are validated as well-formed URLs at the DTO level; `logoUrl`/`bannerUrl` are additionally checked at the service level (see logo/banner validation below).
- Update is a full replace, except `displayOrder`/`active`, where `null` means "leave unchanged".

**Response** (`BrandResponse`):

```json
{
  "id": "...",
  "name": "Nike",
  "slug": "nike",
  "description": "Just Do It",
  "logoUrl": "https://cdn.example.com/nike/logo.png",
  "bannerUrl": "https://cdn.example.com/nike/banner.webp",
  "websiteUrl": "https://nike.com",
  "displayOrder": 1,
  "active": true,
  "createdAt": "...",
  "updatedAt": "..."
}
```

## Business rules

- **Slug generation**: same convention as Category — if `slug` is omitted, it's derived from `name` and auto-uniquified with a `-2`, `-3`, … suffix on collision. An explicitly-supplied slug that collides fails with `409 Conflict`.
- **Logo/banner validation**: two layers.
  1. `@URL` (Hibernate Validator) on `logoUrl`/`bannerUrl`/`websiteUrl` enforces a well-formed URL.
  2. The service additionally checks that `logoUrl`/`bannerUrl` end with a recognized image extension (`.jpg`, `.jpeg`, `.png`, `.gif`, `.svg`, `.webp`; query strings are ignored, e.g. `banner.webp?v=2` is valid). A syntactically valid but non-image URL (e.g. `logo.pdf`) is rejected with `400 Bad Request`.
- **Not found**: an unknown brand id returns `404 Not Found`.

## Error responses

Handled centrally by `GlobalExceptionHandler`:

| Status | Cause                                                          |
|--------|------------------------------------------------------------------|
| 400    | Validation failure, non-image logo/banner URL, malformed UUID path variable |
| 401    | Missing/invalid JWT                                              |
| 403    | Authenticated but role not permitted                              |
| 404    | Brand not found                                                    |
| 409    | Slug already in use                                                 |

## Testing

- **Unit tests**: `BrandServiceImplTest` (slug generation, logo/banner validation, CRUD — Mockito, no DB).
- **Integration tests**: `BrandControllerIntegrationTest` — full Spring context, real security filter chain, real Postgres-backed repository via `@SpringBootTest` + `@AutoConfigureMockMvc`. Requires a running Postgres instance matching `application.yml` (same prerequisite as `AffiliateServiceApplicationTests`); role-based access is simulated with `@WithMockUser` rather than real JWTs.

Run everything:

```bash
mvn test
```

Run just the DB-free unit test:

```bash
mvn test -Dtest=BrandServiceImplTest
```

## Postman

See `postman/Brand-Module.postman_collection.json`. Run **Auth > Login** first (update the email/password in the request body to a real seeded admin account) to populate the `accessToken` collection variable used by every Brand request. `brandId` is captured automatically from the create response.
