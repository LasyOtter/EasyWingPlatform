# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

EasyWing Platform 是基于 Spring Boot 3.5 / Java 21 的企业级微服务框架，采用 Maven 多模块结构。包含自研框架层（framework + starters）、可运行服务（gateway / auth / system / ai / led / aid，以及 SCM 的 9 个服务）、示例服务（samples）以及 Vue 3 前端（easywing-ui）。

## 常用命令

### 构建

```bash
mvn clean install -DskipTests          # 全量构建（跳过测试）
mvn clean install                       # 全量构建并测试
mvn -pl <module> -am install            # 只构建某模块及其依赖
```

### 测试

```bash
mvn test                                # 单元测试（surefire，匹配 **/*Test.java、**/*Tests.java）
mvn test -Dtest=ClassName               # 单个测试类
mvn test -Dtest=ClassName#method        # 单个测试方法
mvn verify                              # 生命周期到 verify；failsafe 仅在父 POM 的 pluginManagement 声明，当前未实际启用
# 注意：不存在 -Pintegration-test profile（CONTRIBUTING.md 中的说法已过时）
# Windows/Git Bash 下 mvn 可能不在 PATH，用 H:/soft/apache-maven-3.9.16/bin/mvn 绝对路径
```

### 代码质量

```bash
mvn spotless:apply                      # 自动格式化（Palantir Java Format，必须先 apply 再提交）
mvn spotless:check                      # 格式化检查（CI 会跑，阻断）
mvn checkstyle:check                    # 使用根目录 checkstyle.xml（CI 中 continue-on-error）
mvn com.github.spotbugs:spotbugs-maven-plugin:check
```

### 运行服务

```bash
mvn spring-boot:run                     # 在对应模块目录下执行
```

### 前端（easywing-ui，pnpm）

```bash
pnpm install
pnpm dev            # 开发服务器（端口见 .env.* 的 VITE_APP_PORT，代理 /api 到网关 8080）
pnpm lint / pnpm lint:fix
pnpm type-check     # vue-tsc --noEmit
pnpm test           # vitest run
pnpm build          # 类型检查 + 生产构建
```

SCM 页面还有 `/scm/design|purchase|inventory|base|item|system|sales|production|finance` 直连代理到 8100–8180。全站文案走 vue-i18n 词条（`src/locales/zh-CN.ts`，目前仅 `zh-CN` 一种语言，新增词条须同步该文件）；AI 聊天页的流式输出用 `src/api/ai/stream.ts` 的 `fetch` + `ReadableStream` 消费 SSE（axios 不支持浏览器流式响应体），`/chat/completions/stream` 本身不写库，发送后需同步会话消息列表。

### 基础设施

```bash
docker-compose up -d                    # 根目录：MySQL/Redis/Nacos/全部服务/监控
cd easywing-platform-samples && docker-compose up -d   # 精简版
```

## Maven Profile

定义在 `easywing-platform-parent/pom.xml`：

| Profile | 用途 |
|---------|------|
| `dev`（默认激活） | 本地开发 |
| `test` | 测试环境 |
| `prod` | 生产（额外启用 source/javadoc 插件） |
| `native` | GraalVM Native Image（启用 native-maven-plugin） |
| `crac` | CRaC  Coordinated Restore at Checkpoint 支持 |

`${revision}` 为 CI-friendly 版本占位符，由 flatten-maven-plugin 在 `process-resources` 阶段解析，构建后生成 `.flattened-pom.xml`。

## 模块架构

