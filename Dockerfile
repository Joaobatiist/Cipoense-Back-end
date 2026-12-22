# ESTÁGIO 1: BUILD
FROM gradle:jdk21 AS build
WORKDIR /home/gradle/src
COPY --chown=gradle:gradle . /home/gradle/src
RUN gradle build -x test

# ESTÁGIO 2: EXECUÇÃO (Runtime)
FROM eclipse-temurin:21-jre-alpine
EXPOSE 8080
RUN mkdir /app
WORKDIR /app
COPY --from=build /home/gradle/src/build/libs/*.jar /app/app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]