# ============================================================
#  Stage 1: Build React frontend
# ============================================================
FROM node:20-alpine AS frontend-build

WORKDIR /app/frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# ============================================================
#  Stage 2: Build Spring Boot backend
# ============================================================
FROM maven:3.9-eclipse-temurin-21 AS backend-build

WORKDIR /app

# Copy pom first for layer-cache of dependencies
COPY pom.xml ./
RUN mvn -q dependency:go-offline -DskipTests

# Copy source + frontend build into Spring Boot static resources
COPY src/ ./src/
COPY --from=frontend-build /app/frontend/dist ./src/main/resources/static/

RUN mvn -q -DskipTests package

# ============================================================
#  Stage 3: Runtime image
# ============================================================
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Non-root user for security
RUN addgroup -S app && adduser -S app -G app
USER app

COPY --from=backend-build /app/target/codeclash-*.jar app.jar

EXPOSE 8080

# Render injects $PORT; fall back to 8080 locally
ENTRYPOINT ["java", "-jar", "app.jar"]
