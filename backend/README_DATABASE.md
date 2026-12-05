# Yonder-COMP490-Main
Comp 490 Senior design project Main repository, for the project YONDER... (Improve description)

Java download:
https://code.visualstudio.com/docs/languages/java

Build tool:
Maven for Java is included in the Extension Pack for Java. VS Code can run Maven goals through that extension; a separate Maven installation is optional when working through VS Code. To run the `mvn` command directly in a terminal, install Apache Maven and add it to PATH (https://maven.apache.org/install.html). --> Note from Bartle: I used the maven from the Extention pack, havent downloaded maven directly.

Extentions installed:
-Extension Pack for Java
-SQLTools - (by Matheus Teixeira)
-PostgreSQL - (by Chris Kolkman)

## Backend database setup

### Local versions

- Java: Eclipse Temurin OpenJDK 25
- PostgreSQL JDBC driver: 42.7.13 (pgJDBC)

The PostgreSQL installer installs the database server and related tools. The JDBC driver is a separate Java dependency; it must be on the Java project's classpath for Java code to connect to PostgreSQL. pgJDBC 42.7.13 supports Java 8 and newer and PostgreSQL 8.4 and newer. Driver testing is currently limited to PostgreSQL 9.1 and newer.

The Spring Boot Maven project is the `backend/` folder containing this README and `pom.xml`. There is no need to generate another project. Open this folder as the Maven project, or run commands from it.

## Java 25 setup for local terminal use

When running Maven from PowerShell, make sure the shell is using Java 25 instead of an older JDK. The projects target Java 25 and the installed local JDK is Eclipse Temurin 25. If `JAVA_HOME` still points to an older Java installation, Maven can fail with a release-version mismatch.

Set the environment for the current terminal session before running any `mvn` or `./mvnw.cmd` commands:

```powershell
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.5.8-hotspot"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

Then verify:

```powershell
java -version
mvn -version
```

If the Java version still appears incorrect, close and reopen the terminal and run the commands again. VS Code may also need a restart after the JDK change so the editor and terminal both pick up the new installation.s

## JDBC driver dependency

The pgJDBC 42.7.13 dependency is declared in `pom.xml`. Maven downloads the driver and adds it to the project's classpath when the project is built; do not download the JAR manually.

## Database credentials

Create a `backend/.env` file with your local database credentials. This file is ignored by Git; do not commit it.

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/yonder
DB_USER=postgres
DB_PASSWORD=your_local_password
JWT_ENABLED=true
JWT_SECRET_KEY=your_base64_encoded_random_secret
```

Generate a fresh Base64-encoded JWT secret with at least 32 random bytes; do not use the example text above as the actual key. Keep the `.env` file private and do not commit it. JWT is disabled by default; setting `JWT_ENABLED=true` enables it. The backend loads `DB_`, `JWT_`, and `CLOUDINARY_` values from `.env` at startup. These can also be supplied as environment variables.

## Initialize the database
Create the `yonder` database first, then run `src/main/resources/init.sql` once against it using pgAdmin's Query Tool or `psql`. The script creates the tables; it does not create the database and is not run automatically when the backend starts.

## Cloudinary avatar uploads

Add these values to `backend/.env` to enable signed avatar uploads:

```dotenv
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret
```

Keep the API secret private. The backend returns a short-lived upload signature;
the frontend sends the image directly to Cloudinary and saves the returned
`secure_url` with the profile.

## Build and test

From the `backend/` directory, run the included Maven wrapper:

```powershell
./mvnw.cmd test
```

Alternatively, use the Maven for Java extension in VS Code to run the `test` goal. The wrapper and VS Code extension avoid the need to install Maven separately. Maven reads `pom.xml` and downloads declared dependencies; it does not recreate the project structure. Build output is generated in `target/` and does not need to be committed.

## Connection details

I will give database credentials in Person.(Not good to store credentials in a shared file.)


-------------
Added swagger UI to see the endpoints in the web. http://localhost:8080/swagger-ui/index.html

"email": "test@example.com",
  "password": "secret123"

-------------
In a new terminal in backend run : .\mvnw.cmd spring-boot:run

In another terminal run: npm.cmd run dev


SELECT current_database(), inet_server_addr(); --> run in the SQL query in the PostgreSQL extention query editor to verify connection to online database if needed.


------------
In case of 