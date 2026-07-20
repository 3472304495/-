# 后端Dockerfile - 基于OpenJDK 17
FROM maven:3.9-eclipse-temurin-17 as build

# 设置工作目录
WORKDIR /app

# 复制pom.xml
COPY pom.xml .
COPY api/pom.xml ./api/
COPY common/pom.xml ./common/
COPY model/pom.xml ./model/
COPY utils/pom.xml ./utils/
COPY gateway/pom.xml ./gateway/
COPY service/pom.xml ./service/
COPY service/search/pom.xml ./service/search/
COPY service/song/pom.xml ./service/song/
COPY service/user/pom.xml ./service/user/

# 下载依赖（利用Docker缓存）
RUN mvn dependency:go-offline -B

# 复制源代码
COPY api/src ./api/src
COPY common/src ./common/src
COPY model/src ./model/src
COPY utils/src ./utils/src
COPY gateway/src ./gateway/src
COPY service/search/src ./service/search/src
COPY service/song/src ./service/song/src
COPY service/user/src ./service/user/src

# 构建所有模块
RUN mvn clean package -DskipTests

# 运行阶段
FROM eclipse-temurin:17-jre-alpine

# 设置工作目录
WORKDIR /app

# 复制所有jar文件
COPY --from=build /app/gateway/target/*.jar gateway.jar
COPY --from=build /app/service/search/target/*.jar search.jar
COPY --from=build /app/service/song/target/*.jar song.jar
COPY --from=build /app/service/user/target/*.jar user.jar

# 暴露端口
EXPOSE 8080

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 根据MODULE环境变量启动对应服务
ENTRYPOINT ["sh", "-c", "java -jar ${MODULE}.jar"]
