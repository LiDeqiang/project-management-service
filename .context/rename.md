# 项目改名修改清单

> 扫描日期：2026-12-23\
> 最近调整：已确定全部核心新名称，并完成名称冲突、DO/表映射及保留项复核。\
> 实施状态：**已按本清单完成源码、POM、配置、SQL 改名及本地仓库目录迁移**；编译与全量测试已执行，结果见第 16 节。真实数据库迁移、应用启动及远程仓库改名尚未验证或执行。\
> 扫描范围：排除 `.git`、`target`、`.idea`、`.context`、`.claude` 等生成或本地目录。\
> 行号均为扫描时的近似值，实施时应以内容搜索结果为准。

## 1. 改名前需要确定的新名称

本文采用以下最终名称映射。代码标识、数据库名、仓库/目录名和品牌展示名分别适用于不同范围，不得跨范围机械替换。

| 旧值 | 新值或处理方式 | 状态 | 用途 |
|---|---|---|---|
| `yudao` | `pms` | **已明确** | Maven artifact、模块目录、配置前缀、应用名、部分示例值 |
| `Yudao` | `Pms` | **已明确** | Java 类名前缀、启动类、自动配置类；表对应 DO 例外 |
| `cn.iocoder.boot` | **保持不变** | 已明确 | Maven `groupId` |
| `cn.iocoder.yudao` | `cn.iocoder.pms` | 已明确 | Java 包名、组件扫描、Mapper 扫描、SPI 和配置中的全限定类名 |
| `ruoyi-vue-pro`（数据库名） | `pms-pro` | **已明确** | JDBC 数据库名、测试数据库名、SQL 中的 Schema 说明 |
| `ruoyi-vue-pro`（仓库、本地目录、文档名称） | `project-management-service` | **已明确** | 本地目录、远程仓库、README 项目名称等 |
| 所有数据库表名 | **全部保持不变** | **已明确** | 包括 `system_*`、`infra_*`、`bpm_*`、`QRTZ_*`、`yudao_demo*` 等 |
| 所有表对应的 DO | **不做表名相关修改** | **已明确** | 不重命名 DO 类，不改 `@TableName`、字段及字段映射；包名迁移除外 |
| `芋道管理系统`、`芋道快速开发平台`、`芋道源码`、`若依` | `项目管理平台` | 仅替换产品展示文案 | Swagger、水印、横幅、初始化业务数据、README 等；历史来源说明除外 |

### 1.1 名称使用规则

- Maven `groupId` 继续使用 `cn.iocoder.boot`，不要因为 Java 包名改为 `cn.iocoder.pms` 而同步修改。
- 根 artifact、模块 artifact、模块目录和 `yudao:` 配置前缀统一由 `yudao` 改为 `pms`。
- Java 包名统一由 `cn.iocoder.yudao` 改为 `cn.iocoder.pms`；除表对应 DO 外，`Yudao*` 类和文件改为 `Pms*`。
- 数据库名统一改为 `pms-pro`。`pms-pro-jdk8` 等从库名称按同一规则处理；下划线或大写形式只用于原本采用该形式的数据库或示例，不要求机械转换。
- **只修改数据库名，不修改任何表名。** 所有 `@TableName` 的值、SQL 中的 `CREATE TABLE`、`ALTER TABLE`、`INSERT INTO`、`UPDATE` 和查询引用均保持原表名。
- **表对应的 DO 不重命名，也不修改字段或字段映射。** 全局包名迁移时，DO 文件的 `package` 声明、`import` 和被其他类引用的全限定名仍需随包路径变化；这是包迁移，不是表结构或 DO 映射调整。
- 数据库名与项目/仓库名分别使用 `pms-pro` 和 `project-management-service`，不得互相替换。本地仓库根目录目标为 `D:\workspace\project-management-service`；远程仓库目标名为 `project-management-service`，但远程平台改名和 `origin` 更新需按第 11 节执行。
- 品牌替换只面向当前项目的展示名称。**MIT 许可证中的原版权声明、有技术溯源价值的 `@author` 和上游 Issue/PR 链接不做机械替换**；“若依”出现在框架来源、版权或历史说明中时，也应保留其原始含义。
- 外部依赖中的 `cn.iocoder.spring-ai`、`cn.iocoder.spring-ai-alibaba`、`cn.iocoder.ureport2` 等不属于本项目包名，不能改为 `cn.iocoder.pms`。

## 2. 扫描结果概览

- 共发现约 **974 个 Java 文件**包含 `cn.iocoder.yudao`，需要迁移包目录、包声明、import 和字符串中的全限定类名。
- 其中约 **544 个 Java 文件**包含“芋道”或“芋艿”，多数是 `@author` 注释，不影响运行，按第 1.1 节和第 9.3 节单独处理。
- 共有 **33 个 `Yudao*.java` 源文件**（32 个主代码文件、1 个测试文件），按映射重命名为 `Pms*.java`；若其中存在表对应的 DO，则按第 4.4 节保留 DO 类名，仅迁移包名。
- 共 **20 个 `pom.xml`** 包含旧 Maven 坐标、旧模块名或原项目链接。
- 有 **10 个自动配置导入文件**、**2 个 `spring.factories`**、**2 个验证码 SPI 文件**需要同步全限定类名。
- `sql/mysql/init.sql` 中存在旧数据库名、品牌数据、文件客户端类名、Quartz 类名和旧图片域名，以及按要求保留不变的 `yudao_demo*` 表名。
- 当前工作区没有前端工程；前端系统名、Logo、浏览器标题等不在本次扫描范围内。

## 3. 必须修改：Maven 与模块目录

### 3.1 根 POM

文件：`pom.xml`

需要修改：

- 第 6 行：`<groupId>cn.iocoder.boot</groupId>` **保持不变**。
- 第 7 行：根 `<artifactId>yudao</artifactId>` 改为 `pms`。
- 第 10—19 行：`<modules>` 中的模块目录名按第 3.2 节修改。
- 第 22 行：`<description>芋道项目基础脚手架</description>` 改为当前项目描述，例如 `项目管理平台基础脚手架`。
- 第 23 行：原项目 `<url>` 按需替换为新项目地址；尚未确定地址时可移除或保留，不要填写虚构地址。
- 第 43—47 行：内部依赖的 `groupId` 仍为 `cn.iocoder.boot`，`artifactId` 改为 `pms-dependencies`。

### 3.2 需要重命名的模块目录

目录名和对应 `artifactId` 应保持一致：

| 旧目录 / artifactId | 新目录 / artifactId |
|---|---|
| `yudao-dependencies` | `pms-dependencies` |
| `yudao-framework` | `pms-framework` |
| `yudao-server` | `pms-server` |
| `yudao-module-system` | `pms-module-system` |
| `yudao-module-infra` | `pms-module-infra` |
| `yudao-module-bpm` | `pms-module-bpm` |

`yudao-framework` 下 13 个子模块统一将 `yudao-` 前缀改为 `pms-`：

