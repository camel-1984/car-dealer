FROM eclipse-temurin:21-jdk AS builder

WORKDIR /workspace

COPY gradlew gradlew
COPY gradle gradle
COPY settings.gradle build.gradle ./
COPY order-service order-service
COPY storage-service storage-service

RUN chmod +x gradlew
RUN ./gradlew --no-daemon :order-service:bootJar

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder /workspace/order-service/build/libs/order-service-*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

