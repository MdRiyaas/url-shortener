## URL Shortener

Simple, real-world backend URL shortener built with Spring Boot, MySQL, and Redis.  
You send a long URL, it stores it in MySQL, generates a short code, and later redirects anyone hitting that short code to the original URL. Redis caches lookups so redirects are fast.

### Tech Stack

- **Backend**: Java 17, Spring Boot
- **HTTP**: Spring Web
- **Persistence**: Spring Data JPA, MySQL
- **Caching**: Spring Cache, Redis
- **Build**: Maven
- **Containers**: Docker, Docker Compose

### How It Works

- **Create short URL**
  - Client calls `POST /shorten?url={LONG_URL}`.
  - Backend:
    - Saves the original URL into `url_mapping` table (MySQL) to get an auto-increment ID.
    - Encodes that ID into a Base62 string (letters + numbers) → this becomes the `shortCode`.
    - Saves the `shortCode` back on the same record.
    - Returns the code (or a full URL, depending on endpoint).

- **Redirect**
  - Client/browser hits `GET /{code}`.
  - Backend:
    - Looks up original URL by `shortCode`.
    - Result is cached in Redis using Spring Cache (`@Cacheable`).
    - Responds with HTTP 302 + `Location: {originalUrl}` header.

### Main Components (Code)

- **Entity**: `UrlMapping`
  - Fields: `id`, `originalUrl`, `shortCode`, `createdAt`.
  - Mapped with JPA annotations to a MySQL table.

- **Repository**: `UrlRepository`
  - Extends `JpaRepository<UrlMapping, Long>`.
  - Custom method: `Optional<UrlMapping> findByShortCode(String shortCode)`.

- **Util**: `Base62Encoder`
  - Converts numeric database ID to a Base62 short code (a–z, A–Z, 0–9).

- **Service**: `UrlService`
  - `createShortUrl(String originalUrl)`:
    - Saves new `UrlMapping`, sets `createdAt`, persists to get ID.
    - Encodes ID to Base62 and stores as `shortCode`.
  - `getOriginalUrl(String code)`:
    - Annotated with `@Cacheable(value = "urls", key = "#code")`.
    - First call hits MySQL, then result is cached in Redis.

- **Controller**: `UrlController`
  - `POST /shorten?url=...` → returns only the short code.
  - `POST /shorten/full?url=...` → returns `http://localhost:8080/{code}`.
  - `GET /{code}` → 302 redirect to original URL.

- **App config**: `UrlShortenerApplication`
  - Annotated with `@SpringBootApplication` and `@EnableCaching` to turn on cache support.

### Configuration (Local Development)

Edit `src/main/resources/application.properties` as needed. Defaults:

```properties
spring.application.name=url-shortener

spring.datasource.url=jdbc:mysql://localhost:3306/url_shortener
spring.datasource.username=root
spring.datasource.password=root

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.cache.type=redis
```

You can override these with environment variables if needed.

### Running Locally (Without Docker)

**Prerequisites**

- Java 17
- MySQL running locally on `localhost:3306`
  - Database: `url_shortener`
  - User: `root` / `root` (or adjust properties)
- Redis running on `localhost:6379`

**1. Create the database**

```sql
CREATE DATABASE url_shortener;
```

**2. Build the project**

From the `demo` folder (where `pom.xml` lives):

```bash
./mvnw clean package -DskipTests
```

On Windows PowerShell:

```powershell
.\mvnw.cmd clean package -DskipTests
```

**3. Run the app**

```bash
./mvnw spring-boot:run
```

Or on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The app listens on `http://localhost:8080`.

### API Usage

**1. Shorten a URL**

- **Endpoint**: `POST /shorten`
- **Params**: `url` (query param)
- **Example (curl)**:

```bash
curl -X POST "http://localhost:8080/shorten?url=https://www.google.com"
```

- **Response**:

```text
abc12
```

**2. Shorten a URL and get full short URL back**

- **Endpoint**: `POST /shorten/full`
- **Params**: `url` (query param)

```bash
curl -X POST "http://localhost:8080/shorten/full?url=https://www.google.com"
```

- **Response**:

```text
http://localhost:8080/abc12
```

**3. Redirect using a short code**

- **Endpoint**: `GET /{code}`
- **Example**:

Visit in browser:

```text
http://localhost:8080/abc12
```

You should be redirected (HTTP 302) to the original URL.

### Redis Caching Behavior

- First time `GET /{code}` is called:
  - Service hits MySQL, finds `UrlMapping`, returns `originalUrl`.
  - Result is cached under key `code` in Redis (cache named `urls`).
- Next calls to the same code:
  - Served directly from Redis (no DB hit), as long as cache entry is valid.

This is enabled via:

```java
@EnableCaching
```

on the main application class and:

```java
@Cacheable(value = "urls", key = "#code")
```

on `getOriginalUrl`.

### Running with Docker & Docker Compose

**Prerequisites**

- Docker
- Docker Compose

**1. Build the jar**

From `demo`:

```bash
./mvnw clean package -DskipTests
```

This creates `target/url-shortener.jar`.

**2. Start the full stack**

From `demo`:

```bash
docker-compose up --build
```

This will start:

- `mysql` (database)
- `redis` (cache)
- `app` (Spring Boot service listening on `8080`)

The app is configured via environment variables in `docker-compose.yml` to talk to `mysql` and `redis` containers.

**3. Test inside Docker**

Once containers are up, in another terminal:

```bash
curl -X POST "http://localhost:8080/shorten?url=https://www.google.com"
```

Take the returned code and open:

```text
http://localhost:8080/{code}
```

You should be redirected to the original URL.

### What To Show On Your Resume

- **Built** a production-style backend URL shortener with:
  - Spring Boot, MySQL (JPA), Redis (cache).
  - REST APIs for create + redirect.
  - Base62 ID-to-short-code encoding.
  - Caching with `@Cacheable` + `@EnableCaching`.
  - Containerization via Docker + Docker Compose.

This is a complete, working backend you can run locally or in containers and demo to recruiters.

