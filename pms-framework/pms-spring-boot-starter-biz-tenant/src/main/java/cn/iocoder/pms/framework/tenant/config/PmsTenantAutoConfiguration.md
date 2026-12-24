# PmsTenantAutoConfiguration 生效机制分析

`PmsTenantAutoConfiguration` 不是靠 `@ComponentScan` 生效的，而是通过 **Spring Boot Starter 的自动装配机制**生效。完整链路如下。

## 1. 先进入应用 Classpath

依赖链为：

```text
pms-server
  └─ pms-module-system
       └─ pms-spring-boot-starter-biz-tenant
```

`pms-module-system/pom.xml:32-35` 引入了租户 starter，因此启动应用时该类及其依赖都在 Classpath 中。

## 2. Spring Boot 读取自动配置注册文件

关键不是类上的 `@AutoConfiguration` 本身，而是这个文件：

`pms-framework/pms-spring-boot-starter-biz-tenant/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports:1`

其中只有一行：

```text
cn.iocoder.pms.framework.tenant.config.PmsTenantAutoConfiguration
```

Spring Boot 启动时会读取所有 jar 中的该文件，并加载其中的自动配置类。

这一点在当前项目中尤其重要，因为启动类的扫描范围只有：

```java
@SpringBootApplication(scanBasePackages = {
    "${pms.info.base-package}.server",
    "${pms.info.base-package}.module"
})
```

见 `pms-server/src/main/java/cn/iocoder/pms/server/PmsServerApplication.java:16`。

也就是只扫描 `cn.iocoder.pms.server` 和 `cn.iocoder.pms.module`，**不会扫描 `cn.iocoder.pms.framework`**。所以，如果删除上述 `.imports` 注册，这个配置类通常不会仅靠组件扫描生效。

## 3. 开关和配置绑定决定是否装配

类上有两个关键注解：

```java
@AutoConfiguration
@ConditionalOnProperty(
    prefix = "pms.tenant",
    value = "enable",
    matchIfMissing = true
)
@EnableConfigurationProperties(TenantProperties.class)
```

见 `PmsTenantAutoConfiguration.java:55-58`。

含义：

- `pms.tenant.enable=true`：生效。
- 不配置该属性：默认生效。
- `pms.tenant.enable=false`：整个自动配置类跳过，其中的过滤器、SQL 拦截器、缓存管理器等 Bean 都不会由它注册。

当前配置显式开启：

`pms-server/src/main/resources/application.yaml:397-409`

```yaml
pms:
  tenant:
    enable: true
    ignore-urls:
      - /jmreport/*
    ignore-visit-urls:
      - /admin-api/system/user/profile/**
      - /admin-api/system/auth/**
    ignore-tables:
    ignore-caches:
      - user_role_ids
      - permission_menu_ids
      - oauth_client
      - notify_template
```

这些值会绑定到 `TenantProperties`，对应忽略 URL、忽略表、忽略缓存等配置，见 `TenantProperties.java:15-55`。

## 4. 启动时注册了哪些能力

### 4.1 租户校验服务

```java
@Bean
public TenantFrameworkService tenantFrameworkService(TenantCommonApi tenantApi)
```

见 `PmsTenantAutoConfiguration.java:63-66`。

它依赖 `TenantCommonApi`。当前应用中的实现是：

`pms-module-system/src/main/java/cn/iocoder/pms/module/system/api/tenant/TenantApiImpl.java:15-29`

该实现由 `@Service` 注册，并调用 `TenantService` 校验租户状态。`TenantFrameworkServiceImpl` 还对租户列表和校验结果做了短时缓存。

因此，在只引入租户 starter、但没有提供 `TenantCommonApi` 实现的切片测试或独立应用中，这个 Bean 可能因找不到依赖而创建失败。

### 4.2 Web 请求过滤器

注册了两个 Servlet Filter：

| Filter | 顺序 | 作用 |
|---|---:|---|
| `TenantContextWebFilter` | `-104` | 从 `tenant-id` 请求头读取租户编号并写入上下文 |
| `TenantSecurityWebFilter` | `-99` | 校验登录用户与请求租户是否一致、租户是否有效、请求是否允许忽略租户 |

顺序定义见 `WebFilterOrderEnum.java:22-30`。`-99` 位于 Spring Security 过滤器之后，因此此时通常已经能拿到 `LoginUser`。

注册代码分别位于：

- `PmsTenantAutoConfiguration.java:89-95`
- `PmsTenantAutoConfiguration.java:118-128`

此外，`tenantWebMvcConfigurer` 会把 `TenantVisitContextInterceptor` 注册到 Spring MVC，用于跨租户访问相关控制，见 `PmsTenantAutoConfiguration.java:97-114`。

### 4.3 启动时收集 `@TenantIgnore` 接口

