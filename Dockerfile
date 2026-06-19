# syntax=docker/dockerfile:1

# ---- Build stage: compile, test, and package with Maven ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Cache dependencies first for faster rebuilds.
COPY pom.xml .
RUN mvn -q -e -B dependency:go-offline

# Build the runnable jar (tests run as part of the build).
COPY src ./src
RUN mvn -q -e -B clean package

# ---- Runtime stage: small JRE image that runs the jar ----
FROM eclipse-temurin:17-jre AS runtime
WORKDIR /app

COPY --from=build /app/target/uno-cli.jar ./uno-cli.jar

# Default arguments run a quick bot game
ENTRYPOINT ["java", "-jar", "/app/uno-cli.jar"]
CMD ["--bots", "3", "--games", "1"]
