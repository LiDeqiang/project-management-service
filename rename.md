# 项目改名修改清单

> 扫描日期：2026-12-23  
> 当前阶段：仅分析并整理修改范围，**尚未修改任何源码、POM、配置或 SQL**。  
> 扫描范围：排除 `.git`、`target`、`.idea`、`.context`、`.claude` 等生成或本地目录。

## 1. 改名前需要确定的新名称

建议先确定以下映射。本文使用占位符表示，不替项目决定新名称：

| 旧值 | 建议新值 | 用途 |
|---|---|---|
| `yudao` | `<artifact-prefix>`，例如 `pm` | Maven artifact、模块目录、配置前缀、应用名 |
| `Yudao` | `<ClassPrefix>`，例如 `Pm` | Java 类名前缀 |
| `cn.iocoder.boot` | `<maven-group-id>`，例如 `com.example.pm` | Maven `groupId` |
| `cn.iocoder.yudao` | `<java-package>`，例如 `com.example.pm` | Java 包名 |
| `ruoyi-vue-pro` | `<repository-or-database-name>`，例如 `project-manager` | 数据库名、仓库名、文档名称 |
| `芋道管理系统`、`芋道快速开发平台`、`芋道源码`、`若依` | `<中文产品名>` | 品牌文案、水印、Swagger、初始化数据、作者注释 |

说明：

- Maven `groupId` 与 Java 包名可以不同，不要求强制一致。
- 如果只改产品显示名称，可以保留 `cn.iocoder.yudao` 包名、`yudao-*` 模块名和 `yudao:` 配置前缀，风险会小很多。
- 如果彻底修改配置前缀 `yudao`，必须同步修改所有 `@ConfigurationProperties`、`@Value`、`@ConditionalOnProperty`、YAML、测试配置和横幅变量。

## 2. 扫描结果概览

- 共发现约 **974 个 Java 文件**包含 `cn.iocoder.yudao`，需要迁移包目录、包声明、import 和字符串中的全限定类名。
- 其中约 **544 个 Java 文件**包含“芋道”或“芋艿”，多数是 `@author` 注释，不影响运行，可单独决定是否清理。
- 共有 **33 个 `Yudao*.java` 源文件**，需要决定是否同步重命名类和文件名。
- 共 **20 个 `pom.xml`** 包含旧 Maven 坐标、旧模块名或原项目链接。
- 有 **10 个自动配置导入文件**、**2 个 `spring.factories`**、**2 个验证码 SPI 文件**需要同步全限定类名。
- `sql/mysql/init.sql` 中存在旧数据库名、品牌数据、文件客户端类名、Quartz 类名、演示表名和旧图片域名。
- 当前工作区没有前端工程；前端系统名、Logo、浏览器标题等不在本次扫描范围内。

## 3. 必须修改：Maven 与模块目录

### 3.1 根 POM

文件：`pom.xml`

需要修改：

- 第 6 行：`<groupId>cn.iocoder.boot</groupId>`
- 第 7 行：根 `<artifactId>yudao</artifactId>`
- 第 10—19 行：`<modules>` 中的模块目录名
- 第 22 行：`<description>芋道项目基础脚手架</description>`
- 第 23 行：原项目 `<url>`，按需替换为新项目地址
- 第 43—47 行：`yudao-dependencies` 的内部依赖坐标

### 3.2 需要重命名的模块目录

以下目录名和对应 `artifactId` 应保持一致：

- `yudao-dependencies`
- `yudao-framework`
- `yudao-server`
- `yudao-module-system`
- `yudao-module-infra`
- `yudao-module-bpm`

`yudao-framework` 下还有 13 个子模块：

- `yudao-common`
- `yudao-spring-boot-starter-biz-data-permission`
- `yudao-spring-boot-starter-biz-ip`
- `yudao-spring-boot-starter-biz-tenant`
- `yudao-spring-boot-starter-excel`
- `yudao-spring-boot-starter-job`
- `yudao-spring-boot-starter-mq`
- `yudao-spring-boot-starter-mybatis`
- `yudao-spring-boot-starter-protection`
- `yudao-spring-boot-starter-redis`
- `yudao-spring-boot-starter-security`
- `yudao-spring-boot-starter-test`
- `yudao-spring-boot-starter-web`

### 3.3 所有需要检查的 POM

共 20 个：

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

