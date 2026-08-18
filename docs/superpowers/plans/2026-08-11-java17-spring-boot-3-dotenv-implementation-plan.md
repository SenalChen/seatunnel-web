# SeaTunnel Web Java 17、Spring Boot 3.5.16 与 dotenv 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将整个 SeaTunnel Web Maven Reactor 升级到 Java 17，将服务端升级到 Spring Boot 3.5.16，并通过 Springdoc OpenAPI 和 dotenv 保留现有功能及 Windows 本机运行能力。

**Architecture:** 根 Reactor 只统一 Java 17；Spring Boot 3.5.16 BOM 限定在 `seatunnel-server`，避免覆盖 SeaTunnel 2.3.13 datasource 插件依赖。服务端按 Jakarta/数据访问、OpenAPI、dotenv 三个边界迁移，最后同步 distribution 依赖和许可证并完成 Windows 端到端验证。

**Tech Stack:** Java 17、Maven 3.8.4、Spring Boot 3.5.16、Spring Framework 6.2、Spring Security 6、Jetty 12、MyBatis-Plus 3.5.17、Druid 1.2.24、Springdoc OpenAPI 2.8.17、springboot3-dotenv 5.1.0、SeaTunnel 2.3.13、Vue 3。

## Global Constraints

- 整个 Maven Reactor 的编译和运行基线固定为 Java 17。
- Spring Boot 固定为 3.5.16，不迁移到 Spring Boot 4。
- SeaTunnel Engine 和所有 SeaTunnel Framework 依赖固定为 2.3.13。
- Spring Boot BOM 只作用于 `seatunnel-server`，不得改变 datasource 插件的依赖模型。
- MySQL 是唯一运行数据库；移除 H2 依赖和 H2 profile。
- 保持现有 HTTP 路径、方法、参数名、响应结构、鉴权逻辑和前端调用不变。
- 保留 Swagger UI 和 OpenAPI 文档，使用 Springdoc OpenAPI 2.8.17。
- `.env` 不得进入 Git；任何检查和日志不得输出真实密码、JWT 密钥或本机路径值。
- Windows 路径在 `.env` 中使用正斜杠。
- 只修改完成当前任务所需内容；禁止格式化、import 重排、空行或缩进噪音。
- Maven 验证使用项目内隔离仓库 `.m2-task2`，并使用 `-Dskip.spotless=true` 避开既有 CRLF 格式问题。

---

## 文件结构与职责

- `pom.xml`：全 Reactor Java 17 基线、项目级版本属性和非 Spring 插件依赖管理。
- `seatunnel-server/pom.xml`：仅服务端可见的 Spring Boot 3.5.16 BOM 和平台依赖覆盖。
- `seatunnel-server/seatunnel-app/pom.xml`：Boot 3 Starter、Springdoc、dotenv、MyBatis-Plus 和 Druid 运行依赖。
- `seatunnel-server/seatunnel-app/src/main/resources/application.yml`：MySQL、JWT、dotenv 和 SeaTunnel 路径映射；不再包含 H2 profile。
- `seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/config/OpenApiConfig.java`：OpenAPI 元信息配置。
- `seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/controller/**` 与 `domain/**`：Jakarta 和 OpenAPI 3 注解迁移，不改变业务行为。
- `seatunnel-server/seatunnel-app/src/test/java/org/apache/seatunnel/app/config/OpenApiConfigTest.java`：OpenAPI 元信息契约。
- `seatunnel-server/seatunnel-app/src/test/java/org/apache/seatunnel/app/config/DotenvIntegrationTest.java`：dotenv 到 Spring Environment 和 System properties 的集成契约。
- `.gitignore`：忽略所有本机 dotenv 文件，仅放行 `.env.example`。
- `.env.example`：可提交的非敏感配置模板。
- `.env`：本机填写文件，必须被 Git 忽略，不提交。
- `tools/dependencies/known-dependencies.txt`：distribution 实际 JAR 白名单。
- `seatunnel-web-dist/release-docs/LICENSE` 与 `seatunnel-web-dist/release-docs/licenses/**`：二进制分发许可证清单。
- `README.md`、`README_CN.md`、`seatunnel-web-it/README.md`：Java 17、dotenv、MySQL 和本机验证说明。

---

### Task 1: 建立 Java 17 与服务端 Spring Boot 3.5.16 依赖基线

**Files:**
- Modify: `pom.xml`
- Modify: `seatunnel-server/pom.xml`

