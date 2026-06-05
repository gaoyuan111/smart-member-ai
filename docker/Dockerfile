# 单体部署Dockerfile
FROM openjdk:8-jdk-slim

LABEL maintainer="smart-member"

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 创建目录
RUN mkdir -p /app /app/logs /app/upload

WORKDIR /app

# 复制JAR
COPY smart-member-member/target/*.jar app.jar

# 暴露端口
EXPOSE 8081

# JVM参数
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# 启动
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar ${SPRING_OPTS}"]
