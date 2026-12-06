# Build stage: Maven and the JDK, never shipped.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# Run stage: a small, pinned JRE image.
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /src/target/reminders-api.jar app.jar
RUN addgroup -S app && adduser -S app -G app
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
