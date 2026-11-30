# Run Qaryati and MySQL locally with Docker Compose

Run these commands from the repository root. Use Docker Desktop with the Linux container
engine on Windows, or Docker Engine with Compose v2 on Linux. Recent Compose versions support
`up --wait`. Initial builds need Internet access for images and Maven dependencies.

## First start from Windows CMD

Generate the local environment file once. Keep it with the corresponding database volume.

```cmd
powershell -NoProfile -ExecutionPolicy RemoteSigned -File docker\init-local.ps1
docker compose --env-file docker/.env config --quiet
docker compose --env-file docker/.env up -d --build --wait
docker compose --env-file docker/.env ps
curl.exe -i "http://127.0.0.1:8082/api/v1/villages?page=0&size=1"
```

On Linux or WSL, an alternative to the PowerShell step is:

```bash
(umask 077; set -eC; printf 'QARYATI_COMPOSE_DB_PASSWORD=%s\nQARYATI_COMPOSE_ROOT_PASSWORD=%s\n' "$(openssl rand -hex 32)" "$(openssl rand -hex 32)" >docker/.env)
```

The first call to the public village list should return 200 with an empty list on a new database.
The protected CSRF endpoint should return 401 to an anonymous caller:

```cmd
curl.exe -i http://127.0.0.1:8082/api/v1/auth/csrf
```

MySQL runs on the private Compose network; the application connects to `db:3306/qaryati`.
The WSL database called `qaryati_identity_lab` is separate. The first start deliberately
does not insert sample villages or personal accounts. No local JDK, Maven or host MySQL
is required to run the containers.

## Editor for the demo

To exercise protected writes, create a local editor once. From WSL in the project directory,
with Docker Desktop's WSL integration enabled and the existing htpasswd utility installed:

```bash
bash docker/create-editor.sh
curl -i --user editor http://127.0.0.1:8082/api/v1/auth/csrf
```

The helper prompts for the editor password twice, stores its bcrypt hash and grants ROLE_EDITOR.
It fails on a duplicate username rather than changing the existing account. From Windows CMD,
the equivalent HTTP check is `curl.exe -i --user editor http://127.0.0.1:8082/api/v1/auth/csrf`.
For writes, keep the session cookie and send the returned CSRF token as described by the auth API.

## Persistence and diagnostics

From CMD or Bash, run these commands to compare the MySQL instance UUID before and after
recreating the containers. Both UUIDs should match.

```text
docker compose --env-file docker/.env exec -T db cat /var/lib/mysql/auto.cnf
docker compose --env-file docker/.env down
docker compose --env-file docker/.env up -d --wait
docker compose --env-file docker/.env exec -T db cat /var/lib/mysql/auto.cnf
```

The named volume holds the database. Ordinary `down` retains it. To inspect a startup failure
run `docker compose --env-file docker/.env logs --tail=100 db app`. For a new deployment the
MySQL image runs the project's V1 through V8 SQL scripts and then applies table-specific grants.
The official image's initialization only runs for a fresh MySQL data directory. For an existing
volume, apply later migrations and any new grants deliberately before deploying a version that
depends on them. Rebuilding images alone does not upgrade an existing schema.
