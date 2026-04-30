# llxx-framework

基于 Spring Boot 3.x + Java 21 的微服务基础框架，提供认证、缓存、数据库、消息、文件存储等通用能力，各模块独立引入，按需使用。

## 技术栈

| 基础 | 版本 |
|------|------|
| Java | 21 |
| Spring Boot | 3.5.14 |
| Spring Cloud | 2024.0.0 |

## 模块概览

| 模块 | artifactId | 说明 |
|------|-----------|------|
| 基础工具 | `framework-base` | 统一响应、全局异常、断言工具 |
| 认证授权 | `framework-auth` | JWT、用户上下文、登录拦截器 |
| 数据库 | `framework-mybatis` | MyBatis Plus 自动配置、分页、字段自动填充 |
| 缓存 | `framework-redis` | Redis 工具类（String/Hash/Set/List/Geo/Bitmap） |
| JSON | `framework-json` | Jackson 全局序列化配置 |
| 对象存储 | `framework-cos` | 腾讯云 COS 文件上传封装 |
| Excel | `framework-excel` | EasyExcel 导入导出、字典转换 |
| 线程池 | `framework-threadpool` | 多场景线程池（缓存/日志/调度/异步任务） |
| Feign | `framework-feign` | OpenFeign 配置、请求头透传、统一错误解码 |
| Kafka | `framework-kafka` | Kafka 消费者自动配置、批量队列管理 |
| Retrofit | `framework-retrofit` | Retrofit HTTP 客户端配置、日志/签名拦截器 |

---

## 快速接入

### 1. 配置私服仓库

在使用方项目的 `pom.xml` 或 Maven 全局 `settings.xml` 中添加：

```xml
<repositories>
    <repository>
        <id>2659655-release-OlIppf</id>
        <url>https://packages.aliyun.com/69f2fbd3ad0a337b92d9bf9c/maven/2659655-release-olippf</url>
    </repository>
    <repository>
        <id>2659655-snapshot-VkiKww</id>
        <url>https://packages.aliyun.com/69f2fbd3ad0a337b92d9bf9c/maven/2659655-snapshot-vkikww</url>
        <snapshots><enabled>true</enabled></snapshots>
    </repository>
</repositories>
```

### 2. 按需引入模块

```xml
<!-- 只需要哪个引哪个 -->
<dependency>
    <groupId>com.llxx.framework</groupId>
    <artifactId>framework-auth</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

所有模块版本统一为 `1.0-SNAPSHOT`，groupId 统一为 `com.llxx.framework`。

---

## 各模块使用说明

### framework-base

所有其他模块的基础依赖，提供：

- **统一响应体** `Result<T>`
- **业务异常** `BusinessException`
- **全局异常处理** `GlobalExceptionHandler`（自动装配）
- **断言工具** `AssertUtil`

```java
// 抛出业务异常
AssertUtil.notNull(user, "用户不存在");

// 返回统一响应
return Result.success(data);
return Result.fail("操作失败");
```

---

### framework-auth

提供 JWT 签发/解析、用户上下文透传、登录拦截。

#### 配置项（application.yml）

```yaml
jwt:
  secret: 你的密钥（建议至少32位）
  expiration: 604800000   # Token 有效期，单位毫秒，默认7天
  header: Authorization
  token-prefix: "Bearer "
```

#### 核心类

**UserContext** — 存储当前登录用户信息，通过 `UserContextHolder` 获取：

```java
UserContext user = UserContextHolder.getContext();
Long userId   = user.getUserId();
String name   = user.getUsername();
```

**@RequireLogin** — 标注在 Controller 方法或类上，未登录时拦截请求：

```java
@RequireLogin
@GetMapping("/profile")
public Result<UserVO> profile() { ... }
```

**JwtUtil** — 手动生成/解析 Token：

```java
@Autowired
private JwtUtil jwtUtil;

String token = jwtUtil.generateToken(userContext);
UserContext ctx = jwtUtil.parseToken(token);
```

**请求头透传规则**

网关将用户信息写入以下请求头，框架自动解析并注入 `UserContextHolder`：

| 请求头 | 含义 |
|--------|------|
| `X-User-Id` | 用户 ID |
| `X-Username` | 用户名 |

---

### framework-mybatis

MyBatis Plus 增强配置，自动装配，无需额外配置即可使用。

- 分页插件（方言：MySQL，单页最大 1000 条）
- 自动填充 `createTime` / `updateTime` 字段

实体类字段加注解即可触发自动填充：

```java
@TableField(fill = FieldFill.INSERT)
private LocalDateTime createTime;