- `pms-common`
- `pms-spring-boot-starter-biz-data-permission`
- `pms-spring-boot-starter-biz-ip`
- `pms-spring-boot-starter-biz-tenant`
- `pms-spring-boot-starter-excel`
- `pms-spring-boot-starter-job`
- `pms-spring-boot-starter-mq`
- `pms-spring-boot-starter-mybatis`
- `pms-spring-boot-starter-protection`
- `pms-spring-boot-starter-redis`
- `pms-spring-boot-starter-security`
- `pms-spring-boot-starter-test`
- `pms-spring-boot-starter-web`

### 3.3 所有需要检查的 POM

共 20 个。下列为改名前的当前路径，实施时目录会按第 3.2 节同步重命名：

1. `pom.xml`
2. `yudao-dependencies/pom.xml`
3. `yudao-framework/pom.xml`
4. `yudao-server/pom.xml`
5. `yudao-module-system/pom.xml`
6. `yudao-module-infra/pom.xml`
7. `yudao-module-bpm/pom.xml`
8. `yudao-framework/yudao-common/pom.xml`
9. `yudao-framework/yudao-spring-boot-starter-biz-data-permission/pom.xml`
10. `yudao-framework/yudao-spring-boot-starter-biz-ip/pom.xml`
11. `yudao-framework/yudao-spring-boot-starter-biz-tenant/pom.xml`
12. `yudao-framework/yudao-spring-boot-starter-excel/pom.xml`
13. `yudao-framework/yudao-spring-boot-starter-job/pom.xml`
14. `yudao-framework/yudao-spring-boot-starter-mq/pom.xml`
15. `yudao-framework/yudao-spring-boot-starter-mybatis/pom.xml`
16. `yudao-framework/yudao-spring-boot-starter-protection/pom.xml`
17. `yudao-framework/yudao-spring-boot-starter-redis/pom.xml`
18. `yudao-framework/yudao-spring-boot-starter-security/pom.xml`
19. `yudao-framework/yudao-spring-boot-starter-test/pom.xml`
20. `yudao-framework/yudao-spring-boot-starter-web/pom.xml`

每个 POM 需检查：

- 自身 `<groupId>`：外部继承或显式声明的 `cn.iocoder.boot` 不变。
- 自身 `<artifactId>`：内部模块按 `yudao-*` → `pms-*` 修改。
- `<parent>` 中的 `artifactId`。
- 内部模块依赖的 `<artifactId>`。
- `pms-dependencies` 中内部模块的依赖管理。
- `<description>`、`<url>` 等品牌或原仓库信息。

重点文件：

- 当前 `yudao-server/pom.xml:12`：`<artifactId>yudao-server</artifactId>` 改为 `pms-server`。
- 当前 `yudao-server/pom.xml:59`：`<finalName>${project.artifactId}</finalName>` 保持不变，构建产物会自动变为 `pms-server.jar`。
- `pms-dependencies/pom.xml`：集中维护全部内部 starter 和模块坐标，不能遗漏。

### 3.4 不应盲目替换的外部 Maven 坐标

以下 `cn.iocoder.*` 是外部依赖，不应随项目包名一起替换：

- `cn.iocoder.spring-ai`
- `cn.iocoder.spring-ai-alibaba`
- `cn.iocoder.ureport2`

当前 POM 中未发现实际的 `yudao-milo` 依赖，但 `ProjectReactor` 已包含对 `yudao-milo` 外部坐标的保护。后续合并其他模块时仍需检查；如果新增 `yudao-milo-*` 外部依赖，其 artifactId 也不能改为 `pms-milo-*`。

## 4. 必须修改：Java 包名、类名与字符串

### 4.1 Java 包根目录

各模块的以下目录：

```text
src/main/java/cn/iocoder/yudao
src/test/java/cn/iocoder/yudao
```

统一迁移为：

```text
src/main/java/cn/iocoder/pms
src/test/java/cn/iocoder/pms
```

涉及：

- `pms-framework` 下全部子模块的主代码和测试代码
- `pms-module-system`
- `pms-module-infra`
- `pms-module-bpm`
- `pms-server`

每个 Java 文件需同步：

- `package` 声明
- `import`
- 同模块中的全限定类名
- Javadoc、字符串、注解和配置值中的旧包名
- 测试资源、SPI、自动配置文件中的类名

### 4.2 启动类与扫描包

当前文件：

`yudao-server/src/main/java/cn/iocoder/yudao/server/YudaoServerApplication.java`

目标文件：

`pms-server/src/main/java/cn/iocoder/pms/server/PmsServerApplication.java`

需要修改：

- 包名、类名、文件名。
- `${yudao.info.base-package}` 改为 `${pms.info.base-package}`。
- `scanBasePackages` 中两处占位符同步修改。
- 启动类类名引用改为 `PmsServerApplication`。
- 作者和原教程链接按第 9.3 节处理，不要求删除。

当前文件：

`yudao-framework/yudao-spring-boot-starter-mybatis/src/main/java/cn/iocoder/yudao/framework/mybatis/config/YudaoMybatisAutoConfiguration.java`

目标类：

`cn.iocoder.pms.framework.mybatis.config.PmsMybatisAutoConfiguration`

- `@MapperScan(value = "${yudao.info.base-package}", ...)` 改为 `${pms.info.base-package}`。
- 类名、文件名和自动配置导入文件同步改为 `PmsMybatisAutoConfiguration`。

### 4.3 `Yudao` 前缀类

除表对应的 DO 外，所有匹配以下模式的主代码和测试代码文件均按 `Yudao` → `Pms` 重命名，并同步类名、构造器、引用和注册信息。DO 例外仅适用于类名和映射，包名仍按第 4.1 节迁移：

```text
**/src/main/java/**/Yudao*.java
**/src/test/java/**/Yudao*.java
```

主要映射包括：

| 旧类名 | 新类名 |
|---|---|
| `YudaoServerApplication` | `PmsServerApplication` |
| `YudaoWebAutoConfiguration` | `PmsWebAutoConfiguration` |
| `YudaoSecurityAutoConfiguration` | `PmsSecurityAutoConfiguration` |
| `YudaoMybatisAutoConfiguration` | `PmsMybatisAutoConfiguration` |
| `YudaoDataSourceAutoConfiguration` | `PmsDataSourceAutoConfiguration` |
| `YudaoRedisAutoConfiguration` | `PmsRedisAutoConfiguration` |
| `YudaoCacheAutoConfiguration` | `PmsCacheAutoConfiguration` |
| `YudaoCacheProperties` | `PmsCacheProperties` |
| `YudaoTenantAutoConfiguration` | `PmsTenantAutoConfiguration` |
| `YudaoDataPermissionAutoConfiguration` | `PmsDataPermissionAutoConfiguration` |
| `YudaoDeptDataPermissionAutoConfiguration` | `PmsDeptDataPermissionAutoConfiguration` |
| `YudaoDictAutoConfiguration` | `PmsDictAutoConfiguration` |
| `YudaoTranslateAutoConfiguration` | `PmsTranslateAutoConfiguration` |
| `YudaoFileAutoConfiguration` | `PmsFileAutoConfiguration` |
| `YudaoCaptchaConfiguration` | `PmsCaptchaConfiguration` |
| `YudaoQuartzAutoConfiguration` | `PmsQuartzAutoConfiguration` |
| `YudaoAsyncAutoConfiguration` | `PmsAsyncAutoConfiguration` |
| `YudaoRabbitMQAutoConfiguration` | `PmsRabbitMQAutoConfiguration` |
| `YudaoRedisMQProducerAutoConfiguration` | `PmsRedisMQProducerAutoConfiguration` |
| `YudaoRedisMQConsumerAutoConfiguration` | `PmsRedisMQConsumerAutoConfiguration` |
| `YudaoApiSignatureAutoConfiguration` | `PmsApiSignatureAutoConfiguration` |
| `YudaoRateLimiterConfiguration` | `PmsRateLimiterConfiguration` |
| `YudaoIdempotentConfiguration` | `PmsIdempotentConfiguration` |
| `YudaoLock4jConfiguration` | `PmsLock4jConfiguration` |
| `YudaoApiEncryptAutoConfiguration` | `PmsApiEncryptAutoConfiguration` |
| `YudaoJacksonAutoConfiguration` | `PmsJacksonAutoConfiguration` |
| `YudaoSwaggerAutoConfiguration` | `PmsSwaggerAutoConfiguration` |
| `YudaoXssAutoConfiguration` | `PmsXssAutoConfiguration` |
| `YudaoApiLogAutoConfiguration` | `PmsApiLogAutoConfiguration` |
| `YudaoOperateLogConfiguration` | `PmsOperateLogConfiguration` |
| `YudaoWebSecurityConfigurerAdapter` | `PmsWebSecurityConfigurerAdapter` |
| `YudaoSqlInjector` | `PmsSqlInjector` |

