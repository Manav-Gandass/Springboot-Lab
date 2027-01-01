# Home Repair Service Hub

Spring Boot REST API for managing customer profiles and home repair requests.

## Tech Stack

- Java 17
- Spring Boot 4 (Web MVC, Data JPA, Bean Validation)
- PostgreSQL (runtime)
- H2 (tests)

## Setup

1. Create a PostgreSQL database named `homerepairhub`.
2. Copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties` and configure your database credentials (or set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`).
3. Start the application:
   ```bash
   ./mvnw spring-boot:run
   ```
   On Windows PowerShell:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
4. Run the test suite:
   ```bash
   ./mvnw clean test
   ```
   On Windows PowerShell:
   ```powershell
   .\mvnw.cmd clean test
   ```

## Endpoints

### Customer Profiles (`/api/profiles`)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/profiles` | Create a customer profile |
| `GET` | `/api/profiles?page=0&size=10` | List profiles (paginated, sorted by `id` asc) |
| `GET` | `/api/profiles/{id}` | Get a profile by ID |
| `PUT` | `/api/profiles/{id}` | Replace a profile completely |
| `PATCH` | `/api/profiles/{id}` | Partially update a profile (`{}` is a no-op; `tags: []` clears tags) |
| `GET` | `/api/profiles/search?tag=plumbing&page=0&size=10` | Search profiles by tag (distinct, case-insensitive, paginated) |

### Repair Requests (`/api/listings`)

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/listings` | Create a repair request listing |
| `GET` | `/api/listings?page=0&size=10` | List repair requests (paginated, sorted by `id` asc) |
| `GET` | `/api/listings/{id}` | Get a repair request by ID |
| `PUT` | `/api/listings/{id}` | Replace a repair request completely |
| `PATCH` | `/api/listings/{id}` | Partially update a repair request (`{}` is a no-op; `tags: []` clears tags) |
| `GET` | `/api/listings/search?tag=plumbing&page=0&size=10` | Search repair requests by tag (distinct, case-insensitive, paginated) |
| `GET` | `/api/listings/by-owner/{ownerId}?page=0&size=10` | List repair requests for an owner (404 if owner does not exist) |

## Pagination Response Shape

Collection routes accept `page` (default `0`, min `0`) and `size` (default `10`, range `1` to `100`) and return:

```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

Out-of-range pages return HTTP `200` with an empty `content` array and accurate totals.

## Validation Rules

- `customerName` / `title`: required on create/replace, nonblank, 2 to 100 characters after trimming.
- `email`: required on create/replace, valid email format, at most 254 characters, unique (case-insensitive check plus database unique constraint).
- `serviceAreaDescription` / `description`: required on create/replace, nonblank, 5 to 1000 characters after trimming.
- `tags`: array required on create/replace, 0 to 10 items, each nonblank and 1 to 40 characters after trimming.
- `ownerId`: required on create/replace, positive integer.
- `id` / `ownerId` path variables: positive integers.
- `tag` search query parameter: required, nonblank, 1 to 40 characters after trimming.
- `PATCH` requests preserve omitted fields, reject explicit `null` on editable fields, allow `tags: []` to clear tags, and treat `{}` as a valid no-op.

## Error Response Shape

All handled errors return a consistent JSON structure:

```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/profiles",
  "errors": {
    "email": "email must be a valid email address"
  }
}
```

- `400`: Validation failures, `InvalidRequestException`, malformed JSON, wrong parameter types, missing required parameters.
- `404`: Missing customer profile/owner, missing repair request, or unknown route.
- `405` / `415`: Framework HTTP status codes preserved.
- `409`: Duplicate customer profile email.
- `500`: Unhandled exceptions return `message: "Internal server error"` with an empty `errors` object; the cause is logged server-side.

## Postman Collection

Import `postman/HomeRepairServiceHub.postman_collection.json` into Postman and set `baseUrl` (default `http://localhost:8080`). It covers valid CRUD, pagination, tag search (`plumbing`), out-of-range pages, validation errors, duplicate email conflict, malformed JSON, missing resources, and framework HTTP errors (`405` / `415`).
