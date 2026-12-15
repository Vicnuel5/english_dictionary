# English Dictionary

Angular frontend plus Spring Boot microservices, protected by Keycloak.

## Services

| Service | Port | Purpose |
| --- | --- | --- |
| `web-app` | `4200` | Angular UI |
| `back-core` | `8081` | Dictionary API (words, search, word types) |
| `back-iam` | `8082` | Owns the Keycloak identity to application `user_id` mapping |
| Keycloak | `8080` | Login and token issuer |
| PostgreSQL | `5432` | Dictionary, IAM and Keycloak databases |

## Identity flow

```text
Browser ──login──► Keycloak
                     │
                     │ custom protocol mapper
                     ▼
             POST /identity
             { keycloakId }
                     │
                     ▼
             back-iam: identity
             user_id (BIGSERIAL) ↔ keycloak_id
                     │
                     ▼
Keycloak token: { "sub": "...", "user_id": 1, "realm_access": ... }
                     │
                     ▼
back-core validates the JWT locally and reads user_id.
It never calls back-iam while handling a request.
```

The claim name is fixed to `user_id`; the mapper does not expose it as a
configuration option.

`identity` has only two columns:

| Column | Type | Purpose |
| --- | --- | --- |
| `user_id` | `BIGSERIAL` | Sequential application user id |
| `keycloak_id` | `VARCHAR(255)` | Keycloak `sub`, unique |

The mapping lives in `iam`. `core.dictionary.user_id` stores
the sequential IAM id as `BIGINT`, without a cross-database foreign key.

The claim is produced by the Keycloak protocol mapper configured for the
realm; its plugin is deployed from `deploy/keycloak/plugin.jar`.

## Databases

| Database | Owner | Contents |
| --- | --- | --- |
| `core` | `back-core` | `word_types`, `dictionary` |
| `iam` | `back-iam` | `identity` |
| `keycloak` | Keycloak | Realm, users, sessions and mapper configuration |

On a fresh Docker volume, PostgreSQL creates `core` automatically. The
Keycloak role and the `keycloak` and `iam` databases must be created once
before starting Keycloak or IAM:

```bash
docker compose up -d postgres
docker exec -i postgres-db psql -U admin -d postgres <<'SQL'
CREATE ROLE keycloak LOGIN PASSWORD 'keycloak';
CREATE DATABASE keycloak OWNER keycloak;
CREATE DATABASE iam;
SQL
```

If the databases already exist, run the commands only when the corresponding
role or database is missing.

## Run locally

Start PostgreSQL and Keycloak:

```bash
docker compose up -d
```

Start IAM:

```bash
mvn -f back-iam/pom.xml spring-boot:run
```

Start the dictionary API and the frontend:

```bash
mvn -f back-core/pom.xml spring-boot:run
cd web-app && npm start
```

## Tests

```bash
mvn -f back-core/pom.xml test
mvn -f back-iam/pom.xml test
```