- 自身 `<groupId>`、`<artifactId>`
- `<parent>` 坐标
- 内部模块依赖的 `<groupId>`、`<artifactId>`
- `yudao-dependencies` 中内部模块的依赖管理
- `<description>`、`<url>` 等品牌或原仓库信息

重点文件：

- `yudao-server/pom.xml:12`：`<artifactId>yudao-server</artifactId>`
- `yudao-server/pom.xml:59`：`<finalName>${project.artifactId}</finalName>`，修改 artifact 后构建产物名称会自动变化
- `yudao-dependencies/pom.xml`：集中维护全部内部 starter 和模块坐标，不能遗漏

### 3.4 不应盲目替换的外部 Maven 坐标

以下 `cn.iocoder.*` 是外部依赖，不应随项目包名一起替换：

- `cn.iocoder.spring-ai`
- `cn.iocoder.spring-ai-alibaba`
- `cn.iocoder.ureport2`

当前 POM 中未发现实际的 `yudao-milo` 依赖，但 `ProjectReactor` 已包含对 `yudao-milo` 外部坐标的保护。后续合并其他模块时仍需检查。

## 4. 必须修改：Java 包名、类名与字符串

### 4.1 Java 包根目录

各模块的以下目录需要迁移到新包路径：

```text
src/main/java/cn/iocoder/yudao
src/test/java/cn/iocoder/yudao
```

涉及：

- `yudao-framework` 下全部子模块的主代码和测试代码
- `yudao-module-system`
- `yudao-module-infra`
- `yudao-module-bpm`
- `yudao-server`

每个 Java 文件需同步：

- `package` 声明
- `import`
- 同模块中的全限定类名
- Javadoc、字符串、注解和配置值里的旧包名
- 测试资源、SPI、自动配置文件中的类名

### 4.2 启动类与扫描包

文件：

`yudao-server/src/main/java/cn/iocoder/yudao/server/YudaoServerApplication.java`

需要修改：

- 包名、类名、文件名
- 第 15 行：`${yudao.info.base-package}` 注释
- 第 16 行：`scanBasePackages` 中的两个 `${yudao.info.base-package}`
- 第 17、24、25 行：启动类类名引用
- 第 13、20—31 行：作者和原教程链接，可按需清理

文件：

`yudao-framework/yudao-spring-boot-starter-mybatis/src/main/java/cn/iocoder/yudao/framework/mybatis/config/YudaoMybatisAutoConfiguration.java`

- 第 43 行：`@MapperScan(value = "${yudao.info.base-package}", ...)`
- 类名和文件名如更换，还需同步自动配置导入文件。

### 4.3 `Yudao` 前缀类

可通过以下文件模式获得完整列表：

```text
**/src/main/java/**/Yudao*.java
**/src/test/java/**/Yudao*.java
```

主要包括：

- `YudaoServerApplication`
- `YudaoWebAutoConfiguration`
- `YudaoSecurityAutoConfiguration`
- `YudaoMybatisAutoConfiguration`
- `YudaoDataSourceAutoConfiguration`
- `YudaoRedisAutoConfiguration`
- `YudaoCacheAutoConfiguration`
- `YudaoCacheProperties`
- `YudaoTenantAutoConfiguration`
- `YudaoDataPermissionAutoConfiguration`
- `YudaoDeptDataPermissionAutoConfiguration`
- `YudaoFileAutoConfiguration`
- `YudaoCaptchaConfiguration`
- `YudaoQuartzAutoConfiguration`
- `YudaoAsyncAutoConfiguration`
- `YudaoRabbitMQAutoConfiguration`
- `YudaoRedisMQProducerAutoConfiguration`
- `YudaoRedisMQConsumerAutoConfiguration`
- `YudaoApiSignatureAutoConfiguration`
- `YudaoRateLimiterConfiguration`
- `YudaoIdempotentConfiguration`
- `YudaoLock4jConfiguration`
- `YudaoApiEncryptAutoConfiguration`
- `YudaoJacksonAutoConfiguration`
- `YudaoSwaggerAutoConfiguration`
- `YudaoXssAutoConfiguration`
- `YudaoApiLogAutoConfiguration`
- `YudaoOperateLogConfiguration`
- `YudaoWebSecurityConfigurerAdapter`
- `YudaoSqlInjector`
- 其他测试及自动配置类

如果保留这些类名，只迁移包名，也可以运行；但旧品牌会保留在代码和自动配置注册信息中。

