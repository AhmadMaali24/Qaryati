FROM mysql:8.4
COPY src/main/resources/db/migration/V*__*.sql /docker-entrypoint-initdb.d/
COPY docker/mysql/zz_app_grants.sql /docker-entrypoint-initdb.d/