```
easywing-platform-bom/         依赖版本统一收敛（所有第三方版本号在此）
easywing-platform-parent/      父 POM：插件管理、profile、测试依赖
easywing-platform-framework/   自研框架层（被各服务/ starter 依赖）
  easywing-core/               常量、异常体系、BizAssert 工具
  easywing-web/                RFC 9457、全局异常处理、幂等、限流切面
  easywing-security/           OAuth2 资源服务器、JWT 校验、JwtAuthConverter
  easywing-observability/      OpenTelemetry、TraceIdFilter、健康指示
easywing-platform-starters/   场景启动器（每个 starter 一个 AutoConfiguration）
  starter-web / otel / security-oauth2 / resilience4j / data / cache /
  feign / messaging / seata / gray / virtual-thread / ai
easywing-platform-gateway/     API 网关（Spring Cloud Gateway，WebFlux 响应式）
easywing-platform-auth/        认证服务（RS256 JWT 签发/刷新/注销 + JWKS）
easywing-platform-system/      系统管理服务（用户/角色/菜单/部门/岗位/字典/日志）
easywing-platform-ai/          AI 服务（LangChain4j Agent/RAG/MCP/多模态 + LibreChat 会话/分享/Agent 定义/Workspace）
easywing-platform-led/         LED 显示服务（多厂商控制卡适配、节目下发、内码刷新）
easywing-platform-aid/         AID 漫剧工坊（项目/资产/镜头/剧集/视觉设定 + FFmpeg 合成 + Redis Stream 任务队列）
easywing-platform-scm/         供应链管理（9 个子服务共享 MySQL `scm` 库，自带 Result/错误码/审计约定，见下方专节）
easywing-platform-samples/     示例：sample-user-service、sample-order-service
easywing-ui/                   Vue 3 + Element Plus + Vite 前端（pnpm，含 vue-i18n）
```

### 自动配置机制

**注册方式**：所有自动配置类通过 `src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 声明（Spring Boot 3 风格，不使用 `spring.factories`）。新增 starter / framework 模块时必须创建该文件，否则配置不生效。

**条件装配约定**：
- 类级 `@AutoConfiguration`，通过 `@ConditionalOnClass` / `@ConditionalOnWebApplication(type = SERVLET)` 控制生效范围。
- 开关属性统一走 `easywing.<模块>.enabled`，多数为 `havingValue = "true", matchIfMissing = true`（默认开启），例外见下表。
- 每个 `@Bean` 尽量加 `@ConditionalOnMissingBean`，允许使用方覆盖默认实现。
- 需要抢在官方自动配置之前/之后时用 `@AutoConfiguration(before = XxxAutoConfiguration.class)` / `after =`，例如 `data` starter `before = MybatisPlusAutoConfiguration`、`cache` starter `after = RedisAutoConfiguration`。

**各模块开关与属性前缀**：

| 模块 | 配置前缀 | 默认 | 备注 |
|------|----------|------|------|
| starter-web | — | 始终生效 | 由 `easywing-web` 提供唯一的全局异常处理器，见下方「异常处理器」 |
| starter-otel / framework observability | `easywing.otel` | 开启 | `exporter.endpoint` 默认 `http://localhost:4317` |
| starter-security-oauth2 | `easywing.oauth2` | 开启 | `JwtDecoder` 取自 `easywing.security.oauth2.jwt.jwk-set-uri` 或 `issuer-uri` |
| framework security | `easywing.security` | 开启 | `public-paths` 放行清单；与 starter-security-oauth2 功能重叠，注意避免同时引入 |
| starter-resilience4j | `easywing.resilience` | 开启 | |
| starter-cache | `easywing.cache.type` | `multi` | 可选 `caffeine` / `multi`（本地+Redis） |
| starter-data | `easywing.data` / `easywing.datasource.dynamic` | — | 动态数据源 |
| starter-feign | `easywing.feign` | 开启 | |
| starter-messaging | `easywing.messaging` | 开启 | |
| starter-gray | `easywing.gray` | **关闭** | 需显式 `enabled=true` |
| starter-seata | `easywing.seata` | **关闭** | `matchIfMissing = false` |
| starter-virtual-thread | `spring.threads.virtual` | 开启 | 注意前缀是 `spring.*` 而非 `easywing.*` |
| starter-ai | `easywing.ai` | 开启 | 子开关 `easywing.ai.agent`（**默认关闭**）、`chat-model`、`embedding-model`、`rag`；`chat-model` 下按 `openai`/`deepseek`/`qwen`/`ollama` 的 `api-key`/`base-url` 条件创建 `ChatModel`。`AiProperties` 前缀现为 `easywing.ai`（旧文档的 `easywing.langchain4j` 已过时） |
| led 服务 | `easywing.led` | 开启 | `file-config-enabled` 控制是否加载 YAML 三层配置；`base-dir` 解析 SDK dll 相对路径。数据同时落库（`led_screen` 等三表，Flyway 管理） |
| aid 服务 | `easywing.aid` | 开启 | `queue.type`（`redis-stream` 默认 / `local` 降级）、`ffmpeg.*`、`storage.*`、`data.tenant-enabled`（**默认关闭**，开启前需先接 JWT tenant_id → `TenantContext`）；详见下方 AID 专节 |
| SCM 服务 | `easywing.security.enabled=false` + `easywing.data.audit-enabled=false` | 全放行 | SCM 各服务关闭平台 JWT 与蛇形审计填充，改用自带 `ScmSecurityConfig` / `ScmMetaObjectHandler`；详见下方 SCM 专节 |