## 5. 必须修改：Spring SPI 与资源注册

### 5.1 10 个自动配置导入文件

各 starter 的：

```text
src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

涉及模块：

- `yudao-spring-boot-starter-biz-data-permission`
- `yudao-spring-boot-starter-biz-tenant`
- `yudao-spring-boot-starter-excel`
- `yudao-spring-boot-starter-job`
- `yudao-spring-boot-starter-mq`
- `yudao-spring-boot-starter-mybatis`
- `yudao-spring-boot-starter-protection`
- `yudao-spring-boot-starter-redis`
- `yudao-spring-boot-starter-security`
- `yudao-spring-boot-starter-web`

文件中的每一行都是自动配置类全限定名。包名或类名变化后必须同步，否则对应自动配置可能不生效。

### 5.2 2 个 `spring.factories`

- `yudao-framework/yudao-spring-boot-starter-biz-tenant/src/main/resources/META-INF/spring.factories`
  - `TenantKafkaEnvironmentPostProcessor` 的全限定名
- `yudao-framework/yudao-spring-boot-starter-mybatis/src/main/resources/META-INF/spring.factories`
  - `IdTypeEnvironmentPostProcessor` 的全限定名

### 5.3 2 个验证码 SPI 文件

文件名属于第三方验证码组件接口，**只改文件内容中的实现类名，不需要改文件名**：

- `yudao-module-system/src/main/resources/META-INF/services/com.anji.captcha.service.CaptchaService`
  - 当前内容：`cn.iocoder.yudao.module.system.framework.captcha.core.PictureWordCaptchaServiceImpl`
- `yudao-module-system/src/main/resources/META-INF/services/com.anji.captcha.service.CaptchaCacheService`
  - 当前内容：`cn.iocoder.yudao.module.system.framework.captcha.core.RedisCaptchaServiceImpl`

### 5.4 MyBatis 资源

当前快照未发现 MyBatis `*Mapper.xml`，因此不存在此类 XML 的 namespace、resultType 批量改名工作。

但以下配置仍需同步：

- `application.yaml`
- 三个模块的 `application-unit-test.yaml`
- `type-aliases-package`
- `${yudao.info.base-package}` 及其配置键（如果修改配置前缀）

## 6. 必须修改或确认：应用配置

### 6.1 主配置

文件：`yudao-server/src/main/resources/application.yaml`

| 行号附近 | 配置内容 | 处理方式 |
|---|---|---|
| 3 | `spring.application.name: yudao-server` | 改为新应用名；同时影响日志文件名、MQ 分组等 |
| 79 | `mybatis-plus.type-aliases-package` | 同步新包名和配置键 |
| 111 | `aj.captcha.water-mark: 芋道源码` | 改为新品牌或按需要关闭水印 |
| 204 | `spring.ai.mcp.server.name: yudao-mcp-server` | 可选修改 MCP 服务名 |
| 219、326 | 两处顶层 `yudao:` | 若改配置前缀，两处都要改 |
| 321 | `index-prefix: yudao_ai1_knowledge` | 可选修改 ES 索引前缀；已有数据需考虑迁移 |
| 329 | `yudao.info.base-package: cn.iocoder.yudao` | 必须同步新包名 |
| 332 | `yudao.web.admin-ui.url` | 改为新前端地址 |
| 382 | `yudao.swagger.title: 芋道快速开发平台` | 改为新产品名 |
| 383—388 | Swagger 描述、版本变量、URL、邮箱、许可证地址 | 按新项目信息修改 |
| 390 | `yudao.codegen.base-package` | 同步代码生成默认包名 |

注意：文件中 `yudao:` 出现于多个 YAML 文档段，不能只改其中一处。

### 6.2 本地环境配置

文件：`yudao-server/src/main/resources/application-local.yaml`

需要检查：

- 第 51—59 行：MySQL、PostgreSQL、SQL Server、DM、HighGo 等示例连接中的 `ruoyi-vue-pro`、`RUOYI_VUE_PRO`
- 第 72 行：从库数据库名 `ruoyi-vue-pro-jdk8`
- 第 77、88 行：注释中的 TDengine、IoTDB 数据库名
- 第 200—222 行：MyBatis 日志级别的 `cn.iocoder.yudao.*` 包名
- 第 258 行起：`yudao:` 自定义配置段
- 第 255、257 行附近：“芋道”注释

数据库密码、第三方密钥等环境相关内容不属于品牌改名范围，本文不复制这些敏感值；实施时也不应把真实密钥写入公开文档或提交到仓库。

### 6.3 开发环境配置

文件：`yudao-server/src/main/resources/application-dev.yaml`

需要检查：

- 第 50、55 行：主库、从库 URL 中的 `ruoyi-vue-pro`
- 第 60、71 行：注释中的时序数据库名
- 第 202 行起：`yudao:` 自定义配置段
- 第 199、201 行附近：“芋道”注释

### 6.4 单元测试配置

以下三个文件均需同步 `spring.datasource.name: ruoyi-vue-pro`、`yudao.info.base-package` 和包名：

- `yudao-module-system/src/test/resources/application-unit-test.yaml`
- `yudao-module-infra/src/test/resources/application-unit-test.yaml`
- `yudao-module-bpm/src/test/resources/application-unit-test.yaml`

其中 infra、bpm 配置还包含 `type-aliases-package`。

### 6.5 如果修改 `yudao` 配置前缀

除 YAML 外，还必须修改以下 Java 配置键及相关测试：

| 文件（相对各模块 `src/main/java` 下） | 配置键 |
|---|---|
| `cn/iocoder/yudao/framework/redis/config/YudaoCacheProperties.java` | `yudao.cache` |
| `cn/iocoder/yudao/framework/web/config/WebProperties.java` | `yudao.web` |
| `cn/iocoder/yudao/framework/swagger/config/SwaggerProperties.java` | `yudao.swagger` |
| `cn/iocoder/yudao/framework/security/config/SecurityProperties.java` | `yudao.security` |
| `cn/iocoder/yudao/framework/tenant/config/TenantProperties.java` | `yudao.tenant` |
| `cn/iocoder/yudao/framework/tenant/config/YudaoTenantAutoConfiguration.java` | `yudao.tenant.enable` |
| `cn/iocoder/yudao/framework/tenant/core/util/TenantUtils.java` | `yudao.tenant.enable` |
| `cn/iocoder/yudao/framework/xss/config/XssProperties.java` | `yudao.xss` |
| `cn/iocoder/yudao/framework/xss/config/YudaoXssAutoConfiguration.java` | `yudao.xss.enable` |
| `cn/iocoder/yudao/framework/encrypt/config/ApiEncryptProperties.java` | `yudao.api-encrypt` |
| `cn/iocoder/yudao/framework/encrypt/config/YudaoApiEncryptAutoConfiguration.java` | `yudao.api-encrypt.enable` |
| `cn/iocoder/yudao/framework/apilog/config/YudaoApiLogAutoConfiguration.java` | `yudao.access-log` |
| `cn/iocoder/yudao/framework/web/config/YudaoWebAutoConfiguration.java` | `yudao.demo` |
| `cn/iocoder/yudao/module/system/service/auth/AdminAuthServiceImpl.java` | `${yudao.captcha.enable:true}` |
| `cn/iocoder/yudao/module/bpm/framework/flowable/config/BpmHttpRequestProperties.java` | `yudao.bpm.http-request` |
| `cn/iocoder/yudao/framework/mybatis/config/YudaoMybatisAutoConfiguration.java` | `${yudao.info.base-package}` |
| `cn/iocoder/yudao/server/YudaoServerApplication.java` | `${yudao.info.base-package}` |

还需搜索所有测试中的相同字符串，例如 `TenantUtilsTest`。

**为降低风险，可以只改 Java 包和 Maven 模块，保留 `yudao:` 配置前缀。**

## 7. 必须检查：SQL 与已有数据库

文件：`sql/mysql/init.sql`

这是当前唯一的初始化 SQL，约 4.25 MB。它同时包含表结构、初始化数据和演示数据，不能只做简单文本替换后就认为数据库迁移完成。

### 7.1 数据库名

旧值：`ruoyi-vue-pro`，以及注释或其他数据库示例中的 `RUOYI_VUE_PRO`、`ruoyi_vue_pro`。

出现位置包括：

- 第 16 行文件头 `Source Schema`
- 第 10443、10774 行附近的导出信息
- 第 10723 行附近的执行说明
- 第 11398 行附近的表结构注释

该 SQL 没有完整的 `CREATE DATABASE` 语句。若修改 JDBC 连接中的数据库名，需要先创建新数据库，再导入 SQL。

### 7.2 文件客户端 JSON 中的类名

`infra_file_config.config` 的 `@class` 保存了旧全限定类名，涉及：

- `DBFileClientConfig`
- `S3FileClientConfig`
- `LocalFileClientConfig`
- `SftpFileClientConfig`

源码映射位置：

- `yudao-module-infra/src/main/java/cn/iocoder/yudao/module/infra/framework/file/core/client/FileClientConfig.java:18-24`
- `yudao-module-infra/src/main/java/cn/iocoder/yudao/module/infra/dal/dataobject/file/FileConfigDO.java:80-110`

注意：

- `FileClientConfig` 使用 `@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "@class")`。
- `FileConfigDO` 已有按简单类名兼容老版本包路径的解析逻辑。
- 如果修改类名或包名，应保留旧类型名兼容，或提供明确的存量 JSON 迁移。
- 沿用已有数据库时，必须实际验证文件配置读取、上传和下载。

### 7.3 Quartz 中的类名和序列化数据

`QRTZ_JOB_DETAILS` 中存在：

```text
cn.iocoder.yudao.framework.quartz.core.handler.JobHandlerInvoker
```

同时 `JOB_DATA` 是二进制序列化内容。处理建议：

- 不要直接替换十六进制 `JOB_DATA`。
- 优先在迁移前暂停任务，迁移后重新创建或通过管理界面维护任务。
- 沿用旧库时检查任务是否能正常加载和执行。

### 7.4 品牌、演示数据和外部链接

旧品牌或旧域名主要分布在：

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

全新部署时，可以在初始化 SQL 中清理这些演示数据；已有数据库应编写增量 `UPDATE` 或数据迁移脚本，**不要重新执行 `init.sql` 覆盖现有业务数据**。

### 7.5 `yudao_demo*` 表不是统一业务表前缀

只有以下演示表使用 `yudao_` 前缀：

- `yudao_demo01_contact`
- `yudao_demo02_category`
- `yudao_demo03_course`
- `yudao_demo03_grade`
- `yudao_demo03_student`

核心表主要是 `system_*`、`infra_*`、`bpm_*`、`QRTZ_*`。**不需要因为项目改名而批量修改所有核心表名**。

如果项目不需要代码生成示例，建议直接删除这些 demo 表及其示例代码；如果保留并改名，则必须同步实体 `@TableName`、Mapper、SQL、菜单和代码生成配置。当前主代码中未发现 `@TableName("yudao...")`，这些表演示代码可能已被裁剪，需结合实际功能确认。

## 8. 建议修改：启动横幅、Docker、HTTP 测试和 BPMN

### 8.1 启动横幅

文件：

`yudao-framework/yudao-spring-boot-starter-web/src/main/resources/banner.txt`

需要修改：

- 第 1 行：“芋道源码”和 `www.iocoder.cn`
- 第 2 行：`${yudao.info.version}`，若配置前缀变化需同步
- 第 5—17 行：旧 ASCII 图案，可替换为新项目横幅

### 8.2 Docker

文件：`yudao-server/Dockerfile`

- 第 6—7 行：`/yudao-server` 工作目录
- 第 9 行：`COPY ./target/yudao-server.jar app.jar`，必须与新的 `finalName` 一致
- 第 20 行端口如不变则无需修改

### 8.3 `.http` 测试文件

- `yudao-module-infra/src/main/java/cn/iocoder/yudao/module/infra/controller/admin/file/FileConfigController.http`
  - `ruoyi-vue-pro` 桶名
  - `http://test.yudao.iocoder.cn` 域名
