FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /src
COPY . .
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /src/yz-web/target/yz-web-1.0.0.jar app.jar
COPY --from=build /src/yz-web/uploads /app/uploads
EXPOSE 8082
ENTRYPOINT ["java","-jar","/app/app.jar"]
