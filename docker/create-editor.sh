#!/usr/bin/env bash
# Run from WSL with Docker Desktop integration enabled.
set -euo pipefail
cd "$(dirname "$0")/.."
command -v htpasswd >/dev/null || { echo "Install apache2-utils for htpasswd." >&2; exit 1; }
line=$(htpasswd -nBC 12 editor)
hash=${line#editor:}
if [[ ! $hash =~ ^\$2[aby]\$12\$[./A-Za-z0-9]{53}$ ]]; then
    echo "Unable to generate a bcrypt hash." >&2
    exit 1
fi
docker compose --env-file docker/.env exec -T db sh -c \
    'MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql --protocol=socket -uroot qaryati' <<SQL
START TRANSACTION;
INSERT INTO users (username, password, enabled) VALUES ('editor', '{bcrypt}$hash', TRUE);
INSERT INTO authorities (username, authority) VALUES ('editor', 'ROLE_EDITOR');
COMMIT;
SQL
echo "Created local editor account."