**Interfaces:**
- Consumes: 根 Reactor 的 `${revision}` 和 `${seatunnel-framework.version}`。
- Produces: `${java.version}=17`、`${spring-boot.version}=3.5.16`，以及仅由 `seatunnel-server` 子模块继承的 Spring Boot 3.5.16 BOM。

- [ ] **Step 1: 记录 RED 基线**

运行以下只读断言，确认当前配置尚未满足目标：

```powershell
$root = [xml](Get-Content -Raw pom.xml)
$ns = New-Object System.Xml.XmlNamespaceManager($root.NameTable)
$ns.AddNamespace('m', 'http://maven.apache.org/POM/4.0.0')
if ($root.SelectSingleNode('/m:project/m:properties/m:java.version', $ns).'#text' -eq '17') { exit 1 }
if ($root.SelectSingleNode('/m:project/m:properties/m:spring-boot.version', $ns).'#text' -eq '3.5.16') { exit 1 }
```

Expected: exit 0，证明 Java 和 Boot 版本仍是旧值。

- [ ] **Step 2: 修改根 Java 与版本属性**

使用 `apply_patch` 在 `pom.xml` 中完成最小修改：

```xml
<maven.compiler.source>${java.version}</maven.compiler.source>
<maven.compiler.target>${java.version}</maven.compiler.target>
<maven.compiler.release>${java.version}</maven.compiler.release>
<java.version>17</java.version>
...
<spring-boot.version>3.5.16</spring-boot.version>
<mybatis-plus-boot-starter.version>3.5.17</mybatis-plus-boot-starter.version>
<druid-spring-boot-starter.version>1.2.24</druid-spring-boot-starter.version>
<springdoc-openapi.version>2.8.17</springdoc-openapi.version>
<spring-dotenv.version>5.1.0</spring-dotenv.version>
```

保留 `${seatunnel-framework.version}=2.3.13`。此步骤不在根 POM 导入 Spring Boot BOM，也不批量升级 datasource 插件依赖。

- [ ] **Step 3: 在服务端父 POM 导入 Boot BOM**