**新增 starter 检查清单**：① 建 `AutoConfiguration.imports`；② 类级 `@AutoConfiguration` + 条件注解；③ `@ConfigurationProperties` 类配合 `@EnableConfigurationProperties`；④ Bean 加 `@ConditionalOnMissingBean`；⑤ 在 BOM 中登记版本（如引入新依赖）。

### 请求处理与错误规范

**端口**：Gateway `8080`、System `8083`、Auth `8085`、AI `8082`（`${AI_SERVER_PORT:8082}`）、LED `8084`、AID `8086`（`${AID_SERVER_PORT:8086}`）、User 示例 `8081`；SCM 九服务 `8100`–`8180`（见 SCM 专节）。网关已配置 `/api/v1/aid/**` → `aid-service` 路由。

**统一错误格式**：所有服务返回 RFC 9457 Problem Details（`Content-Type: application/problem+json`），标准字段 `type`/`title`/`status`/`detail`/`instance`，扩展字段 `errorCode`/`timestamp`/`traceId`/`errors`。`type` 默认形如 `https://api.easywing.io/errors/<errorCode>`。

**异常体系**（`easywing-core`）：
- `BizException` — 业务异常，携带 `errorCode`/`status`/`title`/`detail`，构造器自动从 `ErrorCode` 查表补全（`new BizException(ErrorCode.RESOURCE_NOT_FOUND, "自定义详情")`）。
- `SystemException` — 系统异常，固定 500。
- `ValidationException` — 校验异常，携带 `List<ValidationError(field, message)>`。
- Token 相关：`TokenExpiredException` / `TokenSignatureException` / `TokenBlacklistedException`。
- 原则：抛异常而非返回错误码对象；服务层统一 `throw new BizException(...)`。

**错误码**：集中在 `ErrorCode`，按 `SYS`/`BIZ`/`VAL`/`AUTH`/`SEC`/`RATE`/`IDEM` 前缀编号（如 `BIZ001` 资源不存在、`VAL001` 校验失败、`RATE001` 限流），并通过 `ERROR_MAP` 映射到 HTTP 状态码与默认标题。新增错误码需在此登记。

**异常处理器**（按服务选择）：
- `easywing-web` 提供 `GlobalExceptionHandler`（`@RestControllerAdvice`），覆盖 `BizException`/`SystemException`/`ValidationException`、Spring Validation（`@Valid`/`BindException`/`ConstraintViolation`）、认证授权（`AuthenticationException`→401、`AccessDeniedException`→403）、Resilience4j（`RequestNotPermitted`→429 带 `Retry-After: 60`、`CallNotPermittedException`→503）、`ErrorResponseException` 与兜底 `Exception`。
- `easywing-boot-starter-web` 的 `WebAutoConfiguration` 已移除早期重复的 `@RestControllerAdvice`（保留注释说明由 `easywing-web` 提供唯一处理器），改动错误格式时仍需全局搜索确认无第二实现。
- AI 服务不依赖 `easywing-web`，自行实现 `AiGlobalExceptionHandler`（`web/` 包），字段与平台对齐。
- Auth 服务 `AuthExceptionHandler`（`exception/` 包）已改用 `Rfc9457ProblemDetail.builder()`，带 `errorCode`/`traceId`/`errors`。
- Gateway（WebFlux）已有 `error/GatewayErrorWebExceptionHandler`（由 `GatewayAutoConfiguration` 装配）；`RateLimitFilter` 通过 `ProblemDetailSupport.writeTooManyRequests` 返回 RFC 9457 响应（errorCode=`RATE_LIMITED`、带 traceId），旧文档中“纯文本 JSON、无错误处理器”的说法已过时。

