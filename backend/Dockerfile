# Compile and generate the .jar
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

# Downloading dep before copying the code
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -q

# Compile the project
COPY src ./src
RUN ./mvnw package -DskipTests -q

# Running the generated .jar
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/receivables-api-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
