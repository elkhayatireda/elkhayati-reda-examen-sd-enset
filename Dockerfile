# syntax=docker/dockerfile:1
FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /workspace
ARG MAVEN_MODULE
ARG SERVICE_PATH
COPY . .
RUN printf '%s\n' \
    '<settings>' \
    '  <mirrors>' \
    '    <mirror>' \
    '      <id>google-maven-central</id>' \
    '      <mirrorOf>central</mirrorOf>' \
    '      <url>https://maven-central.storage-download.googleapis.com/maven2</url>' \
    '    </mirror>' \
    '  </mirrors>' \
    '</settings>' > /tmp/maven-settings.xml
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn -B -ntp -s /tmp/maven-settings.xml \
    -Dmaven.artifact.threads=2 \
    -Daether.connector.basic.threads=2 \
    -Daether.transport.http.retryHandler.count=6 \
    -Daether.transport.http.retryHandler.interval=3000 \
    -Daether.transport.http.retryHandler.serviceUnavailable=429,500,502,503,504 \
    -pl "${MAVEN_MODULE}" -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
ARG SERVICE_PATH
COPY --from=build /workspace/${SERVICE_PATH}/target/*.jar /app/app.jar
RUN useradd --system --uid 10001 appuser
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
