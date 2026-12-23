# 项目索引

- 扫描日期：2026-12-22
- 扫描方式：静态读取 Maven 配置、Java 源码、资源文件与 SQL 文件名；未执行构建、测试，也未连接数据库或中间件。
- 路径均相对于仓库根目录。行号对应当前工作区文件。
- 当前工作区是一个 Maven 多模块的 Java 后端。启动模块只有 `yudao-server`，业务模块只有 `system`、`infra`、`bpm`；未发现前端或 Python 依赖清单。

## 1. 技术栈与版本

### 1.1 构建与语言

依据：`pom.xml:25-39`、`yudao-dependencies/pom.xml:16-116`。

| 项目 | 版本 / 事实 | 依据 |
|---|---|---|
| 项目坐标 | `cn.iocoder.boot:yudao` | `pom.xml:6-9` |
| 项目版本 | `2026.11-jdk8-SNAPSHOT` | `pom.xml:26` |
| Java | `1.8`，source/target 均为 1.8 | `pom.xml:28-30` |
| 构建工具 | Maven；未见 Maven Wrapper（`mvnw` / `mvnw.cmd`） | 根目录与 POM 扫描 |
| Spring Boot | `2.7.18` | `pom.xml:36` |
| Spring Framework | `5.3.39`，BOM 显式覆盖 | `yudao-dependencies/pom.xml:20` |
| Spring Security | `5.8.16`，BOM 显式覆盖 | `yudao-dependencies/pom.xml:21` |
| Maven Compiler Plugin | `3.14.0` | `pom.xml:32` |
| Maven Surefire Plugin | `3.5.3` | `pom.xml:31` |
| Flatten Maven Plugin | 根 POM `1.7.2`；Dependencies BOM 声明 `1.6.0` | `pom.xml:33`、`yudao-dependencies/pom.xml:18` |
| Lombok | `1.18.48` | `pom.xml:35` |
| MapStruct | `1.7.0.Beta2` | `pom.xml:37` |
| 编码 | UTF-8 | `pom.xml:38` |
| 前端 / Python | 未发现 `package.json`、`requirements.txt` | 全仓库文件名扫描 |

源码使用 `javax.servlet`、`javax.annotation` 等 Java EE 命名空间，与 Spring Boot 2.7 / JDK 8 一致。

### 1.2 当前模块实际使用或由 starter 引入的主要组件

下表的“版本”是 POM 显式管理的版本；标注“Boot BOM 管理”的组件未在项目属性中单独声明版本。

| 类别 | 技术与版本 | 使用位置 / 说明 |
|---|---|---|
| Web | Spring MVC、`spring-boot-starter-web`；Spring Boot `2.7.18` | `yudao-spring-boot-starter-web` |
| 安全 | Spring Security `5.8.16`；Token + Redis + OAuth2 业务实现 | `yudao-spring-boot-starter-security`、`yudao-module-system` |
| 接口文档 | springdoc `1.8.0`、Knife4j `4.5.0`，OpenAPI 3 | `yudao-spring-boot-starter-web` |
| ORM | MyBatis `3.5.19`、MyBatis-Plus `3.5.18.1`、MyBatis-Plus Join `1.5.9` | `yudao-spring-boot-starter-mybatis` |
| 数据源 | Druid `1.2.28`、dynamic-datasource `4.6.0`；默认 MySQL，另声明 Oracle/PostgreSQL/SQL Server/达梦/Kingbase/openGauss 等可选驱动 | `yudao-spring-boot-starter-mybatis` |
| 数据翻译 | easy-trans `2.3.6` | MyBatis starter |
| 缓存 / 锁 | Redis、Redisson `4.8.0`、`redisson-spring-data-27`、Spring Cache | `yudao-spring-boot-starter-redis` |
| 定时任务 | Quartz（Boot BOM 管理版本）、Spring `@Async`、框架 `JobHandler` | `yudao-spring-boot-starter-job` |
| 消息队列 | 自研 Redis Stream 封装；可选 Kafka、RabbitMQ、RocketMQ `2.3.6` | `yudao-spring-boot-starter-mq`；Kafka/Rabbit 版本由 Boot BOM 管理 |
| 工作流 | Flowable `6.8.0`，`flowable-spring-boot-starter-process` 与 actuator starter | `yudao-module-bpm` |
| 服务保障 | Lock4j `2.2.7`、Redis 分布式锁、幂等、限流、API 签名 | `yudao-spring-boot-starter-protection` |
| 操作日志 | bizlog-sdk `3.0.6` | `yudao-spring-boot-starter-security` |
| Excel | Apache Fesod Sheet `2.1.0-incubating` | `yudao-spring-boot-starter-excel` |
| 文件存储 | 本地、DB、FTP、SFTP、S3；AWS SDK S3 `2.59.4`、commons-net `3.13.0`、JSch `2.28.8`、Tika Core `2.9.4` | `yudao-module-infra` |
| 验证码 | anji-plus captcha `2.0.0` | `yudao-module-system` |
| 工具库 | Hutool `5.8.48`、Fastjson2 `2.0.66`（含 Fastjson 1.x 兼容包）、Guava `33.8.0-jre`、Commons Lang3 `3.22.0`、Transmittable ThreadLocal `2.14.5` | `yudao-common` 及 BOM |
| 测试 | JUnit 5 / Spring Boot Test、Mockito Inline `4.11.0`、H2、Jedis Mock `1.1.21`、PODAM `7.2.11.RELEASE` | 各模块 `src/test` 与 test starter |
| 数据库脚本 | MySQL；`sql/mysql/init.sql` 中识别到 67 张表，其中 QRTZ 表 11 张、bpm 8、infra 11、system 32、`yudao_` 前缀 5 | 仅发现该一份初始化 SQL |

