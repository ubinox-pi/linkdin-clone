FROM maven:3.9.11-eclipse-temurin-21 AS build

WORKDIR /workspace

COPY pom.xml .
COPY src ./src
COPY common ./common

# Install the shared library into the container's local Maven repository
RUN mvn install:install-file \
    -Dfile=common/common-service-0.0.1-SNAPSHOT.jar \
    -DgroupId=com.linkedin \
    -DartifactId=common-service \
    -Dversion=0.0.1-SNAPSHOT \
    -Dpackaging=jar

RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S spring && adduser -S spring -G spring
RUN mkdir -p /app/logs && chown -R spring:spring /app

USER spring:spring

COPY --from=build /workspace/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/app.jar"]
