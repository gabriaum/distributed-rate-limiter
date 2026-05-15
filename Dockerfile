# Build stage
FROM gradle:8.14.0-jdk21 AS builder

WORKDIR /build

COPY build.gradle.kts .
COPY settings.gradle.kts .
COPY gradle.properties .
COPY gradle gradle
COPY src src

RUN gradle build -x test

# Runtime stage
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /build/build/quarkus-app/ .

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "quarkus-run.jar"]