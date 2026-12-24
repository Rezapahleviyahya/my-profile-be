# Profile Website — Backend CMS

A headless CMS and API for the profile website frontend (`my-profile-fe`),
built with **Kotlin** and **Spring Boot**. It serves the public read API the
frontend consumes, an authenticated admin API for editing content, and an **MCP
server** so an AI assistant can read and edit content over the Model Context
Protocol.

The response shapes match the frontend contract exactly (the Zod schemas in
`my-profile-fe/src/lib/schemas.ts`), and the seed data mirrors the frontend's
mock fixtures, so pointing the frontend at this API (`USE_MOCK=false`) renders
the same content it shows in mock mode.

## Stack

- **Kotlin** on **Spring Boot 3.3** (Web, Data JPA, Validation, Actuator)
- **PostgreSQL** in production, **H2** in-memory for local dev and tests
- **Flyway** for schema migrations and seed data
- **JSoup** to sanitize CMS-authored HTML before it is stored
- **Gradle** (Kotlin DSL) with the wrapper
- **JUnit 5** + Spring MockMvc for tests

No JDK is needed on the host: build and run through Docker. If you do have a
JDK 21 toolchain, `./gradlew` works directly.

## Running

### Local dev (H2, no database)

```bash
# With a local JDK 21:
./gradlew bootRun --args='--spring.profiles.active=dev'

# Or in Docker:
docker run --rm -p 8080:8080 -v "$PWD":/src -w /src gradle:8.10.2-jdk21 \
  gradle bootRun --args='--spring.profiles.active=dev' --no-daemon
```

The `dev` profile uses an in-memory H2 database seeded from the migrations and
sets a default admin key `dev-admin-key`. The API is at http://localhost:8080.

### Full stack (PostgreSQL) with Docker Compose

```bash
ADMIN_API_KEY=your-strong-key docker compose up --build
```

This starts PostgreSQL and the API (on :8080), runs the Flyway migrations, and
seeds the content.

### Tests

```bash
./gradlew test
# or
docker run --rm -v "$PWD":/src -w /src gradle:8.10.2-jdk21 gradle test --no-daemon
```

## Public API (consumed by the frontend)

Read-only, no auth. Matches the frontend contract field-for-field.

| Endpoint              | Returns           | Notes                          |
| --------------------- | ----------------- | ------------------------------ |
| `GET /profile`        | `Profile`         |                                |
| `GET /projects`       | `Project[]`       | Featured first, then by title  |
| `GET /projects/{slug}`| `Project` or 404  |                                |
| `GET /experience`     | `Experience[]`    | Newest first by `startDate`    |
| `GET /skills`         | `Skill[]`         |                                |
| `GET /posts`          | `BlogPost[]`      | Newest first by `publishedAt`  |
| `GET /posts/{slug}`   | `BlogPost` or 404 |                                |

Unknown slugs return HTTP 404, which the frontend maps to its not-found page.
Optional fields (`endDate`, `location`, `level`, `coverImage`, `resumeUrl`) are
omitted when absent, matching the Zod `.optional()` fields.

### Pointing the frontend at this API

In `my-profile-fe`, set:

```bash
USE_MOCK=false
API_BASE_URL=http://localhost:8080
```

## Admin API (authenticated editing)

Under `/admin`, guarded by a static API key sent in the `x-api-key` header
(`ADMIN_API_KEY`). If the key is unset the admin API refuses every request
(fail closed). Writes use `PUT .../{id}` with the full object, so create and
update share one idempotent path.

| Endpoint                      | Action                        |
| ----------------------------- | ----------------------------- |
| `PUT /admin/profile`          | Create/update the profile     |
| `GET /admin/projects`         | List (same as public)         |
| `PUT /admin/projects/{id}`    | Create/update a project       |
| `DELETE /admin/projects/{id}` | Delete a project              |
| `PUT /admin/experience/{id}`  | Create/update an experience   |
| `DELETE /admin/experience/{id}` | Delete an experience        |
| `PUT /admin/skills/{id}`      | Create/update a skill         |
| `DELETE /admin/skills/{id}`   | Delete a skill                |
| `PUT /admin/posts/{id}`       | Create/update a blog post     |
| `DELETE /admin/posts/{id}`    | Delete a blog post            |

Example:

```bash
curl -X PUT http://localhost:8080/admin/skills/s12 \
  -H "x-api-key: dev-admin-key" \
  -H "Content-Type: application/json" \
  -d '{"id":"s12","name":"Kotlin","category":"Languages","level":5}'
```

