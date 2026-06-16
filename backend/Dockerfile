FROM maven:3.9-eclipse-temurin-21 AS builder

ARG SERVICE_NAME
WORKDIR /workspace
COPY . .
RUN mvn -pl ${SERVICE_NAME} -am clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine

ARG SERVICE_NAME
WORKDIR /app
COPY --from=builder /workspace/${SERVICE_NAME}/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