`yudao-dependencies` 还管理 AI、报表、微信 / 支付、Elasticsearch、时序数据库等组件版本，但对应业务模块或依赖大多不在当前工作区，不能仅凭 BOM 或 `application.yaml` 判定为已启用。

## 2. 顶层目录与职责

| 目录 / 文件 | 扫描到的事实 | 职责判断 |
|---|---|---|
| `yudao-dependencies/` | 独立 POM，打包类型 `pom`，集中声明第三方与内部模块版本 | POM 明确说明其为基础 BOM；负责依赖版本管理 |
| `yudao-framework/` | 聚合 13 个通用 starter / common 模块；主 Java 文件约 326 个 | POM 明确说明其为技术组件集合；提供 Web、安全、ORM、Redis、MQ、租户、数据权限等基础能力 |
| `yudao-module-system/` | 单个 Jar 业务模块；主 Java 文件约 212 个 | POM 声明负责用户、部门、权限、数据字典等通用业务；当前源码还包含 OAuth2、租户、登录 / 操作日志、地区 |
| `yudao-module-infra/` | 单个 Jar 业务模块；主 Java 文件约 64 个 | POM 声明负责基础设施与研发工具；当前源码实际仅保留参数配置、文件 / 文件存储及少量框架配置，未见完整代码生成器、定时任务管理、API 日志等源码 |
| `yudao-module-bpm/` | 单个 Jar 业务模块；主 Java 文件约 230 个 | POM 明确声明基于 Flowable 6 提供流程定义、表单、流程实例、任务、审批中心等能力 |
| `yudao-server/` | 含唯一 Spring Boot 启动类、默认 Controller、`application*.yaml`、日志配置和测试用 `ProjectReactor` | POM 称其为容器 / 空壳；负责聚合业务模块、打包可执行 Jar 和提供运行配置 |
| `sql/` | 仅见 `sql/mysql/init.sql`，约 4.2 MB | 推测：当前工作区的 MySQL 数据库初始化基线 |
| `context/` | 本次创建，包含 `index.md` | 存放本次扫描索引 |
| `.idea/` | IntelliJ IDEA 工程、编译器、数据源等本地配置 | 推测：本地 IDE 配置，不是运行时模块 |
| `README.md` | 上游项目说明，描述完整版众多模块与功能 | 可用于了解上游背景；其模块清单大于当前工作区实际内容，不能直接作为当前代码清单 |
| `pom.xml` | 根聚合 POM，声明上述 6 个 Maven 子模块 | 统一版本、编译插件与仓库配置 |
| `lombok.config` | Lombok 全局配置：链式 accessor、`callSuper = CALL`、停止向上查找 | 统一 Lombok 行为 |
| `.gitignore`、`LICENSE` | 忽略构建 / IDE / 本地配置；MIT 许可证 | 仓库辅助文件 |

