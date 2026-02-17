FROM maven:3.9.9-eclipse-temurin-17 AS build
ARG SERVICE
WORKDIR /workspace

COPY infra/docker/maven-settings.xml /root/.m2/settings.xml
COPY backend/pom.xml backend/pom.xml
COPY backend/common/pom.xml backend/common/pom.xml
COPY backend/gateway-service/pom.xml backend/gateway-service/pom.xml
COPY backend/auth-service/pom.xml backend/auth-service/pom.xml
COPY backend/user-service/pom.xml backend/user-service/pom.xml
COPY backend/content-service/pom.xml backend/content-service/pom.xml
COPY backend/ai-service/pom.xml backend/ai-service/pom.xml
COPY backend/review-service/pom.xml backend/review-service/pom.xml
COPY backend/scheduler-service/pom.xml backend/scheduler-service/pom.xml
COPY backend/notification-service/pom.xml backend/notification-service/pom.xml

RUN mvn -s /root/.m2/settings.xml -f backend/pom.xml -pl common,${SERVICE} -am dependency:go-offline

COPY backend backend
RUN mvn -s /root/.m2/settings.xml -f backend/pom.xml -pl ${SERVICE} -am -DskipTests package

FROM eclipse-temurin:17-jre
ARG SERVICE
WORKDIR /app
COPY --from=build /workspace/backend/${SERVICE}/target/${SERVICE}-0.1.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
