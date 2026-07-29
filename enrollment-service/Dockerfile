FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY enrollment-service/pom.xml enrollment-service/
RUN mvn dependency:go-offline -pl enrollment-service -am -q
COPY enrollment-service/src enrollment-service/src
RUN mvn package -pl enrollment-service -am -DskipTests -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser
COPY --from=build /app/enrollment-service/target/*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