上表未列出的其他 `Yudao*` 测试类和自动配置类也按同一规则处理。只修改类名而不修改包名或注册文件，会导致编译或自动配置加载失败。

### 4.4 DO 与表映射保持不变

本项目所有数据库表名保持不变，因此 DO 层不做与表改名有关的调整：

- 不因为表名包含 `yudao_` 而重命名 `yudao_demo*` 表，也不修改对应 DO 的 `@TableName`。
- 不批量给 DO 类增加、删除或替换 `Pms` 前缀；DO 类名保持原样。
- 不修改 DO 字段、`@TableId`、`@TableField` 及其他表字段映射。
- Mapper、XML 或 SQL 中引用的表名保持原样；本次仅在确实存在旧包名时修改 namespace、resultType 等类型全限定名。
- DO 文件仍位于统一迁移后的 `cn.iocoder.pms` 包下，因此其 `package`、`import` 和其他类对它的类型引用需要随第 4.1 节调整。

简言之：**包路径可以变，DO 类名与表映射不变。**

## 5. 必须修改：Spring SPI 与资源注册

### 5.1 10 个自动配置导入文件

各 starter 的：

```text
src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

涉及模块：

- `pms-spring-boot-starter-biz-data-permission`
- `pms-spring-boot-starter-biz-tenant`
- `pms-spring-boot-starter-excel`
- `pms-spring-boot-starter-job`
- `pms-spring-boot-starter-mq`
- `pms-spring-boot-starter-mybatis`
- `pms-spring-boot-starter-protection`
- `pms-spring-boot-starter-redis`
- `pms-spring-boot-starter-security`
- `pms-spring-boot-starter-web`

文件中的每一行都是自动配置类全限定名，需要同时完成：

```text
cn.iocoder.yudao...YudaoXxxAutoConfiguration
→ cn.iocoder.pms...PmsXxxAutoConfiguration
```

修改后必须逐行确认对应 `.class` 文件存在，否则相关自动配置可能不生效。

### 5.2 2 个 `spring.factories`

- `pms-framework/pms-spring-boot-starter-biz-tenant/src/main/resources/META-INF/spring.factories`
  - 更新 `TenantKafkaEnvironmentPostProcessor` 的包名。
- `pms-framework/pms-spring-boot-starter-mybatis/src/main/resources/META-INF/spring.factories`
  - 更新 `IdTypeEnvironmentPostProcessor` 的包名。

这两个类本身没有 `Yudao` 前缀，只需修改全限定包名。

### 5.3 2 个验证码 SPI 文件

文件名属于第三方验证码组件接口，**只改文件内容中的实现类名，不需要改文件名**：

- `pms-module-system/src/main/resources/META-INF/services/com.anji.captcha.service.CaptchaService`
  - 改为 `cn.iocoder.pms.module.system.framework.captcha.core.PictureWordCaptchaServiceImpl`
- `pms-module-system/src/main/resources/META-INF/services/com.anji.captcha.service.CaptchaCacheService`
  - 改为 `cn.iocoder.pms.module.system.framework.captcha.core.RedisCaptchaServiceImpl`

### 5.4 MyBatis 资源

当前快照未发现 MyBatis `*Mapper.xml`，因此不存在此类 XML 的 namespace、resultType 批量改名工作。

但以下配置仍需同步：

- `application.yaml`
- 三个模块的 `application-unit-test.yaml`
- `type-aliases-package`：改为 `cn.iocoder.pms` 下的对应包。
- `${yudao.info.base-package}`：改为 `${pms.info.base-package}`。

## 6. 必须修改或确认：应用配置

### 6.1 主配置

当前文件：`yudao-server/src/main/resources/application.yaml`\
目标文件：`pms-server/src/main/resources/application.yaml`

| 配置内容 | 处理方式 |
|---|---|
| `spring.application.name: yudao-server` | 改为 `pms-server`；同时影响日志文件名、MQ 分组等 |
| `mybatis-plus.type-aliases-package` | 同步为 `cn.iocoder.pms` 下的新包名和 `pms` 配置键 |
| `aj.captcha.water-mark: 芋道源码` | 改为 `项目管理平台`，或按需要关闭水印 |
| `spring.ai.mcp.server.name: yudao-mcp-server` | 可选改为 `pms-mcp-server` |
| 两处顶层 `yudao:` | 均改为 `pms:`；文件包含多个 YAML 文档段，不能只改一处 |
| `index-prefix: yudao_ai1_knowledge` | 可选改为 `pms_ai1_knowledge`；已有 ES 数据需考虑迁移或重建索引 |
| `yudao.info.base-package: cn.iocoder.yudao` | 改为 `pms.info.base-package: cn.iocoder.pms` |
| `yudao.web.admin-ui.url` | 配置键改为 `pms.web.admin-ui.url`，值按新前端地址修改 |
| `yudao.swagger.title: 芋道快速开发平台` | 改为 `pms.swagger.title: 项目管理平台` |
| Swagger 描述、版本变量、URL、邮箱、许可证地址 | 配置键统一为 `pms.swagger.*`；仅在已有真实新项目信息时替换对应值，原许可证或上游来源链接可保留，不要填写虚构地址 |
| `yudao.codegen.base-package: ${yudao.info.base-package}` | 改为 `pms.codegen.base-package: ${pms.info.base-package}`，继续引用统一基础包配置 |

### 6.2 本地环境配置

当前文件：`yudao-server/src/main/resources/application-local.yaml`

需要检查：

- MySQL、PostgreSQL、SQL Server、DM、HighGo 等示例连接中的 `ruoyi-vue-pro`、`RUOYI_VUE_PRO`，按对应环境改为 `pms-pro` 或其实际大小写/下划线形式。
- 从库数据库名 `ruoyi-vue-pro-jdk8`：如继续使用该独立从库，改为 `pms-pro-jdk8`；如从库实际名称不同，以实际部署为准，但不要继续使用旧主库名 `ruoyi-vue-pro`。
- 注释中的 TDengine、IoTDB 数据库名不属于本次关系型数据库改名范围，按实际部署处理。
- MyBatis 日志级别的 `cn.iocoder.yudao.*` 改为 `cn.iocoder.pms.*`。
- `yudao:` 自定义配置段统一改为 `pms:`。
- “芋道”产品注释改为 `项目管理平台`；涉及来源说明的注释可保留。

数据库密码、第三方密钥等环境相关内容不属于品牌改名范围。实施时不应把真实密钥写入公开文档或提交到仓库。

### 6.3 开发环境配置

当前文件：`yudao-server/src/main/resources/application-dev.yaml`

需要检查：

- 主库、从库 URL 中的 `ruoyi-vue-pro` 统一改为 `pms-pro`；从库使用独立名称时按第 6.2 节规则同步。
- 注释中的时序数据库名。
- `yudao:` 自定义配置段统一改为 `pms:`。
- “芋道”产品注释按第 6.2 节同一规则处理。

### 6.4 单元测试配置

以下三个文件均需同步数据库名、`pms.info.base-package` 和 Java 包名：

- `pms-module-system/src/test/resources/application-unit-test.yaml`
- `pms-module-infra/src/test/resources/application-unit-test.yaml`
- `pms-module-bpm/src/test/resources/application-unit-test.yaml`

具体包括：

- `spring.datasource.name: ruoyi-vue-pro`：改为 `pms-pro`，并同步测试环境中创建数据库的脚本、容器环境变量和连接 URL。
- `yudao.info.base-package` → `pms.info.base-package: cn.iocoder.pms`。
- infra、bpm 配置中的 `type-aliases-package` 同步为新包名。
- 测试代码中通过 `${yudao.tenant.enable}` 等字符串读取的配置键也要修改。

### 6.5 `yudao` 配置前缀统一改为 `pms`

本次按第 1 节决策修改配置前缀。除 YAML 外，还必须修改以下 Java 配置键及相关测试：

| 当前文件（相对各模块 `src/main/java` 下） | 旧配置键 → 新配置键 |
|---|---|
| `cn/iocoder/yudao/framework/redis/config/YudaoCacheProperties.java` | `yudao.cache` → `pms.cache` |
| `cn/iocoder/yudao/framework/web/config/WebProperties.java` | `yudao.web` → `pms.web` |
| `cn/iocoder/yudao/framework/swagger/config/SwaggerProperties.java` | `yudao.swagger` → `pms.swagger` |
| `cn/iocoder/yudao/framework/security/config/SecurityProperties.java` | `yudao.security` → `pms.security` |
| `cn/iocoder/yudao/framework/tenant/config/TenantProperties.java` | `yudao.tenant` → `pms.tenant` |
| `cn/iocoder/yudao/framework/tenant/config/YudaoTenantAutoConfiguration.java` | `yudao.tenant.enable` → `pms.tenant.enable` |
| `cn/iocoder/yudao/framework/tenant/core/util/TenantUtils.java` | `yudao.tenant.enable` → `pms.tenant.enable` |
| `cn/iocoder/yudao/framework/xss/config/XssProperties.java` | `yudao.xss` → `pms.xss` |
| `cn/iocoder/yudao/framework/xss/config/YudaoXssAutoConfiguration.java` | `yudao.xss.enable` → `pms.xss.enable` |
| `cn/iocoder/yudao/framework/encrypt/config/ApiEncryptProperties.java` | `yudao.api-encrypt` → `pms.api-encrypt` |
| `cn/iocoder/yudao/framework/encrypt/config/YudaoApiEncryptAutoConfiguration.java` | `yudao.api-encrypt.enable` → `pms.api-encrypt.enable` |
| `cn/iocoder/yudao/framework/apilog/config/YudaoApiLogAutoConfiguration.java` | `yudao.access-log` → `pms.access-log` |
| `cn/iocoder/yudao/framework/web/config/YudaoWebAutoConfiguration.java` | `yudao.demo` → `pms.demo` |
| `cn/iocoder/yudao/module/system/service/auth/AdminAuthServiceImpl.java` | `${yudao.captcha.enable:true}` → `${pms.captcha.enable:true}` |
| `cn/iocoder/yudao/module/bpm/framework/flowable/config/BpmHttpRequestProperties.java` | `yudao.bpm.http-request` → `pms.bpm.http-request` |
| `cn/iocoder/yudao/framework/mybatis/config/YudaoMybatisAutoConfiguration.java` | `${yudao.info.base-package}` → `${pms.info.base-package}` |
| `cn/iocoder/yudao/server/YudaoServerApplication.java` | `${yudao.info.base-package}` → `${pms.info.base-package}` |

实施后表中文件路径应迁移到 `cn/iocoder/pms`，`Yudao*` 类名应改为 `Pms*`。还需全局搜索测试中的相同字符串，例如 `TenantUtilsTest`，避免测试仍设置旧配置键。

## 7. 必须检查：SQL 与已有数据库

文件：`sql/mysql/init.sql`

这是当前唯一的初始化 SQL，约 4.25 MB。它同时包含表结构、初始化数据和演示数据，不能只做简单文本替换后就认为数据库迁移完成。

### 7.1 只修改数据库名，不修改表名

旧数据库名：`ruoyi-vue-pro`，以及注释或其他数据库示例中的 `RUOYI_VUE_PRO`、`ruoyi_vue_pro`。

目标数据库名：`pms-pro`。原本采用大写或下划线形式的示例，按对应数据库的命名规则调整为实际的 `pms-pro`、`PMS_PRO` 或 `pms_pro`，不要混用。

数据库名出现位置包括：

- 文件头 `Source Schema`
- 导出信息
- 执行说明
- 表结构或导出工具生成的 Schema 注释

该 SQL 没有完整的 `CREATE DATABASE` 语句。全新部署时，先创建 `pms-pro`，再导入 SQL；已有环境需要通过备份恢复、导出导入或其他受支持方式迁移到 `pms-pro`，并同步修改所有 JDBC 配置。**迁移只改变数据库 Schema 名称，不重命名其中任何表。**

`pms-pro` 含连字符，手写 `CREATE DATABASE`、`USE` 或带库名限定的 SQL 时，MySQL 等数据库应使用反引号引用为 `` `pms-pro` ``；不要在手写脚本中误写成下划线名称 `pms_pro`，除非目标数据库实际采用该名称。

对 `init.sql` 中旧库名的修改仅限 Schema 名、连接说明和限定名中的数据库部分。不得把表名、字段名、DO 映射或业务数据里恰好出现的 `ruoyi-vue-pro` 一概替换。

### 7.2 文件客户端 JSON 中的类名

`infra_file_config.config` 的 `@class` 保存了旧全限定类名。包名迁移后，新数据应使用 `cn.iocoder.pms`，涉及：

- `DBFileClientConfig`
- `S3FileClientConfig`
- `LocalFileClientConfig`
- `SftpFileClientConfig`

源码映射位置：

- 当前 `yudao-module-infra/src/main/java/cn/iocoder/yudao/module/infra/framework/file/core/client/FileClientConfig.java:18-24`
- 当前 `yudao-module-infra/src/main/java/cn/iocoder/yudao/module/infra/dal/dataobject/file/FileConfigDO.java:80-110`

注意：

- `FileClientConfig` 使用 `@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "@class")`。
- `FileConfigDO` 已有按简单类名兼容老版本包路径的解析逻辑。
- 如果修改类名或包名，应保留旧类型名兼容，或提供明确的存量 JSON 迁移。
- 沿用已有数据库时，必须实际验证文件配置读取、上传和下载。
- 全新初始化的 SQL 可以将示例 JSON 中的包名更新为 `cn.iocoder.pms`；已有库应编写增量迁移，不能只改 `init.sql`。

### 7.3 Quartz 中的类名和序列化数据

`QRTZ_JOB_DETAILS` 中存在：

```text
cn.iocoder.yudao.framework.quartz.core.handler.JobHandlerInvoker
```

新包名应为：

```text
cn.iocoder.pms.framework.quartz.core.handler.JobHandlerInvoker
```

同时 `JOB_DATA` 是二进制序列化内容。处理建议：

- 不要直接替换十六进制 `JOB_DATA`。
- 优先在迁移前暂停任务，迁移后重新创建或通过管理界面维护任务。
- 对迁移到 `pms-pro` 的已有数据库，检查任务是否能正常加载和执行；表名及 `QRTZ_*` 结构保持不变。

### 7.4 品牌、演示数据和外部链接

面向用户的旧品牌主要分布在：

- `system_tenant`：租户名称、网站
- `system_dept`：根部门“芋道源码”
- `system_users`：昵称、头像、示例信息
- `system_oauth2_client`：客户端名称、Logo、描述、回调示例
- `system_menu`：外链和菜单示例
- `system_notice`
- `system_notify_message`
- `system_mail_template`
- `infra_file_config`：旧文件域名和桶名
- `bpm_process_definition_info`：流程图标中的 `test.yudao.iocoder.cn` 等 URL
- 其他示例头像、图片和文档链接

产品展示名称可以统一改为 `项目管理平台`。但旧域名、邮箱、头像和回调地址不能机械替换成不存在的新地址，应换成实际的新地址或删除无效演示数据。

全新部署时，可以在初始化 SQL 中清理这些演示数据；已有数据库应编写增量 `UPDATE` 或数据迁移脚本，**不要重新执行 `init.sql` 覆盖现有业务数据**。

### 7.5 所有表名保持不变，包括 `yudao_demo*`

以下演示表虽然使用 `yudao_` 前缀，本次也**不改名、不删除**：

- `yudao_demo01_contact`
- `yudao_demo02_category`
- `yudao_demo03_course`
- `yudao_demo03_grade`
- `yudao_demo03_student`

`system_*`、`infra_*`、`bpm_*`、`QRTZ_*` 以及其他所有表名同样保持不变。项目前缀 `yudao` → `pms` **不适用于数据库表名**，因此不存在 `yudao_demo*` → `pms_demo*` 的迁移。

对应要求：

- 不修改任何 `@TableName`，不重命名表对应的 DO 类。
- 不修改字段、索引、约束、Quartz 表名或 Flowable 表名。
- 不批量替换 SQL 语句中作为表名出现的 `yudao_`、`system_`、`infra_`、`bpm_` 等前缀。
- 即使不需要代码生成示例，也不能在本次改名中自行删除 demo 表或示例代码；如后续确需清理，应作为独立需求确认。
- 当前主代码中未发现 `@TableName("yudao...")`，这不改变“表名全部不变”的约束；如存在其他模块或后续合并代码，也按同一规则执行。

## 8. 建议修改：启动横幅、Docker、HTTP 测试和 BPMN

### 8.1 启动横幅

当前文件：

`yudao-framework/yudao-spring-boot-starter-web/src/main/resources/banner.txt`

需要修改：

- “芋道源码”和 `www.iocoder.cn`：替换为 `项目管理平台` 和实际的新项目地址；没有新地址时删除 URL。
- `${yudao.info.version}` 改为 `${pms.info.version}`。
- 旧 ASCII 图案可替换为新项目横幅，不影响运行。

### 8.2 Docker

当前文件：`yudao-server/Dockerfile`\
目标文件：`pms-server/Dockerfile`

- `/yudao-server` 工作目录可改为 `/pms-server`。
- `COPY ./target/yudao-server.jar app.jar` 必须改为 `COPY ./target/pms-server.jar app.jar`，与新的 `finalName` 一致。
- 端口如不变则无需修改。
- 如果修改工作目录，还要同步检查启动脚本、挂载路径和部署文档。

### 8.3 `.http` 测试文件

- 当前 `yudao-module-infra/src/main/java/cn/iocoder/yudao/module/infra/controller/admin/file/FileConfigController.http`
  - `ruoyi-vue-pro` 桶名按实际测试桶修改。
  - `http://test.yudao.iocoder.cn` 域名按实际测试环境修改。
