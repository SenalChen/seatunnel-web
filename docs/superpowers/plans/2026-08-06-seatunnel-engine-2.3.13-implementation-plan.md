# SeaTunnel Engine 2.3.13 兼容升级实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**目标：** 将 `seatunnel-web` 的构建期、运行期、部署元数据和操作文档统一到 SeaTunnel Engine 2.3.13，并让 `seatunnel-datasource-plugins` 下所有现存 Maven 模块完整进入父 reactor。

**架构：** Maven 依赖版本继续由根 POM 的 `seatunnel-framework.version` 统一管理；运行时展示和新建任务使用 `Constants.SEATUNNEL_ENGINE_VERSION`，避免 Java 代码重复硬编码。Datasource 子模块继续继承现有三层父子关系，只修正父版本属性并补齐聚合模块，不调整业务实现和依赖顺序。

**技术栈：** Java 8 目标字节码、Maven 3.8.4、Spring Boot 2.7.18、SeaTunnel Engine/API/Client 2.3.13、JUnit 5、Windows PowerShell。

## 全局约束

- 升级后只支持 SeaTunnel Engine `2.3.13`，不保留 `2.3.11` 兼容层。
- 不升级 Java、Spring Boot、前端依赖、认证体系或数据库结构。
- MySQL 由用户配置；不得创建、读取、提交或输出真实数据库密码。
- 所有 datasource 子 POM 的父版本必须使用 `${revision}`，不得使用 CBAS 的 `${st_revision}`。
- 13 个已确认的 datasource 模块必须加入 `seatunnel-datasource-plugins` reactor，且每个模块只出现一次。
- 保留当前工作区中的用户修改；只修改本计划明确列出的行，不做格式化、import 重排或空行清理。
- 当前相关 POM 已包含用户修改，实施阶段默认不提交业务改动；如用户要求提交，必须按 hunk 精确暂存并先核对 `git diff --cached --name-only`。
- `seatunnel-mpack/src/main/resources/extensions/SEATUNNEL/2.3.8` 是 BIGTOP/Ambari extension 定义，不声明 SeaTunnel 服务版本，保持不变。

---

## 文件结构与职责

- `pom.xml`：唯一的 SeaTunnel Maven 依赖版本入口。
- `seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/common/Constants.java`：唯一的运行时 Engine 版本常量。
- `EngineServiceImpl.java`：对外返回支持的 Engine 及版本。
- `JobDefinitionServiceImpl.java`：为新建任务版本记录 Engine 版本。
- `seatunnel-datasource/seatunnel-datasource-plugins/pom.xml`：聚合全部 datasource 插件模块。
- `seatunnel-datasource/seatunnel-datasource-plugins/*/pom.xml`：统一继承 `${revision}` 对应的 datasource 父 POM。
- `seatunnel-mpack/src/main/resources/addon-services/SEATUNNEL/2.3.13/`：SeaTunnel 2.3.13 Ambari addon service 定义。
- `tools/dependencies/known-dependencies.txt` 与 `seatunnel-web-dist/release-docs/LICENSE`：发行包实际依赖及许可证记录。
- README 与 IT README：2.3.13 安装、运行和测试操作说明。

---

### Task 1：建立运行时 Engine 版本单一来源

**文件：**

- 修改：`pom.xml:77`
- 修改：`seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/common/Constants.java:32-40`
- 修改：`seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/service/impl/EngineServiceImpl.java:19-40`
- 修改：`seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/service/impl/JobDefinitionServiceImpl.java:17-100`
- 新建测试：`seatunnel-server/seatunnel-app/src/test/java/org/apache/seatunnel/app/service/impl/EngineServiceImplTest.java`

**接口：**

- 产生：`Constants.SEATUNNEL_ENGINE_VERSION`，类型为 `public static final String`，值为 `"2.3.13"`。
- 消费：`EngineServiceImpl` 和 `JobDefinitionServiceImpl`。

- [ ] **步骤 1：记录改动前版本基线**

运行：

```powershell
rg -n 'seatunnel-framework.version|2\.3\.11|2\.3\.13' pom.xml `
  seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/common/Constants.java `
  seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/service/impl/EngineServiceImpl.java `
  seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/service/impl/JobDefinitionServiceImpl.java
```

预期：根 POM、`EngineServiceImpl` 和 `JobDefinitionServiceImpl` 仍报告 `2.3.11`，常量尚不存在。

- [ ] **步骤 2：先编写失败测试**

创建 `EngineServiceImplTest.java`：

```java
/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.seatunnel.app.service.impl;