**TraceId**：`easywing-observability` 的 `TraceIdFilter`（`Ordered.HIGHEST_PRECEDENCE + 10`）把 OTel TraceId 写入 MDC 与响应头 `X-Trace-Id`，异常处理器通过 MDC 取 `traceId`。网关侧由 `RequestIdFilter` 生成/透传 `X-Trace-Id`。

**切面**：`@RateLimit`（`RateLimitAspect`）与 `@Idempotent`（`IdempotentAspect`）均基于 Redis + Lua 脚本，仅在 `StringRedisTemplate` Bean 存在时注册。API 版本用 `@ApiVersion` 标记。

### 网关（WebFlux）

`easywing-platform-gateway` 基于 `spring-cloud-starter-gateway-server-webflux`（响应式，非 MVC），过滤器链位于 `filter/` 下：`jwt/JwtValidationFilter`、`ratelimit/RateLimitFilter`（Redis + Lua 滑动窗口）、`gray/GrayReleaseFilter`（一致性哈希流量染色）、`logging/LoggingFilter`（脱敏）。改动网关时注意保持 `Mono`/`Flux` 语义。

### 认证体系

Auth 服务用 RS256 签发 JWT，暴露 `/.well-known/jwks.json`（`JwkSetController`）；资源服务器通过 `JWK_SET_URI` 校验。注销走 Redis 黑名单（`TokenBlacklistedException`）。资源服务器侧有两套并存实现：`easywing-security` 的 `OAuth2ResourceServerConfig`（`JwtAuthConverter` 提取权限）与 `easywing-boot-starter-security-oauth2` 的 `OAuth2ResourceServerAutoConfiguration`（`@EnableMethodSecurity`，`jwk-set-uri` 优先于 `issuer-uri`）。实际接入 starter（见各服务 pom），修改鉴权行为时注意二者的 `authoritiesClaimName` 必须与 Auth 签发时的 claim 名一致。

### 数据访问

- `easywing-boot-starter-data` 集成 MyBatis-Plus + 动态数据源（`DynamicRoutingDataSource` + `DynamicDataSourceContextHolder`）。
- System 服务用 Flyway 管理 DDL（`src/main/resources/db/migration`），逻辑删除字段 `deleted`，主键策略 `assign_id`。
- 虚拟线程：`easywing-boot-starter-virtual-thread` 通过 `spring.threads.virtual.enabled=true`（默认开启）将 `AsyncTaskExecutor` 切到虚拟线程；Web 容器另需在服务配置 `server.tomcat.threads.virtual: true`。

### AI 服务

`easywing-platform-ai` 集成 LangChain4j，包结构按能力域划分（`agent/`、`agentdef/`、`workspace/`、`tool/`、`skill/`、`rag/`、`multiagent/`、`mcp/`、`memory/`、`session/`、`multimodal/`、`sandbox/`、`cost/`、`provider/`、`websocket/` 等）。REST 入口集中在 `gateway/AiGatewayController`（`/api/v1/ai/**`），流式接口返回 `Flux`/SSE；Provider 通过 `AiProviderRegistry` 路由，配置属性见 `AiProperties`（前缀 `easywing.ai`）与 `application-example.yml`。