- 当前 `yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/controller/admin/tenant/TenantController.http`
  - “芋道源码”“芋道”等示例名称可改为 `项目管理平台`。
  - `https://www.iocoder.cn` 按实际新地址修改或删除。

其余 `.http` 文件可通过全局搜索 `yudao|ruoyi|iocoder|芋道` 复查。测试数据的修改应与接口断言和实际环境保持一致。

### 8.4 BPMN 测试资源

目录：

`yudao-module-bpm/src/test/resources/bpmn/`

共 17 个 BPMN XML 的 `targetNamespace` 使用：

```text
http://www.yudao.iocoder.cn/bpm
```

这些主要是测试命名空间，通常不影响运行。若做品牌清理，应替换为新的明确命名空间，而不是简单拼成仍含旧域名的 `http://www.pms.iocoder.cn/bpm`；也可以为减少无意义差异而保留，并确认不会影响测试断言。

## 9. 建议修改：产品文案、文档和示例值

以下内容通常不影响编译运行，可按需要处理。

### 9.1 默认 Controller 提示

当前文件：

`yudao-server/src/main/java/cn/iocoder/yudao/server/controller/DefaultController.java`

“模块已禁用”提示包含：

- `yudao-module-bpm`
- `yudao-module-pay`
- `yudao-module-erp`
- `yudao-module-pms`
- 其他未引入模块名和 `doc.iocoder.cn` 链接

