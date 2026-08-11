# SeaTunnel Web Java 17、Spring Boot 3.5.16 与 dotenv 升级设计

## 1. 背景与目标

当前项目已经将 SeaTunnel Engine 相关版本统一到 2.3.13，但 Web 后端仍以 Java 8、Spring Boot 2.7.18、Spring Framework 5 和 Springfox 为基础。Windows 本机运行还依赖单独配置系统环境变量，不便于开发和验证。

本次升级目标如下：

- 整个 Maven Reactor 统一使用 Java 17 编译和运行。
- `seatunnel-server` 升级到 Spring Boot 3.5.16。
- 保持 SeaTunnel Engine 版本固定为 2.3.13。
- 保持现有 HTTP 接口、请求响应结构、登录鉴权逻辑和前端调用方式不变。
- 使用 Springdoc OpenAPI 2.8.17 替换 Springfox，保留 OpenAPI 文档和 Swagger UI。
- 使用 `springboot3-dotenv` 5.1.0 从 `.env` 加载本机配置，避免在 Windows 中逐项配置环境变量。
- 保证 `.env` 及其中的数据库、JWT 和本机路径信息不会被提交到 GitHub。
- 完成全 Reactor 打包、distribution 核对和 Windows 本机端到端验证。

## 2. 非目标

- 不升级 SeaTunnel Engine 到 2.3.13 之外的版本。
- 不迁移到 Spring Boot 4 或 Spring Framework 7。
- 不修改现有业务接口语义、数据库表结构或前端交互设计。
- 不对 datasource 插件做与 Java 17 编译无关的依赖升级或代码重构。
- 不引入脚本式启动流程。
- 不把真实数据库密码、JWT 密钥或本机绝对路径写入受 Git 跟踪的文件。

## 3. 总体架构

采用“整个 Reactor 升级 Java 17，Spring Boot 依赖仅在服务端隔离升级”的方案。

根 POM 负责统一 Java 17 编译基线。Spring Boot 3.5.16 的依赖管理作用域限制在 `seatunnel-server` 体系，避免 Spring Boot BOM 改写 datasource 插件中由 SeaTunnel 2.3.13 带入的 Kafka、Jackson、日志和其他连接器依赖。

服务端迁移分为五个边界清晰的部分：

1. Java 17 与 Maven 插件基线。
2. Spring Boot 3.5.16、Spring Framework 6.2 和 Spring Security 6 依赖体系。
3. Jakarta API、MyBatis-Plus、Druid 和嵌入式 Jetty 兼容迁移。
4. Springdoc OpenAPI 与 dotenv 集成。
5. distribution、许可证、单元测试和端到端验证。

## 4. 依赖设计

### 4.1 Java 与 Spring

- 根 POM 的 Java 编译目标改为 17。
- Spring Boot 固定为 3.5.16。
- Spring Framework、Spring Security、Jetty、SLF4J、Logback、Jackson 和 Jakarta API 优先由 Spring Boot 3.5.16 的依赖管理提供版本。
- 清理仅用于锁定 Spring 5、Security 5、SLF4J 1.7、Logback 1.2 或旧 Servlet API 的服务端覆盖项。
- 保留 SeaTunnel 连接器需要的日志排除规则，但不得同时引入多个 SLF4J Provider。

### 4.2 数据访问

- MyBatis-Plus 固定为 3.5.17。
- `mybatis-plus-boot-starter` 替换为 `mybatis-plus-spring-boot3-starter`。
- Java 17 下使用 MyBatis-Plus 推荐的 `mybatis-plus-jsqlparser` 模块，不再保留仅面向 Java 8 的 4.9 兼容模块。
- Druid 固定为 1.2.24，并将 `druid-spring-boot-starter` 替换为 `druid-spring-boot-3-starter`。
- MySQL 是唯一运行数据库；移除 H2 依赖和 H2 profile，禁止缺少 MySQL 配置时静默回退到 H2。

### 4.3 OpenAPI

- 移除 Springfox Swagger 2 依赖和 `Swagger2` 配置类。
- 引入 `springdoc-openapi-starter-webmvc-ui` 2.8.17。
- Swagger 2 注解迁移到 `io.swagger.v3.oas.annotations`。
- 使用 Springdoc 的 `OpenAPI` 或 `GroupedOpenApi` Bean 保留文档元信息和控制器扫描范围。
- Swagger UI 使用 `/swagger-ui.html`，OpenAPI JSON 使用 `/v3/api-docs`。
- 现有业务接口路径、HTTP 方法、参数名称和响应结构不得因文档迁移而改变。

### 4.4 dotenv

