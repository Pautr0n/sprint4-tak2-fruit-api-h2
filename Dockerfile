# ========================================
# ETAPA 1: CONSTRUCCIÓN (pesada, temporal)
# ========================================
# Imagen base con Java + Maven para compilar
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

# Directorio de trabajo dentro del contenedor
WORKDIR /app

# Copia solo pom.xml primero (cache de dependencias)
COPY pom.xml .

# Copia TODO el código fuente
COPY src ./src

# Descarga dependencias (se cachea si pom.xml no cambia)
RUN mvn dependency:go-offline -B

# Compila → Genera JAR ejecutable en /target/
RUN mvn clean package -DskipTests

# ========================================
# ETAPA 2: PRODUCCIÓN (ligera, FINAL)
# ========================================
# Imagen base MINIMAL solo con JRE (sin Maven, sin src)
FROM eclipse-temurin:21-jre-alpine

# Usuario no-root por seguridad (buena práctica)
RUN addgroup -g 1001 -S spring && \
    adduser -S springuser -u 1001 -G spring

# Directorio de trabajo
WORKDIR /app

# Copia SOLO el JAR desde la ETAPA 1 (ignora todo lo demás)
COPY --from=builder /app/target/*.jar app.jar

# Propietario del JAR = usuario no-root
RUN chown springuser:spring app.jar

# Cambia a usuario no-root
USER springuser:spring

# Puerto que expone la app Spring Boot
EXPOSE 8080

# Ejecuta la aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
