FROM eclipse-temurin:21-jdk-jammy
WORKDIR /app
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} insurance-policy-api.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","insurance-policy-api.jar"]