import org.apache.seatunnel.app.common.Constants;
import org.apache.seatunnel.app.common.EngineType;
import org.apache.seatunnel.app.domain.response.engine.Engine;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EngineServiceImplTest {

    @Test
    public void testListSupportEnginesUsesConfiguredSeaTunnelVersion() {
        List<Engine> engines = new EngineServiceImpl().listSupportEngines();

        assertEquals(1, engines.size());
        assertEquals(EngineType.SeaTunnel, engines.get(0).getName());
        assertEquals(Constants.SEATUNNEL_ENGINE_VERSION, engines.get(0).getVersion());
        assertEquals("2.3.13", engines.get(0).getVersion());
    }
}
```

- [ ] **步骤 3：运行测试并确认先失败**

运行：

```powershell
.\mvnw.cmd -pl seatunnel-server/seatunnel-app -am `
  -DskipIT=true `
  -Dtest=EngineServiceImplTest `
  -Dsurefire.failIfNoSpecifiedTests=false test
```

预期：FAIL，错误指出 `Constants.SEATUNNEL_ENGINE_VERSION` 尚不存在，或者返回值仍为 `2.3.11`。

- [ ] **步骤 4：实现最小版本改动**

将根 POM 属性改为：

```xml
<seatunnel-framework.version>2.3.13</seatunnel-framework.version>
```

在 `Constants` 的通用字符串常量区域加入：

```java
public static final String SEATUNNEL_ENGINE_VERSION = "2.3.13";
```

在 `EngineServiceImpl` 中增加现有常量类的 import，并使用：

```java
new Engine(EngineType.SeaTunnel, Constants.SEATUNNEL_ENGINE_VERSION)
```

在 `JobDefinitionServiceImpl` 中复用同一个常量：

```java
.engineVersion(Constants.SEATUNNEL_ENGINE_VERSION);
```

修改前先搜索相同常量，确保只存在一个定义。

- [ ] **步骤 5：运行目标测试**

运行步骤 3 的 Maven 命令。

预期：`EngineServiceImplTest` PASS，并成功解析 SeaTunnel 2.3.13 Maven 依赖。

- [ ] **步骤 6：检查依赖版本和源代码残留**

运行：

```powershell
.\mvnw.cmd -pl seatunnel-server/seatunnel-app -am `
  -DskipTests dependency:tree `
  -Dincludes=org.apache.seatunnel

rg -n '2\.3\.11' `
  seatunnel-server/seatunnel-app/src/main/java `
  pom.xml
```

预期：依赖树中的 SeaTunnel framework artifacts 为 `2.3.13`；Java 主代码和根 POM 不再出现有效的 `2.3.11`。

- [ ] **步骤 7：自检本任务 diff**

运行：

```powershell
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web diff -- `
  pom.xml `
  seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/common/Constants.java `
  seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/service/impl/EngineServiceImpl.java `
  seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/service/impl/JobDefinitionServiceImpl.java `
  seatunnel-server/seatunnel-app/src/test/java/org/apache/seatunnel/app/service/impl/EngineServiceImplTest.java