- **会话与分享**：`/sessions/**` 一组端点（列表/导出/搜索/分支/chat/share 等）；`ShareLinkService` 走 `ShareLinkStore`（`easywing.ai.share.storage-type=memory|redis`，默认关闭 `enabled=false`，限流 `rateLimitPerMinute`）。
- **Agent 定义**：`agentdef/AgentDefinitionController`（`/api/v1/ai/agents`），需 `easywing.ai.agent-def.enabled=true`（默认开）；支持 `/share`、机器客户端 `admin/all` 与工具白名单，`AgentCaller` 统一 JWT 身份解析。存储由 `easywing.ai.agent-def.storage-type` 决定。
- **Workspace（实验性）**：`workspace/WorkspaceController`（`/api/v1/ai/workspaces`），需 `easywing.ai.workspace.enabled=true`（**默认关闭**）；提供文件树/读写/`bash` 能力，`allowBash` 默认 false。Redis 存储实现 `RedisWorkspaceStore`，生产 profile 中 `share`/`workspace`/`agent-def`/`prompt` 的 `storage-type` 切为 `redis`。会话查询与 JWT 身份已按租户隔离，改动时保持 `TenantContext`/`SessionOwnership` 语义。
- **WebSocket**：`/ws/agent` 由 `WebSocketTokenInterceptor` 在握手阶段独立校验（Spring Security 不拦截握手），执行链路已接入 Agent 定义。

### AID 漫剧工坊服务

`easywing-platform-aid` 是漫剧创作工坊，M0/M1 阶段骨架（数据模型 + CRUD + FFmpeg 合成 + 任务队列）；需求/预研文档在 `docs/AID漫剧工坊_*.md`。

- **REST**：`/api/v1/aid/**` — `projects`、`episodes`、`visual-settings`（含 `/export`、`/import`）、`assets`（含 `/upload`、`/files/{fileName}`）、`shots`、`tasks`、`health`（public-paths 放行）；网关已配路由。
- **数据**：Flyway 管理 6 张 `aid_*` 表（`V1__init_aid_schema.sql`）；MyBatis-Plus `assign_id` + 逻辑删除 `deleted`。
- **任务队列**：`task/TaskQueueAutoConfiguration` 按 `easywing.aid.queue.type` 装配 `RedisStreamTaskQueue`（默认，需 `StringRedisTemplate`）或 `LocalTaskQueue`（无 Redis 降级，不跨实例/不持久化）。队列键默认 `aid:tasks`、组 `aid-workers`，含 reclaim/去重/max-len 配置。
- **FFmpeg/存储**：`ffmpeg/FfmpegService`（时间线合成/配音对位/字幕烧录，需外部 `ffmpeg`/`ffprobe`，`AID_FFMPEG_*` 环境变量）；`storage/AssetStorageService` 默认本地磁盘 + 静态端点 `/api/v1/aid/assets/files`，生产换对象存储只需替换实现。
- **多租户**：`easywing.aid.data.tenant-enabled` 默认 false；`TenantLineInnerInterceptor` 在无 `TenantContext` 时会退化为 `tenant_id = 0`，开启前必须先接 JWT tenant_id → TenantContext 的过滤器。

### SCM 供应链管理服务

`easywing-platform-scm` 是聚合模块（parent=`easywing-platform-parent`），含 `scm-common` + 9 个服务，**共享同一个 MySQL 库 `scm`**（9 服务通过不同 context-path 区分）。根 `pom.xml:87` 登记；SCM 依赖版本只在 SCM 根 POM 的 dependencyManagement 声明，未进 BOM。

| 服务 | 端口 | context-path | 域 |
|---|---:|---|---|
| scm-system-service | 8100 | `/system` | 成员/日志/报表/工作流/消息渠道 |
| scm-base-service | 8110 | `/base` | 字典/款式类型/地区/周日历 |
| scm-item-service | 8120 | `/item` | 商品/SKC/条码/合格证 |
| scm-design-service | 8130 | `/design` | 设计档案/BOM/工艺/样衣 |
| scm-purchase-service | 8140 | `/purchase` | 供应商/采购单/询价 |
| scm-inventory-service | 8150 | `/inventory` | 库存/PDA/报表引擎 |
| scm-production-service | 8160 | `/production` | 生产跟单/送货/送检 |
| scm-finance-service | 8170 | `/finance` | 结算/付款/OMS-POS |
| scm-sales-service | 8180 | `/sales` | 销售订单/物流/售后 |

