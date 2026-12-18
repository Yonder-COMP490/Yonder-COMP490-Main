# Yonder Backend Database Guide

This document describes the PostgreSQL database and the current Spring
Persistence setup for the Yonder backend.

## Technology Stack

- Java 25
- Spring Boot 4.1.1
- Spring Data JPA
- Spring JDBC / `JdbcTemplate`
- PostgreSQL
- PostgreSQL JDBC driver 42.7.13
- Maven Wrapper
- Spring Security with BCrypt and HS256 JWT authentication

The backend project is in `backend/`. Run Maven commands from that directory.

## Prerequisites

Install or configure:

- Java 25
- PostgreSQL
- A PostgreSQL database for Yonder
- VS Code Java extension support, or another Java IDE

Verify Java:

```powershell
java -version
```

For a local Eclipse Temurin JDK 25 installation, PowerShell can use:

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
.\mvnw.cmd -version
```

The PostgreSQL JDBC driver is declared in `pom.xml`. Maven installs it as a
runtime dependency; it does not need to be downloaded separately.

## Database Setup

Create a PostgreSQL database, for example:

```sql
CREATE DATABASE yonder;
```

The default application connection points to:

```text
jdbc:postgresql://localhost:5432/Yonder
```

Database table creation is not automatic. After creating the database, run
`src/main/resources/init.sql` once using pgAdmin's Query Tool or `psql`.

The script uses `CREATE TABLE IF NOT EXISTS`, so rerunning it does not replace
existing tables. It creates the application tables but does not insert
application data or back up existing data.

## Environment Configuration

Create `backend/.env`. The file is ignored by Git and must not be committed.
The backend loads `DB_`, `JWT_`, and `CLOUDINARY_` properties at startup.

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/yonder
DB_USER=postgres
DB_PASSWORD=your_local_password

JWT_SECRET_KEY=your_base64_encoded_secret
JWT_ENABLED=true

CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret
```

The Spring properties in `application.properties` are:

```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/Yonder}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD:1234}

security.jwt.secret-key=${JWT_SECRET_KEY}
security.jwt.expiration-time=3600000

cloudinary.cloud-name=${CLOUDINARY_CLOUD_NAME:}
cloudinary.api-key=${CLOUDINARY_API_KEY:}
cloudinary.api-secret=${CLOUDINARY_API_SECRET:}
```

Generate a unique Base64-encoded secret with at least 32 random bytes. Do not
reuse the example or any secret that has already been committed to Git.

> `JWT_ENABLED` in `.env` is currently not read by the Java backend. JWT
> authentication is controlled by the Spring Security filter configuration.
> `security.jwt.enabled` is also not implemented as a feature switch in the
> current code.

## Persistence Architecture

Yonder uses two persistence approaches:

### Spring Data JPA

These model classes are JPA entities:

- `User`
- `Profile`
- `Categorie`

Their corresponding Spring Data repositories extend `JpaRepository`:

- `UserRepository`
- `ProfileRepository`
- `CategorieRepository`

Spring creates the repository implementations and handles CRUD operations and
generated queries. `User` implements Spring Security's `UserDetails`
interface, and `UserRepository.findByEmail(...)` is used to locate accounts
during login and JWT authentication.

### Spring JDBC

Trip persistence currently uses `JdbcTemplate`:

- `TripRepository`
- `JunctionUserTripRepository`

`Trip` is not a JPA entity. It is mapped manually by `TripRepository`.

## Database Tables

`init.sql` defines the following tables:

| Table | Purpose |
|---|---|
| `users` | Login identity and BCrypt password hash |
| `profiles` | Optional profile name, biography, and avatar URL |
| `categories` | User travel preference values |
| `trips` | Trip dates, name, and preferred currency |
| `activities` | Activities associated with trips |
| `costs` | Shared lower/upper cost ranges and currency |
| `budgetItem` | Trip budget entries |
| `pointOfInterest` | Points of interest associated with trips |
| `housingBooking` | Housing stays associated with trips |
| `junctionUserTrip` | Many-to-many relationship between users and trips |
| `contact_info` | Optional contact information associated with users |

Some of these tables are currently used by the JPA or JDBC implementation,
while others may be prepared for future or partially implemented features.

## Important Relationships

- `profiles.user_id` is both the primary key and foreign key to `users.user_id`.
- `categories.user_id` is both the primary key and foreign key to `users.user_id`.
- `junctionUserTrip` uses `(user_id, trip_id)` as a composite primary key.
- Trip-related records such as activities, housing, and budget items use
  `trip_id` as a foreign key.
- Selected foreign keys use `ON DELETE CASCADE`, so deleting a parent can
  delete dependent child records.

The JPA relationships for profiles and categories use `@MapsId`, `@OneToOne`,
and `@JoinColumn` so that the user's ID is shared by both records.

## Authentication and Password Storage

User passwords are not stored as plaintext.

During registration:

1. The backend validates the email and password.
2. Spring's `BCryptPasswordEncoder` creates a BCrypt password hash.
3. JPA stores the hash in `users.password_hash`.
4. The backend creates a matching profile and category record.
5. The backend issues an HS256 JWT access token.

During login:

1. Spring Security receives the email and plaintext password.
2. `DaoAuthenticationProvider` loads the `User` through
   `UserDetailsService`.
3. BCrypt compares the submitted password with `password_hash`.
4. `JwtService` creates a one-hour access token signed with
   `JWT_SECRET_KEY`.

The backend currently does not provide refresh tokens.

## Cloudinary Avatar Storage

Cloudinary is a third-party image service used for avatar uploads.

The backend:

1. Authenticates the profile request with the JWT.
2. Generates a short-lived Cloudinary upload signature.
3. Limits uploads to JPG, PNG, and WebP.
4. Keeps the Cloudinary API secret on the server.

The frontend uploads the image directly to Cloudinary. Cloudinary returns a
secure image URL, and the backend stores that URL in `profiles.avatar_url`.
The image file itself is stored in Cloudinary, not PostgreSQL.

## Running the Backend

From `backend/`:

```powershell
.\mvnw.cmd clean spring-boot:run
```

The backend normally runs at:

```text
http://localhost:8080
```

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

Stop the process with `Ctrl+C`.

## Running Tests

From `backend/`:

```powershell
.\mvnw.cmd test
```

Test results are written by Maven under `target/`.

## Troubleshooting

### Database connection failure

Verify that:

- PostgreSQL is running.
- The database exists.
- `DB_URL`, `DB_USER`, and `DB_PASSWORD` are correct.
- The database is not blocked by the firewall or pg_hba rules.

### `JWT_SECRET_KEY` missing or invalid

Verify that `backend/.env` contains a valid Base64-encoded key. A missing key
can prevent JWT creation or token verification.

### Tables missing

Run `src/main/resources/init.sql` against the configured database. Spring Boot
does not execute this script automatically.

### Avatar upload unavailable

Verify that `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, and
`CLOUDINARY_API_SECRET` are configured. If they are missing, the backend
returns a service-unavailable response for avatar signature requests.