- `yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/controller/admin/tenant/TenantController.http`
  - “芋道源码”“芋道”
  - `https://www.iocoder.cn`

其余 `.http` 文件可通过全局搜索 `yudao|ruoyi|iocoder|芋道` 复查。

### 8.4 BPMN 测试资源

目录：

`yudao-module-bpm/src/test/resources/bpmn/`

共 17 个 BPMN XML 的 `targetNamespace` 使用：

```text
http://www.yudao.iocoder.cn/bpm
```

这些主要是测试命名空间，通常不影响运行；做品牌清理时可统一替换，也可保留以减少无意义差异。

## 9. 建议修改：产品文案、文档和示例值

以下内容通常不影响编译运行，可按需要处理：

### 9.1 默认 Controller 提示

文件：

`yudao-server/src/main/java/cn/iocoder/yudao/server/controller/DefaultController.java`

第 24—120 行的“模块已禁用”提示包含：

- `yudao-module-bpm`
- `yudao-module-pay`
- `yudao-module-erp`
- `yudao-module-pms`
- 其他未引入模块名和 `doc.iocoder.cn` 链接

如模块前缀已修改，这些提示也应同步；否则可能误导开发者。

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

其中部分只是测试夹具或示例值，不应机械替换，应根据断言和测试语义逐项修改。

