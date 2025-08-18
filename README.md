## Slowdive Backend

Spring Boot 3 application for music discovery and recommendations. Exposes REST APIs for authentication, artists/genres management, and AI-powered music recommendations (Anthropic) with data from Spotify.

### Tech stack
- **Java 21**, **Spring Boot 3** (Web, Validation, Security, Data JPA)
- **PostgreSQL** with **Liquibase** migrations
- **JWT** auth, **MapStruct**, **Lombok**, **springdoc-openapi**
- Optional: **Spring AI Anthropic** integration

### Prerequisites
- JDK 21
- Maven 3.9+
- PostgreSQL database

### Quick start (local)
1) Set required environment variables (examples):
   - `SERVER_PORT=8080`
   - `APPLICATION_NAME=slowdive-backend`
   - `DB_URL=jdbc:postgresql://<host>:<port>/<db>`
   - `DB_USERNAME=<user>`
   - `DB_PASSWORD=<password>`
   - `JWT_SECRET=<long-random-string>`
   - `JWT_EXPIRATION=3600000`
   - Spotify: `SPOTIFY_CLIENT_ID=<id>`, `SPOTIFY_CLIENT_SECRET=<secret>`
   - Anthropic (recommended var that Spring maps): `SPRING_AI_ANTHROPIC_API_KEY=<key>`

2) Build and run:
```bash
mvn clean package
java -jar target/slowdive-backend-0.0.1-SNAPSHOT.jar
```

Liquibase will apply migrations automatically on startup.

### API docs
Swagger UI: `http://localhost:8080/swagger-ui/index.html`
