# LL-61: this Dockerfile works, but it isn't production-ready. Fix it.
FROM maven:latest
WORKDIR /app
COPY . .
RUN mvn -q package -DskipTests
ENV LIFFEY_SECRET=dev-secret-change-me
EXPOSE 8080
CMD ["java", "-jar", "target/reminders-api.jar"]