### 9.3 作者注释和历史链接

- 约 544 个 Java 文件包含“芋道”或“芋艿”，多数为 `@author 芋道源码`。
- 少量文件包含 `@author ruoyi`。
- 多个注释保留原项目 Issue、PR、Gitee、GitHub 链接。

建议保留有技术溯源价值的原始链接；作者信息可追加修改者，不建议为了品牌清理而破坏历史出处。

### 9.4 README

文件：`README.md`

约 80 处旧名称或链接，主要包括：

- 第 4 行：原仓库 License 徽章
- 第 18—22 行：演示地址和文档
- 第 28—34 行：版本、仓库和迁移文档
- 第 38—40 行：“芋道”及作者说明
- 第 80—101 行：架构图、相关项目和前端仓库
- 第 107 行：许可证说明
- 第 127、133 行：架构图和 RuoYi-Vue 来源说明
- 第 381—401 行：模块名称表
- 第 410 行以后：第三方组件文档中的旧站链接

建议直接重写为当前项目的介绍、环境要求、启动方式、模块说明和仓库地址，而不是逐条替换原项目宣传内容。

### 9.5 `.gitignore`

文件：`.gitignore:53`

```gitignore
/yudao-ui-app/unpackage/
```

只有后续加入对应 uni-app 前端时才需要同步修改；当前没有该目录，不影响后端运行。

