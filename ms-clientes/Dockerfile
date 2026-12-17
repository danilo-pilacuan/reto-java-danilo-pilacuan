# Multi-stage: build with Maven, run with JRE 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
COPY ms-clientes/pom.xml ms-clientes/
COPY ms-cuentas/pom.xml ms-cuentas/
RUN mvn -q -DskipTests -pl ms-clientes -am dependency:go-offline || true
COPY ms-clientes/src ms-clientes/src
COPY ms-cuentas/src ms-cuentas/src
RUN mvn -q -DskipTests -pl ms-clientes -am package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /build/ms-clientes/target/ms-clientes-*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