根 POM 的 `<modules>` 是当前 Maven 模块的权威清单：`yudao-dependencies`、`yudao-framework`、`yudao-server`、`yudao-module-system`、`yudao-module-infra`、`yudao-module-bpm`（`pom.xml:10-19`）。

### 2.1 三个业务模块的源码分区

共同根包为 `cn.iocoder.yudao.module.<module>`，常见分层如下：

| 包 | 事实职责 |
|---|---|
| `controller.admin.<domain>` | 管理端 HTTP 接口及 VO |
| `controller.app.<domain>` | 用户端 HTTP 接口及 VO；infra 无此包，bpm 仅有空的 `package-info.java` |
| `service.<domain>` | 业务逻辑；部分模块区分查询 / 更新服务 |
| `dal.dataobject.<domain>` | MyBatis-Plus 数据对象 |
| `dal.mysql.<domain>` | Java Mapper 接口；未发现主代码 Mapper XML |
| `dal.redis.<domain>` | Redis 数据访问，仅 system、bpm 存在相关实现 |
| `api.<domain>` | 供其他业务模块调用的 Spring Bean API、DTO；不是 HTTP/Feign 接口 |
| `framework.*` | 模块内安全、Web、Flowable、文件客户端等配置与扩展 |
| `convert` / `enums` | 对象转换与枚举 |

实际业务域：

- **system**：`auth`、`user`、`dept`（部门、岗位）、`permission`（用户、角色、菜单）、`dict`、`tenant`、`oauth2`、`logger`、地区 / IP、站内信用户 API。
- **infra**：`config`、`file`（文件元数据、文件内容、存储器配置与客户端）。
- **bpm**：`definition`（分类、表单、模型、流程定义、表达式、监听器、用户组）、`task`（实例、任务、抄送）、`comment`、`oa` 请假示例、`message`。

## 3. 关键入口文件

### 3.1 启动、路由与运行配置

| 类型 | 入口 | 说明 |
|---|---|---|
| Spring Boot 启动类 | `yudao-server/src/main/java/cn/iocoder/yudao/server/YudaoServerApplication.java:17` | `main` 方法在 `:19`；扫描 `${yudao.info.base-package}.server` 与 `.module`，见 `:16` |
| 默认 / 兜底 Controller | `yudao-server/src/main/java/cn/iocoder/yudao/server/controller/DefaultController.java:22` | 为未包含的 pay、report、mall、crm 等路径返回“模块未启用”；另有 `/test` 调试接口。其存在不代表这些模块已引入 |
| 主配置 | `yudao-server/src/main/resources/application.yaml` | 默认激活 `local`，见 `:5-6`；含 MyBatis-Plus、Flowable、Redis、MQ、租户、安全、文档等配置 |
| 本地环境 | `yudao-server/src/main/resources/application-local.yaml:1` | 端口 `48080`，见 `:2`；配置 MySQL 动态数据源、Redis、Quartz、MQ、Actuator 等 |
| 开发环境 | `yudao-server/src/main/resources/application-dev.yaml:1` | 同样使用端口 `48080`，包含另一套环境特定配置 |
| 日志配置 | `yudao-server/src/main/resources/logback-spring.xml` | 日志输出配置 |
| API 前缀规则 | `yudao-framework/yudao-spring-boot-starter-web/src/main/java/cn/iocoder/yudao/framework/web/config/WebProperties.java:21` | `controller.app` 自动加 `/app-api`；`:24` 定义 `controller.admin` 自动加 `/admin-api`。下文 Controller 路径均为类级 `@RequestMapping`，完整 URL 还需加对应前缀 |
| Mapper 扫描 | `yudao-framework/yudao-spring-boot-starter-mybatis/src/main/java/cn/iocoder/yudao/framework/mybatis/config/YudaoMybatisAutoConfiguration.java:43` | 扫描 `${yudao.info.base-package}` 下带 `@Mapper` 的接口 |
| 安全方法级鉴权 | `yudao-framework/yudao-spring-boot-starter-security/src/main/java/cn/iocoder/yudao/framework/security/config/YudaoWebSecurityConfigurerAdapter.java:48` | 启用方法级安全；具体放行规则由框架与各模块 `SecurityConfiguration` 共同提供 |
| 接口文档 | `yudao-server/src/main/resources/application.yaml:41-53` | `/v3/api-docs`、`/swagger-ui`，Knife4j 开启；各业务模块另有 OpenAPI Group 配置 |
| Flowable | `yudao-server/src/main/resources/application.yaml:55-64` | `database-schema-update: true`，关闭自动部署 `resources/processes`，历史级别 `audit` |
| 打包入口 | `yudao-server/pom.xml:57-74` | 最终包名 `yudao-server.jar`，使用 `spring-boot-maven-plugin repackage` |

