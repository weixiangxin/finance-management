# 项目模块类图 (优化版)

这个版本的类图专门针对布局进行了优化，通过将内边距（Padding）设为 0，使方块极度贴合文字，同时保留了完整的代码内容。

## 优化说明：
- **极致内边距**：使用了 Mermaid 的 `classPadding: 0` 配置，消除了文字与边框之间的所有多余空白。
- **内容完整性**：恢复了所有类、方法、属性及关系连线的完整原始描述，确保信息的全面性。
- **专业风格**：保持白底黑字的 IDE 风格，确保在各种文档背景下都有良好的可读性。

```mermaid
%%{init: { 'themeVariables': { 'classPadding': 0, 'fontSize': '18px' } } }%%
classDiagram
    direction TB

    %% --- 核心控制器 ---
    class ProjectController {
        -projectService: ProjectService
        -equipmentService: EquipmentService
        -lstmRentService: LstmRentService
        -projectWebSocketHandler: ProjectWebSocketHandler
        +selectProjectPage() Result
        +update(project) Result
    }

    %% --- 服务层 ---
    class ProjectService {
        -projectMapper: ProjectMapper
        +selectProjectPage() PageInfo
        +updateById(project) void
    }

    class GnnScoringService {
        <<Credit AI Service>>
        +evaluateUserScore(userId) double
    }

    class LstmRentService {
        <<Prediction AI Service>>
        +getPredictedRent(projectId) Double
    }

    class ProjectWebSocketHandler {
        <<Real-time Communication>>
        -SESSIONS: Map
        +sendMessageToWorker(workerId, msg) void
        +sendToAllWorkers(msg) void
    }

    class EquipmentService {
        +updateEquipment(equipment) void
    }

    class UserService {
        -userMapper: UserMapper
        +updateUserScore(userId, score) void
    }

    %% --- 实体层 ---
    class Contract {
        <<Entity>>
        -contractId: Integer
        -projectId: String
        -rent: Double
        -interest: Double
        -status: String
        -time: Date
    }

    class Project {
        <<Entity>>
        -projectId: String
        -userId: String
        -workerId: String
        -equipmentId: String
        -price: Double
        -term: Integer
        -status: String
        -date: Date
    }

    class Equipment {
        <<Entity>>
        -equipmentId: Integer
        -name: String
        -flag: Integer (租赁状态)
        -condition: Integer (成色/健康度)
    }

    class User { <<Entity>> }
    class Worker { <<Entity>> }

    %% --- 关系连线 ---
    ProjectController ..> ProjectService : 业务调度
    ProjectController ..> GnnScoringService : 审核阶段信用评估
    ProjectController ..> LstmRentService : 获取租金预测
    ProjectController ..> ProjectWebSocketHandler : 推送状态变更通知
    ProjectController ..> EquipmentService : 设备状态更新

    GnnScoringService ..> UserService : 更新用户信用分
    GnnScoringService ..> User : 评分对象

    Contract "1" -- "1" Project : 对应项目
    Project "1" -- "1" User : 申请人
    Project "1" -- "1" Worker : 审核人
    Project "1" -- "1" Equipment : 租赁设备

    EquipmentService ..> Equipment : 更新
    UserService ..> User : 更新
    LstmRentService ..> Project : 预测输入
    ProjectWebSocketHandler ..> Worker : 推送

    %% --- 样式统一定义 ---
    style ProjectController fill:#fff,stroke:#333,stroke-width:1px
    style ProjectService fill:#fff,stroke:#333,stroke-width:1px
    style GnnScoringService fill:#fff,stroke:#333,stroke-width:1px
    style LstmRentService fill:#fff,stroke:#333,stroke-width:1px
    style ProjectWebSocketHandler fill:#fff,stroke:#333,stroke-width:1px
    style EquipmentService fill:#fff,stroke:#333,stroke-width:1px
    style UserService fill:#fff,stroke:#333,stroke-width:1px
    style Contract fill:#fff,stroke:#333,stroke-width:1px
    style Project fill:#fff,stroke:#333,stroke-width:1px
    style Equipment fill:#fff,stroke:#333,stroke-width:1px
    style User fill:#fff,stroke:#333,stroke-width:1px
    style Worker fill:#fff,stroke:#333,stroke-width:1px
```

## 租赁模块类图

