# AGENTS.md

## 注意
* 目前是开发初期，先不使用`RabbitMQ`，只用`openfeign`


## 项目概述
这是一个本科毕业设计项目：智能物流管理系统，聚焦于以货物为核心的全链路追踪。系统强调使用唯一标识符（如二维码）实现端到端溯源，并集成AI增强功能用于预测、优化和预警。

### 核心架构
- **微服务架构 (Spring Cloud)**：系统划分为以下核心微服务：
  - **user-service**: 用户服务（消费者端）。
  - **order-service**: 订单服务（核心交易流程）。
  - **inventory-service**: 库存服务（仓储管理）。
  - **merchant-service**: 商家服务（店铺与商品管理）。
  - **delivery-service**: 配送服务（物流与运单追踪）。
  - **delivery-person-service**: 配送员服务（骑手管理与调度）。
  - **admin-service**: 管理服务（平台运营与配置）。
  - **ai-service**: 智能服务（预测、风控、推荐、RAG）。
  - **gateway**: API网关。
  - **eureka**: 服务注册与发现。

- **前端应用**：
  - **用户端**: React Native移动端开发。
  - **骑手端（配送员）**: React Native移动端开发。
  - **商家端**: Vue 3 + TypeScript + Element Plus构建Web端。
  - **管理后台**: Vue 3 + TypeScript + Element Plus构建Web端。

- **AI能力**：
  - LSTM时间序列模型（用于预测，如订单需求和延迟预警）。
  - 随机森林算法（用于风控和异常识别）。
  - 协同过滤算法（用于个性化推荐）。
  - RAG（Retrieval-Augmented Generation）+大模型接口+Embedding（用于增强AI决策，如异常诊断和路径优化）。

- **实时同步**：使用WebSocket更新轨迹/状态。
- **基础设施**：MySQL（结构化数据），Redis（缓存），RabbitMQ（消息队列），外部集成（支付网关、地图API）。

### 关键目标
提升订单履约效率、实时追踪、AI驱动洞察，以及适用于电商零售场景的可扩展性。优先确保所有模块中以货物为中心的溯源逻辑。

## 设置命令
- 克隆仓库：`git clone <repo-url>`
- 安装依赖：
  - 用户移动端（React Native）：`cd apps/frontend/user-mobile && pnpm install`
  - 骑手移动端（React Native）：`cd apps/frontend/delivery-mobile && pnpm install`
  - 商家Web端（Vue）：`cd apps/frontend/merchant-web && pnpm install`
  - 管理后台Web端（Vue）：`cd apps/frontend/admin-web && pnpm install`
  - 后端（Spring Cloud）：`cd apps/backend && mvn clean install`（确保Maven已安装）
- 环境设置：复制 `.env.example` 到 `.env` 并配置密钥（如DB_URL、MAP_API_KEY、PAYMENT_GATEWAY_SECRET、AI_MODEL_ENDPOINT、WEB_SOCKET_CONFIG）
- 启动开发：
  - 用户移动端：`cd apps/frontend/user-mobile && pnpm android` 或 `pnpm ios`（需要模拟器/设备设置）
  - 骑手移动端：`cd apps/frontend/delivery-mobile && pnpm android` 或 `pnpm ios`（需要模拟器/设备设置）
  - 商家Web端：`cd apps/frontend/merchant-web && pnpm serve`
  - 管理后台Web端：`cd apps/frontend/admin-web && pnpm serve`
  - 后端：`cd apps/backend && mvn spring-boot:run`（或使用IDE如IntelliJ运行微服务模块）
  - AI服务：如果独立部署，`cd apps/backend/ai-service && python app.py`（假设Python Flask/FastAPI包装模型）
- 数据库迁移：使用Flyway – 运行 `mvn flyway:migrate`
- AI设置：加载预训练模型从 `./models/`（LSTM/RF/Embedding模型）；训练使用 `./ai-scripts/` 中的Python脚本，依赖PyTorch/Transformers（用于RAG和大模型如BERT/LLAMA接口）
- 构建生产版本：每个前端运行 `pnpm build`；后端使用Docker（`docker build -t logistics-backend .`），部署Spring Cloud微服务到Kubernetes或Eureka
- WebSocket测试：使用工具如ws-client连接 `ws://localhost:8080/track` 测试实时更新