在 `seatunnel-server/pom.xml` 的 `<modules>` 后添加：

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-dependencies</artifactId>
            <version>${spring-boot.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

- [ ] **Step 4: 验证 effective POM 的服务端隔离性**

```powershell
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -pl seatunnel-server/seatunnel-app help:effective-pom "-Doutput=seatunnel-server/seatunnel-app/target/effective-pom.xml"
Select-String -Path 'seatunnel-server/seatunnel-app/target/effective-pom.xml' -Pattern '<version>3.5.16</version>','<version>6.2.','<version>6.5.','<version>2.0.','<version>1.5.'
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -pl seatunnel-datasource/seatunnel-datasource-plugins/datasource-kafka help:effective-pom "-Doutput=seatunnel-datasource/seatunnel-datasource-plugins/datasource-kafka/target/effective-pom.xml"
```

Expected: 服务端解析到 Boot 3.5.16、Spring 6.2、Security 6.5、SLF4J 2.0 和 Logback 1.5；datasource-kafka 不继承 `spring-boot-dependencies`。

- [ ] **Step 5: 运行 Java 17 Reactor validate**

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
javac -version
mvn -version
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -DskipUT=true -DskipIT=true validate
```

Expected: 三个版本输出均为 Java 17，Reactor validate 为 `BUILD SUCCESS`。

- [ ] **Step 6: 检查 diff 并提交**

```powershell
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web diff -- pom.xml seatunnel-server/pom.xml
git -c safe.directory=F:/Projects/seatunnel-web add -- pom.xml seatunnel-server/pom.xml
git -c safe.directory=F:/Projects/seatunnel-web commit -m "build: migrate reactor to Java 17 and Spring Boot 3"
```

---

### Task 2: 迁移 Jakarta、Boot 3 数据访问依赖并移除 H2

**Files:**
- Modify: `pom.xml`
- Modify: `seatunnel-server/seatunnel-app/pom.xml`
- Modify: `seatunnel-server/seatunnel-app/src/main/resources/application.yml`
- Modify: tracked Java files under `seatunnel-server/seatunnel-app/src/main/java/**` that import `javax.annotation`、`javax.servlet` or `javax.validation`
- Modify: `seatunnel-server/seatunnel-app/src/test/java/org/apache/seatunnel/app/WebMvcApplicationTest.java`

**Interfaces:**
- Consumes: Task 1 的 Java 17 和 Boot 3.5.16 服务端依赖管理。
- Produces: Jakarta API 服务端源码、Boot 3 MyBatis/Druid 运行依赖，以及只使用 MySQL 的应用配置。

- [ ] **Step 1: 运行 Jakarta 和旧 Starter 的 RED 检查**

```powershell
$legacyImports = git -c safe.directory=F:/Projects/seatunnel-web grep -n -E 'import javax\.(annotation|servlet|validation)' -- 'seatunnel-server/seatunnel-app/src/**/*.java'
$legacyDeps = git -c safe.directory=F:/Projects/seatunnel-web grep -n -E 'mybatis-plus-boot-starter|druid-spring-boot-starter|<artifactId>h2</artifactId>|on-profile: h2' -- 'pom.xml' 'seatunnel-server/seatunnel-app/pom.xml' 'seatunnel-server/seatunnel-app/src/main/resources/application.yml'
if (-not $legacyImports -or -not $legacyDeps) { exit 1 }
```

Expected: exit 0，并列出当前遗留项。

- [ ] **Step 2: 切换 MyBatis-Plus、Druid 和 JSqlParser**

在 dependency management 与 `seatunnel-app/pom.xml` 中使用以下 artifact：

```xml
<artifactId>mybatis-plus-spring-boot3-starter</artifactId>
<artifactId>mybatis-plus-jsqlparser</artifactId>
<artifactId>druid-spring-boot-3-starter</artifactId>
```

删除 `mybatis-plus-boot-starter`、`mybatis-plus-jsqlparser-4.9`、`druid-spring-boot-starter` 和 app 中的 H2 dependency。不得增加额外 MyBatis Starter。

- [ ] **Step 3: 精确迁移 Jakarta import**

先用 `git grep` 得到精确文件集合，再仅通过 `apply_patch` 替换：

```text
javax.annotation.Resource      -> jakarta.annotation.Resource
javax.annotation.PostConstruct -> jakarta.annotation.PostConstruct
javax.annotation.PreDestroy    -> jakarta.annotation.PreDestroy
javax.servlet.*                -> jakarta.servlet.*
javax.validation.*             -> jakarta.validation.*
```

不得修改 `javax.net.ssl`、`javax.security`、`javax.sql` 或其他 Java SE 包。保持每个文件原有 import 相对位置，不运行自动 import 优化。

- [ ] **Step 4: 更新 Boot 3 测试 import**

在 `WebMvcApplicationTest.java` 中只做以下替换：

```java
import org.springframework.boot.test.web.server.LocalServerPort;
```

- [ ] **Step 5: 移除 H2 profile**

从 `application.yml` 删除第二个 YAML document，即从 `---` 到文件末尾的 H2 profile。保留默认 MySQL 配置及其四个占位符，不新增数据库默认密码。

- [ ] **Step 6: 运行 GREEN 静态检查**

```powershell
if (git -c safe.directory=F:/Projects/seatunnel-web grep -n -E 'import javax\.(annotation|servlet|validation)' -- 'seatunnel-server/seatunnel-app/src/**/*.java') { exit 1 }
if (git -c safe.directory=F:/Projects/seatunnel-web grep -n -E 'mybatis-plus-boot-starter|mybatis-plus-jsqlparser-4.9|druid-spring-boot-starter|<artifactId>h2</artifactId>|on-profile: h2' -- 'pom.xml' 'seatunnel-server/seatunnel-app/pom.xml' 'seatunnel-server/seatunnel-app/src/main/resources/application.yml') { exit 1 }
```

Expected: exit 0，无输出。

- [ ] **Step 7: 编译服务端**

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -pl seatunnel-server/seatunnel-app -am -DskipUT=true -DskipIT=true compile
```

Expected: `BUILD SUCCESS`。若编译器指出仍有 Boot 3 包迁移错误，只修改错误直接引用的符号并重新运行同一命令，不做无关重构。

- [ ] **Step 8: 检查同名方法和 diff 后提交**

```powershell
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web diff --stat
git -c safe.directory=F:/Projects/seatunnel-web add -- pom.xml seatunnel-server/seatunnel-app/pom.xml seatunnel-server/seatunnel-app/src/main/resources/application.yml seatunnel-server/seatunnel-app/src/main/java seatunnel-server/seatunnel-app/src/test/java/org/apache/seatunnel/app/WebMvcApplicationTest.java
git -c safe.directory=F:/Projects/seatunnel-web commit -m "refactor: migrate server runtime to Jakarta APIs"
```

---

### Task 3: 使用 Springdoc OpenAPI 2.8.17 替换 Springfox

**Files:**
- Modify: `pom.xml`
- Modify: `seatunnel-server/seatunnel-app/pom.xml`
- Delete: `seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/config/Swagger2.java`
- Create: `seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/config/OpenApiConfig.java`
- Create: `seatunnel-server/seatunnel-app/src/test/java/org/apache/seatunnel/app/config/OpenApiConfigTest.java`
- Modify: tracked files under `seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/controller/**` and `domain/**` containing active Swagger 2/Springfox annotations

**Interfaces:**
- Consumes: Task 2 可编译的 Boot 3 WebMVC 服务端。
- Produces: `OpenApiConfig.seatunnelOpenApi(): OpenAPI`，Swagger UI `/swagger-ui.html` 和 OpenAPI JSON `/v3/api-docs`。

- [ ] **Step 1: 写 OpenAPI 配置 RED 测试**

创建 `OpenApiConfigTest.java`：

```java
package org.apache.seatunnel.app.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class OpenApiConfigTest {

    @Test
    public void testSeatunnelOpenApiMetadata() {
        OpenAPI openAPI = new OpenApiConfig().seatunnelOpenApi();

        assertEquals("seatunnel api docs", openAPI.getInfo().getTitle());
        assertEquals("1.0.0", openAPI.getInfo().getVersion());
        assertEquals("API description of Seatunnel", openAPI.getInfo().getDescription());
        assertEquals("https://seatunnel.apache.org/", openAPI.getInfo().getTermsOfService());
    }
}
```

- [ ] **Step 2: 运行测试确认 RED**

```powershell
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -pl seatunnel-server/seatunnel-app -am -DskipIT=true -Dsurefire.failIfNoSpecifiedTests=false "-Dtest=OpenApiConfigTest" test
```

Expected: FAIL，`OpenApiConfig` 或 OpenAPI 3 类型尚不存在。

- [ ] **Step 3: 替换依赖并创建配置类**

删除 Springfox 和 Swagger 1.x dependency management/dependencies，引入：

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>${springdoc-openapi.version}</version>
</dependency>
```

删除 `Swagger2.java`，创建 `OpenApiConfig.java`：

```java
package org.apache.seatunnel.app.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI seatunnelOpenApi() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title("seatunnel api docs")
                                .version("1.0.0")
                                .description("API description of Seatunnel")
                                .termsOfService("https://seatunnel.apache.org/"));
    }
}
```

- [ ] **Step 4: 迁移 Swagger 注解**

按以下确定映射逐文件修改，不改变方法签名或字段：

```text
@ApiOperation(value = X)                -> @Operation(summary = X)
@ApiOperation(value = X, notes = Y)     -> @Operation(summary = X, description = Y)
@ApiModel(value = X)                    -> @Schema(name = X)
@ApiModel(value = X, description = Y)   -> @Schema(name = X, description = Y)
@ApiModelProperty(value = X)            -> @Schema(description = X)
@ApiParam(value = X)                    -> @Parameter(description = X)
@ApiIgnore                              -> @Hidden
@ApiImplicitParams({...})               -> @Parameters({...})
@ApiImplicitParam(name=N,value=V)       -> @Parameter(name=N,description=V)
@ApiModelProperty(required = true)       -> @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
@ApiModelProperty(hidden = true)         -> @Schema(hidden = true)
@ApiModelProperty(example = X)           -> @Schema(example = X)
@ApiParam(required = true)               -> @Parameter(required = true)
@ApiImplicitParam(required = true)       -> @Parameter(required = true)
dataType = "String"                    -> implementation = String.class
dataType = "Integer"                   -> implementation = Integer.class
dataType = "Byte"                      -> implementation = Byte.class
dataType = "Map"                       -> implementation = Map.class
dataType = "List"                      -> implementation = List.class
```

使用 `io.swagger.v3.oas.annotations.Operation`、`Parameter`、`Parameters`、`Hidden` 和 `io.swagger.v3.oas.annotations.media.Schema`。删除旧注解不支持且不影响接口行为的 `position`、`httpMethod` 属性。

- [ ] **Step 5: 运行 OpenAPI GREEN 测试和静态检查**

```powershell
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -pl seatunnel-server/seatunnel-app -am -DskipIT=true -Dsurefire.failIfNoSpecifiedTests=false "-Dtest=OpenApiConfigTest" test
if (git -c safe.directory=F:/Projects/seatunnel-web grep -n -E 'springfox|io\.swagger\.annotations|@Api(Operation|Model|ModelProperty|Param|Implicit)' -- 'pom.xml' 'seatunnel-server/seatunnel-app/pom.xml' 'seatunnel-server/seatunnel-app/src/**/*.java') { exit 1 }
```

Expected: 1 test PASS，静态检查无输出。

- [ ] **Step 6: 编译完整服务端并提交**

```powershell
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -pl seatunnel-server/seatunnel-app -am -DskipUT=true -DskipIT=true compile
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web add -- pom.xml seatunnel-server/seatunnel-app/pom.xml seatunnel-server/seatunnel-app/src/main/java seatunnel-server/seatunnel-app/src/test/java/org/apache/seatunnel/app/config/OpenApiConfigTest.java
git -c safe.directory=F:/Projects/seatunnel-web commit -m "feat: migrate API documentation to Springdoc"
```

---

### Task 4: 集成 springboot3-dotenv 并保护本机隐私配置

**Files:**
- Modify: `seatunnel-server/seatunnel-app/pom.xml`
- Modify: `seatunnel-server/seatunnel-app/src/main/resources/application.yml`
- Create: `seatunnel-server/seatunnel-app/src/test/java/org/apache/seatunnel/app/config/DotenvIntegrationTest.java`
- Create: `.gitignore`
- Create: `.env.example`
- Create locally but do not stage: `.env`

**Interfaces:**
- Consumes: Task 1 的 `${spring-dotenv.version}=5.1.0` 和 Task 2 的 MySQL-only YAML。
- Produces: `.env` → Spring Environment → System properties 配置通道，变量名为 `DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET_KEY`、`SEATUNNEL_HOME`、`ST_WEB_BASEDIR_PATH`。

- [ ] **Step 1: 写 dotenv RED 集成测试**

创建 `DotenvIntegrationTest.java`，使用临时目录和非敏感值：

```java
package org.apache.seatunnel.app.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DotenvIntegrationTest {

    private static final String TEST_KEY = "SEATUNNEL_DOTENV_TEST_VALUE";

    @TempDir Path dotenvDirectory;

    @Test
    public void testLoadsDotenvIntoSpringEnvironmentAndSystemProperties() throws Exception {
        Files.writeString(dotenvDirectory.resolve(".env"), TEST_KEY + "=local-test-value\n");
        String previousDirectory = System.getProperty("springdotenv.directory");
        String previousExport = System.getProperty("springdotenv.exportToSystemProperties");
        String previousValue = System.getProperty(TEST_KEY);
        System.setProperty("springdotenv.directory", dotenvDirectory.toString());
        System.setProperty("springdotenv.exportToSystemProperties", "true");

        try (ConfigurableApplicationContext context =
                new SpringApplicationBuilder(TestApplication.class)
                        .web(WebApplicationType.NONE)
                        .run()) {
            assertEquals("local-test-value", context.getEnvironment().getProperty(TEST_KEY));
            assertEquals("local-test-value", System.getProperty(TEST_KEY));
        } finally {
            restore("springdotenv.directory", previousDirectory);
            restore("springdotenv.exportToSystemProperties", previousExport);
            restore(TEST_KEY, previousValue);
        }
    }

    private static void restore(String key, String value) {
        if (value == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, value);
        }
    }

    @SpringBootConfiguration
    static class TestApplication {}
}
```

- [ ] **Step 2: 运行测试确认 RED**

```powershell
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -pl seatunnel-server/seatunnel-app -am -DskipIT=true -Dsurefire.failIfNoSpecifiedTests=false "-Dtest=DotenvIntegrationTest" test
```

Expected: FAIL，dotenv Boot 3 集成尚未在 classpath。

- [ ] **Step 3: 引入 Boot 3 dotenv dependency**

在 `seatunnel-app/pom.xml` 添加：

```xml
<dependency>
    <groupId>me.paulschwarz</groupId>
    <artifactId>springboot3-dotenv</artifactId>
    <version>${spring-dotenv.version}</version>
    <optional>true</optional>
