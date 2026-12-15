FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn clean package

FROM tomcat:11.0-jdk21-temurin
COPY --from=build /app/target/tennis-scoreboard-1.0-SNAPSHOT.war /usr/local/tomcat/webapps/tennis-scoreboard.war