## 代码风格
- 语言：前端使用TypeScript（严格模式）；后端使用Java（Spring Boot）；AI脚本使用Python。
- 格式化：Prettier用于JS/TS（2空格缩进、单引号、尾随逗号、无分号，在.prettierrc配置）；Checkstyle用于Java；Black用于Python。
- Linting：ESLint + Airbnb预设用于TS；SonarLint用于Java；Pylint用于Python。
- 组件：React Native/Vue使用函数组件和钩子；Spring使用@Controller/@Service/@Repository分层。
- 命名：组件/函数使用CamelCase，CSS类/文件使用kebab-case，Python变量使用snake_case，Java变量使用camelCase。
- 状态管理：React Native使用Zustand；Vue使用Pinia；避免过度全局状态。
- API风格：RESTful端点（如 /api/orders）；使用DTO和VO；WebSocket使用STOMP协议。
- AI集成：模块化调用（如Feign客户端调用AI微服务）；async处理预测；RAG使用Pinecone或FAISS作为向量数据库，Embedding使用Sentence Transformers。
- 最佳实践：不可变数据；错误边界；在所有溯源逻辑中使用货物唯一ID作为主键；AI模型轻量化，避免高计算开销。
- 避免：直接DOM操作；硬编码密钥；同步阻塞，尤其在WebSocket和AI路径中。

## 目录结构
优化后的目录结构强调微服务模块化、AI独立服务和前后端分离，支持Spring Cloud的分布式部署。

- `apps/`：所有前后端应用代码。
  - `frontend/`：前端应用。
    - `user-mobile/`：React Native用于用户端APP。
      - `components/`：可复用UI（如OrderCard、MapTracker、RealTimeTrackComponent支持WebSocket）。
      - `screens/`：页面（如OrderListScreen、TrackingScreen）。
      - `services/`：API调用、AI集成（如predictETA调用LSTM、WebSocketService）。
      - `store/`：Zustand状态管理（订单状态、实时位置）。
      - `utils/`：工具（如UniqueIDValidator、EmbeddingUtils如果需前端预处理）。
    - `delivery-mobile/`：React Native用于骑手端（配送员）APP。
      - `components/`：可复用UI（如TaskCard、NavigationMap、RealTimeUpdateComponent）。
      - `screens/`：页面（如TaskListScreen、DeliveryTrackingScreen）。
      - `services/`：API调用、AI集成（如pathOptimize调用Dijkstra+WebSocket）。
      - `store/`：Zustand状态管理（任务状态、负荷监控）。
      - `utils/`：工具（如LoadBalancer、UniqueIDScanner）。
    - `merchant-web/`：Vue 3 + TypeScript + Element Plus用于商家端。
      - `components/`：可复用（如OrderTable、InventoryChart、WarehouseView）。
      - `views/`：页面（如OrderProcessView、InventoryManageView）。
      - `api/`：基于Axios的服务（调用Spring API、WebSocket客户端）。
      - `store/`：Pinia模块（库存、订单、AI备货建议）。
      - `router/`：Vue Router配置（路由守卫确保权限）。
    - `admin-web/`：Vue 3 + TypeScript + Element Plus用于管理后台。
      - `components/`：可复用（如DashboardPanel、UserManageTable、TraceabilityReport）。
      - `views/`：页面（如PlatformManageView、DataMonitorView）。
      - `api/`：基于Axios的服务（调用Spring API、WebSocket客户端）。
      - `store/`：Pinia模块（全局数据、风控结果）。
      - `router/`：Vue Router配置（路由守卫确保权限）。
  - `backend/`：Spring Cloud微服务架构。
    - `gateway/`：API网关（Zuul或Spring Cloud Gateway，路由到其他微服务）。
    - `nacos/`：服务注册与发现（Nacos Server）。
    - `user-service/`：用户微服务（消费者账户管理）。
    - `order-service/`：订单微服务（核心交易）。
      - `controller/`：API控制器（如OrderController）。
      - `service/`：业务逻辑（如OrderService、TraceabilityService用于唯一ID追踪）。
      - `repository/`：DAO（如GoodsRepository）。
      - `model/`：实体（如GoodsEntity with uniqueID）。
      - `websocket/`：WebSocket配置（如TrackHandler for 轨迹更新）。
    - `inventory-service/`：库存微服务（仓储逻辑）。
    - `merchant-service/`：商家微服务（店铺、商品上架）。
    - `delivery-service/`：配送微服务（运单管理、物流追踪）。
    - `delivery-person-service/`：配送员微服务（骑手调度、状态管理）。
    - `admin-service/`：管理微服务（平台配置、报表）。
    - `ai-service/`：AI专用微服务（Java包装Python模型，或纯Python部署）。
      - `controller/`：AI端点（如PredictController）。
      - `model/`：AI逻辑（如LstmPredictor、RandomForestClassifier、RagIntegrator）。
      - `embedding/`：Embedding处理（如使用HuggingFace接口）。
      - `rag/`：RAG组件（检索器+生成器，连接大模型如GPT接口）。