</dependency>
```

- [ ] **Step 4: 更新 application.yml**

删除现有：

```yaml
spring:
  config:
    import: optional:classpath:.env[.properties],optional:file:.env[.properties]
```

在顶层增加：

```yaml
springdotenv:
  export-to-system-properties: true
```

在 `seatunnel-web` 下增加显式路径映射：

```yaml
  engine:
    home: ${SEATUNNEL_HOME}
  base-directory: ${ST_WEB_BASEDIR_PATH}
```

- [ ] **Step 5: 创建 Git 安全规则与模板**

创建 `.gitignore`：

```gitignore
.env
.env.*
!.env.example
```

创建 `.env.example` 和本机 `.env`，内容均只保留字段与安全注释；`.env` 由用户填写，不提交：

```dotenv
# Windows paths should use forward slashes, for example F:/path/to/directory.
DB_URL=
DB_USERNAME=
DB_PASSWORD=
JWT_SECRET_KEY=
SEATUNNEL_HOME=
ST_WEB_BASEDIR_PATH=
```

- [ ] **Step 6: 运行 dotenv GREEN 测试和隐私检查**

```powershell
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -pl seatunnel-server/seatunnel-app -am -DskipIT=true -Dsurefire.failIfNoSpecifiedTests=false "-Dtest=DotenvIntegrationTest" test
git -c safe.directory=F:/Projects/seatunnel-web check-ignore -v .env
if (git -c safe.directory=F:/Projects/seatunnel-web ls-files --error-unmatch .env 2>$null) { exit 1 }
git -c safe.directory=F:/Projects/seatunnel-web grep -n -I -E 'DB_PASSWORD=.+|JWT_SECRET_KEY=.+|jdbc:mysql://[^$]' -- ':!docs/superpowers/**'
```

Expected: dotenv test PASS；`.env` 命中 `.gitignore`；`.env` 不在 tracked files；敏感扫描没有新增真实值。

- [ ] **Step 7: 检查 diff 并提交安全文件**

```powershell
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web add -- .gitignore .env.example seatunnel-server/seatunnel-app/pom.xml seatunnel-server/seatunnel-app/src/main/resources/application.yml seatunnel-server/seatunnel-app/src/test/java/org/apache/seatunnel/app/config/DotenvIntegrationTest.java
git -c safe.directory=F:/Projects/seatunnel-web status --short
git -c safe.directory=F:/Projects/seatunnel-web commit -m "feat: load local configuration from dotenv"
```

Expected: staged/commit 列表不包含 `.env`。

---

### Task 5: 同步 distribution 依赖与许可证

**Files:**
- Modify: `tools/dependencies/known-dependencies.txt`
- Modify: `seatunnel-web-dist/release-docs/LICENSE`
- Rename or replace: `seatunnel-web-dist/release-docs/licenses/LICENSE-Jetty-9.x.txt`
- Delete: `seatunnel-web-dist/release-docs/licenses/LICENSE-h2.txt`
- Replace: `seatunnel-web-dist/release-docs/licenses/LICENSE-swagger-core-1.5.0.txt`
- Create: `seatunnel-web-dist/release-docs/licenses/LICENSE-spring-dotenv.txt`
- Create: `seatunnel-web-dist/release-docs/licenses/LICENSE-springdoc-openapi.txt`

**Interfaces:**
- Consumes: Tasks 1–4 的最终服务端依赖图。
- Produces: 与 clean distribution 中实际 JAR 双向一致的 known-dependencies 和许可证声明。

- [ ] **Step 1: 构建 clean distribution 作为依赖事实源**

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -DskipUT=true -DskipIT=true clean package
```

