# Java AOT Benchmark

A Quarkus REST API designed to benchmark **Java 25 Ahead-of-Time compilation** (Project Leyden). The app is intentionally heavy at startup — multiple CDI beans, Jackson mapper instances, REST client proxies, search indexes, and analytics computed at boot — so the difference between a cold JVM and an AOT-warmed JVM is clearly visible.

## What this tests

Three JDK 25 features:

- **JEP 514** — AOT cache stores loaded/verified/linked classes so subsequent runs skip that work entirely
- **JEP 515** — AOT method profiling saves JIT compilation profiles from a training run so the JIT starts optimized
- **JEP 519** — Compact Object Headers reduces per-object memory overhead from 96 bits to 64 bits

## Prerequisites

- JDK 25+
- Docker (for the containerized AOT workflow)

---

## Running without AOT

### Locally

```bash
./gradlew build -x test
java -jar build/quarkus-app/quarkus-run.jar
```

### Docker

```bash
./gradlew build -x test
docker build -f src/main/docker/Dockerfile.jvm -t quarkus/aot-baseline .
docker run -i --rm -p 8080:8080 quarkus/aot-baseline
```

---

## Running with AOT

The AOT workflow has two phases: a **training run** that exercises the app and writes a cache file (`app.aot`), then a **runtime run** that consumes it. The `Dockerfile.jvm-aot` handles both in a multi-stage build.

### Docker (recommended)

```bash
./gradlew build -x test
docker build -f src/main/docker/Dockerfile.jvm-aot -t quarkus/aot .
docker run -i --rm -p 8080:8080 quarkus/aot
```

The training stage starts the app with `-XX:AOTCacheOutput`, hits every endpoint to build JIT profiles, then shuts down cleanly so the cache is flushed to disk. The runtime stage starts with `-XX:AOTCache` pointing at that file.

### Locally (manual)

**Step 1 — training run** (writes `app.aot`, then stop with Ctrl+C once started):

```bash
java -XX:AOTCacheOutput=app.aot \
     -XX:+UseCompactObjectHeaders \
     -Xms128m -Xmx512m \
     -Dquarkus.http.host=0.0.0.0 \
     -Djava.util.logging.manager=org.jboss.logmanager.LogManager \
     -jar build/quarkus-app/quarkus-run.jar
```

**Step 2 — warm up endpoints** (while the training run is live):

```bash
curl http://localhost:8080/books
curl http://localhost:8080/books/1
curl "http://localhost:8080/books?genre=Programming"
curl "http://localhost:8080/books/search?q=java"
curl http://localhost:8080/books/analytics
curl http://localhost:8080/books/stats
curl http://localhost:8080/books/export
curl http://localhost:8080/q/health
```

Stop the training run (Ctrl+C). The cache is written on shutdown.

**Step 3 — runtime with cache**:

```bash
java -XX:AOTCache=app.aot \
     -XX:+UseCompactObjectHeaders \
     -Xms128m -Xmx512m \
     -Dquarkus.http.host=0.0.0.0 \
     -Djava.util.logging.manager=org.jboss.logmanager.LogManager \
     -jar build/quarkus-app/quarkus-run.jar
```

---

## Measuring startup time

Quarkus prints startup time on every boot:

```
started in 2.631s (Quarkus 2.301s, JVM 0.330s)
```

Run each variant a few times and compare the `started in` value. The AOT run should be noticeably faster because class loading, verification, linking, and JIT compilation of hot methods are restored from cache instead of repeated from scratch.

---

## Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/books` | List all books (filter by `author`, `genre`, `year`) |
| GET | `/books/{id}` | Get book by ID |
| POST | `/books` | Create a book |
| PUT | `/books/{id}` | Update a book |
| DELETE | `/books/{id}` | Delete a book |
| GET | `/books/search?q=` | Full-text search (inverted index) |
| GET | `/books/analytics` | Pre-computed stats, percentiles, genre matrix |
| GET | `/books/stats` | Aggregated counts and average rating |
| GET | `/books/audit` | Recent audit log |
| GET | `/books/export` | Export catalog as JSON |
| GET | `/q/health` | Health check |
| GET | `/hello/hey` | Greeting |
