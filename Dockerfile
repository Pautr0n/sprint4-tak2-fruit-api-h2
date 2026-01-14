# ========================================
# ETAPA 1: CONSTRUCCIÓN
# ========================================
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

WORKDIR /app

# Copia pom.xml primero para aprovechar cache de Docker
COPY pom.xml .

# Descarga dependencias (se cachea si pom.xml no cambia)
RUN mvn dependency:go-offline -B

# Copia el código fuente
COPY src ./src

# Compila y empaqueta (sin tests)
RUN mvn clean package -DskipTests

# ========================================
# ETAPA 2: PRODUCCIÓN
# ========================================
FROM eclipse-temurin:21-jre-alpine

# Crea usuario no-root para seguridad
RUN addgroup -g 1001 -S spring && \
    adduser -S springuser -u 1001 -G spring

WORKDIR /app

# Copia el JAR desde la etapa de construcción
COPY --from=builder /app/target/*.jar app.jar
RUN chown springuser:spring app.jar

# Cambia al usuario no-root
USER springuser:spring

# Expone el puerto 8080
EXPOSE 8080

# Variable de entorno para el perfil de Spring
ENV SPRING_PROFILES_ACTIVE=docker

# Ejecuta la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