Expected: 44 个 Reactor 模块全部 `SUCCESS`，生成 ZIP 和 TAR.GZ distribution。

- [ ] **Step 2: 生成实际 JAR 差异清单**

```powershell
$distRoot = Get-ChildItem 'seatunnel-web-dist\target' -Directory | Where-Object Name -Like 'apache-seatunnel-web-*' | Select-Object -First 1
$actual = Get-ChildItem $distRoot.FullName -Recurse -Filter '*.jar' | ForEach-Object Name | Sort-Object -Unique
$known = Get-Content 'tools\dependencies\known-dependencies.txt' | Where-Object { $_ -and -not $_.StartsWith('#') } | Sort-Object -Unique
Compare-Object $known $actual
```

Expected: 差异只来自本次 Java 17/Boot 3/OpenAPI/dotenv 依赖迁移。将 `$actual` 输出作为事实源，通过 `apply_patch` 更新 `known-dependencies.txt`，保留文件原有分组和说明结构。

- [ ] **Step 3: 同步许可证**

删除 H2 声明和 `LICENSE-h2.txt`。将 Jetty 9、Swagger Core 1.x 条目替换为实际打包的 Jetty 12、Swagger Core 2.x。为 `spring-dotenv`/`dotenv-java` 添加其 JAR 内 `META-INF/LICENSE*` 或官方源码仓库 LICENSE 中的原文；Springdoc 使用其 Apache License 2.0 声明。不得从非官方聚合网站复制许可证正文。

