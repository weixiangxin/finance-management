# CHANGELOG

## [2026-03-12] Worker 模块拆分与重构

### 拆分原因
为了提高代码的可维护性、可扩展性以及模块间的独立性，将原有的单一 `Worker` 模块拆分为三个独立的子模块：`BMworker` (业务经理)、`FDworker` (财务部门) 和 `RDworker` (风控部门)。

### 模块职责
- **BMworker (Business Manager)**: 负责合同管理、待办审核等业务相关功能。
- **FDworker (Finance Department)**: 财务相关的数据展示与分析功能。
- **RDworker (Risk Department)**: 风险评估与控制相关的功能。

### 路由变更
路由前缀已由原来的 `/worker` 变更为更具体的路径，以支持更好的权限隔离：
- `/BMworker` -> `/bm-worker`
- `/FDworker` -> `/fd-worker`
- `/RDworker` -> `/rd-worker`

所有原有的子路由（如 `BMIndex`, `BMTodo`, `personInfo` 等）在新的前缀下保持不变。

### 目录结构调整
- 原 `src/views/Worker` 目录已被删除。
- 新建子模块目录位于 `src/views/` 下：
  - `src/views/BMworker/`
  - `src/views/FDworker/`
  - `src/views/RDworker/`
- 各模块现在拥有独立的 `PersonInfo.vue` 组件，确保模块间的零交叉引用。

### 升级指南 / 迁移措施
1. **链接更新**: 请将所有指向 `/BMworker/...` 的链接更新为 `/bm-worker/...`。同样，更新 `FDworker` 和 `RDworker` 的前缀。
2. **组件引用**: 如果在其他模块中直接引用了 `Worker` 下的组件，请更新 `import` 路径为新的子模块路径。
3. **API 保持兼容**: 后端 API 路径（如 `/worker/...`）保持不变，无需修改 API 请求。
4. **测试建议**: 在迁移后，建议重点测试登录后的重定向逻辑以及各模块内的路由跳转。

---
*注：由于项目中暂未配置单元测试框架，建议手动验证各模块功能。*
