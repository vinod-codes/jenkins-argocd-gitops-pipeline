# syntax=docker/dockerfile:1
# Multi-stage build: Maven builds the jar, then a slim JRE image runs it.
# Build with: docker build -t docker.io/vinodg/gitops-demo:1.0.0 .

# Maven is pinned to an exact patch (3.9.11): the floating 3.9 tag
# moves under the build. Maven 3.10.x images exist; move only after a
# verified build, since the pom pins plugin versions for the offline
# repository.
FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /src
COPY app/pom.xml app/pom.xml
COPY app/src app/src
RUN mvn -f app/pom.xml -q clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
# Fixed UID/GID 10001 so the Kubernetes securityContext (runAsUser: 10001)
# matches the user inside the image.
RUN addgroup -S -g 10001 appgroup && adduser -S -u 10001 appuser -G appgroup
WORKDIR /app
COPY --from=build /src/app/target/gitops-demo-1.0.0.jar app.jar
USER appuser
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
  CMD wget -qO- http://localhost:8080/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