- **平台约定例外（改动前必读）**：`scm-common` 自带 `api.Result`（`{code,message,data}`，HTTP 风格整型 code）、`PageQuery`/`PageResult`、`constant/ScmErrorCode`（含 503 降级码）；`ScmExceptionHandler` 用 `@Order(HIGHEST_PRECEDENCE)` 覆盖平台 RFC 9457 处理器；各服务设 `easywing.data.audit-enabled=false`，审计列（PascalCase + Att1~6/Remark）由 `ScmMetaObjectHandler` 填充；`easywing.security.enabled=false` 时 `ScmSecurityConfig` 全放行，`HeaderAuthenticationFilter` 把网关 `X-User-Id`/`Roles`/`Permissions` 转成 Authentication。新增实体沿用 `ScmBaseEntity`（GUID）/`ScmIntIdEntity`（INT），字段逐列 `@TableField("PascalCase")`。
- **账号与隔离**：账号统一到平台 `maku_boot.sys_user`（SCM 只维护 `scm_*` 业务列）；`VdScopeResolver` 读 `sys_user.scm_vd_id` 做供应商数据隔离（表名 `scm.user.table` 可配），写操作必须 `assertOwnedByCurrentVd` 防越权。SMTP/OMS/POS 均为占位配置，靠 `SCM_MAIL_*`、`SCM_INTEGRATION_OMS_URL`、`SCM_INTEGRATION_POS_URL` 环境变量替换。
- **迁移脚本**：`sql/migrate/` 从 SQL Server `sskscm` 迁到 MySQL `scm`。`bash run_migration_window.sh --dry-run` 只导出；无参则 `run_migration.py`（导出→编码探测→UTF-8→分批 INSERT→回填款式类型→`SYS_Member`→`sys_user` 映射）后跑 `verify.py`。凭据 `SCM_MYSQL_USER`/`SCM_MYSQL_PASSWORD`。**前置条件**：原库停写、新库数据已备份、`sys_user.username` 有唯一索引；正式窗口需停 9 个服务或切只读。迁移工具细节与踩坑见 `easywing-platform-scm/sql/migrate/README.md`。
- **注意**：约 220 张表仍是仅表名骨架；SCM 服务 URL 要带 `/<context-path>` 前缀（README 中的 curl 示例缺前缀，照抄会 404）。

### LED 显示服务

`easywing-platform-led` 把独立 LED 显示控制系统迁入平台，统一为「多厂商 SDK 适配 + 节目下发 + 内码实时刷新」三层。

- **SDK 适配**（`sdk/`）：`SdkRegistry` 按 `effectiveProvider` 选择实现，`LedSdk` 用 `default` 方法做能力分级（如 `supportsNeimaRefresh()`）。三套实现：
  - `sdk/vision/VisionSdk` — 灵信 1.0.8，`lv_led_64.dll`，句柄式下发管线（`ProgramBuilder`）。
  - `sdk/listen/ListenSdk` — 灵信五代 V2014，`ListenPlayDll.dll`，会话句柄模型（`beginSession` → `deployOne` → `SendControl` → `EndSend`）；V2014 无 `ProgramSwitch` 导出，`switchProgram` 退化为重发节目，`supportsNeimaRefresh()` 为 `false`。
  - `sdk/onbon/OnbonSdk` — 仰邦 bx06 纯 Java SDK（无 JNI），TCP 5005，支持内码刷新（`true`）。
  - `com/listenvision/*`、`cn/com/listentech/*` 是**原包名**的 JNI 本地声明（dll 未随仓库分发），加载路径由 `-Dledsystem.listen.dll` 或 `easywing.led.base-dir` 解析。
