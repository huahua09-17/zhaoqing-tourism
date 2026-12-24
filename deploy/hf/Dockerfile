# Hugging Face Spaces Docker SDK 适配版
# 多阶段构建：Maven 编译打包 + JRE 运行
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
ENV MAVEN_OPTS=-Xmx768m
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests clean package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/zhaoqing-tourism-1.0.0.jar app.jar
# Hugging Face Spaces Docker 默认将流量转发到 7860
ENV PORT=7860
EXPOSE 7860
ENV JAVA_TOOL_OPTIONS="-Xmx768m -XX:MaxMetaspaceSize=256m -XX:ReservedCodeCacheSize=64m -XX:+UseSerialGC -XX:ActiveProcessorCount=2 -Djava.awt.headless=true"
CMD ["java", "-jar", "/app/app.jar"]