## 10. 许可证和版权

文件：`LICENSE`

第 3 行：

```text
Copyright (c) 2021 ruoyi-vue-pro
```

原项目采用 MIT License。实施时应：

- 保留原作者版权声明和 MIT 许可文本；
- 可以追加当前项目或公司的版权、修改说明；
- **不要直接把原 Copyright 替换成新项目名后删除原声明**；
- README 中“不用保留 Copyright”等说法不能替代对实际许可证的合规判断，建议以 `LICENSE` 原文及相关法律意见为准。

## 11. 无需手工修改或应重新生成的内容

| 路径 | 处理方式 |
|---|---|
| `**/target/**` | 编译产物，执行 Maven clean 后重新生成，不要手工逐项修改 |
| 各模块 `.flattened-pom.xml` | flatten-maven-plugin 生成，且已被 `.gitignore` 忽略，不手工维护 |
| `.idea/**` | 本地 IDE 配置；重新导入 Maven 项目，必要时删除并重建运行配置 |
| `.context/index.md` | 之前生成的项目结构分析，含大量旧路径；可重新生成或删除，不影响程序 |
| 本地仓库目录 `D:\workspace\ruoyi-vue-pro` | 关闭 IDE 和相关进程后，在文件系统中重命名 |
| GitHub/Gitee 仓库名 | 在代码托管平台修改，并同步本地 `origin` 远程 URL |

当前 `origin` 指向用户自己的 GitHub  fork：

```text
https://github.com/LiDeqiang/ruoyi-vue-pro.git
```

是否修改远程仓库名和地址由仓库所有者决定，不属于源码批量替换范围。

## 12. 项目自带改名工具及局限

文件：

`yudao-server/src/test/java/cn/iocoder/yudao/ProjectReactor.java`

关键位置：

- 第 37—40 行：原 `GROUP_ID`、`ARTIFACT_ID`、`PACKAGE_NAME`、`TITLE`
- 第 69—73 行：示例新值和新项目目录
- 第 113—125 行：遍历文件并排除 `target`、`.idea`、`.git` 等
- 第 144—148 行：替换 groupId、包名、artifact、类名前缀和标题
- 第 237—243 行：迁移包目录和文件名

该工具可复制出一个新项目并完成基础替换，但不能直接视为完整方案，原因包括：

- 新值目前是示例：`cn.star.gg`、`star`、`cn.start.pp`、`土豆管理系统`。
- 不会完整处理所有 `ruoyi`、数据库名和中文品牌文案。
- 不会自动完成 SQL 存量 JSON、Quartz 数据和数据库迁移。
- 许可证版权需要单独处理。
- 外部 `cn.iocoder.*` 依赖仍需逐个确认，不能全部替换。
- 不处理前端、IDE 运行配置、远程仓库和本地目录名。
- 它生成的是旁边的新目录，不是原地修改；使用前应先提交或备份当前工作区。