未发现 Spring Cloud Gateway、独立路由服务、Feign 或 Dubbo 路由定义；当前 HTTP 路由由 Spring MVC Controller 和统一前缀规则组成。

### 3.2 System Controller（19 个）

路径前缀缩写：

`SYS_CTRL = yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/controller`

| 端 / 子包 | 类与类级基础路径 | 文件位置（相对 `SYS_CTRL`） |
|---|---|---|
| admin/auth | `AuthController` — `/system/auth` | `admin/auth/AuthController.java:59` |
| admin/captcha | `CaptchaController` — `/system/captcha` | `admin/captcha/CaptchaController.java:23` |
| admin/user | `UserController` — `/system/user` | `admin/user/UserController.java:46` |
| admin/user | `UserProfileController` — `/system/user/profile` | `admin/user/UserProfileController.java:40` |
| admin/dept | `DeptController` — `/system/dept` | `admin/dept/DeptController.java:30` |
| admin/dept | `PostController` — `/system/post` | `admin/dept/PostController.java:38` |
| admin/permission | `MenuController` — `/system/menu` | `admin/permission/MenuController.java:30` |
| admin/permission | `PermissionController` — `/system/permission` | `admin/permission/PermissionController.java:26` |
| admin/permission | `RoleController` — `/system/role` | `admin/permission/RoleController.java:37` |
| admin/dict | `DictDataController` — `/system/dict-data` | `admin/dict/DictDataController.java:36` |
| admin/dict | `DictTypeController` — `/system/dict-type` | `admin/dict/DictTypeController.java:35` |
| admin/tenant | `TenantController` — `/system/tenant` | `admin/tenant/TenantController.java:39` |
| admin/tenant | `TenantPackageController` — `/system/tenant-package` | `admin/tenant/TenantPackageController.java:30` |
| admin/logger | `LoginLogController` — `/system/login-log` | `admin/logger/LoginLogController.java:35` |
| admin/logger | `OperateLogController` — `/system/operate-log` | `admin/logger/OperateLogController.java:38` |
| admin/ip | `AreaController` — `/system/area` | `admin/ip/AreaController.java:27` |
| app/dict | `AppDictDataController` — `/system/dict-data` | `app/dict/AppDictDataController.java:28` |
| app/ip | `AppAreaController` — `/system/area` | `app/ip/AppAreaController.java:25` |
| app/tenant | `AppTenantController` — `/system/tenant` | `app/tenant/AppTenantController.java:29` |

### 3.3 Infra Controller（2 个）

路径前缀缩写：

`INFRA_CTRL = yudao-module-infra/src/main/java/cn/iocoder/yudao/module/infra/controller`

| 端 / 子包 | 类与类级基础路径 | 文件位置（相对 `INFRA_CTRL`） |
|---|---|---|
| admin/config | `ConfigController` — `/infra/config`；当前仅见按 key 获取配置值的接口 | `admin/config/ConfigController.java:23` |
| admin/file | `FileController` — `/infra/file`；覆盖上传、预签名 URL、文件记录创建与读取 | `admin/file/FileController.java:43` |

`FileConfigController.http` 中存在 `/infra/file-config/**` 请求样例，但当前源码没有对应 `FileConfigController`，不能视为有效入口。

### 3.4 BPM Controller（11 个）

路径前缀缩写：

`BPM_CTRL = yudao-module-bpm/src/main/java/cn/iocoder/yudao/module/bpm/controller`

