# Build Stage
FROM sbtscala/scala-sbt:eclipse-temurin-17.0.4_1.7.1_3.2.0 as builder
WORKDIR /app
COPY . /app
RUN sbt "project app" assembly

# Run Stage
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /app/modules/app/target/scala-3.3.1/purefp-rules-engine-app-assembly-0.1.0-SNAPSHOT.jar app.jar
CMD ["java", "-jar", "app.jar"]
