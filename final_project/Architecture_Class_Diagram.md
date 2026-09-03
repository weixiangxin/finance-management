# 系统类图 (IDE 风格)

根据图一的样式对图二进行了重新设计，采用了更加清晰、专业的 IDE 类图风格（类似于 IntelliJ IDEA）。

## 改进点：
- **风格对齐**：参考图一，去除了繁琐的边框颜色，改用简洁的矩形框和标准的 UML 符号。
- **关系清晰**：使用了组合（实线+实心菱形）表示成员变量引用，虚线表示依赖和调用关系。
- **文字易读**：移除了类的所有属性和方法，仅保留类名和关系。这使得类图变成了高层级的“组件/类关系图”，文字极大程度地简化，确保在任何分辨率下都非常清晰。
- **层次分明**：将配置类、拦截器、控制器、服务层和实体类按逻辑层次排列。

```mermaid
classDiagram
    direction TB

    %% 定义样式
    class WebConfig {
        <<Configuration>>
    }

    class JWTInterceptor {
        <<Interceptor>>
    }

    class WebController {
    }

    class AdminService {
    }

    class UserService {
    }

    class Account {
        <<Entity/DTO>>
    }

    class User {
        <<Entity>>
    }

    class Worker {
        <<Entity>>
    }

    class Result {
        <<Common>>
    }

    class TokenUtils {
        <<Utility>>
    }

    class BCrypt {
        <<External Library>>
    }

    %% 关系连线
    WebConfig ..> JWTInterceptor : 注册拦截器
    
    JWTInterceptor *-- AdminService : 验证身份
    JWTInterceptor *-- UserService : 验证身份
    
    WebController *-- AdminService : 依赖
    WebController *-- UserService : 依赖
    WebController ..> Result : 返回
    
    AdminService ..> TokenUtils : 调用生成Token
    UserService ..> TokenUtils : 调用生成Token
    
    AdminService ..> BCrypt : 密码校验
    UserService ..> BCrypt : 密码校验
    
    User --|> Account : 继承
    Worker --|> Account : 继承
    
    %% 布局优化
    class AdminMapper <<Interface>>
    class UserMapper <<Interface>>
    AdminService *-- AdminMapper
    UserService *-- UserMapper

    %% 样式调整
    style WebConfig fill:#f9f9f9,stroke:#333,stroke-width:1px
    style Account fill:#f9f9f9,stroke:#333,stroke-width:1px
    style Result fill:#f9f9f9,stroke:#333,stroke-width:1px
```

## 如何查看
您可以直接在支持 Mermaid 的编辑器（如 VS Code, Obsidian 或 GitHub）中查看此文件。如果您需要导出的图片，可以复制上述代码到 [Mermaid Live Editor](https://mermaid.live/) 导出高清图片。