其中当前实际模块名应同步为 `pms-module-bpm` 等；未引入的外部或未来模块是否改名，应按其真实 artifactId 处理，不能仅因前缀替换而填写不存在的模块。原项目文档链接可保留为技术参考，或替换为当前项目文档地址。

### 9.2 Java 示例字符串

需检查的类型包括：

- `yudao.jpg`
- `process_yudao`
- `yudao@iocoder.cn`
- `yudaoyuanma`
- S3 桶名和测试路径中的 `yudao`、`ruoyi-vue-pro`
- 测试 SQL 异常中的 `ruoyi-vue-pro.xxx`
- OAuth 测试参数中的 `tenant=yudao`
- 表单测试数据中的 `{'yudao': 'yuanma'}`

这些字符串中，产品标识或项目示例值可按语义改为 `pms`；测试 SQL 异常信息里的数据库限定名 `ruoyi-vue-pro.xxx` 应随测试库改为 `pms-pro.xxx`。S3 桶名、路径、协议字段、租户编码和其他测试夹具不应机械替换，应根据实际环境、断言和测试语义逐项修改。

### 9.3 作者注释和历史链接

- 约 544 个 Java 文件包含“芋道”或“芋艿”，多数为 `@author 芋道源码`。
- 少量文件包含 `@author ruoyi`。
- 多个注释保留原项目 Issue、PR、Gitee、GitHub 链接。

