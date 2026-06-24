FROM maven:3.9-eclipse-temurin-17-alpine AS builder
WORKDIR /build

# Copy all pom.xml files — Maven needs all module descriptors from the parent
COPY pom.xml ./
COPY ms-clientes/pom.xml ms-clientes/
COPY ms-cuentas/pom.xml ms-cuentas/

# Pre-download dependencies (cache layer)
RUN mvn dependency:go-offline -pl ms-clientes -am -q

# Copy source and build
COPY ms-clientes/src ms-clientes/src
RUN mvn package -pl ms-clientes -am -DskipTests -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=builder /build/ms-clientes/target/*.jar app.jar
USER appuser
ENTRYPOINT ["java", "-jar", "app.jar"]
