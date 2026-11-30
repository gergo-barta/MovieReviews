#  Movie Reviews

A Spring Boot web application for managing movies and the reviews.

---

##  Tech Stack

| Category      | Technology                         |
|---------------|------------------------------------|
| Language      | Java 25                            |
| Framework     | Spring Boot (Web MVC, Data JPA, Validation) |
| Database      | H2 (in-memory), PostgreSQL         |
| API docs      | springdoc OpenAPI / Swagger UI     |
| Build         | Maven                              |
| Code quality  | Checkstyle (Google style), JaCoCo (≥ 80% line and branch coverage) |
| Containers    | Docker, Docker Compose             |
| CI/CD         | GitHub Actions, GitHub Packages    |

---

## Tables

### Movie

| Field          | Type           | Notes            |
|----------------|----------------|------------------|
| `id`           | `Long`         | Primary key      |
| `title`        | `String`       | Required         |
| `releaseYear`  | `Integer`      | Required         |
| `rating`       | `Double`       | Required, 0.0 – 10.0 |
| `actors`       | `List<String>` | Required         |

### Review

| Field          | Type     | Notes                         |
|----------------|----------|-------------------------------|
| `reviewId`     | `Long`   | Primary key                   |
| `movie`        | `Movie`  | Foreign key → `Movie.id`      |
| `authorName`   | `String` | Required                      |
| `text`         | `String` | Required, max 600 characters  |

### Relationship

One movie can have many reviews; each review belongs to exactly one movie.

```mermaid
erDiagram
    MOVIE ||--o{ REVIEW : "has"
    MOVIE {
        Long id PK
        String title
        Integer releaseYear
        Double rating
        List actors
    }
    REVIEW {
        Long reviewId PK
        Long movieId FK
        String authorName
        String text
    }
```

---

## Project description 

### Requirements

- JDK 25
- Docker 

### Build and test

```bash
./mvnw -B verify        # Linux / macOS
.\mvnw.cmd -B verify    # Windows
```

Reports:

| Report     | Location                           |
|------------|------------------------------------|
| Coverage   | `target/site/jacoco/index.html`    |
| Checkstyle | `target/checkstyle-result.xml` (HTML: `./mvnw checkstyle:checkstyle` → `target/reports/checkstyle.html`) |

### Run with Docker (PostgreSQL)

```bash
docker compose up --build -d   # start the app and the database
docker compose logs -f app     # follow the app logs
docker compose down            # stop (data is kept)
docker compose down -v         # stop and delete the database data
```

The app runs on <http://localhost:8080> and stores its data in PostgreSQL.

### Run locally (in-memory H2)

```bash
./mvnw spring-boot:run          # Linux / macOS
.\mvnw.cmd spring-boot:run      # Windows
```

---

## API

Interactive documentation (Swagger UI): <http://localhost:8080/swagger-ui.html>

### Movies

| Method   | Endpoint                    | Description                                  |
|----------|-----------------------------|----------------------------------------------|
| `GET`    | `/api/movies`               | List movies (optional `?minRating=8.0`)      |
| `GET`    | `/api/movies/{id}`          | Get one movie                                |
| `GET`    | `/api/movies/{id}/reviews`  | List the reviews of a movie                  |
| `POST`   | `/api/movies`               | Create a movie                               |
| `PUT`    | `/api/movies/{id}`          | Update a movie                               |
| `DELETE` | `/api/movies/{id}`          | Delete a movie together with its reviews     |

### Reviews

| Method   | Endpoint             | Description                                       |
|----------|----------------------|---------------------------------------------------|
| `GET`    | `/api/reviews`       | List reviews (optional `?movieId=1`)              |
| `GET`    | `/api/reviews/{id}`  | Get one review                                    |
| `POST`   | `/api/reviews`       | Create a review                                   |
| `PUT`    | `/api/reviews/{id}`  | Update a review (cannot move it to another movie) |
| `DELETE` | `/api/reviews/{id}`  | Delete a review                                   |

## CI/CD

The GitHub Actions workflow (`.github/workflows/ci.yaml`) runs on every push and pull request to `master`:

1. `./mvnw -B verify` (Checkstyle, tests, coverage check)
2. Builds the Docker image
3. Publishes the jar to GitHub Packages (pushes to `master` only)
4. Uploads the coverage and Checkstyle reports as a build artifact