- `scripts/`：脚本目录，含AI训练与离线处理。
  - `ai/`：Python脚本用于模型训练和离线处理。
    - `lstm/`：LSTM模型脚本（如order_predict.py）。
    - `rf/`：随机森林脚本（如risk_classifier.py）。
    - `cf/`：协同过滤脚本（如recommend.py）。
    - `rag-embedding/`：RAG和Embedding脚本（如vectorize_data.py，使用FAISS）。
- `docs/`：文档（需求、流程、API规格）。
- `tests/`：测试目录。
  - `unit/`：单元测试（JUnit for Java、Jest for TS、Pytest for Python）。
  - `integration/`：集成测试（Spring Boot Test、React Testing Library）。
  - `e2e/`：端到端测试（如Cypress for Web、Appium for Mobile）。
- `config/`：配置（如application.yml for Spring、Docker Compose for 微服务部署）。
- `models/`：预训练AI模型文件（.h5 for LSTM、.pkl for RF、.bin for Embedding）。
- `resources/`：静态资源（如SQL脚本、证书）。
- `docker/`：Docker 部署配置。
  - `mysql/`：MySQL 镜像配置（含 `init/` 初始化脚本）。
  - `redis/`：Redis 配置。
  - `rabbitmq/`：RabbitMQ 配置。
  - `nginx/`：Nginx 负载均衡与静态资源托管配置。
  - `nacos/`：Nacos 服务发现配置（如适用）。
  - `ai-service/`：AI 服务 Docker 部署。
- 嵌套AGENTS.md：子目录专用（如apps/backend/ai-service/AGENTS.md for AI特定规则；apps/frontend/user-mobile/AGENTS.md for 用户移动端规范）。

## 测试说明
- 运行测试：后端 `mvn test`；前端 `pnpm test`；AI脚本 `pytest`。
- 监视模式：前端 `pnpm test --watch`。
- 覆盖率：目标80%以上；聚焦关键路径如唯一ID验证、WebSocket推送、AI预测（准确率≥85%）。
- 框架：JUnit + Mockito for Java；Jest + React Testing Library for UI；Pytest for Python；Postman for API。
- 最佳实践：模拟外部服务（如地图API、WebSocket mock）；测试边缘案例（如高并发订单、无效唯一ID、RAG查询失败）；包括溯源断言和AI集成测试（如Embedding相似度阈值）。
- 性能测试：JMeter模拟1000并发（订单处理≥500/分钟）；Locust for WebSocket负载。
- AI测试：使用样本数据集验证LSTM/RF准确率；RAG测试检索召回率。

## PR指南
- 分支命名：`feature/<issue-id>-description` （如feature/101-add-rag-integration）或 `fix/<issue-id>-bug`。
- 提交消息：常规提交（如 "feat: integrate LSTM in ai-service", "fix: resolve WebSocket disconnect issue"）。
- 合并前：运行 `mvn verify`、`pnpm lint`、`pnpm test`；确保无冲突；更新docs如果更改微服务接口。
- 审查焦点：代码质量、安全（如Embedding数据隐私）、与需求对齐（如AI作为<<extend>>）、溯源/WebSocket/AI强制执行。
- 大小：保持PR小；分解大功能（如分开PR处理Spring微服务、RAG集成）。

## 安全考虑
- 认证：Spring Security + JWT；角色访问控制（用户/商家/骑手/管理员）。
- 数据保护：HTTPS加密；唯一ID哈希存储；输入净化防XSS/SQL注入；Embedding数据匿名化。
- 依赖：Maven Dependency Check for Java；pnpm audit for 前端；pip check for Python。
- 密钥：使用Spring Config Server或.env；永不提交（如DB凭证、大模型API密钥）。
- AI安全：模型输入验证；防对抗攻击；RAG检索限制敏感数据。
- 溯源：唯一ID不可变；审计日志所有变更。
- 合规：PII处理（如地址）符合GDPR；WebSocket安全（wss://）。

## AI代理的额外提示
- 优先货物中心逻辑：在代码中始终使用唯一ID溯源（如在服务层绑定、验证）。
- 生成功能时：遵循用例关系；集成WebSocket for 实时更新；AI调用异步（Feign + Hystrix容错）。
- AI模块：轻量部署；RAG优先检索本地知识库；Embedding用于相似性匹配（如异常诊断）。
- 错误处理：AI/WebSocket添加try-catch/fallback。
- 如不确定：参考需求模式（如LSTM for 时序预测）；模拟微服务调用。
- 对于大更改：原子提交；端到端测试溯源+实时同步。
- 性能：优化≤500ms；缓存频繁查询；Spring Cloud负载均衡。
