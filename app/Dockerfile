# Stage 1: Build
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY gradlew .
COPY gradle ./gradle
COPY build.gradle settings.gradle ./
COPY src ./src

RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

RUN ./gradlew clean bootJar -x test --no-daemon


# Stage 2: Runtime
FROM eclipse-temurin:21-jre

WORKDIR /app

ARG APP_VERSION=v1

ENV APP_VERSION=${APP_VERSION}
ENV APP_COLOR=blue
ENV TZ=Asia/Seoul

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-Duser.timezone=Asia/Seoul", "-jar", "app.jar"]