# EasyWing Platform AI

企业级 AI 服务模块，支持多模型提供商、Agent、MCP、知识库和工具调用。

## 核心特性

### 1. 多模型提供商支持

- **OpenAI**: GPT-4o, GPT-4o Mini, GPT-4 Turbo, GPT-3.5 Turbo
- **Anthropic**: Claude 3.5 Sonnet, Claude 3 Opus, Claude 3 Sonnet
- **Google**: Gemini 2.0 Flash, Gemini 1.5 Pro, Gemini 1.5 Flash

### 2. 标准协议兼容

- **Chat Completions API**: OpenAI 兼容
- **Messages API**: Anthropic 兼容
- **Responses API**: Google Gemini 兼容
- **交错思考**: 支持 Claude 的 thinking 特性

### 3. MCP (Model Context Protocol)

- 标准化工具调用协议
- 资源管理
- 提示模板
- 跨平台兼容

### 4. Agent 框架

- 多轮对话支持
- 工具调用链
- 技能系统
- 迭代执行控制

### 5. 记忆与上下文管理

- Redis 分布式存储
- 智能上下文压缩
- 会话摘要生成
- 历史消息检索

### 6. SKILL 系统

- 技能注册与发现
- 内置代码助手技能
- 内置数据分析技能
- 可扩展技能架构

### 7. 工具调用

- 统一的工具接口
- 工具注册表
- 异步执行支持
- 执行结果缓存

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.easywing.platform</groupId>
    <artifactId>easywing-platform-ai</artifactId>
    <version>${revision}</version>
</dependency>
```

### 2. 配置 API Key

```yaml
easywing:
  ai:
    enabled: true
    providers:
      openai:
        enabled: true
        apiKey: ${OPENAI_API_KEY}
        model: gpt-4o
      anthropic:
        enabled: true
        apiKey: ${ANTHROPIC_API_KEY}
        model: claude-3-5-sonnet-20241022
```

### 3. 使用 AI 服务

```java
@Autowired
private AiProviderRegistry providerRegistry;

public void chat() {
    ChatCompletionRequest request = ChatCompletionRequest.builder()
            .model("gpt-4o")
            .messages(List.of(
                    ChatMessage.builder()
                            .role("user")
                            .content("Hello, how are you?")
                            .build()
            ))
            .temperature(0.7)
            .build();

    ChatCompletionResponse response = providerRegistry.chat(request).block();
}
```

## API 端点

所有 REST 端点位于 `/api/v1/ai` 前缀下（`public-paths` 除外），并要求 JWT 认证。

### 对话与模型

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/chat/completions` | OpenAI 兼容对话补全 |
| POST | `/chat/completions/stream` | SSE 流式对话补全 |
| POST | `/messages` | Anthropic 兼容消息接口 |
| GET | `/models`、`/models/{model}` | 模型列表与详情 |
| GET | `/providers` | 已装配的模型提供商 |
| GET/POST/DELETE | `/custom-endpoints`、`/custom-endpoints/{id}` | 自定义 OpenAI 兼容端点 |

### Agent 执行

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/agent/execute` | 自动选择简单对话、ReAct 或 Function Calling；可通过 `easywing.ai.agent.error-recovery-enabled=true` 开启失败恢复 |
| POST | `/agent/execute/planned` | Plan & Execute：先规划再逐步执行 |
| POST | `/agent/execute/reflected` | 执行后由模型评审，不达标时携带反馈重试 |
| GET | `/agent/execute/stream` | SSE 流式 ReAct Agent |
| GET | `/agent/config` | 当前 Agent 默认配置 |
| POST | `/subagents/delegate` | 任务分解与委派 |

Function Calling 会执行模型返回的 `tool_calls`，按 `call_id` 回填工具结果并继续推理；
工具白名单在**执行阶段**再次校验，单轮最多 20 个工具调用，总调用数受 `maxToolCalls` 限制。

### 工具、技能与 MCP

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/tools` | 可用工具列表 |
| POST | `/tools/execute`、`/tools/execute/batch` | 单个/批量工具执行 |
| GET/DELETE | `/tools/cache`、`/tools/cache/stats` | 工具缓存清理与统计 |
| GET/POST/DELETE | `/skills`、`/skills/{name}` | 技能定义管理 |
| POST | `/skills/{skillName}/execute`、`/skills/auto/execute`、`/skills/chain` | 技能执行、自动选择与链式执行 |
| GET | `/skills/recommend` | 技能推荐 |
| GET | `/mcp/servers`、`/mcp/servers/{serverName}/tools` | MCP 服务器与工具发现 |
| POST | `/mcp/servers/{serverName}/tools/{toolName}` | 调用 MCP 工具 |

