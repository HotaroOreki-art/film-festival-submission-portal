# Film Festival Submission Portal

Lab 03 continues the Lab 02 API. Filmmaker profiles and film listings are still stored in PostgreSQL. This version adds request validation, paged collection responses, and one error format for failed requests.

Earlier Spring Boot work is in [HotaroOreki-art/springboot](https://github.com/HotaroOreki-art/springboot).

## Setup

1. Install PostgreSQL and keep it running on `localhost:5432`.
2. Create the database if it does not already exist:

```powershell
& "C:\Program Files\PostgreSQL\19\bin\psql.exe" -U postgres -h localhost -p 5432 -c "CREATE DATABASE film_festival_db;"
```

3. Put the local `postgres` password in `src/main/resources/application.properties`.
4. Start the app from this folder:

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8080`. `spring.jpa.hibernate.ddl-auto=update` keeps existing tables and rows after a restart.

## Database

| Setting | Value |
| --- | --- |
| URL | `jdbc:postgresql://localhost:5432/film_festival_db` |
| Username | `postgres` |
| Password | local `postgres` password |

## What each record stores

`FilmmakerProfile` has a generated id, name, unique contact email, bio, and genre tags.

`FilmEntry` has a generated id, title, synopsis, tags, and an owner profile id. A listing cannot be saved unless that owner already exists.

## Validation

Create and replace requests must send every editable field.

- Name and title: 2 to 100 characters after trimming
- Email: valid format, at most 254 characters
- Bio and synopsis: 5 to 1000 characters after trimming
- Tags: required array, 0 to 10 items, each 1 to 40 characters after trimming
- Owner id: required positive number on listing create and replace

PATCH only changes fields that are present. An omitted field stays as it is. `{}` is accepted and changes nothing. `[]` clears tags. An explicit `null` on a required field returns 400.

Path ids and owner ids must be positive. Collection routes take `page` (default 0) and `size` (default 10, from 1 to 100). Search needs a non-blank `tag`.

## Pagination

`GET /api/profiles`, `GET /api/profiles/search`, `GET /api/listings`, `GET /api/listings/search`, and `GET /api/listings/by-owner/{ownerId}` return:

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

Results are sorted by id. A page past the end still returns 200 with empty `content` and the real totals.

## Errors

Failed requests return:

```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/profiles",
  "errors": {
    "name": "size must be between 2 and 100"
  }
}
```

- 400 for invalid input, bad paging, malformed JSON, or a missing parameter
- 404 if the profile, listing, or owner does not exist
- 409 if the contact email is already used
- 500 with `Internal server error` if something unexpected happens

## Endpoints

| Method | Path |
| --- | --- |
| POST | `/api/profiles` |
| GET | `/api/profiles?page=0&size=10` |
| GET | `/api/profiles/{id}` |
| PUT | `/api/profiles/{id}` |
| PATCH | `/api/profiles/{id}` |
| GET | `/api/profiles/search?tag=documentary&page=0&size=10` |
| POST | `/api/listings` |
| GET | `/api/listings?page=0&size=10` |
| GET | `/api/listings/{id}` |
| PUT | `/api/listings/{id}` |
| PATCH | `/api/listings/{id}` |
| GET | `/api/listings/search?tag=short-film&page=0&size=10` |
| GET | `/api/listings/by-owner/{ownerId}?page=0&size=10` |

Create still returns 201. Reads and updates return 200.

### Sample requests

```http
POST /api/profiles
Content-Type: application/json

{
  "name": "Mira Sen",
  "email": "mira@example.test",
  "bio": "Independent documentary filmmaker",
  "genreTags": ["documentary"]
}
```

```http
POST /api/listings
Content-Type: application/json

{
  "title": "Night Market",
  "synopsis": "Short documentary about an evening market",
  "tags": ["short-film"],
  "ownerId": 1
}
```

```http
GET /api/profiles/search?tag=documentary
GET /api/listings/by-owner/1
PATCH /api/profiles/1
Content-Type: application/json

{
  "bio": "Documentary filmmaker based in the city"
}
```

## Checks

Import `postman/Film-Festival-Submission-Portal.postman_collection.json`, or send the same requests with another client. Create the profile first, then the listing, and reuse the returned ids.

## Verification

These checks were run against the local app and `film_festival_db`.

| Check | Result |
| --- | --- |
| Valid profile and listing create | 201 |
| Paged list and search, including `tag=documentary` | 200 with `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last` |
| Empty search and page past the end | 200, empty `content`, totals kept |
| Invalid POST, PUT, and PATCH | 400, stored row unchanged |
| `{}` PATCH | 200, record unchanged |
| `[]` on tags | 200, tags cleared |
| Explicit null on a required PATCH field | 400 |
| Invalid id, page, or size | 400 |
| Missing profile, listing, or owner | 404 |
| Duplicate email | 409 |
| Malformed JSON | 400 |
| Simulated unexpected error | 500, message `Internal server error`, empty `errors` |
