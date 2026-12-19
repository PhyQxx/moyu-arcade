FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /build
COPY .mvn .mvn
COPY pom.xml .
COPY continew-module-moyu/pom.xml continew-module-moyu/
COPY continew-server/pom.xml continew-server/
COPY continew-module-moyu/src continew-module-moyu/src
COPY continew-server/src continew-server/src
RUN mvn -s .mvn/settings.xml -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
ENV TZ=Asia/Shanghai
RUN addgroup -S moyu && adduser -S moyu -G moyu
COPY --from=builder --chown=moyu:moyu /build/continew-server/target/continew-server-*.jar app.jar
USER moyu
EXPOSE 8000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
