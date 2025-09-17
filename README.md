# OFD转PDF转换服务

这是一个基于Spring Boot的OFD格式文件转换为PDF格式的REST API服务，使用OFDRW库进行转换。

## 功能特性

- 接收OFD格式文件上传
- 转换为PDF格式
- 以流的形式返回PDF文件
- 完整的API文档（Swagger UI）
- 文件上传限制：最大100MB

## 技术栈

- Java 17
- Spring Boot 3.2.0
- OFDRW 2.2.8
- SpringDoc OpenAPI 3 (Swagger)
- Maven

## 快速开始

### 1. 运行应用

```bash
# 克隆项目到本地（如果需要）
# cd ofdToPdf

# 编译并运行
mvn spring-boot:run

# 或者先编译再运行
mvn clean package
java -jar target/ofd-to-pdf-1.0.0.jar
```

### 2. 访问应用

- 应用启动后访问：http://localhost:8080
- API文档：http://localhost:8080/swagger-ui.html
- OpenAPI JSON：http://localhost:8080/api-docs

### 3. 使用API

#### 转换OFD文件为PDF

**接口地址：** `POST /api/convert/ofd-to-pdf`

**请求方式：** POST (multipart/form-data)

**参数：**
- `file`: OFD文件 (必需)

**响应：** PDF文件流

#### 使用curl示例

```bash
curl -X POST \
  http://localhost:8080/api/convert/ofd-to-pdf \
  -H 'Content-Type: multipart/form-data' \
  -F 'file=@/path/to/your/file.ofd' \
  --output converted.pdf
```

#### 健康检查

**接口地址：** `GET /api/convert/health`

```bash
curl http://localhost:8080/api/convert/health
```

## API文档详情

启动应用后，访问 http://localhost:8080/swagger-ui.html 查看完整的API文档，包括：

- 接口描述
- 请求参数说明
- 响应格式说明
- 在线测试功能

## 项目结构

```
ofdToPdf/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/ofdtopdf/
│   │   │       ├── OfdToPdfApplication.java      # 主启动类
│   │   │       ├── config/
│   │   │       │   └── OpenApiConfig.java        # OpenAPI配置
│   │   │       └── controller/
│   │   │           └── OfdToPdfController.java   # 转换接口控制器
│   │   └── resources/
│   │       └── application.properties            # 应用配置
│   └── test/
├── pom.xml                                       # Maven配置
└── README.md                                     # 项目说明
```

## 配置说明

主要配置项在 `src/main/resources/application.properties` 中：

```properties
# 服务端口
server.port=8080

# 文件上传限制
spring.servlet.multipart.max-file-size=100MB
spring.servlet.multipart.max-request-size=100MB

# API文档路径
springdoc.swagger-ui.path=/swagger-ui.html
```

## 注意事项

1. 确保系统已安装Java 17或更高版本
2. 上传的文件必须是OFD格式（.ofd扩展名）
3. 单个文件大小限制为100MB
4. 转换过程中会创建临时文件，转换完成后自动清理

## 错误处理

- 400: 文件为空或格式不正确
- 500: 服务器内部错误（转换失败等）

应用包含完整的错误处理机制，确保在转换失败时能正确返回错误信息并清理临时文件。