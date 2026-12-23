# Film Festival Submission Portal

Lab 02 Spring Boot API for filmmaker profiles and the draft film listings they manage.

This repository is the Lab 02 submission for the Film Festival Submission Portal. Earlier Spring Boot coursework lives in [HotaroOreki-art/springboot](https://github.com/HotaroOreki-art/springboot).

## Setup

1. Install PostgreSQL and make sure it is running on `localhost:5432`.
2. Create the database:

```powershell
& "C:\Program Files\PostgreSQL\19\bin\psql.exe" -U postgres -h localhost -p 5432 -c "CREATE DATABASE film_festival_db;"
```

3. In `src/main/resources/application.properties`, set `spring.datasource.password` to the local `postgres` password.
4. Start the application from this folder:

```powershell
.\mvnw.cmd spring-boot:run
```

The API listens on `http://localhost:8080`. Hibernate uses `ddl-auto=update`, so tables and rows stay in place across restarts.

## Database

| Setting | Value |
| --- | --- |
| URL | `jdbc:postgresql://localhost:5432/film_festival_db` |
| Username | `postgres` |
| Password | local `postgres` password |
| Schema | created and updated by Hibernate |

## Modules

- `FilmmakerProfile` stores a generated id, name, unique contact email, bio, and genre tags.
- `FilmEntry` stores a generated id, title, synopsis, genre or format tags, and a required owner profile.
- One profile can own many listings. A listing must refer to an existing profile.

## DTO decisions

Request and response bodies use DTOs in `edu.sst.filmfestivalsubmissionportal.dto`. Entities stay in the persistence and service layers.

| Operation | Profile DTO | Listing DTO | Fields |
| --- | --- | --- | --- |
| Create | `FilmmakerProfileCreateRequest` | `FilmEntryCreateRequest` | All editable fields. The generated id is assigned by the database. |
| Replace | `FilmmakerProfileReplaceRequest` | `FilmEntryReplaceRequest` | The full editable state. `PUT` overwrites every editable field and keeps the existing id. |
| Patch | `FilmmakerProfilePatchRequest` | `FilmEntryPatchRequest` | Only the fields included in the JSON body are changed. |
| Response | `FilmmakerProfileResponse` | `FilmEntryResponse` | Generated id plus the stored fields. A listing response includes `ownerId`. |

### PATCH and explicit null

- An omitted field is left unchanged.
- An explicit JSON `null` on `name`, `email`, `genreTags`, `title`, `synopsis`, `tags`, or `ownerId` returns `400`. Those fields cannot be cleared.
- An explicit JSON `null` on profile `bio` clears the bio. A blank bio is stored as `null`.
- Patching one field preserves every other stored field.

## Endpoints

Base URL: `http://localhost:8080`

| Method | Path | Success |
| --- | --- | --- |
| POST | `/api/profiles` | 201 |
| GET | `/api/profiles` | 200 |
| GET | `/api/profiles/{id}` | 200 |
| PUT | `/api/profiles/{id}` | 200 |
| PATCH | `/api/profiles/{id}` | 200 |
| GET | `/api/profiles/search?tag=` | 200 |
| POST | `/api/listings` | 201 |
| GET | `/api/listings` | 200 |
| GET | `/api/listings/{id}` | 200 |
| PUT | `/api/listings/{id}` | 200 |
| PATCH | `/api/listings/{id}` | 200 |
| GET | `/api/listings/search?tag=` | 200 |
| GET | `/api/listings/by-owner/{ownerId}` | 200 |

A search or list with no matches returns `[]`. Invalid input returns `400`. A missing record or owner returns `404`. A duplicate contact email returns `409`. Tag search matches a complete tag and ignores case.

### Sample requests

Create Mira Sen:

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

Create Night Market under that profile:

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

Find records by tag, then retrieve the listing through its owner:

```http
GET /api/profiles/search?tag=Documentary
GET /api/listings/search?tag=Short-Film
GET /api/listings/by-owner/1
```

Patch only the bio:

```http
PATCH /api/profiles/1
Content-Type: application/json

{
  "bio": "Documentary filmmaker based in the city"
}
```

## Request checklist

Import `postman/Film-Festival-Submission-Portal.postman_collection.json` into Postman, or send the same requests with another HTTP client. Run the create calls first, then copy the returned ids into the later requests.

## Verification results

These checks were run against `http://localhost:8080` after connecting to `film_festival_db`.

| Check | Result |
| --- | --- |
| Create Mira Sen | `201` with `id`, `name`, `email`, `bio`, and `genreTags` |
| Create Night Market under that profile | `201` with `id`, `title`, `synopsis`, `tags`, and `ownerId` |
| Search profiles with `tag=Documentary` | `200` and the Mira Sen profile |
| Search listings with `tag=Short-Film` | `200` and the Night Market listing |
| Retrieve the listing through its owner | `GET /api/listings/by-owner/1` returned Night Market |
| List and retrieve both modules | `200` responses contained DTO fields only |
| `PUT` profile and listing | `200` and the full editable state was stored |
| `PATCH` only the profile bio | `200`; name, email, and genre tags stayed the same |
| `PATCH` only the listing synopsis | `200`; title, tags, and owner stayed the same |
| Search with no matches | `200` and `[]` |
| Invalid profile input | `400` |
| Missing profile or listing | `404` |
| Duplicate email `MIRA@example.test` | `409` |
| Listings for an unknown owner | `404` |
| Create a listing for an unknown owner | `404` |
| `PATCH` profile with `"name": null` | `400`; the stored name stayed `Mira Sen` |
| `PATCH` profile with `"bio": null` | `200`; bio became `null` and the other fields stayed the same |
| `PATCH` listing with `"title": null` | `400`; the stored title stayed `Night Market` |
| Restart the application | Mira Sen and Night Market were still returned by `GET` |

HikariCP logged `HikariPool-1 - Start completed` and Hibernate connected to `jdbc:postgresql://localhost:5432/film_festival_db`.
