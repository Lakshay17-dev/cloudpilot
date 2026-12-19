FROM maven:3.9.9-eclipse-temurin-21 AS builder

WORKDIR /workspace

COPY app/pom.xml .
COPY app/src ./src

RUN mvn -B -DskipTests package \
    && cp target/*.jar /workspace/app.jar

FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

RUN useradd --system --uid 10001 --create-home appuser

COPY --from=builder --chown=10001:10001 /workspace/app.jar /app/app.jar

USER 10001

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
