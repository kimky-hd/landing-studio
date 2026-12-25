# Stage 1: Build WAR using Maven + Temurin JDK 17 (multi-arch: amd64 & arm64)
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# Cache dependencies first
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copy source and build production WAR
COPY src ./src
RUN mvn -B clean package -DskipTests

# Stage 2: Runtime on Apache Tomcat 10.1 (Jakarta EE 10 / Servlet 6.0)
FROM tomcat:10.1-jdk17-temurin

ENV TZ=Asia/Ho_Chi_Minh
ENV CATALINA_OPTS="-Xms256m -Xmx512m -Duser.timezone=Asia/Ho_Chi_Minh"

# Remove default Tomcat webapps and deploy our WAR as ROOT
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=builder /build/target/landing-studio-1.0-SNAPSHOT.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD curl -fsS http://localhost:8080/ >/dev/null || exit 1

CMD ["catalina.sh", "run"]
