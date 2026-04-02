# ============================================================
# STAGE 1 — BUILD
# Compila el proyecto y genera el JAR ejecutable.
# Usa una imagen con Maven y JDK 17 para el build.
# ============================================================
FROM eclipse-temurin:17-jdk-alpine AS build

WORKDIR /workspace

# Copiar solo el pom.xml primero para aprovechar la caché de capas Docker:
# si las dependencias no cambian, esta capa no se reconstruye.
COPY pom.xml .
COPY .mvn/ .mvn/
COPY mvnw .

RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copiar el código fuente y compilar
COPY src/ src/

RUN ./mvnw package -DskipTests -B

# ============================================================
# STAGE 2 — RUN
# Imagen final mínima: solo JRE 17 + el JAR compilado.
# Sin Maven, sin código fuente, sin capas de build.
# ============================================================
FROM eclipse-temurin:17-jre-alpine AS run

WORKDIR /app

# Crear usuario no-root por seguridad
RUN addgroup -S universidad && adduser -S universidad -G universidad
USER universidad

# Copiar el JAR desde la etapa de build
COPY --from=build /workspace/target/*.jar app.jar

# Puerto de la aplicación
EXPOSE 8080

# Health check: verifica que la app responda en /api/estudiantes
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
  CMD wget -qO- http://localhost:8080/api/estudiantes || exit 1

# Configuración JVM optimizada para contenedor:
# -XX:+UseContainerSupport  → detecta límites de CPU/memoria del contenedor
# -XX:MaxRAMPercentage=75.0 → usa máximo 75% de la RAM asignada al contenedor
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-jar", "app.jar"]