@TableField(fill = FieldFill.INSERT_UPDATE)
private LocalDateTime updateTime;
```

---

### framework-redis

开箱即用的 Redis 工具类 `RedisUtil`，自动装配，直接注入使用。

```java
@Autowired
private RedisUtil redisUtil;

// String
redisUtil.set("key", "value", 3600);
String val = (String) redisUtil.get("key");

// Hash
redisUtil.hset("user:1", "name", "张三");
Object name = redisUtil.hget("user:1", "name");

// 计数器
redisUtil.incr("pv:home", 1);

// 分布式锁（结合 Redisson，框架已配置 RedissonClient）
```

支持的操作类型：String / Hash / Set / List / Bitmap / Geo / Lua 脚本。

---

### framework-json

Jackson 全局配置，自动装配，包含：

- 时间序列化格式统一（`LocalDateTime` → `yyyy-MM-dd HH:mm:ss`）
- Long 类型转 String（防止前端精度丢失）
- 忽略未知属性

---

### framework-cos

腾讯云 COS 文件上传封装。

#### 配置项

```yaml
cos:
  access-key: 你的 SecretId
  secret-key: 你的 SecretKey
  region: ap-guangzhou
  bucket-name: your-bucket-name
```

#### 使用

```java
@Autowired
private CosService cosService;

String url = cosService.upload(multipartFile);
```

---

### framework-excel

基于 EasyExcel 的导入导出封装，支持字典值自动转换。

#### 导入（Controller 参数注解方式）

```java
@PostMapping("/import")
public Result<Void> importData(@RequestExcel List<UserExcelVO> list) {
    // list 已由框架自动解析，直接使用
    userService.batchSave(list);
    return Result.success();
}
```

#### 字典转换

```java
@ExcelProperty("性别")
@DictTypeProperty(dictType = "sys_gender")  // 自动将字典 code 转为中文
private String gender;
```

---

### framework-threadpool

预置四个线程池，自动装配，按业务场景选用：

| Bean 名称 | 适用场景 | 核心/最大线程 | 队列 |
|-----------|---------|-------------|------|
| `cacheAsyncExecutor` | 缓存、IO 密集型 | 5 / 20 | 200 |
| `logExecutor` | 异步日志写入 | 2 / 10 | 200 |
| `scheduledTaskExecutor` | `@Async` 异步任务 | 10 / 50 | 500 |
| `taskScheduler` | `@Scheduled` 定时任务 | 5 / — | — |

```java
@Async("cacheAsyncExecutor")
public void asyncRefreshCache() { ... }
```

---

### framework-feign

OpenFeign 增强配置，自动装配。

- OkHttp 替换默认 HTTP 客户端
- 请求头自动透传（`Authorization`、`X-User-Id`、`X-Username`、`X-Trace-Id` 等）
- 统一错误解码，将 Feign 异常转为 `BusinessException`

使用方只需在启动类加 `@EnableFeignClients` 即可，无需其他配置。

---

### framework-kafka

Kafka 消费者增强，提供 `BatchConsumerQueueManager` 批量消费队列管理器，适用于高吞吐场景。

```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: your-group
```

---

### framework-retrofit

Retrofit HTTP 客户端自动配置，内置拦截器：

| 拦截器 | 作用 |
|--------|------|
| `JsonLoggingInterceptor` | 请求/响应 JSON 日志 |
| `ContentTypeInterceptor` | 自动设置 Content-Type |
| `DynamicBaseUrlInterceptor` | 运行时动态切换 BaseUrl |
| `TencentCloudSignInterceptor` | 腾讯云 API 签名 |

---

## 构建与发布

### 本地安装

```bash
mvn clean install -DskipTests
```

### 发布到私服

```bash
mvn clean install org.apache.maven.plugins:maven-deploy-plugin:2.8:deploy -DskipTests
```

> 需在 Maven `settings.xml` 中配置对应私服的 `<server>` 认证信息。

---

## 项目结构

```
framework/
├── framework-base/         # 基础工具：响应体、异常、断言
├── framework-auth/         # 认证授权：JWT、用户上下文
├── framework-mybatis/      # MyBatis Plus 增强
├── framework-redis/        # Redis 工具类
├── framework-json/         # Jackson 配置
├── framework-cos/          # 腾讯云 COS 对象存储
├── framework-excel/        # Excel 导入导出
├── framework-threadpool/   # 多场景线程池
├── framework-feign/        # OpenFeign 增强
├── framework-kafka/        # Kafka 消费者增强
├── framework-retrofit/     # Retrofit HTTP 客户端
└── pom.xml                 # 父 POM（统一版本管理）
```
