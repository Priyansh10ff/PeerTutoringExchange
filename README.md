# Peer Tutoring Exchange

Spring Boot Lab 02. A tutor can have multiple tutoring offers. Each offer belongs to one existing tutor.

## Run the application

Use JDK 17 or 21. Open a terminal in the folder containing `pom.xml`. The Maven wrapper downloads Maven and the dependencies on the first run.

**Windows PowerShell**

```powershell
.\mvnw.cmd spring-boot:run
```

**macOS or Linux**

```sh
sh mvnw spring-boot:run
```

Open [the profile list](http://localhost:8080/api/profiles). A new database returns `[]`. Send JSON requests with the header `Content-Type: application/json`.

## Database

The application uses file-based H2 with Spring Data JPA. No separate database installation is needed. The connection settings are in `src/main/resources/application.properties`.

| Setting | Value |
| --- | --- |
| JDBC URL | `jdbc:h2:file:./data/peertutoring` |
| Username | `sa` |
| Password | Empty |
| Schema | Hibernate creates or updates tables on startup |

The file `data/peertutoring.mv.db` is relative to the working directory. Stop the server with Ctrl+C and restart from the same folder to reuse your records. The database and build output are excluded from Git.

## Example requests

Create a tutor with `POST /api/profiles`.

```json
{
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "tags": ["java"]
}
```

Use the returned profile ID as `ownerId` in `POST /api/listings`. This example assumes the ID is 1.

```json
{
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "tags": ["collections"],
  "ownerId": 1
}
```

Search with `GET /api/profiles/search?tag=JaVa` and `GET /api/listings/search?tag=Collections`. Use `GET /api/listings/by-owner/1` to retrieve Asha's listings.

[requests.http](requests.http) contains the full request checklist for all 13 endpoints, including expected results. Start with a fresh database and use the IDs returned by the two create requests.

## DTOs and updates

Both modules have separate create, replace, patch and response DTOs. The service maps between DTOs and JPA entities. Only response DTOs include the generated ID.

| Response | Fields |
| --- | --- |
| TutorProfileResponse | `id`, `name`, `email`, `bio`, `tags` |
| TutoringOfferResponse | `id`, `title`, `description`, `tags`, `ownerId` |

The offer description covers the topic and intended learner level. The offer stores a many-to-one link to its tutor and returns the tutor's ID. Email addresses are stored in lowercase and must be unique across profiles.

- POST and PUT require every editable field, including at least one nonblank tag. PUT keeps the existing ID.
- PATCH changes only supplied, non-null fields. Omitted fields and explicit JSON `null` keep their previous values. Supplying `tags` replaces the entire list.
- Tag searches match the complete tag, ignore case and return each matching record once.

For example, after creating Asha above, send `PATCH /api/profiles/1` with `{"bio":"Teaches Java and DSA"}`. The response keeps the same ID, name, email and tags.

```json
{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Teaches Java and DSA",
  "tags": ["java"]
}
```

## Verification results

Maven compiled the project for Java 17. The running application passed 66 HTTP checks on JDK 21 with a temporary file-based H2 database.

| Check | Observed result |
| --- | --- |
| Create, list and retrieve both resources | 201 on creation, 200 on reads, expected DTO fields |
| Full and partial updates | 200, IDs preserved, unchanged fields retained |
| Exact mixed-case tag searches and duplicate tags | Each matching record returned once |
| Empty lists, unknown tags and partial tag matches | 200 with `[]` |
| Existing owner with zero or multiple offers | 200 with only that owner's offers |
| Missing profile, listing or owner | 404 |
| Invalid email, blank fields, incomplete PUT and missing search input | 400 |
| Duplicate email on create or update, including case changes | 409 |
| Stop and restart using the same database | Profiles, offers, tags and owner links were retained |