建议保留原始作者和技术溯源信息；如需记录当前项目修改者，可追加 `@author` 或修改记录。不要为了品牌清理批量删除来源，也不要把“若依”在框架来源说明中的所有出现都替换成 `项目管理平台`。

### 9.4 README

文件：`README.md`

约 80 处旧名称或链接，主要包括：

- 原仓库 License 徽章
- 演示地址和文档
- 版本、仓库和迁移文档
- “芋道”及作者说明
- 架构图、相关项目和前端仓库
- 许可证说明
- RuoYi-Vue 来源说明
- 模块名称表
- 第三方组件文档中的旧站链接

建议直接重写为当前项目的介绍、环境要求、启动方式、模块说明和仓库地址，而不是逐条替换原项目宣传内容。

名称使用规则：

- 作为当前项目名、本地目录名、仓库名或文档项目标识的 `ruoyi-vue-pro`，改为 `project-management-service`。
- 中文产品展示名使用 `项目管理平台`，不要把英文仓库名直接当作中文标题的机械替换值。
- 指向 `YunaiV/ruoyi-vue-pro` 等上游仓库的徽章、来源链接和致谢可以保留；指向当前 fork 的克隆地址、徽章和仓库链接，应在远程仓库实际改名后改为 `LiDeqiang/project-management-service`（所有者或托管地址变化时以实际为准）。
- `LICENSE` 中的原版权行不属于 README 项目名替换范围，必须按第 10 节保留。

### 9.5 `.gitignore`

文件：`.gitignore:53`

```gitignore
/yudao-ui-app/unpackage/
```

只有后续加入对应 uni-app 前端时才需要同步修改，例如改为 `/pms-ui-app/unpackage/`；当前没有该目录，不影响后端运行。

## 10. 许可证和版权

文件：`LICENSE`

第 3 行：

```text
Copyright (c) 2021 ruoyi-vue-pro
```

原项目采用 MIT License。实施时应：

- 保留原作者版权声明和 MIT 许可文本；
- 可以追加当前项目或公司的版权、修改说明；
- **不要直接把原 Copyright 替换成 `pms-pro`、`project-management-service` 或 `项目管理平台` 后删除原声明**；
- README 中“不用保留 Copyright”等说法不能替代对实际许可证的合规判断，建议以 `LICENSE` 原文及相关法律意见为准。

## 11. 无需手工修改或应重新生成的内容

| 路径 | 处理方式 |
|---|---|
| `**/target/**` | 编译产物，执行 Maven clean 后重新生成，不要手工逐项修改 |
| 各模块 `.flattened-pom.xml` | flatten-maven-plugin 生成，且已被 `.gitignore` 忽略，不手工维护 |
| `.idea/**` | 本地 IDE 配置；重新导入 Maven 项目，必要时删除并重建运行配置 |
| `.context/index.md` | 之前生成的项目结构分析，含大量旧路径；可重新生成或删除，不影响程序 |
| 本地仓库目录 `D:\workspace\ruoyi-vue-pro` | **已完成（2026-12-23）**：已重命名为 `D:\workspace\project-management-service`，原目录已不存在，Git 仓库和当前分支可正常识别，未提交改动仍在。其他环境若需原地迁移，仍应关闭 IDE 和相关进程后操作；若使用 `ProjectReactor` 直接生成到目标目录，则无需再次重命名 |
| GitHub/Gitee 仓库名 | 目标仓库名为 `project-management-service`。由仓库所有者在代码托管平台完成改名，再同步本地 `origin`；数据库名 `pms-pro` 不用于远程仓库 |

当前 `origin` 指向用户自己的 GitHub fork：

```text
https://github.com/LiDeqiang/ruoyi-vue-pro.git
```

远程仓库改名为 `project-management-service` 属于仓库所有者在托管平台上的操作，不能通过源码批量替换完成。远程实际改名后，再执行：

```bash
git remote set-url origin https://github.com/LiDeqiang/project-management-service.git
git remote -v
```

如果实际所有者或托管平台不是上述地址，应使用真实的新 URL。**远程尚未改名前，不要仅因本地目录已重命名就修改 `origin`。** 本地目录改名也不会改变 Git 提交历史、分支或远程配置。

## 12. 项目自带改名工具及局限

文件：

`yudao-server/src/test/java/cn/iocoder/yudao/ProjectReactor.java`

关键位置：

- 第 37—40 行：原 `GROUP_ID`、`ARTIFACT_ID`、`PACKAGE_NAME`、`TITLE`
- 第 69—73 行：示例新值和新项目目录
- 第 113—125 行：遍历文件并排除 `target`、`.idea`、`.git` 等
- 第 144—148 行：替换 groupId、包名、artifact、类名前缀和标题
- 第 237—243 行：迁移包目录和文件名

如果使用该工具生成新项目，应保留第 37—40 行的旧值作为匹配基准，只修改“需要手动修改”的新值配置：

```java
String groupIdNew = "cn.iocoder.boot"; // groupId 保持不变
String artifactIdNew = "pms";
String packageNameNew = "cn.iocoder.pms";
String titleNew = "项目管理平台";
String projectBaseDirNew = "D:\\workspace\\project-management-service"; // 目标目录必须尚不存在；数据库名仍为 pms-pro
```

该工具可复制出一个新项目并完成基础替换，但不能直接视为完整方案，原因包括：

- 不会完整处理所有 `ruoyi`、数据库名和中文品牌变体；`pms-pro` 数据库名需要单独修改。
- 第 146—147 行的 `yudao` / `Yudao` 是全文件文本替换，可能把 `init.sql` 中的 `yudao_demo*` 表名、其他数据库标识以及 DO 中若存在的 `@TableName("yudao...")` 一并改成 `pms`，**违反“所有表名和 DO 表映射不变”的要求**。使用前必须排除或保护这些内容，执行后还要逐项还原并核对。
- 该工具还会改写 `rename.md` 中的旧名称映射，并可能改动 `LICENSE` 或上游链接中的品牌文本。应将 `rename.md`、`LICENSE` 加入排除/保护范围，或在生成后恢复；需要保留的作者注释和历史链接也要按第 9.3、10 节复查。
- 不会自动完成 SQL 存量 JSON、Quartz 数据和数据库迁移。
- 许可证版权和原作者信息需要单独处理。
- 外部 `cn.iocoder.*` 依赖及 `yudao-milo-*` 仍需逐个确认，不能全部替换。
- 不处理前端、IDE 运行配置、远程仓库和本地目录名。
- 它生成的是旁边的新目录，不是原地修改；使用前应先提交或备份当前工作区。
- 自动替换后仍需完成第 5、6、7、14 节的专项复查和验证。