### RAG、检索与多模态

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/rag/query` | 检索增强生成；用户与租户归属强制取自 JWT |
| POST | `/rag/documents` | 写入知识库文档；服务端生成文档 ID 并覆盖归属 |
| POST | `/rag/documents/upload` | 上传文本文件并写入知识库 |
| GET/DELETE | `/rag/documents`、`/rag/documents/{documentId}` | 文档列表、详情与删除 |
| POST | `/search` | 联网搜索、正文抓取与重排 |
| POST | `/multimodal` | TEXT + IMAGE 多模态理解 |
| POST | `/image/generate`、`/image/edit` | 文生图与图生图（默认关闭） |
| GET | `/image/models` | 可用出图模型 |

### 会话、记忆与压缩

| 方法 | 路径 | 说明 |
|---|---|---|
| GET/POST | `/sessions` | 会话列表与创建 |
| GET/DELETE/PATCH | `/sessions/{sessionId}`、`/sessions/{sessionId}/model` | 会话详情、删除与模型切换 |
| POST | `/sessions/{sessionId}/chat`、`/continue` | 会话内对话与继续生成 |
| PUT | `/sessions/{sessionId}/messages/{messageIndex}` | 编辑指定消息 |
| POST | `/sessions/{sessionId}/compact` | 手动压缩会话上下文 |
| POST/GET | `/sessions/{sessionId}/fork`、`/branches`、`/diff` | 会话分支与差异比较 |
| POST/GET/DELETE | `/sessions/{sessionId}/share(s)`、`/shares/{shareId}` | 会话分享管理 |
| GET | `/shared/{token}` | 通过分享令牌读取共享会话 |
| GET/POST/DELETE | `/memory/{conversationId}`、`/messages` | 会话内上下文记忆 |
| POST | `/memory/long-term/search`、`/extract`、`/summarize` | 长期记忆检索、提取与摘要 |
| GET | `/memory/long-term/type/{type}` | 按类型检索长期记忆 |
| POST/PATCH/DELETE | `/memory/long-term`、`/memory/long-term/{memoryId}`、`/importance` | 长期记忆保存、更新与删除 |

### 代码沙箱

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/sandbox/languages` | 支持的语言与当前隔离模式 |
| POST | `/sandbox/execute` | JSON 执行；同路径也支持 `multipart/form-data` 文件输入 |

沙箱默认不注册。生产环境必须配置 `easywing.ai.sandbox.enabled=true` 与 `mode=docker`，
详见下方“代码沙箱”。

## 工具调用

### 定义工具

```java
@Component
public class MyTool implements AiTool {

    @Override
    public String getName() {
        return "my_tool";
    }

    @Override
    public String getDescription() {
        return "Description of what this tool does";
    }

    @Override
    public Map<String, Object> getParameters() {
        return Map.of(
            "param1", Map.of("type", "string", "description", "Parameter description")
        );
    }

    @Override
    public Mono<Map<String, Object>> execute(Map<String, Object> arguments) {
        // Tool logic
        return Mono.just(Map.of("result", "success"));
    }
}
```

### 使用工具

```java
@Autowired
private ToolExecutor toolExecutor;

public void callTool() {
    Map<String, Object> result = toolExecutor.executeTool("my_tool", Map.of("param1", "value"))
            .block();
}
```

## MCP 协议

### 连接到 MCP 服务器

```java
@Autowired
private McpClient mcpClient;

public void connectMcp() {
    McpClient.McpSession session = mcpClient.connect(
            "http://localhost:8080/mcp",
            McpRequest.McpClientInfo.builder()
                    .name("my-client")
                    .version("1.0.0")
                    .build()
    ).block();

    // List available tools
    List<McpTool> tools = session.listTools().block();
}
```

## 会话管理

```java
@Autowired
private SessionManager sessionManager;

public void manageSession() {
    // Create session
    ConversationSession session = sessionManager.createSession("user123", "My Chat")
            .block();

    // Get session
    Optional<ConversationSession> found = sessionManager.getSession(session.getId())
            .block();

    // Archive session
    sessionManager.archiveSession(session.getId()).block();
}
```

## 上下文压缩与会话存储

会话压缩支持手动触发，优先调用模型生成摘要，模型不可用时回退为规则摘要：

```yaml
easywing:
  ai:
    compression:
      enabled: true
      targetTokens: 8000
      keep-last-messages: 6

    session:
      storage-type: redis          # memory（单机开发）或 redis（生产）
      default-ttl-seconds: 86400
```

Redis 会话索引按“租户 + 用户”隔离，更新使用版本号 CAS，避免并发请求互相覆盖消息。

## 架构图

