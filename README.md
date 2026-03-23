# Release Manager

Tracks system-wide version snapshots across a microservice environment. Every time a service is deployed, the release manager checks whether its version changed and , if so , mints a new `SystemVersion` that captures the exact state of every service at that moment.

## Endpoints

### `POST /deploy`

```
POST /deploy
Content-Type: application/json

{ "serviceName": "auth-service", "serviceVersionNumber": 4 }
```

```json
{ "systemVersionNumber": 12 }
```

Returns the same system version if the service version hasn't changed.

### `GET /services?systemVersion=<n>`

```
GET /services?systemVersion=3
```

```json
[
  { "name": "auth-service",    "serviceVersionNumber": 2 },
  { "name": "billing-service", "serviceVersionNumber": 1 }
]
```

Returns `404` if the system version doesn't exist.

## Example sequence

```
POST /deploy { "serviceName": "Service A", "serviceVersionNumber": 1 }  → 1
POST /deploy { "serviceName": "Service B", "serviceVersionNumber": 1 }  → 2
POST /deploy { "serviceName": "Service A", "serviceVersionNumber": 2 }  → 3
POST /deploy { "serviceName": "Service B", "serviceVersionNumber": 1 }  → 3  (no change)

GET /services?systemVersion=2  → [{ A: 1 }, { B: 1 }]
GET /services?systemVersion=3  → [{ A: 2 }, { B: 1 }]
```

## Running

```bash
cp .env.example .env   # then fill in your values
docker compose up --build
```

App available at `http://localhost:8080`. Flyway runs the schema migration automatically on first startup.

```bash
docker compose down      # stop
docker compose down -v   # stop + wipe database
```

## Tests

```bash
mvn test
```

Uses H2 in-memory — no database required.

## Configuration

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/releasedb` | JDBC URL |
| `DB_USERNAME` | `postgres` | Database user |
| `DB_PASSWORD` | *(required)* | Database password |
