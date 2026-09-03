
# 项目文档：finance-management

## 1. 项目概述

`finance-management` 是一个基于 Spring Boot 的融资租赁管理系统，旨在为融资租赁业务提供全面的管理功能，包括客户管理、设备管理、项目管理等。

## 2. 项目结构

```
finance-management
├── pom.xml
└── src
    └── main
        ├── java
        │   └── com
        │       └── finance
        │           ├── FinanceManagementApplication.java
        │           ├── common
        │           │   ├── CorsConfig.java
        │           │   ├── JWTInterceptor.java
        │           │   ├── ProjectWebSocketHandler.java
        │           │   ├── Result.java
        │           │   ├── WebConfig.java
        │           │   └── WebSocketConfig.java
        │           ├── controller
        │           │   ├── AdminController.java
        │           │   ├── EquipmentController.java
        │           │   ├── FileController.java
        │           │   ├── UserController.java
        │           │   ├── WebController.java
        │           │   └── WorkerController.java
        │           ├── entity
        │           │   ├── Account.java
        │           │   ├── Equipment.java
        │           │   ├── Project.java
        │           │   ├── User.java
        │           │   └── Worker.java
        │           ├── exception
        │           │   ├── CustomerException.java
        │           │   └── GlobalExceptionHandler.java
        │           ├── mapper
        │           │   ├── AdminMapper.java
        │           │   ├── EquipmentMapper.java
        │           │   ├── ProjectMapper.java
        │           │   └── UserMapper.java
        │           ├── service
        │           │   ├── AdminService.java
        │           │   ├── EquipmentService.java
        │           │   ├── ProjectService.java
        │           │   └── UserService.java
        │           └── utils
        │               └── TokenUtils.java
        └── resources
            ├── application.yml
            └── mapper
                ├── AdminMapper.xml
                ├── EquipmentMapper.xml
                ├── ProjectMapper.xml
                └── UserMapper.xml
```

## 3. 核心模块职责

| 模块 | 主要职责 |
| :--- | :--- |
| `controller` | 接收客户端请求，调用 `service` 层处理业务逻辑，并返回响应结果。 |
| `service` | 实现具体的业务逻辑，调用 `mapper` 层与数据库进行交互。 |
| `mapper` | 定义与数据库交互的接口，通过 XML 文件实现 SQL 语句。 |
| `entity` | 定义数据实体，与数据库表结构对应。 |
| `common` | 存放通用的配置类、工具类和拦截器等。 |
| `exception` | 存放自定义异常和全局异常处理器。 |
| `utils` | 存放工具类。 |

## 4. 关键依赖

| 依赖 | 用途 |
| :--- | :--- |
| `spring-boot-starter-web` | 构建 Web 应用 |
| `mysql-connector-j` | 连接 MySQL 数据库 |
| `mybatis-spring-boot-starter` | 数据持久化 |
| `pagehelper-spring-boot-starter` | 分页 |
| `hutool-all` | Java 工具库 |
| `poi-ooxml` | 处理 Office 文件 |
| `java-jwt` | JWT 认证 |
| `spring-boot-starter-websocket` | WebSocket 通信 |

## 5. 配置参数

配置文件位于 `src/main/resources/application.yml`。

| 参数 | 描述 | 默认值 |
| :--- | :--- | :--- |
| `server.port` | 服务器端口 | `8080` |
| `spring.datasource.driver-class-name` | 数据库驱动 | `com.mysql.cj.jdbc.Driver` |
| `spring.datasource.username` | 数据库用户名 | `root` |
| `spring.datasource.password` | 数据库密码 | `123456` |
| `spring.datasource.url` | 数据库连接 URL | `jdbc:mysql://localhost:3306/financial_leasing?useSSL=false&serverTimezone=Asia/Shanghai` |
| `mybatis.mapper-locations` | MyBatis Mapper XML 位置 | `classpath:mapper/*.xml` |
| `mybatis.configuration.log-impl` | MyBatis 日志实现 | `org.apache.ibatis.logging.stdout.StdOutImpl` |
| `mybatis.configuration.map-underscore-to-camel-case` | 驼峰命名转换 | `true` |

## 6. 运行流程

1.  **启动**：通过 `FinanceManagementApplication` 类的 `main` 方法启动 Spring Boot 应用。
2.  **认证**：
    *   客户端访问 `/login` 接口，传入用户名、密码和角色（`worker` 或 `user`）。
    *   `WebController` 调用相应的 `Service` 进行认证。
    *   认证成功后，生成 JWT `token` 并返回给客户端。
    *   客户端在后续请求的请求头中携带 `token`。
    *   `JWTInterceptor` 拦截请求，验证 `token` 的有效性。
3.  **业务操作**：
    *   客户端访问受保护的 API 接口。
    *   `Controller` 接收请求，调用 `Service` 处理业务逻辑。
    *   `Service` 调用 `Mapper` 与数据库进行交互。
    *   `Controller` 将处理结果封装成 `Result` 对象并返回给客户端。
4.  **WebSocket 通信**：
    *   当用户添加新项目时，`UserController` 的 `addProject` 方法会调用 `ProjectWebSocketHandler` 向指定的业务员推送一条 WebSocket 消息。

## 7. 环境要求

*   **Java**：17
*   **Maven**：3.x
*   **MySQL**：8.x

## 8. 测试与部署说明

### 8.1 测试

项目中暂未包含单元测试和集成测试。

### 8.2 部署

1.  **打包**：在项目根目录下执行 `mvn clean package` 命令，生成 `finance-management-0.0.1-SNAPSHOT.jar` 文件。
2.  **运行**：执行 `java -jar target/finance-management-0.0.1-SNAPSHOT.jar` 命令启动应用。

## 9. 调用关系与数据流向

### 9.1 登录流程

```mermaid
sequenceDiagram
    participant Client
    participant WebController
    participant AdminService/UserService
    participant TokenUtils

    Client->>WebController: POST /login (account)
    WebController->>AdminService/UserService: login(account)
    AdminService/UserService-->>WebController: dbaccount
    WebController->>TokenUtils: genToken(dbaccount)
    TokenUtils-->>WebController: token
    WebController-->>Client: Result(dbaccount with token)
```

### 9.2 业务接口调用流程

```mermaid
sequenceDiagram
    participant Client
    participant JWTInterceptor
    participant AdminController/UserController
    participant AdminService/UserService
    participant AdminMapper/UserMapper

    Client->>AdminController/UserController: API Request with token
    JWTInterceptor->>JWTInterceptor: preHandle(request)
    JWTInterceptor-->>AdminController/UserController: true
    AdminController/UserController->>AdminService/UserService: Business Logic
    AdminService/UserService->>AdminMapper/UserMapper: Database Operation
    AdminMapper/UserMapper-->>AdminService/UserService: Data
    AdminService/UserService-->>AdminController/UserController: Result
    AdminController/UserController-->>Client: Result
```

### 9.3 WebSocket 推送流程

```mermaid
sequenceDiagram
    participant Client
    participant UserController
    participant ProjectWebSocketHandler

    Client->>UserController: POST /user/addProject (project)
    UserController->>ProjectWebSocketHandler: sendMessageToWorker(workerId, message)
    ProjectWebSocketHandler-->>Client: WebSocket Message
```
