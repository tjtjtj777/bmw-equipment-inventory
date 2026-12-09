# README

# 厂内器具盘点应用

## 配置版本

- **后端**：Java 17 + Spring Boot 3.5.16 + Maven
- **前端**：Vue 3 + Vite（单页，无 UI 库）
- **测试**：后端 JUnit 5 + MockMvc（19 个用例），前端 Vitest + Vue Test Utils（7 个用例）

## 目录结构

```
bmw-program/
├── backend/                      # Spring Boot 后端
│   ├── pom.xml
│   └── src
│       ├── main/java/com/example/stocktake/
│       │   ├── StocktakeApplication.java
│       │   ├── domain/           # InventoryItem、StocktakeOutcome、内置库存 InventoryRepository
│       │   ├── service/          # StocktakeService（校验 + 差异计算）、校验异常
│       │   └── web/              # REST 控制器、DTO、全局异常处理
│       ├── main/resources/application.properties
│       └── test/java/            # 服务单元测试 + API 集成测试
├── frontend/                     # Vue 3 前端
│   ├── src/App.vue               # 盘点页面（库存表格、录入、结果、错误提示）
│   ├── src/api.js                # 封装 GET 库存 / POST 盘点
│   ├── src/style.css
│   ├── tests/App.spec.js         # Vitest 组件测试（mock fetch）
│   └── vite.config.js            # 开发代理 /api -> 127.0.0.1:8080
└── README.md
```

## 运行环境

- JDK 17+
- Maven 3.9+
- Node.js 20.19+ / 22.12+（实测 Node 24 + npm 11；Vite 8 要求）
- 无需数据库

## 启动步骤

### 1. 启动后端（端口 8080）

```bash
cd backend
mvn spring-boot:run
```

### 2. 启动前端（端口 5173）

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 [**http://127.0.0.1:5173**](http://127.0.0.1:5173/) （或 [http://localhost:5173](http://localhost:5173/)）。
开发环境下 Vite 将 `/api` 请求代理到后端 `http://127.0.0.1:8080`，无需配置 CORS。

> 生产构建：`npm run build`，产物在 `frontend/dist`。
> 

## 测试命令

```bash
# 后端：19 个用例（服务单测 8 + API 集成测试 11）
cd backend
mvn test

# 前端：7 个用例（组件测试，mock 后端接口）
cd frontend
npm install
npm test
```

## AI 使用说明

1. **使用 AI 完成了哪些工作？**
使用 Claude Code 辅助完成了：需求分析、API 契约设计、后端（Spring Boot）与前端（Vue 3）全部源代码编写、后端与前端测试用例编写、代码问题排查（Jackson 小数截断、Windows/IPv6 代理问题）以及 README 撰写。所有生成内容均经过人工审查。
2. **如何验证 AI 生成的代码或测试？**
    - 自动化测试：后端 `mvn test`（19 个用例）与前端 `npm test`（7 个用例）全部通过；
    - 端到端实测：启动真实后端，用 HTTP 请求验证 GET 库存、合法提交（返回 −5 盘亏 / +6 盘盈 / 0 一致），以及未填写、负数、1.5、非数字等分支均返回预期的 400 与中文原因；
    - 通过 Vite dev server 代理实际调用接口，确认前端页面与代理链路可用；生产构建 `npm run build` 通过。
3. **当前实现有哪些未完成内容或已知限制？**
- 对于09的数据输入，依旧会校验通过，但是这种输入是不符合校验逻辑的，需求没有说明，ai生成校验代码导致校验逻辑遗漏。后续修复了；
- 非整数/非数字错误在 JSON 解析层返回统一提示，不细化到具体器具（缺失、负数错误仍按器具返回）；
- 浏览器端交互通过组件测试 + 手工验证覆盖，未引入 Playwright 等浏览器端 E2E 自动化测试。