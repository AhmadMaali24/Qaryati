FROM maven:3.9.13-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src/ src/
RUN --mount=type=cache,target=/root/.m2 mvn -B -ntp -DskipTests package && cp target/*.jar /build/qaryati.jar

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /build/qaryati.jar /app/qaryati.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/qaryati.jar"]