- 引入 `me.paulschwarz:springboot3-dotenv:5.1.0`。
- 移除 `application.yml` 中对 `.env` 的重复原生导入，确保 `.env` 只由 dotenv 库加载一次。
- dotenv 值加入 Spring Environment，真实操作系统环境变量优先于 `.env`。
- 开启 dotenv 的 System properties 导出能力，使现有通过 `System.getProperty(...)` 读取 `ST_WEB_BASEDIR_PATH` 的代码继续工作。
- `application.yml` 继续通过 `${DB_URL}`、`${DB_USERNAME}`、`${DB_PASSWORD}` 和 `${JWT_SECRET_KEY}` 解析必要配置，并补充 SeaTunnel 路径的显式映射。

## 5. Jakarta 迁移边界

仅替换 Spring Boot 3 服务端实际受 Jakarta EE 迁移影响的包：

- `javax.annotation` 改为 `jakarta.annotation`。
- `javax.servlet` 改为 `jakarta.servlet`。
- `javax.validation` 改为 `jakarta.validation`。

Java SE 中仍然有效的 `javax.net.ssl`、`javax.security`、`javax.sql` 等包保持不变。修改前后需要按目标符号搜索，防止机械替换扩大范围。

## 6. 配置与数据流

Windows 本机开发时，在项目根目录放置 `.env`，并从项目根目录作为工作目录启动 `SeatunnelApplication`。distribution 运行时，在 distribution 根目录放置对应 `.env`。

配置优先级和数据流如下：

```text
Windows 真实环境变量
        ↓ 优先级更高
当前工作目录中的 .env
        ↓ springboot3-dotenv
Spring Environment
        ↓ application.yml 占位符
数据库、JWT、SeaTunnel 路径配置
        ↓ 导出到 System properties
兼容现有插件路径读取代码
```

`.env` 包含以下必要参数：

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET_KEY`
- `SEATUNNEL_HOME`
- `ST_WEB_BASEDIR_PATH`

Windows 路径使用正斜杠，例如 `F:/apache-seatunnel-2.3.13`。

## 7. 隐私与 Git 安全

- 根 `.gitignore` 忽略 `.env` 和其他本机 `.env.*` 文件，但允许提交 `.env.example`。
- `.env.example` 只包含字段、注释和非敏感示例，不包含真实凭据或本机路径。
- 实际 `.env` 生成后必须通过 `git check-ignore` 验证确实被忽略。
- 提交前扫描 JDBC URL、密码赋值、JWT 密钥和本机路径，确认不存在新增敏感内容。
- 测试和日志只报告配置项是否存在，不输出值。

## 8. 错误处理

- `.env` 仅作为本机开发便利功能；部署环境可继续只使用真实环境变量。
- 必要数据库或 JWT 参数缺失时，应用应在 Spring 配置解析或数据源初始化阶段明确失败，不静默回退到 H2。
- dotenv 文件缺失时，如果真实环境变量齐全则允许启动；两者均缺失时按必要参数缺失处理。
- SeaTunnel 路径不存在、版本不是 2.3.13 或 distribution 目录不完整时，在端到端验证阶段立即失败并报告缺失项名称，不输出隐私值。
- OpenAPI 初始化失败不得改变业务控制器行为，但必须作为服务端启动验证失败处理。

## 9. 测试与验收

### 9.1 静态与依赖检查

- `java`、`javac` 和 Maven 均使用 Java 17。
- 服务端依赖树中不存在 Spring 5、Springfox、旧 Servlet API 或冲突的 SLF4J Provider。
- 源码中不存在服务端遗留的 `javax.annotation`、`javax.servlet` 和 `javax.validation` import。
- `git check-ignore .env` 成功，敏感信息扫描无新增结果。

### 9.2 自动化验证

- 运行 Java 17 编译验证。
- 运行 Jakarta、数据访问、鉴权、JWT、Engine 版本和 dotenv 配置相关单元测试。
- dotenv 测试使用临时非敏感值，只验证 Spring Environment 和 System properties 能否读取，不打印内容。
- 运行全 Maven Reactor `package`。
- 核对 distribution 中的实际依赖、`known-dependencies.txt` 和许可证文件。

### 9.3 Windows 本机验证

- 从 `.env` 加载 MySQL、JWT 和 SeaTunnel 路径配置并启动后端。
- 验证 MySQL 初始化、登录接口、Swagger UI 和 `/v3/api-docs`。
- 启动 SeaTunnel Engine 2.3.13 和前端。
- 验证登录、数据源访问、作业创建、提交、状态查询和终止流程。
- 仅停止本次验证启动的进程。

## 10. 提交与回归控制

迁移拆分为可独立审查的提交：

1. Java 17 与服务端依赖管理。
2. Jakarta 和数据访问兼容迁移。
3. Springdoc OpenAPI 替换。
4. dotenv、本机配置模板和隐私保护。
5. distribution、许可证和文档同步。
6. 编译或运行验证发现的最小修复。

所有提交保留在当前整体升级分支，不创建备份分支，不隔离已有项目更新。每个阶段修改后检查 `git diff`，清理 import 重排、格式化、空行、缩进和重复方法等无业务意义的差异。
