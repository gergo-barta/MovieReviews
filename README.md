# 🎬 Movie Reviews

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
| Code quality  | Checkstyle (Google style), JaCoCo (≥ 80% line coverage) |
| Containers    | Docker                             |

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
