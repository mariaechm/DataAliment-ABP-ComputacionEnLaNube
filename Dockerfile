# syntax=docker/dockerfile:1
# =====================================================================
#  DataAliment - Dockerfile multi-stage (APE 09)
#  Etapa 1 (build):  JDK 21 + Maven Wrapper + Vaadin -> genera el .jar
#  Etapa 2 (runtime): solo JRE 21 en Alpine + el .jar (imagen pequena)
# =====================================================================

# ---------- Etapa 1: compilacion ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# 1) Primero solo los archivos de dependencias: esta capa queda en cache
#    mientras pom.xml no cambie.
COPY mvnw pom.xml package.json package-lock.json ./
COPY .mvn .mvn
# Quita saltos de linea de Windows (CRLF) para que mvnw corra en Linux
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q dependency:go-offline || true

# 2) Luego el codigo fuente (cambia seguido) y el empaquetado
COPY src src
RUN --mount=type=cache,target=/root/.m2 --mount=type=cache,target=/root/.vaadin \
    ./mvnw -B clean package -DskipTests \
 && cp target/*.jar /app/app.jar

# ---------- Etapa 2: ejecucion ----------
FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

# Usuario sin privilegios: el contenedor no corre como root
RUN addgroup -S app && adduser -S app -G app

# Solo se copia el .jar desde la etapa de compilacion
COPY --from=build /app/app.jar /app/app.jar

# Variables de entorno con valores por defecto (se pueden cambiar al ejecutar)
ENV PORT=8080 \
    TZ=America/Guayaquil \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"

EXPOSE 8080
USER app

# Comprueba que la aplicacion responde en /salud
HEALTHCHECK --interval=15s --timeout=5s --start-period=60s --retries=5 \
  CMD wget -qO- http://localhost:${PORT}/salud || exit 1

# ENTRYPOINT: el programa que siempre se ejecuta (no se reemplaza facilmente)
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
# CMD: argumentos por defecto para el ENTRYPOINT (se reemplazan en docker run)
CMD ["--spring.profiles.active=prod"]
