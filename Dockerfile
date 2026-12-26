# Step 1: build the jar. It is the same for amd64 and arm64, so it is built only once.
# The tests need Docker, so they run in the release workflow and not here.
FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
RUN ./mvnw --batch-mode package -Dmaven.test.skip=true

# Step 2: run the jar with a small Java image and a user that is not root.
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
RUN adduser -S blossom
COPY --from=build /app/target/*.jar app.jar
USER blossom
EXPOSE 8080
# Settings: JWT_SECRET, SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME and SPRING_DATASOURCE_PASSWORD.
ENTRYPOINT ["java", "-jar", "app.jar"]
