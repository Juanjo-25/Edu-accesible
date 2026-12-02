# =====================================================================
#  Banco de Estudio - Backend Java 21 (multi-stage) para Render / Railway
#  Build:  docker build -t banco-estudio-backend ./backend
#  Run:    docker run -p 8080:8080 --env-file backend/.env banco-estudio-backend
# =====================================================================

# ---------- Etapa 1: compilación con Maven ----------
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Cachea dependencias: solo se re-descargan si cambia el pom.xml
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------- Etapa 2: runtime liviano (JRE 21) ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN groupadd --system spring && useradd --system --gid spring --home /app spring \
    && mkdir -p /app/uploads && chown -R spring:spring /app

COPY --from=build --chown=spring:spring /workspace/target/banco-estudio.jar /app/app.jar

USER spring

# Render inyecta $PORT; localmente usa 8080
ENV PORT=8080 \
    JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+UseSerialGC -XX:+ExitOnOutOfMemoryError -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -Dserver.port=${PORT} -jar /app/app.jar"]
