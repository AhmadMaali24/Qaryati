# Qaryati

Qaryati is a Spring Boot REST API for documenting Palestinian villages. It organizes village names and administrative affiliations, geography, historical population records, heritage, agriculture, local economy, and public facilities.

## Run locally

Start Docker Desktop with Linux containers. Run the following from the repository root in Windows CMD.

```cmd
powershell -NoProfile -ExecutionPolicy RemoteSigned -File docker\init-local.ps1
docker compose --env-file docker/.env up -d --build --wait
curl.exe -i "http://127.0.0.1:8082/api/v1/villages?page=0&size=1"
```

A fresh database returns HTTP 200 with an empty list. The Docker application listens on host port 8082. MySQL runs on the Compose network and stores its data in a named volume. Stop the services with `docker compose --env-file docker/.env stop`.

The [Docker guide](docker/README.md) covers Linux setup, local editor creation, persistence, and upgrades for existing volumes.

## Architecture

```mermaid
flowchart LR
    Client["HTTP client / Apidog"] --> Security["Spring Security filters"]
    Security --> Controllers["REST controllers"]
    Controllers --> Services["Domain services and rules"]
    Services --> Repositories["Spring Data JPA repositories"]
    Repositories --> Database[("MySQL")]
    Security -->|JDBC user lookup| Database
    Services -->|Elevation lookup| Provider["Open-Meteo adapter"]
```

The application is a modular monolith deployed as one Spring Boot service. Packages group behavior by domain, including village identity, geography, population, heritage, and community. Controllers handle HTTP input and responses. Services own transaction boundaries and coordinate domain rules and repositories. DTOs such as the village page and geography details define the JSON returned to clients.

Spring Boot integrates the REST, security, persistence, and testing layers. MySQL enforces foreign keys and population evidence uniqueness. A single application keeps cross-module transactions and local deployment simple. Independent deployment and scaling of features would require additional boundaries and infrastructure.

The elevation adapter looks up stored coordinates through Open-Meteo. It caches successful results for 24 hours per application instance, limits outbound calls, and maps upstream failures to HTTP errors. [Elevation provider decision](docs/adr/elevation-provider.md)

## Database

The [entity-relationship diagram](docs/database.md) shows the MySQL tables and keys. Docker initializes fresh volumes using the SQL migrations under [db/migration](src/main/resources/db/migration).

## API and data access

The API uses resource-oriented paths under `/api/v1`. Village search supports name and alias matching, governorate filtering, sorting, and zero-based pagination. The [OpenAPI specification](docs/openapi.yaml) includes request and response schemas, examples, and the editor workflow. It can be imported into Apidog.

Controller errors use `application/problem+json` with a status, title, detail, and an instance identifier. Authentication and authorization failures handled in the security filters can have a different body.

| Operation | Access |
| --- | --- |
| Read village information | Public |
| Fetch a CSRF token | Authenticated user |
| Create a population record or correct its count | `ROLE_EDITOR` with HTTP Basic credentials and a valid CSRF token bound to the session |
| Verify or remove village information over HTTP | No operation is exposed |

Local credentials stay outside Git. Application passwords are stored as hashes. To submit a protected write, fetch `GET /api/v1/auth/csrf`, retain the session cookie, and send the returned token in the indicated header with the editor credentials.

Population evidence is keyed by village, reference year, and source. Different sources can coexist for a year. Duplicate evidence keys are constrained by the database. A correction changes the count while retaining the original year and source. Creation and actual corrections append an audit entry in the same transaction, capturing time, actor, and the affected counts. Missing optional information is represented by null fields or empty lists where supported. A missing geography record returns 404.

## Testing and performance

Run `mvn test` with Java 21 and Maven. The suite covers domain validation, persistence, HTTP contracts, and population access and auditing. Test HTTP requests use MockMvc. Elevation tests exercise the provider boundary with controlled responses.

The local k6 benchmark measured a governorate-filtered village search and authenticated population writes. The search index reduced p95 latency from 15.47 ms to 5.81 ms in the measured configuration. The write scenario created 20 records with zero failed requests across the CSRF and create operations. [Benchmark report](performance/benchmark-results.md)

## Architecture decisions

- [Local Docker Compose deployment](docs/adr/local-compose-deployment.md)
- [Elevation provider and failure handling](docs/adr/elevation-provider.md)
- [Village search index](docs/adr/village-search-index.md)