可以将其作为自动化实施的起点，但执行后仍需按本文清单逐项复查。

## 13. 推荐实施顺序

1. **确定名称与范围**
   - 中文产品名
   - Maven groupId
   - Java 包名
   - artifact/模块前缀
   - 是否修改配置前缀
   - 是否修改数据库名、演示表和作者注释

2. **备份并建立独立分支**
   - 确认当前未提交内容已提交或备份。
   - 不建议在未保存本地配置和数据库变更时直接批量替换。

3. **先处理 Maven 和目录**
   - 修改根 POM、依赖管理、各模块 POM。
   - 重命名模块目录。
   - 暂时不要清理外部 `cn.iocoder.*` 依赖。

4. **迁移 Java 包和类名**
   - 移动包目录。
   - 修改 package、import、全限定名字符串。
   - 按需重命名 `Yudao*` 类和文件。

5. **同步所有资源注册**
   - `AutoConfiguration.imports`
   - `spring.factories`
   - 验证码 SPI
   - 日志配置和测试资源
   - BPMN、HTTP 文件按需处理

6. **修改 YAML 和配置键**
   - 先同步 `base-package`、应用名、数据库连接。
   - 若修改 `yudao` 配置前缀，全局同步 Java 与测试中的配置键。

7. **处理数据库**
   - 全新库：修改初始化 SQL 后导入。
   - 已有库：备份并编写增量迁移，重点处理文件配置、Quartz、租户和菜单数据。
   - 不盲目重命名 `system_*`、`infra_*`、`bpm_*` 核心表。

8. **修改品牌文案和部署文件**
   - Swagger、横幅、验证码水印、README、Docker、默认提示等。

9. **清理生成物并重新导入 IDE**
   - 执行 Maven clean。
   - 删除旧 `target` 和 `.flattened-pom.xml` 生成物。
   - 重新导入 Maven 项目，检查启动类和运行配置。

## 14. 实施后的验证清单

- [ ] 全局搜索 `cn.iocoder.yudao`，确认只剩有意保留的兼容逻辑或历史文档。
- [ ] 全局搜索 `cn.iocoder.boot`，确认没有误改外部依赖。
- [ ] 全局搜索 `yudao`、`Yudao`、`ruoyi`、`若依`、`芋道`、`iocoder.cn`，逐项确认保留或修改。
- [ ] 检查所有 `AutoConfiguration.imports`、`spring.factories` 和验证码 SPI 指向的新类存在。
- [ ] 执行 Maven 编译和测试，至少覆盖 system、infra、bpm、server 及 framework starter。
- [ ] 启动 `yudao-server`，确认组件扫描、Mapper 扫描、自动配置和定时任务正常。
- [ ] 验证登录、验证码、租户、权限、Swagger、文件配置、WebSocket、BPM 等实际使用的功能。
- [ ] 若沿用旧数据库，验证文件配置反序列化、文件上传下载和 Quartz 任务加载。
- [ ] 若修改应用名，检查日志文件、MQ 消费者组、Topic/Exchange 等是否符合部署预期。
- [ ] 若修改数据库名，确认所有 profile、从库、测试环境和部署环境连接信息一致。
- [ ] 检查 Docker 构建产物名称、工作目录和启动命令。
- [ ] 检查前端项目中的 API 地址、租户名、系统标题、Logo、存储 key 和路由标题（如后续接入前端）。

## 15. 最小改动方案（仅换产品显示名称）

如果暂时不追求技术标识全部改名，可以只处理：

1. `spring.application.name`
2. Swagger 标题、描述、联系方式和许可证地址
3. `banner.txt`
4. 验证码水印
5. `README.md`
6. `init.sql` 或现有数据库中的租户、部门、用户昵称、菜单外链等展示数据
7. 后续前端工程的系统名称、Logo、页脚、浏览器标题

同时明确保留：

- `cn.iocoder.yudao` Java 包名
- `cn.iocoder.boot` Maven groupId
- `yudao-*` Maven 模块名和目录名
- `yudao:` 配置前缀
- 原数据库名和核心表名

该方案不能消除源码中的旧技术标识，但启动、编译和数据兼容风险最低。
