# Construye el frontend (React) y el backend (Spring Boot) en una sola imagen.
# El backend sirve el frontend ya compilado, asi que en la demo solo hay dos contenedores.

FROM node:20-alpine AS frontend
WORKDIR /app
COPY frontend/package*.json ./
RUN npm install
COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app
COPY backend/pom.xml ./
RUN mvn -q -B dependency:go-offline
COPY backend/src ./src
COPY --from=frontend /app/dist ./src/main/resources/static
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=backend /app/target/muestratrack-0.1.0.jar app.jar
EXPOSE 8080
# Memoria limitada: la Mac de la demo tiene 8 GB
ENTRYPOINT ["java", "-Xmx512m", "-jar", "app.jar"]
