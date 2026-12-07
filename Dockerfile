FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /workspace
ARG MAVEN_MODULE
ARG SERVICE_PATH
COPY . .
RUN mvn -B -ntp -pl "${MAVEN_MODULE}" -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
ARG SERVICE_PATH
COPY --from=build /workspace/${SERVICE_PATH}/target/*.jar /app/app.jar
RUN useradd --system --uid 10001 appuser
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
