# 项目管理平台

`project-management-service` 是基于 RuoYi-Vue / 芋道源码重构的多模块后端项目，当前包含系统管理、基础设施和工作流程模块。

- Maven `groupId`：`cn.iocoder.boot`
- 根 artifact：`pms`
- Java 包名：`cn.iocoder.pms`
- 启动模块：`pms-server`
- 数据库名：`pms-pro`
- 中文产品名：`项目管理平台`

## 技术栈

- JDK 8
- Spring Boot 2.7.18
- Maven 多模块工程
- MySQL + MyBatis Plus
- Redis + Redisson
- Spring Security + Token
- Flowable
- Quartz

## 模块说明

| 模块 | 说明 |
|---|---|
| `pms-dependencies` | 统一依赖版本管理 |
| `pms-framework` | 公共组件及各类 Spring Boot Starter |
| `pms-server` | 后端启动模块 |
| `pms-module-system` | 用户、权限、租户、字典等系统功能 |
| `pms-module-infra` | 文件、定时任务、代码生成等基础设施 |
| `pms-module-bpm` | 工作流程功能 |

## 本地启动

### 1. 准备环境

安装 JDK 8、Maven、MySQL 和 Redis，并启动 MySQL、Redis。

### 2. 初始化数据库

创建数据库 `pms-pro`。数据库名包含连字符，手写 SQL 时应使用反引号：

```sql
CREATE DATABASE `pms-pro` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

然后导入 `sql/mysql/init.sql`。

本次项目改名**只更改数据库名称，不更改任何表名**，包括 `system_*`、`infra_*`、`bpm_*`、`QRTZ_*` 和 `yudao_demo*`。已有数据库迁移时，请先备份并通过导出导入等方式迁移到 `pms-pro`，不要重复执行 `init.sql` 覆盖业务数据。

### 3. 修改配置

在 `pms-server/src/main/resources/application-local.yaml` 中配置数据库和 Redis 连接。不要将真实密码、密钥或其他敏感信息提交到仓库。

### 4. 编译和测试

```bash
mvn clean compile -DskipTests
mvn clean test
```

### 5. 启动应用

运行 `cn.iocoder.pms.server.PmsServerApplication`，或执行：

```bash
mvn -pl pms-server -am spring-boot:run
```

构建产物为 `pms-server/target/pms-server.jar`。Docker 构建方式见 `pms-server/Dockerfile`。

## 改名范围

详细的名称映射、保留项和验证要求见 [`rename.md`](rename.md)。

- 内部 Maven 模块和配置前缀使用 `pms`，非 DO 的 `Yudao*` 类使用 `Pms*`。
- 所有表名及 DO 的类名、`@TableName`、字段映射保持不变；DO 仅随包名迁移调整 package 和 import。
- 外部依赖（如 `cn.iocoder.spring-ai`、`cn.iocoder.ureport2`、`yudao-milo-*`）不属于内部改名范围。
- 远程仓库和本地根目录名为 `project-management-service`。远程地址需在代码托管平台实际改名后更新 `origin`。

## 来源与许可证

本项目基于 [ruoyi-vue-pro](https://github.com/YunaiV/ruoyi-vue-pro) 修改，保留原作者及上游项目的技术溯源信息。

原项目采用 MIT License。[`LICENSE`](LICENSE) 中的原版权声明和许可文本应予保留；当前项目的修改说明或新增版权声明可另行追加。