| 子包 | 类与类级基础路径 | 文件位置（相对 `BPM_CTRL`） |
|---|---|---|
| definition | `BpmCategoryController` — `/bpm/category` | `admin/definition/BpmCategoryController.java:31` |
| definition | `BpmFormController` — `/bpm/form` | `admin/definition/BpmFormController.java:29` |
| definition | `BpmModelController` — `/bpm/model` | `admin/definition/BpmModelController.java:53` |
| definition | `BpmProcessDefinitionController` — `/bpm/process-definition` | `admin/definition/BpmProcessDefinitionController.java:43` |
| definition | `BpmProcessExpressionController` — `/bpm/process-expression` | `admin/definition/BpmProcessExpressionController.java:27` |
| definition | `BpmProcessListenerController` — `/bpm/process-listener` | `admin/definition/BpmProcessListenerController.java:27` |
| definition | `BpmUserGroupController` — `/bpm/user-group` | `admin/definition/BpmUserGroupController.java:30` |
| task | `BpmProcessInstanceController` — `/bpm/process-instance` | `admin/task/BpmProcessInstanceController.java:52` |
| task | `BpmProcessInstanceCopyController` — `/bpm/process-instance/copy` | `admin/task/BpmProcessInstanceCopyController.java:42` |
| task | `BpmTaskController` — `/bpm/task` | `admin/task/BpmTaskController.java:53` |
| comment / oa | `BpmCommentController` — `/bpm/comment`；`BpmOALeaveController` — `/bpm/oa/leave` | `admin/comment/BpmCommentController.java:38`、`admin/oa/BpmOALeaveController.java:35` |

### 3.5 Job、Listener、事件与模块配置

**System**

- `yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/job/token/TokenCleanJob.java:18`：实现 `JobHandler`，跨租户清理过期令牌；调度周期由运行时 Quartz 任务配置决定。
- `yudao-module-system/src/main/java/cn/iocoder/yudao/module/system/job/DemoJob.java:14`：逐租户统计用户数的示例 Job。
- `mq/producer/user/AdminUserProducer.java` 虽在 `mq` 包，但实际通过 Spring `ApplicationContext` 发布 `AdminUserProfileUpdateMessage`；当前仓库未找到该事件的订阅者。
- 未发现 RocketMQ / Kafka / RabbitMQ 消费者，也未发现该模块的 Spring 事件监听器。
- 验证码 SPI：`src/main/resources/META-INF/services/com.anji.captcha.service.CaptchaCacheService` 与 `...CaptchaService`。
- 模块配置：`framework/web/config/SystemWebConfiguration.java`（OpenAPI 分组）、`framework/datapermission/config/DataPermissionConfiguration.java`（数据权限列）、`framework/captcha/config/YudaoCaptchaConfiguration.java`（验证码缓存）。

**Infra**

- 未发现 MQ 消费者、Spring 事件监听器、`@Scheduled`、Quartz `JobHandler` 或启动 Runner。
- `service/file/FileConfigServiceImpl.java` 使用 Guava `LoadingCache` 定时刷新文件客户端，属于本地缓存刷新，不是 Quartz Job。
- `framework/file/config/YudaoFileAutoConfiguration.java`：注册 `FileClientFactory`。
- `framework/security/config/SecurityConfiguration.java`：模块安全放行规则。
- `framework/web/config/InfraWebConfiguration.java`：注册 `infra` OpenAPI 分组。

**BPM**

以下路径均相对于 `yudao-module-bpm/src/main/java/cn/iocoder/yudao/module/bpm/`：

