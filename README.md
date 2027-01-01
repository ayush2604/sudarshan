# Traffic Inspector

An API rate limiting service. Your backend asks it whether a user may make one more request, and it replies yes or no, how many requests are left, and how long to wait.

It is a learning project, still in progress.

## Run it

You need Java 17, Docker and Maven.

```
git clone https://github.com/ayush2604/traffic-inspector.git
cd traffic-inspector
cp .env.example .env
docker compose up -d
mvn spring-boot:run
```
Change the password in .env before the first docker compose up -d, because the database keeps the first one it gets.
It starts on http://localhost:8080.

## Check a request

`POST /v1/check`

```json
{ "rule": "login", "userId": "AAAAA" }
```

| Field | Meaning |
|---|---|
| `rule` | The name of the limit to apply. Required, but not used yet |
| `userId` | The user to count this request for. Required |

**Allowed (200)**

```json
{ "allowed": true, "remaining": 4, "retryAfterSeconds": null }
```

**Blocked (200)**

```json
{ "allowed": false, "remaining": 0, "retryAfterSeconds": 54 }
```

`retryAfterSeconds` is in whole seconds, rounded up, so that nobody retries too early.

A blocked user still gets status 200, because the check itself worked. Your backend decides what to tell the user, usually 429.

**Bad request (400)**

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Some fields are missing or empty.",
  "fields": { "userId": "must not be blank" }
}
```

## Run the tests

Docker must be running, but your own database and .env are not needed.

```
mvn clean test
```

GitHub Actions runs them on every pull request, and again after each merge to `main`.

## Known limits

- Every user gets 5 requests per minute. This can't be changed without editing the code.
- `rule` is ignored, so all rule names share the same count.
- Counts are kept in memory. They are lost on a restart, and two copies of the service would count separately.
- Memory use grows with every new user, because old users are never removed.