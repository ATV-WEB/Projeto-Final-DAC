# Build e runtime separados para manter a imagem final pequena.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./
COPY charge-manager/pom.xml charge-manager/pom.xml
COPY charge-proxy/pom.xml charge-proxy/pom.xml
RUN mvn -B -pl charge-manager -am dependency:go-offline
COPY charge-manager/src charge-manager/src
RUN mvn -B -pl charge-manager -am verify

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/charge-manager/target/charge-manager-*.jar app.jar
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 CMD wget -q -O /dev/null http://127.0.0.1:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