- `framework/flowable/core/listener/BpmTaskEventListener.java:41`：Flowable 引擎全局任务 / 活动 / 定时事件监听。
- `framework/flowable/core/listener/BpmProcessInstanceEventListener.java:24`：流程实例创建、完成、取消事件监听。
- `framework/flowable/core/listener/BpmCopyTaskDelegate.java`：Simple 设计器抄送节点的 `JavaDelegate`。
- `framework/flowable/core/listener/BpmTriggerTaskDelegate.java`：按节点触发器分发的 `JavaDelegate`。
- `framework/flowable/core/listener/BpmCallActivityListener.java`：子流程调用活动的 `ExecutionListener`。
- `framework/flowable/core/listener/BpmUserTaskListener.java`：用户任务 `TaskListener`，按配置发起 HTTP 通知。
- `framework/flowable/core/event/BpmProcessInstanceEventPublisher.java`：发布流程实例状态 Spring 事件。
- `api/event/BpmProcessInstanceStatusEventListener.java`：供业务模块继承的抽象 `ApplicationListener`。
- `service/oa/listener/BpmOALeaveStatusListener.java:17`：监听请假流程结果并更新请假单。
- `framework/flowable/config/BpmFlowableConfiguration.java:38`：注册 Flowable 事件监听器、行为工厂、候选人调用器、事件发布器及数据库兼容配置。
- `framework/web/core/FlowableWebFilter.java`：将当前登录用户写入 Flowable `Authentication`。
- 未发现自定义 Quartz Job、`@Scheduled` 或 MQ 消费者；超时与定时节点依赖 Flowable 自身作业和上述事件处理。
- 生产资源目录 `src/main/resources` 不存在；没有固定生产 BPMN 文件。测试 BPMN 位于 `src/test/resources/bpmn`。

**Framework**

- 自动配置主要位于各 starter 的 `framework/**/config/*AutoConfiguration.java`，并通过 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 或旧版 `spring.factories` 注册。
- `YudaoQuartzAutoConfiguration` 启用 Spring 调度；`YudaoAsyncAutoConfiguration` 启用异步方法；`YudaoMybatisAutoConfiguration` 负责 Mapper 扫描；`YudaoWebAutoConfiguration` 负责 API 前缀；`YudaoSecurityAutoConfiguration` 与 `YudaoWebSecurityConfigurerAdapter` 负责安全链。
- `yudao-spring-boot-starter-mq` 中另有 `RedisPendingMessageResendJob.java:24`、`RedisStreamMessageCleanupJob.java:24`，用于 Redis Stream 待处理消息重发与清理。

## 4. 模块间依赖关系

### 4.1 业务模块与启动模块

以下为 POM 中直接声明的业务模块依赖，箭头表示“依赖”：

```text
yudao-server
├── yudao-module-system ──→ yudao-module-infra
├── yudao-module-infra
├── yudao-module-bpm ─────→ yudao-module-system ──→ yudao-module-infra
└── yudao-spring-boot-starter-protection
```

- 不存在反向业务模块依赖，未形成 Maven 模块环。
- `yudao-module-system/pom.xml:21-25` 直接依赖 infra。
- `yudao-module-bpm/pom.xml:23-28` 直接依赖 system。
- `yudao-server/pom.xml:23-40` 同时引入 system、infra、bpm；因传递依赖，infra 也会进入运行时类路径。

源码 import 与 POM 依赖相互印证：

- `system → infra`
  - `service/user/AdminUserServiceImpl.java` 注入 `ConfigApi`，读取 `system.user.init-password`。
  - `framework/operatelog/core/BooleanParseFunction.java` 引用 `infra.enums.DictTypeConstants`。
  - 测试代码还引用 infra `FileApi`。
- `bpm → system`
  - 通过 `AdminUserApi`、`DeptApi`、`PostApi`、`RoleApi`、`PermissionApi` 及对应 DTO 获取用户、部门、岗位、角色和权限数据。
  - 代表入口：`BpmTaskCandidateInvoker`、`BpmTaskUpdateServiceImpl`、部门负责人审批策略。
  - 未发现 bpm 直接 import infra，也未发现 system import bpm。
- `infra → 其他业务模块`：未发现。
- 跨模块调用主要是同 JVM 的 Spring Bean API，不是 HTTP/Feign 调用。

### 4.2 Framework 内部直接依赖

下表来自各 framework 子模块 `pom.xml`；省略仅用于自身构建的配置处理器。`test`、`provided` 表示作用域，未标注者为默认 compile。

