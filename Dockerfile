# ========================================
# ETAPA 1: CONSTRUCCIÓN
# ========================================
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

WORKDIR /app

# Copia todo de una vez
COPY pom.xml .
COPY src ./src

# Compila (descarga deps automáticamente)
RUN mvn clean compile
RUN mvn package -DskipTests

# ========================================
# ETAPA 2: PRODUCCIÓN
# ========================================
FROM eclipse-temurin:21-jre-alpine

RUN addgroup -g 1001 -S spring && \
    adduser -S springuser -u 1001 -G spring

WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar
RUN chown springuser:spring app.jar

USER springuser:spring
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
