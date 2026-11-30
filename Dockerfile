FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
# "resources" puede venir en la raíz del repositorio (subida por partes) o dentro de src/main
COPY resources ./src/main/resources
RUN mvn -q -B clean package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV JAVA_TOOL_OPTIONS="-Xmx400m"
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