```

预期：只有版本常量、两个使用点、根依赖版本和目标测试的业务 diff。

---

### Task 2：修复 datasource 子模块父版本与 reactor 聚合

**文件：**

- 修改：`seatunnel-datasource/seatunnel-datasource-plugins/pom.xml:28-52`
- 修改以下 35 个子 POM 的 `<parent><version>`，且只修改该行：
  - `datasource-all/pom.xml`
  - `datasource-cassandra/pom.xml`
  - `datasource-console/pom.xml`
  - `datasource-elasticsearch/pom.xml`
  - `datasource-fakesource/pom.xml`
  - `datasource-hive/pom.xml`
  - `datasource-http/pom.xml`
  - `datasource-iceberg/pom.xml`
  - `datasource-jdbc-clickhouse/pom.xml`
  - `datasource-jdbc-cloudberry/pom.xml`
  - `datasource-jdbc-dameng/pom.xml`
  - `datasource-jdbc-db2/pom.xml`
  - `datasource-jdbc-doris/pom.xml`
  - `datasource-jdbc-hive/pom.xml`
  - `datasource-jdbc-kingbase/pom.xml`
  - `datasource-jdbc-mysql/pom.xml`
  - `datasource-jdbc-oceanbase/pom.xml`
  - `datasource-jdbc-oracle/pom.xml`
  - `datasource-jdbc-postgresql/pom.xml`
  - `datasource-jdbc-redshift/pom.xml`
  - `datasource-jdbc-snowflake/pom.xml`
  - `datasource-jdbc-sqlserver/pom.xml`
  - `datasource-jdbc-starrocks/pom.xml`
  - `datasource-jdbc-tidb/pom.xml`
  - `datasource-kafka/pom.xml`
  - `datasource-mongodb/pom.xml`
  - `datasource-mysql-cdc/pom.xml`
  - `datasource-plugins-api/pom.xml`
  - `datasource-rabbitmq/pom.xml`
  - `datasource-redis/pom.xml`
  - `datasource-rocketmq/pom.xml`
  - `datasource-s3/pom.xml`
  - `datasource-sftp/pom.xml`
  - `datasource-sqlserver-cdc/pom.xml`
  - `datasource-starrocks/pom.xml`

**接口：**

- 产生：完整的 Maven reactor；所有插件继承 `org.apache.seatunnel:seatunnel-datasource-plugins:${revision}`。
- 消费：`datasource-all`、服务器 datasource 依赖和发行包构建。

- [ ] **步骤 1：运行结构检查并确认当前失败**

运行：

```powershell
$plugins = 'seatunnel-datasource\seatunnel-datasource-plugins'
[xml]$parent = Get-Content -Raw -Encoding UTF8 "$plugins\pom.xml"
$declared = @($parent.project.modules.module | ForEach-Object { [string]$_ })
$dirs = @(Get-ChildItem $plugins -Directory | Where-Object { Test-Path "$($_.FullName)\pom.xml" } | ForEach-Object Name)
$missing = @($dirs | Where-Object { $declared -notcontains $_ })
$duplicates = @($declared | Group-Object | Where-Object Count -gt 1)
$badParents = @(rg -l '\$\{st_revision\}' $plugins --glob 'pom.xml')
[pscustomobject]@{
    MissingModules = $missing
    DuplicateModules = @($duplicates.Name)
    BadParentPoms = $badParents
} | ConvertTo-Json -Depth 4
if ($missing.Count -or $duplicates.Count -or $badParents.Count) { exit 1 }
```

预期：FAIL，报告 13 个缺失模块和 35 个使用 `${st_revision}` 的子 POM。

- [ ] **步骤 2：补齐父 POM modules**

在同类插件附近分别加入：

```xml
<module>datasource-cassandra</module>
<module>datasource-http</module>
<module>datasource-iceberg</module>
<module>datasource-jdbc-cloudberry</module>
<module>datasource-jdbc-dameng</module>
<module>datasource-jdbc-doris</module>
<module>datasource-jdbc-kingbase</module>
<module>datasource-jdbc-oceanbase</module>
<module>datasource-jdbc-snowflake</module>
<module>datasource-rabbitmq</module>
<module>datasource-redis</module>
<module>datasource-rocketmq</module>
<module>datasource-sftp</module>
```

不得重排已有模块，不得重复添加 `datasource-all` 已经声明的依赖。

- [ ] **步骤 3：统一子 POM 父版本**

在任务文件清单中的每个子 POM 内，将：

```xml
<version>${st_revision}</version>
```

仅替换为：

```xml
<version>${revision}</version>
```

不得修改依赖版本、scope、注释或格式。

- [ ] **步骤 4：重新运行结构检查**

运行步骤 1 的 PowerShell 检查。

预期：PASS；`MissingModules`、`DuplicateModules`、`BadParentPoms` 均为空。

- [ ] **步骤 5：验证 Maven reactor 模型**

运行：

```powershell
.\mvnw.cmd -pl seatunnel-datasource/seatunnel-datasource-plugins -am `
  -DskipTests validate
```

预期：所有 35 个 datasource 子模块出现在 reactor build order，父 POM 均成功解析。

- [ ] **步骤 6：构建 datasource 聚合模块**

运行：

```powershell
.\mvnw.cmd -pl seatunnel-datasource/seatunnel-datasource-plugins/datasource-all -am `
  -DskipTests package
