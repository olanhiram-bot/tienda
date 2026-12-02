# syntax=docker/dockerfile:1

# ---- build ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Primero las dependencias: esa capa se reusa mientras no cambie el pom.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw -q -B dependency:go-offline

COPY src ./src
RUN ./mvnw -q -B package -DskipTests

# ---- runtime ----
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN apt-get update \
 && apt-get install -y --no-install-recommends curl \
 && rm -rf /var/lib/apt/lists/* \
 && groupadd --system --gid 1001 app \
 && useradd --system --uid 1001 --gid app app

# El directorio existe en la imagen con dueno app: al montar un volumen nuevo,
# Docker hereda este dueno. Sin esto el volumen queda de root y la app no puede escribir.
RUN mkdir -p /app/uploads && chown -R app:app /app/uploads

COPY --from=build /app/target/*.jar app.jar

USER app
EXPOSE 8082

# El perfil lo define el entorno (SPRING_PROFILES_ACTIVE).
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
