# ---------- Etapa 1: compilacion y empaquetado del JAR ----------
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

# Se copian primero las dependencias para aprovechar la cache de capas de Docker
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Etapa 2: imagen de ejecucion liviana ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Usuario sin privilegios para ejecutar la aplicacion
RUN addgroup -S sursalud && adduser -S sursalud -G sursalud

COPY --from=build /app/target/sur-salud-citas.jar app.jar
USER sursalud

# Ajuste de memoria para el plan gratuito de Render (512 MB)
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseSerialGC -Duser.timezone=America/Bogota"

# Render asigna el puerto en la variable PORT (por defecto 10000); en local se usa 8080
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
