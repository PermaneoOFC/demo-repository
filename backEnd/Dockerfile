FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml mvnw ./
COPY .mvn/wrapper/maven-wrapper.properties .mvn/wrapper/
COPY src/main/ src/main/
RUN sh ./mvnw --batch-mode --no-transfer-progress -Dmaven.test.skip=true package \
    && cp target/backEnd-0.0.1-SNAPSHOT.jar /app/permaneo.jar

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/permaneo.jar /app/permaneo.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/permaneo.jar"]