- **配置**（`config/`）：`ConfigLoader` 解析三层 YAML（`config/led.yml` + `config/screens/*.yml` + `config/refresh/*.yml`），`LedConfigProperties` 承接 `easywing.led.*`。屏与刷新配置**同时**落在 `led_screen` / `led_refresh_binding` 表，由 `LedScreenRegistry` 索引，两者通过 `screenId` 关联。
- **数据源**（`datasource/`）：SPI 注册表 + 命名源，类型 `jdbc`/`http`/`counter`/`now`/`static`/`script`，失败冷却限流（阈值 3 次 / 冷却 60s）。**`script` 在 JDK 21 不可用**（Nashorn 已移除，`getEngineByName("js")` 返回 null），`BuiltinSources.ScriptSource` 会在构造时抛 `DataSourceException`。
- **刷新引擎**（`engine/LedEngine`）：`RefreshSource` 渲染模板 → `ProgramBuilder.neimaFrame` 拼 `%disp` 帧 → SDK 下发。注意 `neimaFrame` 只拼接 `RefreshContext#renderText` 的返回值，**模板套用发生在 `RefreshSource` 层**，改协议时别在 `neimaFrame` 里重复套模板。
- **REST**：`/api/led/**`（网关路由已配），权限 `led:screen:*`；`GET /api/led/status` 在 `easywing.security.public-paths` 放行。
- **依赖注意**：onbon/uia/simple-xml/rxtx 是本地 `~/.m2` 安装的非公开 SDK，`pom.xml` 里已标 `<optional>true</optional>`，换机器构建前需重新 install。

## 代码风格

- 遵循 Google Java Style（4 空格缩进、120 列、LF），由 Spotless（Palantir）+ Checkstyle 双重约束。
- import 顺序：`java.*` → `jakarta.*` → `org.*` → `com.*` → `com.easywing.*`。
- XML/YAML 用 2 空格缩进，见 `.editorconfig`。
- Lombok + MapStruct 已在父 POM 配置注解处理器；IDE 需开启 Annotation Processing。
- 文件头保留 Apache License 版权注释（新文件沿用现有模板）。

## 提交规范

Conventional Commits：`<type>(<scope>): <subject>`。type 取 `feat|fix|docs|style|refactor|perf|test|chore|deps`，破坏性变更在 type 后加 `!`。提交前确保 `mvn spotless:apply` 与测试通过。

## 文档与部署入口

- `llms.txt` 是面向 LLM 的项目速查（模块/SCM/编码规范摘录），与 `README.md`、`CLAUDE.md` 并列维护。
- `docs/Java开发手册(黄山版).pdf` 是编码规约来源；`llms.txt` 摘录了高频规约。`docs/` 下多数业务 PRD 属于外部项目（LED/漫剧/LibreChat/麦田），不是平台自身规范，见 `docs/README.md` 的「非本项目文档」。
- Helm Chart 在 `helm/easywing-platform/`（入口 `values.yaml`、`templates/`，含 AI/Auth/Gateway/LED/System/MySQL/Nacos/Redis/Ingress），部署指南见 `docs/EasyWingPlatform_部署指南.md` 与 `docs/DEPLOYMENT_CHECKLIST.md`。
- CI（`.github/workflows/`）：`build.yml` 跑 Maven 构建+测试、UI lint/type-check/test/build、Native 检查；`code-quality.yml` 跑 Spotless（阻断）、Checkstyle/SpotBugs/Sonar（continue-on-error）。

## 注意事项

- `AGENTS.md` 当前内容为外部记忆上下文快照，非项目规则来源；以本文件与 `README.md` 为准。
- 根 `docker-compose.yml` 会构建并启动全部服务，本地开发若只需基础设施可用 `easywing-platform-samples/docker-compose.yml`。
- MySQL 初始化脚本位于 `docker/mysql/init/`（挂载为 `/docker-entrypoint-initdb.d`），仅在数据卷首次创建时执行，只建库授权，表结构交给各服务 Flyway。
- 密钥/生产配置通过环境变量注入（如 `NACOS_AUTH_TOKEN`、`OPENAI_API_KEY`、`ADMIN_PASSWORD`、`SCM_MYSQL_PASSWORD`），不要把默认凭据提交到仓库。