```

预期：`datasource-all` 及其全部 reactor 依赖 BUILD SUCCESS；如果失败，先区分 Maven 下载失败与源码/API 兼容失败，不做无关依赖调整。

- [ ] **步骤 7：自检 POM diff**

运行：

```powershell
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web diff -- `
  seatunnel-datasource/seatunnel-datasource-plugins/pom.xml `
  seatunnel-datasource/seatunnel-datasource-plugins/*/pom.xml
```

预期：父 POM 只有 13 条 module 声明；各子 POM 只有本任务的父版本变更以及任务开始前已经存在的用户 diff。不得新增格式化 diff。

---

### Task 3：同步文档、集成测试说明与 Mpack 服务版本

**文件：**

- 修改：`README.md`
- 修改：`README_CN.md`
- 修改：`seatunnel-web-it/README.md`
- 修改：`seatunnel-mpack/README.md`
- 修改：`seatunnel-mpack/src/main/resources/mpack.json:26`
- 移动目录：`seatunnel-mpack/src/main/resources/addon-services/SEATUNNEL/2.3.11` → `seatunnel-mpack/src/main/resources/addon-services/SEATUNNEL/2.3.13`
- 修改：移动后目录中的 `metainfo.xml:25`

**接口：**

- 产生：安装文档、IT 命令和 Ambari addon service 均明确指向 2.3.13。
- 保留：`extensions/SEATUNNEL/2.3.8/metainfo.xml`，因为它只绑定 BIGTOP 3.3.0 extension，不声明 SeaTunnel Engine 服务版本。

- [ ] **步骤 1：列出修改前活动版本引用**

运行：

```powershell
rg -n '2\.3\.(8|11|13)' README.md README_CN.md seatunnel-web-it/README.md seatunnel-mpack
```

预期：操作文档、IT、addon service 和 `service_versions_map` 指向 2.3.11；extension 路径为 2.3.8。

- [ ] **步骤 2：更新操作文档和 IT 命令**

把 README 和 IT README 中作为当前安装包、目录、文档链接、`SEATUNNEL_HOME` 示例的 `2.3.11` 改成 `2.3.13`。不改历史版本表之外的文本结构，不修正文案或格式。

- [ ] **步骤 3：安全移动 Mpack addon service 目录**

先验证源和目标绝对路径均位于当前仓库的 `seatunnel-mpack/src/main/resources/addon-services/SEATUNNEL` 下：

```powershell
$base = (Resolve-Path 'seatunnel-mpack\src\main\resources\addon-services\SEATUNNEL').Path
$source = Join-Path $base '2.3.11'
$target = Join-Path $base '2.3.13'
if (-not (Test-Path -LiteralPath $source)) { throw "Missing source: $source" }
if (Test-Path -LiteralPath $target) { throw "Target already exists: $target" }
if (-not $source.StartsWith($base) -or -not $target.StartsWith($base)) { throw 'Unsafe move target' }
Move-Item -LiteralPath $source -Destination $target
```

然后将移动后 `metainfo.xml` 的服务 `<version>` 改为 `2.3.13`，并将 `mpack.json` 的 `service_version` 改为 `2.3.13`。

- [ ] **步骤 4：验证 Mpack 内容**

运行：

```powershell
.\mvnw.cmd -pl seatunnel-mpack -am -DskipTests package
rg -n '2\.3\.11' seatunnel-mpack README.md README_CN.md seatunnel-web-it/README.md
rg -n '2\.3\.13' seatunnel-mpack README.md README_CN.md seatunnel-web-it/README.md
```

预期：Mpack BUILD SUCCESS；活动服务和文档不再出现 2.3.11；2.3.13 引用存在；唯一保留的 2.3.8 是 Ambari extension 目录。

- [ ] **步骤 5：自检移动与文本 diff**

运行：

```powershell
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web status --short -- `
  README.md README_CN.md seatunnel-web-it seatunnel-mpack
git -c safe.directory=F:/Projects/seatunnel-web diff -- `
  README.md README_CN.md seatunnel-web-it seatunnel-mpack
```

预期：Git 将 addon service 文件识别为目录迁移及一处版本内容变化；不存在无关文案或格式变化。

---

### Task 4：验证 2.3.13 编译兼容性并更新发行依赖记录

**文件：**

- 修改：`tools/dependencies/known-dependencies.txt:114-150`
- 修改：`seatunnel-web-dist/release-docs/LICENSE:229-243`
- 条件性修改仅限编译直接证明不兼容的现有调用点：
  - `seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/thirdparty/engine/SeaTunnelEngineProxy.java`
  - `seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/thirdparty/engine/SeaTunnelEngineMetricsExtractor.java`
  - `seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/utils/JobUtils.java`
  - `seatunnel-server/seatunnel-app/src/main/java/org/apache/seatunnel/app/thirdparty/framework/PluginDiscoveryUtil.java`

**接口：**

- 消费：任务 1 的 2.3.13 Maven 依赖和任务 2 的完整 reactor。
- 产生：能够编译的 2.3.13 Engine Client 调用，以及与实际发行包一致的依赖/许可证清单。

- [ ] **步骤 1：编译服务器应用**

运行：

```powershell
.\mvnw.cmd -pl seatunnel-server/seatunnel-app -am -DskipTests compile
```

预期：BUILD SUCCESS。如果是网络或 Maven 仓库下载错误，保留源码不变并重试获批的网络操作；如果是 Java API 编译错误，只进入步骤 2 列出的四个直接调用文件。

- [ ] **步骤 2：仅在真实 API 编译错误时做最小兼容修复**

对每个编译错误执行以下顺序：

```powershell
rg -n 'SeaTunnelClient|getJobMetrics|getJobStatus|getRunningJobMetrics|savePointJob|getAllSupportedPlugins|getPluginJarPaths' `
  seatunnel-server/seatunnel-app/src/main/java `
  "$env:USERPROFILE\.m2\repository\org\apache\seatunnel"
```

然后使用 `javap` 查看本机已解析的 2.3.13 类签名，例如：

```powershell
javap -classpath "$env:USERPROFILE\.m2\repository\org\apache\seatunnel\seatunnel-engine-client\2.3.13\seatunnel-engine-client-2.3.13.jar" `
  org.apache.seatunnel.engine.client.SeaTunnelClient
```

只把报错调用调整为 `javap` 显示的 2.3.13 签名；不得借机重构代理、指标解析或插件发现。每修复一个错误后重新运行步骤 1。若 2.3.13 删除了当前业务必需能力且没有等价 API，停止并报告阻塞，不猜测替代方案。

- [ ] **步骤 3：运行相关测试**

运行：

```powershell
.\mvnw.cmd -pl seatunnel-server/seatunnel-app -am `
  -DskipIT=true `
  -Dsurefire.failIfNoSpecifiedTests=false `
  -Dtest=EngineServiceImplTest,JobUtilsTests test
```

预期：目标测试 PASS。

- [ ] **步骤 4：构建 Windows 发行包**

运行：

```powershell
.\mvnw.cmd clean package -DskipTests -Pci
```

预期：BUILD SUCCESS，并在 `seatunnel-web-dist/target` 生成 Windows 可检查的发行压缩包。

- [ ] **步骤 5：以实际 JAR 名称更新依赖记录**

先列出发行产物中的 SeaTunnel 依赖：

```powershell
Get-ChildItem -Recurse -File seatunnel-web-dist\target -Filter '*.jar' |
  Where-Object Name -Match 'seatunnel|serializer|checkpoint-storage' |
  Select-Object -ExpandProperty Name -Unique |
  Sort-Object
```

将 `known-dependencies.txt` 中原有 SeaTunnel `2.3.11` JAR 条目替换为上述实际存在的对应 `2.3.13` 名称；不得假设 classifier 或新增未打包的 JAR。将 release LICENSE 中列出的 SeaTunnel Maven 坐标版本同步为 2.3.13，不改变许可证类型、名称或链接结构。

- [ ] **步骤 6：检查依赖清单不存在旧版本**

运行：

```powershell
rg -n '2\.3\.11' tools/dependencies/known-dependencies.txt seatunnel-web-dist/release-docs/LICENSE
rg -n '2\.3\.13' tools/dependencies/known-dependencies.txt seatunnel-web-dist/release-docs/LICENSE
```

预期：第一条命令无结果；第二条命令覆盖 Engine Client、Engine Core/Common、API、Common、Plugin Discovery、Transform 和 Serializer 等实际依赖。

- [ ] **步骤 7：全仓库版本审计与最终 diff 检查**

运行：

```powershell
rg -n '2\.3\.11' --glob '!**/target/**' --glob '!**/node_modules/**' .
rg -n '\$\{st_revision\}' seatunnel-datasource/seatunnel-datasource-plugins --glob 'pom.xml'
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web diff --stat
```

预期：没有活动的 2.3.11 或 `${st_revision}` 引用；如 Git 历史说明中存在不可执行的历史文本，逐项列明而不机械修改。最终 diff 不含 import 排序、空行调整、重复方法或重复依赖。

---

### Task 5：Windows + MySQL + Engine 2.3.13 端到端冒烟

**文件：**

- 不创建或修改包含凭据的仓库文件。
- 只读取用户配置的环境变量：`DB_URL`、`DB_USERNAME`、`DB_PASSWORD`、`JWT_SECRET_KEY`、`SEATUNNEL_HOME`、`ST_WEB_BASEDIR_PATH`。

**接口：**

- 消费：用户提供的 MySQL 和 SeaTunnel 2.3.13 安装目录。
- 产生：Windows 本机完整运行验收记录，不产生包含隐私信息的文件。

- [ ] **步骤 1：只检查环境变量是否存在，不输出值**

运行：

```powershell
$required = 'DB_URL','DB_USERNAME','DB_PASSWORD','JWT_SECRET_KEY','SEATUNNEL_HOME','ST_WEB_BASEDIR_PATH'
$missing = @($required | Where-Object { [string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($_)) })
[pscustomobject]@{ Missing = $missing } | ConvertTo-Json
if ($missing.Count) { exit 1 }
```

预期：PASS，且终端不显示任何凭据值。

- [ ] **步骤 2：确认 Engine 安装版本与客户端配置**

运行：

```powershell
$engineHome = [Environment]::GetEnvironmentVariable('SEATUNNEL_HOME')
Get-ChildItem -LiteralPath $engineHome | Select-Object Name
Get-ChildItem -LiteralPath (Join-Path $engineHome 'bin') | Select-Object Name
Test-Path -LiteralPath (Join-Path $engineHome 'config\hazelcast-client.yaml')
```

预期：目录名和发行内容对应 2.3.13，Hazelcast client 配置存在。不得输出配置文件中的敏感内容。

- [ ] **步骤 3：启动 Engine 2.3.13**

如果 `bin\seatunnel-cluster.bat` 存在，运行该 Windows 启动脚本；否则使用 Git Bash 执行发行包自带的 `bin/seatunnel-cluster.sh -d`。随后运行：

```powershell
Test-NetConnection -ComputerName 127.0.0.1 -Port 5801 -InformationLevel Detailed
```

预期：5801 端口可连接，Engine 日志显示 2.3.13 且无集群启动错误。

- [ ] **步骤 4：启动后端**

运行：

```powershell
.\mvnw.cmd -pl seatunnel-server/seatunnel-app -am spring-boot:run
```

在另一个 PowerShell 中检查：

```powershell
Test-NetConnection -ComputerName 127.0.0.1 -Port 8801 -InformationLevel Detailed
```

预期：8801 可连接，后端成功连接 MySQL 和 Engine，日志不输出数据库密码。

- [ ] **步骤 5：启动并验证前端**

运行：

```powershell
Set-Location seatunnel-ui
npm install
npm run build:prod-check
npm run dev
```

预期：类型检查和生产构建成功，5173 端口可访问，登录页能够调用 8801 后端。

- [ ] **步骤 6：执行最小任务闭环**

通过 Web UI 完成：登录 → 创建 FakeSource 到 Console 的批任务 → 保存 DAG → 提交 → 查看状态和指标。

预期：

- Engine 列表只显示 SeaTunnel 2.3.13。
- 新任务版本的 `engineVersion` 为 2.3.13。
- 任务成功到达 `FINISHED`。
- 状态和指标接口可返回数据。
- 对运行中任务验证取消；对支持 SavePoint 的流任务验证 SavePoint，不支持时必须返回明确业务错误而不是 500/NPE。

- [ ] **步骤 7：最终隐私与工作区检查**

运行：

```powershell
git -c safe.directory=F:/Projects/seatunnel-web status --short
git -c safe.directory=F:/Projects/seatunnel-web diff --check
git -c safe.directory=F:/Projects/seatunnel-web grep -n -I -E 'jdbc:mysql://|DB_PASSWORD=|JWT_SECRET_KEY=' -- ':!docs/superpowers/**'
```

预期：没有新建的凭据文件，没有真实 JDBC URL、密码或 JWT secret 进入 Git diff；只保留本计划批准的业务修改及任务开始前已存在的用户修改。

---

## 完成时执行摘要

实施完成后必须按实际执行情况报告：

1. 按读取顺序列出读取的文件。
2. 列出修改文件及每个文件的必要原因。
3. 列出 Maven、npm、Git 和诊断命令及执行目的。
4. 列出实际运行的测试、构建和端到端检查结果。
5. 明确说明是否发现并清理了无业务意义的 import、格式、空行、重复方法或重复依赖 diff。
6. 明确说明是否存在超出用户要求的修改；正常结果应为“无”。
7. 区分本次新增修改与任务开始前已经存在的用户工作区修改。
