FROM gradle:8.9-jdk21 AS builder
WORKDIR /app
COPY . .
RUN gradle clean jar --no-daemon -x test


FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]