```
┌─────────────────────────────────────────────────────────────┐
│                      AI Gateway                             │
│  ┌─────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │ Chat        │  │ Messages     │  │ Responses        │  │
│  │ Completions │  │ API          │  │ API              │  │
│  └─────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    Provider Registry                        │
│  ┌──────────┐  ┌───────────┐  ┌────────┐  ┌─────────────┐  │
│  │ OpenAI   │  │ Anthropic │  │ Google │  │ Custom      │  │
│  │ Provider │  │ Provider  │  │ Provider│  │ Provider    │  │
│  └──────────┘  └───────────┘  └────────┘  └─────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                      Agent Executor                         │
│  ┌────────────┐  ┌──────────┐  ┌────────┐  ┌────────────┐   │
│  │ Skill      │  │ Tool     │  │ Memory │  │ Compression│   │
│  │ Registry   │  │ Executor │  │ Manager│  │ Context    │   │
│  └────────────┘  └──────────┘  └────────┘  └────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    MCP Protocol Layer                       │
│  ┌────────────┐  ┌──────────┐  ┌────────────────────────┐   │
│  │ MCP Server │  │ MCP Client│  │ Tool Definitions       │   │
│  └────────────┘  └──────────┘  └────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

## 异常处理

服务通过 `AiGlobalExceptionHandler` 将异常统一转换为 RFC 9457 Problem Details
（`Content-Type: application/problem+json`），扩展字段与平台其他服务保持一致：
`errorCode`、`timestamp`、`traceId`、`errors`。

覆盖 `BizException`、`SystemException`、`ValidationException`、`@Valid` 参数校验、
参数缺失 / 类型不匹配、请求体不可读、404、`AccessDeniedException` 以及兜底异常。
未认证请求由 Spring Security 的 `JwtAuthenticationEntryPoint` 直接返回
`401 application/problem+json`（`errorCode=AUTH001`），`traceId` 优先取请求头 `X-Trace-Id`。

## 安全

### 认证

服务引入 `easywing-boot-starter-security-oauth2`，作为 OAuth2 资源服务器校验 JWT。
配置前缀与 `system` 服务一致：

```yaml
easywing:
  security:
    public-paths:
      - /actuator/**
      - /api/v1/ai/health
      - /swagger-ui/**
      - /v3/api-docs/**
    oauth2:
      jwt:
        jwk-set-uri: ${JWK_SET_URI:http://auth-service/.well-known/jwks.json}
        authorities-claim-name: roles
        username-claim-name: preferred_username
```

除 `public-paths` 外的全部 `/api/v1/ai/**` 端点都需要 `Authorization: Bearer <token>`。

### WebSocket

`/ws/agent` 的握手请求**不经过** Spring Security 过滤器链，由
`WebSocketTokenInterceptor` 在握手阶段独立校验 JWT（`easywing.ai.websocket.require-token`
默认 `true`）。浏览器端无法设置自定义请求头，令牌通过查询参数传入：

```javascript
const ws = new WebSocket(`ws://localhost:8082/ws/agent?token=${accessToken}`);
```

执行消息会透传握手 JWT 的用户与租户；客户端上报的身份字段不会被信任。处理器还限制
单条消息字节数、单连接时间窗口内消息数、`prompt` 长度与数值参数范围：

```yaml
easywing:
  ai:
    websocket:
      max-message-bytes: 65536
      max-messages-per-window: 60
      rate-window: 10s
```

### 直连风险

服务默认监听 `8082`。生产部署应通过网关（`/api/v1/ai/**` 路由）暴露，
避免将 `8082` 直接暴露给不可信网络。

## 代码沙箱

`CodeExecutionSandbox` 由 `easywing.ai.sandbox.enabled=true` 控制注册，**默认关闭**。
支持两种模式：

- `process`（默认）：`ProcessBuilder` 子进程 + 临时目录，无内核级隔离边界，仅用于可信开发环境。
- `docker`（生产推荐）：每次执行启动一次性容器，仅挂载沙箱工作目录，并强制应用网络、内存、CPU、
  进程数与权限限制；Docker 不可用时直接拒绝执行，不会静默降级到 `process`。

```yaml
easywing:
  ai:
    sandbox:
      enabled: true
      mode: docker
      max-execution-time: 10000
      max-memory-mb: 512
      max-output-size: 10240
      allow-network-access: false
      allow-file-system-access: false
      docker:
        binary: docker
        network: bridge             # 仅 allow-network-access=true 时使用；默认 none
        cpus: 0.5
        pids-limit: 100
        user: ""                    # 留空沿用镜像默认用户
        read-only-rootfs: false
        warm-images-on-startup: true
        images:                     # 可按语言覆盖为内部加固镜像
          python: registry.internal/sandbox/python:3.12-slim
          javascript: registry.internal/sandbox/node:22-slim
```

Docker 模式会应用 `--network none`（除非显式允许联网）、`--memory`、`--cpus`、`--pids-limit`、
`--cap-drop ALL`、`--security-opt no-new-privileges` 与 `/tmp` tmpfs；超时时按容器唯一名称强制移除。
输入/输出文件数量与大小均受 `SandboxProperties` 限额约束，结果文件以 base64 返回。

## 存储与多模态说明

- `EmbeddingService` 配置 OpenAI API Key 时调用真实 `/v1/embeddings`；未配置时退化为
  **确定性随机向量**，无语义能力，RAG 检索结果不可用，启动时会打印 WARN。
- `MultiModalService` 支持真实的 TEXT + IMAGE 视觉理解；图片以 URL 或 base64 Data URI 传给视觉模型。
  AUDIO、VIDEO、DOCUMENT 当前显式返回 400，不返回模拟数据。
- 图像生成/编辑由 `ImageGenerationService` 走 OpenAI 兼容接口，默认关闭。
- 开发环境可使用内存向量存储；其集合内部为并发结构，支持并发读写与按 ID 幂等更新。

## License

MIT
