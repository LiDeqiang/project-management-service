# 项目管理平台

`project-management-service` 是基于 RuoYi-Vue / 芋道源码二次开发的多模块后端服务，提供系统管理、基础设施和工作流程等能力。本仓库仅包含后端工程。

## 技术栈

- JDK 8、Spring Boot 2.7、Maven 多模块工程
- MySQL、MyBatis Plus、Druid
- Redis、Redisson
- Spring Security、Token 认证
- Flowable 工作流
- Quartz 定时任务

## 模块结构

| 模块 | 说明 |
|---|---|
| `pms-dependencies` | 统一管理 Maven 依赖版本 |
| `pms-framework` | 公共组件及 Spring Boot Starter |
| `pms-server` | 后端启动模块与运行配置 |
| `pms-module-system` | 用户、权限、租户、字典等系统功能 |
| `pms-module-infra` | 文件、定时任务、代码生成等基础设施 |
| `pms-module-bpm` | 工作流程与审批功能 |

## 本地开发

### 环境准备

安装并启动以下依赖服务：

- JDK 8
- Maven
- MySQL
- Redis

### 初始化数据库

创建数据库 `pms-pro`。数据库名包含连字符，执行 SQL 时需使用反引号：

```sql
CREATE DATABASE `pms-pro` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

首次部署时，将 `sql/mysql/init.sql` 导入该数据库。该脚本包含表结构及初始化数据，请勿对已有业务数据库重复执行。

### 修改配置

本地环境默认使用 `local` profile。在 `pms-server/src/main/resources/application-local.yaml` 中按实际环境修改 MySQL 和 Redis 连接；如使用从库，也请同步检查 `slave` 数据源配置。

不要将真实密码、密钥等敏感信息提交到仓库。

### 编译与启动

在项目根目录执行：

```bash
mvn clean package -DskipTests
java -jar pms-server/target/pms-server.jar
```

也可以在 IDE 中运行启动类 `cn.iocoder.pms.server.PmsServerApplication`。

服务默认端口为 `48080`，启动后可通过 `http://localhost:48080` 访问。

如需执行测试，可运行：

```bash
mvn test
```

部分既有测试可能因运行环境、断言或 Mockito 兼容性问题失败；如仅需构建可运行产物，可使用上述 `-DskipTests` 命令。

## Docker 构建

先执行 Maven 打包，再使用 `pms-server/Dockerfile` 构建镜像。Docker 镜像暴露 `48080` 端口，运行时可通过 `JAVA_OPTS` 和 `ARGS` 调整 JVM 及应用参数。

## 来源与许可证

本项目基于 [ruoyi-vue-pro](https://github.com/YunaiV/ruoyi-vue-pro) 二次开发，保留原作者及上游项目的技术溯源信息。

原项目采用 MIT License，原版权声明和许可文本见 [`LICENSE`](LICENSE)。