## 13. 推荐实施顺序

1. **核对最终名称与范围**
   - 已确认 artifact/模块前缀使用 `pms`、类名前缀使用 `Pms`；表对应 DO 按例外规则保留类名。
   - 已确认数据库名改为 `pms-pro`，所有表名及对应 DO 的类名、`@TableName`、字段映射保持不变。
   - 已确认仓库、本地目录和文档项目名使用 `project-management-service`，与数据库名分开处理。
   - 已确认 `cn.iocoder.boot` 保持不变，以及许可证、原作者和上游链接的保留范围。

2. **备份并建立独立分支**
   - 确认当前未提交内容已提交或备份。
   - 不建议在未保存本地配置和数据库变更时直接批量替换。

3. **先处理 Maven 和目录**
   - 修改根 POM、依赖管理、各模块 POM。
   - 将 `yudao-*` 模块目录重命名为 `pms-*`。
   - `groupId` 保持 `cn.iocoder.boot`。
   - 暂时不要清理外部 `cn.iocoder.*` 或 `yudao-milo-*` 坐标。

4. **迁移 Java 包和类名**
   - 将包目录迁移到 `cn/iocoder/pms`。
   - 修改 package、import、全限定名字符串。
   - 将非 DO 的 `Yudao*` 类和文件重命名为 `Pms*`；表对应 DO 的类名、`@TableName` 和字段映射保持不变。

5. **同步所有资源注册**
   - `AutoConfiguration.imports`
   - `spring.factories`
   - 验证码 SPI
   - 日志配置和测试资源
   - BPMN、HTTP 文件按需处理

6. **修改 YAML 和配置键**
   - 同步 `pms.info.base-package`、`pms.info.version`、应用名和数据库连接。
   - 将所有 `yudao` 配置前缀及测试字符串改为 `pms`。
   - 检查多文档 YAML 中的两处配置段。

7. **处理数据库**
   - 全新库：创建 `pms-pro`，同步初始化 SQL 中的 Schema 说明和连接信息后导入。
   - 已有库：先备份，再通过导出导入等受支持方式迁移到 `pms-pro`；重点验证文件配置、Quartz、租户和菜单数据。
   - 只改数据库名，**不重命名、不删除任何表**，包括 `yudao_demo*`、`system_*`、`infra_*`、`bpm_*` 和 `QRTZ_*`。
   - 不修改 DO 类名、`@TableName`、字段和字段映射；不要编写表名迁移脚本。

8. **修改品牌文案和部署文件**
   - Swagger、横幅、验证码水印、README、Docker、默认提示等。
   - 替换示例域名、邮箱和桶名前确认实际值，不保留无效的新地址。

9. **清理生成物并重新导入 IDE**
   - 执行 Maven clean。
   - 删除旧 `target` 和 `.flattened-pom.xml` 生成物。
   - 重新导入 Maven 项目，检查启动类和运行配置。

10. **处理本地目录、README 和远程仓库**
    - 将 README 中当前项目的名称、克隆地址和模块说明更新为 `project-management-service` / 实际新仓库地址。
    - 本地根目录已于 2026-12-23 重命名为 `project-management-service`，本次无需再次操作。其他环境原地实施时，应在关闭 IDE 和相关进程后重命名；使用 `ProjectReactor` 生成到该目录时跳过此步。
    - 远程平台实际改名后更新 `origin` 并执行 `git remote -v` 核对；不要修改 `LICENSE` 中的原版权行。

## 14. 实施后的验证清单

- [ ] 全局搜索 `cn.iocoder.yudao`，确认只剩有意保留的兼容逻辑或历史文档。
- [ ] 全局搜索 `cn.iocoder.pms`，确认包目录、package、import 和配置中的全限定类名一致。
- [ ] 确认所有内部 Maven 坐标的 `groupId` 仍为 `cn.iocoder.boot`，没有误改外部依赖。
- [ ] 全局搜索 `yudao`、`Yudao`、`ruoyi`、`若依`、`芋道`、`iocoder.cn`，逐项确认属于已修改范围、外部依赖、测试夹具、保留表名、迁移工具旧常量、迁移文档或许可证/历史溯源保留项。`rename.md` 若继续保留，其中的旧名称是有意保留的映射说明，不应作为漏改处理。
- [ ] 检查所有 `AutoConfiguration.imports`、`spring.factories` 和验证码 SPI 指向的新类存在。
- [ ] 搜索旧配置键 `yudao.` 和 `${yudao.`，确认应迁移的位置均已改为 `pms.`。
- [ ] 执行 Maven 编译和测试，至少覆盖 system、infra、bpm、server 及 framework starter。
- [ ] 启动 `pms-server`，确认组件扫描、Mapper 扫描、自动配置和定时任务正常。
- [ ] 验证登录、验证码、租户、权限、Swagger、文件配置、WebSocket、BPM 等实际使用的功能。
- [ ] 对迁移到 `pms-pro` 的已有数据库，验证文件配置反序列化、文件上传下载和 Quartz 任务加载。
- [ ] 若修改应用名为 `pms-server`，检查日志文件、MQ 消费者组、Topic/Exchange 等是否符合部署预期。
- [ ] 确认所有 profile、从库、测试环境和部署环境的数据库连接均指向 `pms-pro` 或经确认的对应从库名称，没有残留旧主库名 `ruoyi-vue-pro`。
- [ ] 对比迁移前后的表清单，确认所有表名完全一致；检查改名差异中没有因批量替换产生的 `RENAME TABLE`、`DROP TABLE` 或表名变化。
- [ ] 检查 DO 差异，确认除包名、import 和必要的类型引用外，没有 DO 类名、`@TableName`、字段或字段映射变化。
- [ ] 检查 Docker 构建产物 `pms-server.jar`、工作目录和启动命令。
- [ ] 检查 README：当前项目名和自有仓库链接使用 `project-management-service`，中文标题使用 `项目管理平台`，上游来源与原版权声明仍保留。
- [x] 本地目录已于 2026-12-23 命名为 `project-management-service`，原目录不存在；已确认 Git 仓库根目录、`refactor/project-rename` 分支和未提交改动保持正常。
- [ ] 远程仓库改名后，`git remote -v` 与真实新地址一致；当前 `origin` 仍为 `https://github.com/LiDeqiang/ruoyi-vue-pro.git`。
- [ ] 检查前端项目中的 API 地址、租户名、系统标题、Logo、存储 key 和路由标题（如后续接入前端）。

## 15. 本次明确保留的旧标识与兼容项

完整执行 `yudao` → `pms`、`Yudao` → `Pms` 和包名迁移后，以下旧标识仍可能存在，不应为了“搜索结果为零”而全部清除：

