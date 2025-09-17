#!/bin/bash

# 启动脚本
echo "启动OFD转PDF转换服务..."

# 检查Java版本
java -version

# 编译并启动应用
echo "正在编译项目..."
mvn clean compile spring-boot:run

echo "应用启动完成！"
echo "访问地址："
echo "  - 应用主页: http://localhost:8080"
echo "  - API文档: http://localhost:8080/swagger-ui.html"
echo "  - 健康检查: http://localhost:8080/api/convert/health"