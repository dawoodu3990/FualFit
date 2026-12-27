FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml ./
COPY src ./src
RUN mvn --batch-mode --no-transfer-progress package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /build/target/fualfit-*.jar /app/fualfit.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseSerialGC", "-Xms32m", "-Xmx240m", "-XX:ActiveProcessorCount=2", "-jar", "/app/fualfit.jar"]