使用以下命令定位每个依赖自带许可证：

```powershell
$licenseJars = Get-ChildItem $distRoot.FullName -Recurse -Filter '*.jar' | Where-Object Name -Match 'springdoc|swagger|dotenv|jetty'
foreach ($licenseJar in $licenseJars) {
    Write-Output $licenseJar.Name
    jar tf $licenseJar.FullName | Select-String -Pattern 'META-INF/(LICENSE|NOTICE)'
}
```

根据输出逐个提取 JAR 内许可证，并与官方源码仓库 LICENSE 核对，避免输出无关文件内容。

- [ ] **Step 4: 验证双向一致和许可证引用**

```powershell
$actual = Get-ChildItem $distRoot.FullName -Recurse -Filter '*.jar' | ForEach-Object Name | Sort-Object -Unique
$known = Get-Content 'tools\dependencies\known-dependencies.txt' | Where-Object { $_ -and -not $_.StartsWith('#') } | Sort-Object -Unique
if (Compare-Object $known $actual) { Compare-Object $known $actual; exit 1 }
if (Select-String -Path 'tools\dependencies\known-dependencies.txt','seatunnel-web-dist\release-docs\LICENSE' -Pattern 'spring-boot-2\.7|spring-[a-z-]+-5\.3|springfox|swagger-annotations-1\.|jetty-[a-z-]+-9\.4|h2-' -Quiet) { exit 1 }
```