创建 `TenantSecurityWebFilter` 时，会调用 `getTenantIgnoreUrls()`：

- 获取所有 `RequestMappingHandlerMapping` 中的接口。
- 检查方法或 Controller 类上是否有 `@TenantIgnore`。
- 把这些接口 URL 加入过滤器的忽略集合。

见 `PmsTenantAutoConfiguration.java:130-158`。

这样，标记了 `@TenantIgnore` 的接口在安全过滤阶段就可以不强制要求租户编号。之后 `TenantIgnoreAspect` 还会在方法执行期间设置“忽略租户”标记，见 `TenantIgnoreAspect.java:29-45`。

### 4.4 MyBatis SQL 租户拦截器

```java
@Bean
public TenantLineInnerInterceptor tenantLineInnerInterceptor(
        TenantProperties properties,
        MybatisPlusInterceptor interceptor)
```

见 `PmsTenantAutoConfiguration.java:77-85`。

这里不是简单创建一个 Bean，而是通过：

```java
MyBatisUtils.addInterceptor(interceptor, inner, 0);
```

把租户内部拦截器插入已有的 `MybatisPlusInterceptor` 的**第 0 位**，使其位于分页等内部插件之前。

`MybatisPlusInterceptor` 本身由 MyBatis 自动配置提供，见 `PmsMybatisAutoConfiguration.java:57-68`。

SQL 执行时：

- `getTenantId()` 从 `TenantContextHolder` 取当前租户 ID。
- `ignoreTable()` 判断是否跳过该表。
- 对需要租户隔离的表，由 MyBatis Plus 自动拼接 `tenant_id` 条件或写入租户字段。

具体判断见 `TenantDatabaseInterceptor.java:40-87`：

- 上下文设置了忽略租户：跳过。
- 命中 `ignore-tables`：跳过。
- 非 MyBatis Plus 管理的表：跳过。
- 实体带 `@TenantIgnore`：跳过。
- 继承 `TenantBaseDO` 的实体一定参与租户隔离。

如果 SQL 需要租户 ID，但上下文中没有，则 `getRequiredTenantId()` 会抛出异常，而不是使用 `null`，见 `TenantContextHolder.java:37-44`。

### 4.5 Redis 缓存隔离

`tenantRedisCacheManager` 注册了一个 `@Primary` 的 `RedisCacheManager`，见 `PmsTenantAutoConfiguration.java:197-214`。

获取 Cache 时，`TenantRedisCacheManager` 会在缓存名称后追加当前租户 ID：

```text
cacheName:tenantId
```

见 `TenantRedisCacheManager.java:36-48`。命中 `ignore-caches`、没有租户上下文或处于忽略状态时不追加。

### 4.6 MQ 和定时任务按 Classpath 条件启用

内部配置类还有额外条件：

- 存在 `RedisMessageInterceptor`：注册 Redis MQ 租户拦截器。
- 存在 `RabbitTemplate`：注册 RabbitMQ 初始化器。
- 存在 `RocketMQTemplate`：注册 RocketMQ 初始化器。
- 存在 `JobHandler`：注册 `TenantJobAspect`。

见 `PmsTenantAutoConfiguration.java:162-227`。

因此，没有引入相应 MQ 或 Quartz 依赖时，这些扩展不会加载。

## 5. 一次 HTTP 请求的实际执行顺序

```text
请求携带 tenant-id
   ↓
TenantContextWebFilter（-104）
写入 TenantContextHolder
   ↓
Spring Security 完成登录认证
   ↓
TenantSecurityWebFilter（-99）
比对 LoginUser.tenantId、校验租户状态、处理忽略 URL
   ↓
Controller / Service
   ↓
MyBatis 拦截器拼接 tenant_id
Redis CacheManager 使用带租户后缀的缓存名
   ↓
请求结束，TenantContextWebFilter 在 finally 中清理上下文
```

上下文使用 `TransmittableThreadLocal`，见 `TenantContextHolder.java:16-21`，以便在线程池等场景中传递；但请求结束仍会执行 `clear()`，避免线程复用导致租户串号。

## 6. 关闭开关时的注意点

设置：

```yaml
pms:
  tenant:
    enable: false
```

后，本类注册的 Web、DB、Redis、MQ、Job 扩展都不会加载。

另外，`TenantUtils.isTenantEnable()` 也读取同一个配置项，并在首次使用后缓存结果，见 `TenantUtils.java:25-38`。因此运行期间修改配置不会动态改变该工具方法的判断，需要重启应用。

## 总结

它生效的根本原因是“模块提供依赖 + `.imports` 注册自动配置 + 开关默认开启 + 其他自动配置和业务 Bean 齐备”，随后通过 Filter、AOP、MyBatis 拦截器和 Redis CacheManager 将租户上下文应用到请求、数据库、缓存、MQ 和任务中。
