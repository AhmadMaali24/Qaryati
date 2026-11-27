# Run the API and database as separate services

## Context

The Windows/WSL development setup required manual database startup, migrations, grants,
JDK configuration and a separate application process. A reviewer needs a reproducible first run.

## Decision

Build the executable JAR in a Maven/Java 21 image, then run it as a non-root user in a JRE image.
Build the MySQL 8.4 image from the existing SQL migrations. After bootstrap, restrict the normal
application account to its table-specific operations. Keep the root credential in the database
service only. Use environment-specific credentials outside Git and the Docker build context.

Use a named data volume and a Compose network. Bind only the API to host loopback on port 8082.
Check MySQL readiness via a real query as the application user. Start the API after the query
succeeds, and verify application readiness using its public list endpoint.

## Consequences

This isolates the demo from the host's WSL MySQL instance and the existing API on port 8081.
Both can be used independently. An empty deployment requires its own editor and data.
Existing volumes require an explicit database upgrade for future migrations. The local HTTP
binding is intended for a single-machine demo; a shared deployment must configure HTTPS and
a deployment-specific secrets mechanism.