Expected: known/actual 无差异，旧平台依赖无匹配。

- [ ] **Step 5: 检查 diff 并提交**

```powershell
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web add -- tools/dependencies/known-dependencies.txt seatunnel-web-dist/release-docs/LICENSE seatunnel-web-dist/release-docs/licenses
git -c safe.directory=F:/Projects/seatunnel-web commit -m "build: align distribution with Spring Boot 3"
```

---

### Task 6: 更新 Java 17、dotenv 和 MySQL 运行文档

**Files:**
- Modify: `README.md`
- Modify: `README_CN.md`
- Modify: `seatunnel-web-it/README.md`

**Interfaces:**
- Consumes: Tasks 1–5 已验证的版本、路径和启动方式。
- Produces: Windows 本机从项目根目录读取 `.env`、使用 Java 17 和 SeaTunnel 2.3.13 的可执行说明。

- [ ] **Step 1: 运行文档 RED 搜索**

```powershell
git -c safe.directory=F:/Projects/seatunnel-web grep -n -E 'Java 8|Java 11|springfox|Swagger 2|application\.yml.*password|-DSEATUNNEL_HOME|ST_WEB_BASEDIR_PATH=.*mvn' -- README.md README_CN.md seatunnel-web-it/README.md
```

Expected: 列出仍要求系统变量或直接编辑 YAML 的旧说明。

- [ ] **Step 2: 最小更新英文和中文 README**

只修改安装与启动相关段落：

- 明确 JDK 17 和 Maven 3.6.3+。
- 说明从 `.env.example` 创建根 `.env`，填写六个字段。
- 说明 Windows 路径使用正斜杠。
- 删除直接把密码写入 `application.yml` 的建议。
- 删除要求 IDE 增加 `-DSEATUNNEL_HOME` 和单独配置 `ST_WEB_BASEDIR_PATH` 的说明。
- 保持从项目根目录运行 `SeatunnelApplication`，确保 dotenv 使用根 `.env`。
- 保持 SeaTunnel Engine 示例版本为 2.3.13。
- 说明 Swagger UI 为 `http://localhost:8801/swagger-ui.html`。

- [ ] **Step 3: 更新 IT README**

将 Java 基线改为 17，并说明 IT Maven 参数仍通过 system properties 传递给测试进程；本机应用启动配置来自 `.env`，两者用途不同。不得把 `.env` 的真实值复制到命令示例。

- [ ] **Step 4: 文档静态检查并提交**

```powershell
if (git -c safe.directory=F:/Projects/seatunnel-web grep -n -E 'apache-seatunnel-2\.3\.(11|12)|springfox|Swagger 2' -- README.md README_CN.md seatunnel-web-it/README.md) { exit 1 }
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web add -- README.md README_CN.md seatunnel-web-it/README.md
git -c safe.directory=F:/Projects/seatunnel-web commit -m "docs: document Java 17 and dotenv setup"
```

---

### Task 7: 完整回归与 Windows 本机端到端验证

**Files:**
- Modify only if a command provides direct failure evidence: the smallest source/config file that owns the failing behavior
- Do not stage: `.env`

**Interfaces:**
- Consumes: Tasks 1–6 的所有提交和用户填写的六个 `.env` 参数。
- Produces: Java 17、Boot 3.5.16、MySQL、Swagger UI、前端和 SeaTunnel Engine 2.3.13 的完整运行证据。

