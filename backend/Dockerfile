# ============================================
# 多阶段构建 Dockerfile
# 支持跨平台: AMD64 (X86) 和 ARM64
# ============================================

# 第一阶段: 编译构建
# 使用 $BUILDPLATFORM 确保在构建机器的原生架构上编译，提高构建速度
FROM --platform=$BUILDPLATFORM maven:3.8-openjdk-8-slim AS builder

WORKDIR /app

# 复制 pom.xml 并下载依赖（利用 Docker 缓存层）
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码
COPY src ./src

# 编译打包
RUN mvn clean package -DskipTests -B

# ============================================
# 第二阶段: 运行环境
# 使用 Eclipse Temurin (原 AdoptOpenJDK) 的 Tomcat 镜像
# 该镜像官方支持 linux/amd64 和 linux/arm64
# ============================================
FROM tomcat:9.0-jdk8-temurin

LABEL maintainer="Meeting Room Manager"
LABEL description="会议室管理系统 - JSP/Servlet 应用"

# 设置环境变量
ENV TZ=Asia/Shanghai \
    CATALINA_OPTS="-Xms256m -Xmx512m" \
    LANG=C.UTF-8

# 删除 Tomcat 默认应用
RUN rm -rf /usr/local/tomcat/webapps/*

# 配置 Tomcat URI 编码为 UTF-8
RUN sed -i 's/Connector port="8080"/Connector port="8080" URIEncoding="UTF-8"/' /usr/local/tomcat/conf/server.xml

# 从构建阶段复制 WAR 包，部署为 ROOT 应用
COPY --from=builder /app/target/MeetingRoomManager.war /usr/local/tomcat/webapps/ROOT.war

# 暴露端口
EXPOSE 8080

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/ || exit 1

# 启动 Tomcat
CMD ["catalina.sh", "run"]
