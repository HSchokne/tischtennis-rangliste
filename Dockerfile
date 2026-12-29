FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw -B dependency:go-offline
COPY src src
RUN ./mvnw -B package -DskipTests

FROM eclipse-temurin:25-jre 
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
USER nobody
EXPOSE 8080
ENTRYPOINT [ "java", "-jar", "app.jar" ]