- [ ] **Step 1: 验证工具链和版本常量**

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
java -version
javac -version
mvn -version
git -c safe.directory=F:/Projects/seatunnel-web grep -n -E '<java.version>17</java.version>|<spring-boot.version>3\.5\.16</spring-boot.version>|<seatunnel-framework.version>2\.3\.13</seatunnel-framework.version>' -- pom.xml
```

Expected: 所有工具为 Java 17，三个版本常量各出现一次。

- [ ] **Step 2: 运行服务端定向测试**

```powershell
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -pl seatunnel-server/seatunnel-app -am -DskipIT=true -Dsurefire.failIfNoSpecifiedTests=false "-Dtest=EngineServiceImplTest,JobUtilsTests,OpenApiConfigTest,DotenvIntegrationTest" test
```

Expected: 所列测试全部 PASS，无 Spring 上下文或 SLF4J Provider 错误。

- [ ] **Step 3: 运行 datasource 与全 Reactor 打包**

```powershell
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -pl seatunnel-datasource/seatunnel-datasource-plugins/datasource-all -am -DskipUT=true -DskipIT=true package
mvn "-Dmaven.repo.local=.m2-task2" -Dskip.spotless=true -DskipUT=true -DskipIT=true clean package
```

Expected: datasource reactor 和完整 Reactor 均 `BUILD SUCCESS`。

- [ ] **Step 4: 运行前端生产构建**

```powershell
Set-Location seatunnel-ui
npm run build:prod-check
Set-Location ..
```

Expected: vue-tsc 0 errors，Vite production build 成功；已有 CSS/chunk warning 可记录但不扩展本次范围。

- [ ] **Step 5: 检查 `.env` 参数是否已填写但不输出值**

```powershell
$required = 'DB_URL','DB_USERNAME','DB_PASSWORD','JWT_SECRET_KEY','SEATUNNEL_HOME','ST_WEB_BASEDIR_PATH'
$keys = Get-Content .env | Where-Object { $_ -match '^[A-Z0-9_]+=' } | ForEach-Object { ($_ -split '=',2)[0] }
$missing = $required | Where-Object { $_ -notin $keys }
$empty = Get-Content .env | Where-Object { $_ -match '^([A-Z0-9_]+)=$' } | ForEach-Object { ($_ -split '=',2)[0] }
if ($missing -or $empty) { Write-Output ('Missing or empty keys: ' + (($missing + $empty | Sort-Object -Unique) -join ', ')); exit 1 }
```

Expected: exit 0；命令只显示缺失字段名，不显示任何值。若仍为空，暂停端到端部分并请用户填写 `.env`。

- [ ] **Step 6: 启动并验证后端 OpenAPI 与登录链路**

从项目根目录使用 Java 17 启动 `SeatunnelApplication`，不得通过脚本导入 `.env`。验证：

```powershell
Get-NetTCPConnection -State Listen -LocalPort 8801
Invoke-WebRequest -UseBasicParsing 'http://127.0.0.1:8801/v3/api-docs' | Select-Object StatusCode
Invoke-WebRequest -UseBasicParsing 'http://127.0.0.1:8801/swagger-ui.html' | Select-Object StatusCode
```

Expected: 8801 监听，两个请求均为 200；启动日志确认 MySQL 数据源初始化，但报告中不复制连接串、用户名或密码。

- [ ] **Step 7: 启动 SeaTunnel 2.3.13 和前端并执行浏览器验证**

使用 `.env` 指向的 SeaTunnel 安装目录启动 Engine，验证 Engine 端口 5801；在 `seatunnel-ui` 运行 `npm run dev`，验证 5173。使用 in-app Browser 完成：

1. 打开登录页并成功登录。
2. 打开数据源列表并读取至少一个数据源页面。
3. 创建最小 Console/FakeSource 作业。
4. 提交作业并观察状态进入运行或完成。
5. 查询指标/日志；若作业仍运行则执行终止并确认终态。
6. 打开 Swagger UI，确认 OpenAPI 页面可交互。

不得在截图、日志或最终报告中展示 `.env` 值。

- [ ] **Step 8: 最终 diff、秘密和无意义修改审计**

```powershell
git -c safe.directory=F:/Projects/seatunnel-web status --short
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web diff --stat HEAD~7..HEAD
git -c safe.directory=F:/Projects/seatunnel-web check-ignore -v .env
git -c safe.directory=F:/Projects/seatunnel-web grep -n -I -E 'DB_PASSWORD=.+|JWT_SECRET_KEY=.+|jdbc:mysql://[^$]' -- ':!docs/superpowers/**'
```

逐文件检查：无纯格式化、import 排序、空行、缩进、重复方法或与迁移无关的改动。若验证失败，停止 Task 7，回到产生该文件的 Task 1–6，按对应任务的测试和提交边界修复并重新审查；Task 7 本身不创建兜底修复提交。