- Maven `groupId`：`cn.iocoder.boot`。
- 外部依赖：`cn.iocoder.spring-ai`、`cn.iocoder.spring-ai-alibaba`、`cn.iocoder.ureport2`，以及后续可能引入的 `yudao-milo-*`。
- `LICENSE` 中的原版权声明和 MIT 许可文本。
- 原作者注释、RuoYi-Vue 来源说明、上游 Issue/PR 链接。
- 已有数据库中的历史数据、Quartz 二进制内容和文件配置旧类型名，除非已完成经过验证的数据迁移。
- **全部数据库表名**，包括 `system_*`、`infra_*`、`bpm_*`、`QRTZ_*` 和 `yudao_demo*`。
- **表对应 DO 的类名、`@TableName`、字段及字段映射**；仅包名和 import 随全局迁移变化。
- `LICENSE` 原版权行中的 `ruoyi-vue-pro`，以及上游仓库 URL、架构图片文件名等历史溯源标识；当前项目自己的 README 名称和链接应使用 `project-management-service`。
- 如果保留 `ProjectReactor`，其作为替换基准的旧 `GROUP_ID`、`ARTIFACT_ID`、`PACKAGE_NAME`、`TITLE` 常量仍需保留；旧值只用于识别迁移前内容。
- 如果保留 `rename.md`，其中用于说明映射关系的旧名称也会继续存在；迁移完成后可将其归档或删除，但不应据此误判源码仍未改名。
- 经确认无需调整的测试命名空间、协议字段和第三方测试夹具。

这些保留项应在全局搜索结果中逐项说明原因，而不是简单判定为改名遗漏。

## 16. 实施与验证记录（2026-12-23）

实施分支：`refactor/project-rename`。当前改动尚未提交。

### 16.1 已完成

- 内部 Maven 模块和目录由 `yudao-*` 改为 `pms-*`，`groupId` 保持 `cn.iocoder.boot`。
- 974 个 Java 文件的包声明与目录一致，包名迁移至 `cn.iocoder.pms`；32 个主代码 `Yudao*` 文件及 1 个测试文件已重命名为 `Pms*`。
- 自动配置导入、`spring.factories`、验证码 SPI、YAML 配置键、横幅、Docker、README 和数据库连接已同步。
- `sql/mysql/init.sql` 的 Schema 名改为 `pms-pro`，文件配置和 Quartz 中的类名同步为新包名。
- 68 个 SQL `CREATE TABLE` 名称及顺序与修改前完全一致；34 个 `@TableName` 值完全一致；31 个 DO 文件 basename 集合不变。
- `LICENSE`、原作者注释、上游 URL 和 `ProjectReactor` 的旧匹配常量按保留规则处理。
- 本地目录已于 2026-12-23 由 `D:\workspace\ruoyi-vue-pro` 重命名为 `D:\workspace\project-management-service`；`origin` 仍为 `https://github.com/LiDeqiang/ruoyi-vue-pro.git`，待远程平台实际改名后更新。

### 16.2 编译结果

- `mvn clean compile -DskipTests`：**通过**，20 个 reactor 模块全部 SUCCESS。
- `mvn test-compile -DskipTests`：**通过**，包括 `pms-server` 的测试源码；撤回无关测试修改后再次执行仍为 BUILD SUCCESS。
- `mvn package -DskipTests`：**通过**，Spring Boot repackage 成功，生成 `pms-server/target/pms-server.jar`。

### 16.3 测试结果

- 各 framework starter：在执行到的 reactor 中通过。
- `pms-module-infra`：首轮共运行 146 个测试，出现 2 个失败、1 个错误、13 个跳过；排除两个问题测试类后，其余 125 个测试全部通过，13 个跳过。
- `pms-module-system`：**268 个测试全部通过**。
- `pms-module-bpm`：422 个测试中 4 个失败、3 个错误，其余通过；独立运行 4 个问题测试类时，同样的 7 个问题可复现。
- `pms-server`：测试源码编译通过；该模块没有以 `*Test` 命名的测试类。

未通过的测试如下：

| 模块 / 测试类 | 问题 |
|---|---|
| `FileTypeUtilsTest` | 2 个断言期望 `IOException`，实际为 Hutool `IORuntimeException` |
| `SftpFileClientStreamTest` | Mockito 无法 mock `ChannelSftp`，含 `MalformedParametersException` |
| `BpmTaskSignFlowableTest` | 2 个评论数量断言 `expected: <1> but was: <0>` |
| `BpmFormServiceTest` | 2 个重复字段校验未按预期抛出 `ServiceException` |
| `BpmProcessInstanceUpdateServiceImplTest` | 1 个 Flowable 查询 mock 发生 `ClassCastException` |
| `BpmTaskUpdateServiceImplTest` | 2 个 Flowable 查询 mock 发生 `ClassCastException` |

上述测试及 BPM 被测 `BpmFormServiceImpl` 经对比仅包含预期的包名/类名迁移，没有业务逻辑改动。

**基线复核结论：**已在改名前的 `HEAD`（`0b10766`）独立副本上运行相同测试。infra 的 2 个 `FileTypeUtilsTest` 断言失败和 1 个 `SftpFileClientStreamTest` Mockito 错误原样存在；BPM 的 4 个断言失败和 3 个 `ClassCastException` 也原样存在。因此这 10 个失败均为改名前已有问题，**没有发现由本次改名导致的测试失败**。按当前范围要求，不再修改这些无关的业务逻辑或测试；临时尝试的异常处理、mock 修复和 `@Disabled` 已全部撤回，相关文件恢复为仅含预期改名差异。

### 16.4 数据库只读核对

使用本机 MySQL 连接进行了只读查询，未执行建库、迁移、更新或删除：

- `pms-pro` 与 `ruoyi-vue-pro` 均存在，各有 89 张基础表，表名及顺序完全一致。
- `pms-pro.infra_file_config` 的 12 条记录均使用 `cn.iocoder.pms` 包名；旧库对应 12 条仍为 `cn.iocoder.yudao`。
- `pms-pro.QRTZ_JOB_DETAILS` 的 11 条任务均使用 `cn.iocoder.pms.framework.quartz.core.handler.JobHandlerInvoker`。

这证明目标库的表结构清单和已持久化类名与改名范围一致，但不等同于完成文件上传下载、Quartz 执行或业务流程的运行时验证。

### 16.5 尚未进行的运行验证及远程操作

本次未执行数据库迁移，也未重启或操作正在运行的 `pms-server`。登录、验证码、文件上传下载、Quartz 和 BPM 的实际运行行为仍需在独立测试环境验证；SQL 和数据库只读核对不能替代这些运行时测试。

本地目录改名已完成。2026-12-23 首次执行 `mv /d/workspace/ruoyi-vue-pro /d/workspace/project-management-service` 时曾因进程占用返回 `Device or resource busy`，随后已完成目录迁移并从新路径恢复当前会话。改名后核对结果：

- `git rev-parse --show-toplevel` 输出 `D:/workspace/project-management-service`。
- 原目录 `D:\workspace\ruoyi-vue-pro` 已不存在。
- 当前分支仍为 `refactor/project-rename`，未提交改动仍在。
- `origin` 仍指向 `https://github.com/LiDeqiang/ruoyi-vue-pro.git`，本次未修改远程配置。

远程仓库需由仓库所有者在平台改名为 `project-management-service` 后，再按第 11 节更新 `origin`；远程改名与本地目录改名互不影响。
