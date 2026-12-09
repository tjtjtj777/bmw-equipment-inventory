# README

# 厂内器具盘点应用

## 配置版本

- **后端**：Java 17 + Spring Boot 3.5.16 + Spring Data JPA + Maven
- **前端**：Vue 3 + Vite（单页，无 UI 库）
- **数据库**：MySQL 8.0（表结构与默认数据由应用启动时自动初始化）
- **测试**：后端 JUnit 5 + MockMvc（20 个用例，集成测试连 MySQL 测试库），前端 Vitest + Vue Test Utils（8 个用例）

## 目录结构

```
bmw-program/
├── db/
│   └── init.sql                  # 建库、建专用账号（用 root 执行一次）
├── backend/                      # Spring Boot 后端
│   ├── pom.xml
│   └── src
│       ├── main/java/com/example/stocktake/
│       │   ├── StocktakeApplication.java
│       │   ├── domain/           # StorageArea / InventoryItem 实体、JPA 仓库、StocktakeOutcome
│       │   ├── service/          # InventoryService（库存查询）、StocktakeService（校验 + 差异计算）
│       │   └── web/              # REST 控制器、DTO、全局异常处理
│       ├── main/resources/
│       │   ├── application.properties
│       │   ├── schema.sql        # 建表脚本（启动自动执行）
│       │   └── data.sql          # 默认数据（启动自动执行，幂等）
│       └── test/java/            # 服务单元测试 + API 集成测试（test profile 连 stocktake_test）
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
- MySQL 8.0+（本机已启动；测试也需要 MySQL）

## 启动步骤

### 0. 初始化数据库（首次执行一次）

需要本机 MySQL 8.0+ 已启动。用 root 执行建库/建账号脚本：

```bash
mysql -u root -p --default-character-set=utf8mb4 < db/init.sql
```

脚本创建 `stocktake`（应用库）、`stocktake_test`（测试库）两个 utf8mb4 数据库，以及专用账号 `stocktake / stocktake123`。表结构和默认数据无需手动处理，由应用启动时自动初始化。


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

## 数据库设计

两张表，外键关联：

| 表 | 字段 | 说明 |
| --- | --- | --- |
| `storage_area` | `id`（主键，自增）、`area_name`（唯一） | 库区 |
| `inventory_item` | `id`（主键，自增）、`area_id`（外键 → `storage_area.id`）、`item_code`（唯一）、`item_name`、`system_quantity` | 器具库存 |

- 建表：`backend/src/main/resources/schema.sql`（`CREATE TABLE IF NOT EXISTS`，启动时执行）
- 默认数据：`backend/src/main/resources/data.sql`（`INSERT IGNORE`，幂等，不覆盖已有数据）

内置默认数据（库区「器具暂存区」）：

| item_code | item_name | system_quantity |
| --- | --- | --- |
| BIN-001 | 小型周转箱 | 100 |
| BIN-002 | 标准托盘 | 40 |
| BIN-003 | 可折叠容器 | 0 |

后端通过 Spring Data JPA（`InventoryItemRepository`，`JOIN FETCH` 查询）读取上述数据，库存接口与盘点校验均以数据库中的数据为准。

## 测试命令

```bash
# 后端：20 个用例（服务单测 8 + API 集成测试 12）
# 集成测试使用 test profile，连接 stocktake_test 库（需本机 MySQL 已启动，表与种子数据自动初始化）
cd backend
mvn test

# 前端：8 个用例（组件测试，mock 后端接口）
cd frontend
npm install
npm test
```

## AI 使用说明

1. **使用 AI 完成了哪些工作？**
- 使用 Claude Code 辅助完成了：需求分析、API 契约设计、后端（Spring Boot）与前端（Vue 3）全部源代码编写、后端与前端测试用例编写、代码问题排查（Jackson 小数截断、Windows/IPv6 代理问题）以及 README 撰写。所有生成内容均经过人工审查。
- 数据库改造：设计 `storage_area` / `inventory_item` 表结构，编写 `db/init.sql`、`schema.sql`、`data.sql`，并将后端由内存数据改为 Spring Data JPA 数据库查询。
- 推送代码到远程仓库
2. **如何验证 AI 生成的代码或测试？**
- 自动化测试：后端 `mvn test`（20 个用例，含连接 MySQL 测试库的集成测试）与前端 `npm test`（8 个用例）全部通过；
- 数据库验证：直接修改 MySQL 中的库存数量后，接口返回随之变化，确认数据来自数据库而非硬编码；
- 端到端实测：启动真实后端，用 HTTP 请求验证 GET 库存、合法提交（返回 −5 盘亏 / +6 盘盈 / 0 一致），以及未填写、负数、1.5、非数字等分支均返回预期的 400 与中文原因；
- 通过 Vite dev server 代理实际调用接口，确认前端页面与代理链路可用；生产构建 `npm run build` 通过。
3. **当前实现有哪些未完成内容或已知限制？**
- 对于09的数据输入，依旧会校验通过，但是这种输入是不符合校验逻辑的，需求没有说明，ai生成校验代码导致校验逻辑遗漏。后续修复了；
- 非整数/非数字错误在 JSON 解析层返回统一提示，不细化到具体器具（缺失、负数错误仍按器具返回）；
- 浏览器端交互通过组件测试 + 手工验证覆盖，未引入 Playwright 等浏览器端 E2E 自动化测试。