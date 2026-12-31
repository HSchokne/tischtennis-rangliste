# Table Tennis Ranking

[![CI](https://github.com/HSchokne/table-tennis-ranking/actions/workflows/ci.yml/badge.svg)](https://github.com/HSchokne/table-tennis-ranking/actions/workflows/ci.yml)

A REST API that records table tennis matches and ranks the players by their Elo rating. After every match, the winner gains as many points as the loser loses. The amount depends on both ratings before the match: beating a stronger player earns more points than beating a weaker one.

**Tech stack:** Java 25, Spring Boot, MariaDB, Flyway, Testcontainers, Docker, GitHub Actions, Python

## Getting started

You only need Docker.

```bash
git clone https://github.com/HSchokne/table-tennis-ranking.git
cd table-tennis-ranking
cp .env.example .env
docker compose up --build
```

The API runs at http://localhost:8080.

## Endpoints

| Method | Path                                          | Purpose                                |
| ------ | --------------------------------------------- | -------------------------------------- |
| POST   | `/api/players`                                | Create a player                        |
| GET    | `/api/players/{id}`                           | Get a player                           |
| POST   | `/api/matches`                                | Record a match with its set scores     |
| GET    | `/api/matches?playerId=`                      | List matches, optionally of one player |
| GET    | `/api/rankings`                               | Rankings, best rating first            |
| GET    | `/api/players/{id}/head-to-head/{opponentId}` | Wins and losses against an opponent    |

Errors are returned as `ProblemDetail`: 400 for invalid input, 404 for unknown players, 409 for duplicate names.

## Examples

```bash
curl -X POST http://localhost:8080/api/players \
  -H "Content-Type: application/json" \
  -d '{"name": "Alice"}'

curl -X POST http://localhost:8080/api/players \
  -H "Content-Type: application/json" \
  -d '{"name": "Bob"}'

curl -X POST http://localhost:8080/api/matches \
  -H "Content-Type: application/json" \
  -d '{
    "playerAId": 1,
    "playerBId": 2,
    "playedAt": "2026-12-20T18:00:00Z",
    "sets": [
      {"pointsA": 11, "pointsB": 5},
      {"pointsA": 11, "pointsB": 9},
      {"pointsA": 12, "pointsB": 10}
    ]
  }'

curl http://localhost:8080/api/rankings
```

## CSV import

With the API running (Python 3, no extra packages):

```bash
python scripts/import_matches.py scripts/matches.csv
```

Missing players are created. Duplicate matches are not detected, so import each file only once.

## Architecture

```mermaid
flowchart LR
  Client --> Controller --> Service --> Repository --> MariaDB
  Service --> SetValidator
  Service --> EloCalculator
```

`SetValidator` and `EloCalculator` are plain Java classes without Spring or database access.

## Design decisions

- **Backdated matches:** When a match is added with an earlier date, only the matches played after it are undone and recalculated. Earlier matches cannot be affected.
- **One transaction per match:** A match and all resulting rating changes are saved together or not at all. An error halfway through cannot leave the ratings inconsistent.
- **Integration test without `@Transactional`:** A transaction around the test would stay open until the end and hide lazy loading errors in the services. The test therefore runs without one and deletes its own data.

---

## Tests

Requires Java 25 and a running Docker, because the integration tests use a real MariaDB.

```bash
./mvnw verify
```