Blog post `contentHtml` is sanitized server-side with a conservative allow-list
before being stored, because the frontend renders it directly.

## Frontend cache revalidation

The frontend caches each data function with a tag (`profile`, `projects`,
`project-<slug>`, `experience`, `skills`, `posts`, `post-<slug>`). After any
write, this backend POSTs the affected tags to the frontend's revalidation
route so it refreshes on demand:

```
POST {REVALIDATION_URL}
x-revalidate-secret: {REVALIDATION_SECRET}
{ "tags": ["projects", "project-design-system"] }
```

Configure it with `REVALIDATION_URL` and `REVALIDATION_SECRET` (which must match
the frontend's `REVALIDATE_SECRET`). The frontend route handler lives at
`my-profile-fe/src/app/api/revalidate/route.ts`. When unset, revalidation is
skipped and the frontend still revalidates on its own daily schedule.

## MCP server

The CMS is exposed over the Model Context Protocol so an AI assistant (Kiro,
Claude Desktop, any MCP client) can read and edit content. It runs over
**stdio** under the `mcp` Spring profile; the web server is off and stdout
carries only JSON-RPC frames (logs go to stderr).

Build the jar once, then point your MCP client at it:

```bash
./gradlew bootJar   # produces build/libs/my-profile-be-0.1.0.jar
```

Example MCP client config (see `mcp.example.json`):

```json
{
  "mcpServers": {
    "my-profile-cms": {
      "command": "java",
      "args": [
        "-jar",
        "/absolute/path/to/my-profile-be/build/libs/my-profile-be-0.1.0.jar",
        "--spring.profiles.active=mcp,dev"
      ]
    }
  }
}
```

Use `mcp,dev` for a local H2 store, or set `DB_*` env vars (with just `mcp`) to
operate on the same PostgreSQL database the API uses.

### Tools

Read: `get_profile`, `list_projects`, `get_project`, `list_experience`,
`list_skills`, `list_posts`, `get_post`.

Write: `set_profile`, `save_project`, `delete_project`, `save_experience`,
`delete_experience`, `save_skill`, `delete_skill`, `save_post`, `delete_post`.

Write tools take the full content object matching the frontend contract. They
run through the same service layer as the REST API, so HTML sanitization and
frontend revalidation apply identically.

## Configuration

All via environment variables (see `.env.example`):

| Variable               | Default                                   | Purpose                                 |
| ---------------------- | ----------------------------------------- | --------------------------------------- |
| `DB_URL`               | `jdbc:postgresql://localhost:5432/cms`    | JDBC URL (default profile)              |
| `DB_USERNAME`          | `cms`                                     | DB user                                 |
| `DB_PASSWORD`          | `cms`                                     | DB password                             |
| `ADMIN_API_KEY`        | _(empty; admin disabled)_                 | Admin API key (`x-api-key`)             |
| `REVALIDATION_URL`     | _(empty; disabled)_                       | Frontend revalidation webhook URL       |
| `REVALIDATION_SECRET`  | _(empty)_                                 | Shared secret for the webhook           |
| `PORT`                 | `8080`                                    | HTTP port                               |

## Project structure

```
src/main/kotlin/com/reza/cms/
  CmsApplication.kt          Spring Boot entry point
  domain/Entities.kt         JPA entities (mirror the contract)
  repository/Repositories.kt Spring Data repositories
  dto/Dtos.kt                API DTOs (= the frontend contract) + validation
  service/
    ContentService.kt        read + CRUD, used by REST and MCP
    Mappers.kt               entity <-> DTO
    HtmlSanitizer.kt         JSoup allow-list for contentHtml
    RevalidationService.kt   frontend cache revalidation webhook
  web/
    PublicController.kt      public read API
    ApiExceptionHandler.kt   404 / validation error responses
  admin/AdminController.kt   authenticated CRUD
  config/ApiKeyFilter.kt     admin API-key auth
  mcp/
    McpStdioServer.kt        MCP JSON-RPC over stdio
    McpTools.kt              CMS operations as MCP tools
src/main/resources/
  application.yaml           default (PostgreSQL)
  application-dev.yaml       local H2
  application-mcp.yaml       MCP stdio profile
  logback-spring.xml         logs to stderr under the mcp profile
  db/migration/              Flyway schema (V1) + seed (V2)
```