| Framework 模块 | 依赖的内部模块 |
|---|---|
| `yudao-common` | 无 |
| `yudao-spring-boot-starter-web` | `yudao-common` |
| `yudao-spring-boot-starter-security` | `yudao-common`、`yudao-spring-boot-starter-web` |
| `yudao-spring-boot-starter-mybatis` | `yudao-common`；`yudao-spring-boot-starter-security`（provided） |
| `yudao-spring-boot-starter-redis` | `yudao-common` |
| `yudao-spring-boot-starter-job` | `yudao-common` |
| `yudao-spring-boot-starter-mq` | `yudao-spring-boot-starter-redis`（因此传递使用 common） |
| `yudao-spring-boot-starter-excel` | `yudao-common`、`yudao-spring-boot-starter-biz-ip` |
| `yudao-spring-boot-starter-biz-ip` | `yudao-common` |
| `yudao-spring-boot-starter-biz-tenant` | `yudao-common`、security、mybatis、redis、job、mq |
| `yudao-spring-boot-starter-biz-data-permission` | `yudao-common`、security、mybatis |
| `yudao-spring-boot-starter-protection` | redis；web（provided） |
| `yudao-spring-boot-starter-test` | common、mybatis、redis |

所有业务模块还按自身需要直接引入 security、mybatis、redis、excel、tenant、data-permission、job、mq 等 starter；test starter 主要为 `test` 作用域，但 bpm 的 POM 未给该依赖显式声明 `test` 作用域。

### 4.3 运行时基础设施关系

由 `yudao-server` 配置和 starter 代码可见：

```text
HTTP Client
  → Spring MVC / 统一 admin-api、app-api 前缀
  → Spring Security + Token/Redis
  → system / infra / bpm Controller
  → Service + 模块内 API
  → MyBatis-Plus → dynamic-datasource → MySQL（master；slave 配置为懒加载）
  → Redis / Redisson（缓存、Token、分布式锁、验证码、Redis Stream）
  → Quartz（JDBC JobStore）与 Flowable（独立引擎表 + 本模块业务表）
```

文件模块还可按数据库中的存储器配置连接本地磁盘、FTP/SFTP 或 S3 兼容服务。RocketMQ、Kafka、RabbitMQ 有可选依赖和环境配置，但是否实际启用取决于类路径、配置及业务使用；当前业务源码中未发现相应 MQ 消费者。

## 5. 待确认

1. **代码裁剪范围与来源**：README、根配置和 `DefaultController` 保留支付、商城、ERP、CRM、AI、IoT、IM、报表等上游痕迹，但这些 Maven 模块和源码不在当前工作区。需确认这是有意裁剪的定制版、遗漏了未拉取的模块，还是仅保留学习 / 二次开发所需子集。
2. **本地改动与版本基线**：当前目录没有 `.git` 元数据，无法确认分支、提交、未提交修改及相对上游版本的差异；需要另外关联 Git 仓库后核实。
3. **数据库实际状态**：仅有 `sql/mysql/init.sql`，未发现 Flyway/Liquibase 或增量迁移目录。需确认该脚本是否与当前实体、Mapper 和 Quartz/Flowable 表完全一致，以及运行数据库是否已执行后续手工变更。
4. **构建与运行可用性**：本次未执行 `mvn test` / `mvn package`，也未启动应用；依赖能否完整下载、测试是否通过、JDK 小版本是否兼容均未验证。
5. **外部服务与环境配置**：`local` / `dev` 含数据库、Redis、MQ、第三方登录等环境特定地址或凭据；哪些有效、是否仍在使用、生产配置如何注入均未确认。本索引不复制这些敏感值。
6. **Quartz 任务实际调度**：`TokenCleanJob`、`DemoJob` 的 cron、启停状态和集群执行情况保存在运行时任务数据 / 管理配置中，不能仅由源码确定。
7. **Flowable 实际流程定义**：仓库没有生产 BPMN，具体流程 key、节点、审批人、监听器和超时策略需查运行库中的模型 / 部署数据。
8. **事件消费情况**：`AdminUserProfileUpdateMessage` 在当前仓库只找到发布者，未找到订阅者；其是否供外部模块消费，或属于裁剪后遗留，需要确认。
9. **失效请求样例**：infra 的 `FileConfigController.http` 指向不存在的 Controller；需确认是旧样例未清理，还是对应 Controller 被误删。
10. **前端位置**：当前仓库没有前端工程。若需要联调页面、路由或按钮权限，需另行定位 README 所述管理后台 / App 工程及其版本。
11. **精确的运行时依赖树**：MySQL Driver、Quartz、Kafka、RabbitMQ、Spring Kafka 等版本由 Spring Boot BOM 传递管理；若需要每个 Jar 的最终解析版本，应执行 `mvn dependency:tree` 核实。