```mermaid
%%{init: { 'themeVariables': { 'classPadding': 0, 'fontSize': '18px' } } }%%
classDiagram
    direction TB

    class UserController {
        -userService: UserService
        -equipmentService: EquipmentService
        -projectService: ProjectService
        -projectWebSocketHandler: ProjectWebSocketHandler
        +selectEquipmentPage(pageNum, pageSize, equipment) Result
        +addProject(project) Result
        +selectProjectPage(pageNum, pageSize, project) Result
        +reduceDefaultsScore(params) Result
        +increaseDefaultsScore(params) Result
        +getStatistics(userId) Result
    }

    class ProjectController {
        -projectService: ProjectService
        -equipmentService: EquipmentService
        -lstmRentService: LstmRentService
        -projectMapper: ProjectMapper
        -contractMapper: ContractMapper
        -projectWebSocketHandler: ProjectWebSocketHandler
        +selectProjectPage(pageNum, pageSize, project) Result
        +approve(project) Result
        +reject(project) Result
        +update(project) Result
    }

    class ContractController {
        -contractService: ContractService
        -projectWebSocketHandler: ProjectWebSocketHandler
        +selectPage(pageNum, pageSize, contract) Result
        +update(contract) Result
        +delete(contractId) Result
    }

    class GnnScoringController {
        -gnnScoringService: GnnScoringService
        -userService: UserService
        +evaluate(userId) Result
    }

    class LstmRentController {
        -lstmRentService: LstmRentService
        +predictRent(params) Result
    }

    class UserService {
        -userMapper: UserMapper
        -projectMapper: ProjectMapper
        -scoreLogMapper: ScoreLogMapper
        +addProject(project) void
        +updateUserScore(userId, score) void
        +reduceDefaultsScore(userId, amount, reason) void
        +increaseDefaultsScore(userId, amount, reason) void
        +updateContract(contract) void
    }

    class ProjectService {
        -projectMapper: ProjectMapper
        +selectProjectPage(pageNum, pageSize, project) PageInfo
        +updateById(project) void
    }

    class ContractService {
        -contractMapper: ContractMapper
        -projectMapper: ProjectMapper
        -equipmentService: EquipmentService
        +selectPage(pageNum, pageSize, contract) PageInfo
        +update(contract) void
        +delete(contractId) void
    }

    class EquipmentService {
        -equipmentMapper: EquipmentMapper
        +selectEquipmentPage(pageNum, pageSize, equipment) PageInfo
        +selectByEquipmentId(id) Equipment
        +updateEquipment(equipment) void
    }

    class GnnScoringService {
        -userMapper: UserMapper
        +evaluateUserScore(userId) double
    }

    class LstmRentService {
        -projectMapper: ProjectMapper
        -equipmentService: EquipmentService
        +getPredictedRent(projectId) Double
    }

    class ProjectWebSocketHandler {
        -SESSIONS: Map
        +sendMessageToWorker(workerId, message) void
        +sendToAllWorkers(message) void
    }

    class ProjectMapper {
        <<Mapper>>
        +selectProjects(project) List
        +updateById(project) void
        +selectHistoryByType(type) List
    }

    class ContractMapper {
        <<Mapper>>
        +insert(contract) void
        +selectAll(contract) List
        +update(contract) void
        +deleteById(contractId) void
    }

    class EquipmentMapper {
        <<Mapper>>
        +selectEquipments(equipment) List
        +selectByEquipmentId(equipmentId) Equipment
        +updateByEquipmentId(equipment) void
    }

    class UserMapper {
        <<Mapper>>
        +selectByUserId(userId) User
        +insertProject(project) void
        +updateUserScore(userId, score) void
        +reduceDefaultsScore(userId, amount) void
        +increaseDefaultsScore(userId, amount) void
        +updateContract(contract) void
    }

    class ScoreLogMapper {
        <<Mapper>>
        +insert(log) void
        +selectAll() List
    }

    class Account {
        <<Entity>>
        -id: String; -name: String; -password: String; -department: String; -phone: String
        -type: String; -level: String; -money: Double; -attach: String; -score: Double
        -defaultsNum: Integer; -defaultsLevel: String; -role: String; -avatar: String; -token: String
    }

    class User {
        <<Entity>>
        -userId: String; -status: String; -auditInfo: String; -defaultsScore: Double
    }

    class Worker {
        <<Entity>>
        -workerId: String; -status: String; -auditInfo: String
    }

    class Project {
        <<Entity>>
        -projectId: String; -equipmentId: String; -userId: String; -workerId: String
        -price: Double; -term: Integer; -date: Date; -status: String; -description: String
    }

    class Contract {
        <<Entity>>
        -contractId: Integer; -projectId: String; -userId: String; -workerId: String
        -rent: Double; -term: Integer; -interest: Double; -status: String; -paidTerm: Integer; -isDefault: Integer; -time: Date
    }

    class Equipment {
        <<Entity>>
        -equipmentId: Integer; -name: String; -type: String; -cost: Double
        -condition: Integer; -flag: Integer
    }

    class ScoreLog {
        <<Entity>>
        -id: Integer; -userId: String; -type: String; -amount: Double; -reason: String; -time: Date
    }

    UserController ..> UserService : 提交租赁申请/违约积分变更
    UserController ..> EquipmentService : 设备可用性校验
    UserController ..> ProjectWebSocketHandler : 推送待办/通知

    ProjectController ..> ProjectService : 审核/签订状态更新
    ProjectController ..> EquipmentService : 锁定/扣减设备成色
    ProjectController ..> LstmRentService : 获取月租金预测
    ProjectController ..> ContractMapper : 自动生成合同
    ProjectController ..> ProjectWebSocketHandler : 推送待办/通知
    ProjectController ..> ProjectMapper : 查询项目详情

    ContractController ..> ContractService : 合同放款/还款/结清
    ContractController ..> ProjectWebSocketHandler : 状态变更通知
    ContractService ..> EquipmentService : 结清后解锁设备

    GnnScoringController ..> GnnScoringService : 信用评分预测
    GnnScoringController ..> UserService : 更新用户信用分

    LstmRentController ..> LstmRentService : 租金预测接口

    UserService ..> UserMapper : 用户/项目/合同更新
    UserService ..> ProjectMapper : 项目关联查询
    UserService ..> ScoreLogMapper : 积分日志
    ProjectService ..> ProjectMapper : 项目持久化
    ContractService ..> ContractMapper : 合同持久化
    ContractService ..> ProjectMapper : 反查项目设备
    EquipmentService ..> EquipmentMapper : 设备持久化

    User --|> Account : 继承
    Worker --|> Account : 继承
    Project "1" -- "1" User : 申请人
    Project "1" -- "1" Worker : 业务员
    Project "1" -- "1" Equipment : 租赁设备
    Contract "1" -- "1" Project : 对应项目
    Contract "1" -- "1" User : 承租人
    Contract "1" -- "1" Worker : 经办人
    ScoreLog "0..*" -- "1" User : 归属

    style UserController fill:#fff,stroke:#333,stroke-width:1px
    style ProjectController fill:#fff,stroke:#333,stroke-width:1px
    style ContractController fill:#fff,stroke:#333,stroke-width:1px
    style GnnScoringController fill:#fff,stroke:#333,stroke-width:1px
    style LstmRentController fill:#fff,stroke:#333,stroke-width:1px
    style UserService fill:#fff,stroke:#333,stroke-width:1px
    style ProjectService fill:#fff,stroke:#333,stroke-width:1px
    style ContractService fill:#fff,stroke:#333,stroke-width:1px
    style EquipmentService fill:#fff,stroke:#333,stroke-width:1px
    style GnnScoringService fill:#fff,stroke:#333,stroke-width:1px
    style LstmRentService fill:#fff,stroke:#333,stroke-width:1px
    style ProjectWebSocketHandler fill:#fff,stroke:#333,stroke-width:1px
    style ProjectMapper fill:#fff,stroke:#333,stroke-width:1px
    style ContractMapper fill:#fff,stroke:#333,stroke-width:1px
    style EquipmentMapper fill:#fff,stroke:#333,stroke-width:1px
    style UserMapper fill:#fff,stroke:#333,stroke-width:1px
    style ScoreLogMapper fill:#fff,stroke:#333,stroke-width:1px
    style Account fill:#fff,stroke:#333,stroke-width:1px
    style User fill:#fff,stroke:#333,stroke-width:1px
    style Worker fill:#fff,stroke:#333,stroke-width:1px
    style Project fill:#fff,stroke:#333,stroke-width:1px
    style Contract fill:#fff,stroke:#333,stroke-width:1px
    style Equipment fill:#fff,stroke:#333,stroke-width:1px
    style ScoreLog fill:#fff,stroke:#333,stroke-width:1px
```

## 使用说明
1. **本地查看**：VS Code 或其他支持 Mermaid 的编辑器可直接预览。
2. **导出建议**：如需嵌入报告，建议将代码复制到 [Mermaid Live Editor](https://mermaid.live/)，在右侧设置中微调 `Node Spacing` 或 `Rank Spacing` 以获得最完美的紧凑度。
