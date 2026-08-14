# 智能Agent平台 后端技术架构文档

> 本文档对应 PRD.md，定义后端服务的技术选型、整体架构、模块划分、数据库设计、API 规范与关键技术方案。
> 严格遵循全局编码规范（Java 后端全栈规范：统一返回结构、Service 层事务、全局异常、SLF4J 日志、逻辑删除、分页插件、联表≤3 张等）。

## 1. 总体架构

### 1.1 架构分层

```mermaid
flowchart TB
    subgraph Client["客户端"]
        Web["前端控制台 Vue3"]
        OpenApi["第三方系统"]
        Job["定时任务"]
    end

    subgraph Gateway["网关层"]
        GW["API 网关<br/>鉴权 / 限流 / 路由"]
    end

    subgraph Services["微服务层（Spring Cloud Alibaba）"]
        Auth["认证服务<br/>auth-service"]
        Agent["Agent 服务<br/>agent-service"]
        Workflow["工作流引擎<br/>workflow-service"]
        Knowledge["知识库服务<br/>knowledge-service"]
        Model["模型网关<br/>model-gateway"]
        Plugin["插件服务<br/>plugin-service"]
        Conversation["会话服务<br/>conversation-service"]
        Monitor["监控服务<br/>monitor-service"]
        System["系统服务<br/>system-service"]
    end

    subgraph Middleware["中间件"]
        MySQL[("MySQL 8.0<br/>业务数据")]
        Redis[("Redis 7<br/>缓存/会话/限流")]
        ES[("Elasticsearch 8<br/>日志检索")]
        Milvus[("Milvus<br/>向量库")]
        MinIO[("MinIO<br/>对象存储")]
        MQ["RocketMQ<br/>异步消息"]
    end

    subgraph Infra["基础设施"]
        Nacos["Nacos<br/>注册/配置中心"]
        Sentinel["Sentinel<br/>熔断限流"]
        SkyWalking["SkyWalking<br/>链路追踪"]
        XXLJob["XXL-Job<br/>定时任务"]
    end

    Web --> GW
    OpenApi --> GW
    Job --> XXLJob
    GW --> Auth
    GW --> Agent
    GW --> Workflow
    GW --> Knowledge
    GW --> Model
    GW --> Plugin
    GW --> Conversation
    GW --> Monitor
    GW --> System
    Auth --> MySQL
    Auth --> Redis
    Agent --> MySQL
    Agent --> Redis
    Workflow --> MySQL
    Workflow --> MQ
    Knowledge --> MySQL
    Knowledge --> Milvus
    Knowledge --> MinIO
    Model --> MySQL
    Model --> Redis
    Plugin --> MySQL
    Conversation --> MySQL
    Conversation --> ES
    Conversation --> MQ
    Monitor --> MySQL
    Monitor --> ES
    Monitor --> Redis
    System --> MySQL
    Services -.-> Nacos
    Services -.-> Sentinel
    Services -.-> SkyWalking
```

### 1.2 服务间通信

| 场景 | 通信方式 | 说明 |
|------|---------|------|
| 前端 → 后端 | HTTP RESTful | 经 API 网关统一鉴权 |
| 服务间同步调用 | OpenFeign | 使用 `/feign/` 前缀，网关拦截 |
| 服务间异步通信 | RocketMQ | 会话结束、监控指标采集、告警触发 |
| 第三方系统调用 | HTTP | 使用 `/open-api/` 前缀，专用网关鉴权 |
| 定时任务触发 | XXL-Job | 使用 `/job/` 前缀，网关拦截 |

### 1.3 技术选型

| 类别 | 技术 | 版本 | 说明 |
|------|------|------|------|
| 语言 | Java | 17 | LTS 版本 |
| 框架 | Spring Boot | 3.2.x | 主框架 |
| 微服务 | Spring Cloud Alibaba | 2023.x | 含 Nacos / Sentinel / Seata |
| 网关 | Spring Cloud Gateway | 4.1.x | 反应式网关 |
| ORM | MyBatis-Plus | 3.5.x | 含分页插件 / 逻辑删除 |
| 数据库 | MySQL | 8.0+ | 业务主库 |
| 缓存 | Redis | 7.0 | 会话 / 限流 / 热点缓存 |
| 向量库 | Milvus | 2.4 | 知识库向量存储 |
| 搜索 | Elasticsearch | 8.x | 会话/日志全文检索 |
| 对象存储 | MinIO | RELEASE.2024 | 文件存储 |
| 消息队列 | RocketMQ | 5.x | 异步解耦 |
| 注册中心 | Nacos | 2.3 | 服务注册 + 配置中心 |
| 分布式事务 | Seata | 2.0 | AT 模式（关键场景） |
| 链路追踪 | SkyWalking | 9.x | 全链路监控 |
| 任务调度 | XXL-Job | 2.4 | 定时任务 |
| 鉴权 | JWT + Sa-Token | 1.37 | RBAC 权限 |
| 文档 | Knife4j | 4.5 | OpenAPI 3 |
| 工作流引擎 | 自研 DAG 调度 | - | 基于 Redis + 线程池 |

## 2. 模块划分

### 2.1 服务职责

| 服务 | 端口 | 职责 | 核心表 |
|------|------|------|--------|
| auth-service | 8001 | 登录、JWT 签发、权限校验、用户/角色/团队 | user_info、role、team、user_role |
| agent-service | 8002 | Agent CRUD、配置、版本、发布 | agent_info、agent_version、agent_config |
| workflow-service | 8003 | 工作流编排、调试、执行调度 | workflow_definition、workflow_node、workflow_edge |
| knowledge-service | 8004 | 知识库、文件、切片、向量化、检索 | knowledge_base、knowledge_file、knowledge_slice |
| model-gateway | 8005 | 多模型路由、参数透传、限流、Token 统计 | model_info、model_group、model_call_log |
| plugin-service | 8006 | 插件定义、HTTP 调用、调试、日志 | plugin_info、plugin_log |
| conversation-service | 8007 | 会话、消息、执行轨迹、标注 | conversation、conversation_message、conversation_trace |
| monitor-service | 8008 | 指标聚合、看板查询、告警 | monitor_metric、alert_info |
| system-service | 8009 | 用户、角色、权限、操作日志、系统配置 | operation_log、system_config |

### 2.2 模块包结构（统一规范）

```
com.company.agent.{service}
├── {service}-api           # 对外暴露的 DTO 和 Feign 接口
│   └── src/main/java
│       └── com.company.agent.{service}.api
│           ├── dto         # 数据传输对象（出参/入参）
│           ├── vo          # 视图对象
│           ├── enums       # 枚举
│           └── feign       # Feign 接口
├── {service}-domain        # 领域层
│   └── src/main/java
│       └── com.company.agent.{service}.domain
│           ├── entity      # 实体（PO）
│           ├── mapper      # MyBatis Mapper
│           └── service     # 领域服务接口 + 实现
├── {service}-app           # 应用层（Web 入口）
│   └── src/main/java
│       └── com.company.agent.{service}.app
│           ├── controller  # Controller（/api/）
│           ├── controller.feign  # Feign Controller（/feign/）
│           ├── controller.job    # Job Controller（/job/）
│           ├── controller.open   # OpenApi Controller（/open-api/）
│           ├── config       # 配置类
│           ├── manager      # 业务 Manager（复杂业务编排）
│           └── Application.java
└── {service}-infra          # 基础设施层
    └── src/main/java
        └── com.company.agent.{service}.infra
            ├── config       # 中间件配置
            ├── client       # 外部客户端
            └── util         # 工具类
```

## 3. 数据库设计

### 3.1 通用规范

1. 所有表必须包含：`id`（雪花 ID）、`create_time`、`update_time`、`delete_flag`（0 未删 1 已删）
2. 创建/修改时间由 MyBatis-Plus 自动填充，禁止手动赋值
3. 逻辑删除字段 `delete_flag`，由 MyBatis-Plus 全局配置
4. 字段名小写 + 下划线，禁止 SQL 中写业务逻辑
5. 联表查询不超过 3 张
6. 禁止 `SELECT *`，必须明确字段
7. 仅更新变更字段，使用 MyBatis-Plus 的 `updateById` 动态 SQL
8. 分页统一使用 `Page` 对象 + 分页插件

### 3.2 核心表设计

#### 3.2.1 认证与权限

```sql
-- 用户表
CREATE TABLE user_info (
    id              BIGINT       PRIMARY KEY COMMENT '用户ID',
    username        VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password        VARCHAR(128) NOT NULL COMMENT '密码（BCrypt）',
    nickname        VARCHAR(50)  NOT NULL COMMENT '昵称',
    email           VARCHAR(100) COMMENT '邮箱',
    phone           VARCHAR(20)  COMMENT '手机号',
    avatar          VARCHAR(255) COMMENT '头像URL',
    team_id         BIGINT       COMMENT '团队ID',
    status          TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 1启用 0禁用',
    last_login_time DATETIME     COMMENT '最近登录时间',
    last_login_ip   VARCHAR(50)  COMMENT '最近登录IP',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delete_flag     TINYINT      NOT NULL DEFAULT 0,
    INDEX idx_team_id (team_id),
    INDEX idx_status (status)
) ENGINE=InnoDB COMMENT='用户表';

-- 角色表
CREATE TABLE role (
    id          BIGINT      PRIMARY KEY,
    code        VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    name        VARCHAR(50) NOT NULL COMMENT '角色名称',
    desc        VARCHAR(255) COMMENT '说明',
    data_scope  VARCHAR(20) NOT NULL DEFAULT 'self' COMMENT '数据范围 all/team/self',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delete_flag TINYINT     NOT NULL DEFAULT 0
) ENGINE=InnoDB COMMENT='角色表';

-- 用户角色关联表
CREATE TABLE user_role (
    id          BIGINT PRIMARY KEY,
    user_id     BIGINT NOT NULL,
    role_id     BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB COMMENT='用户角色关联';

-- 权限表
CREATE TABLE permission (
    id          BIGINT PRIMARY KEY,
    parent_id   BIGINT DEFAULT 0,
    key         VARCHAR(100) NOT NULL UNIQUE COMMENT '权限标识 agent:create',
    name        VARCHAR(50) NOT NULL,
    type        VARCHAR(20) NOT NULL COMMENT 'menu/button',
    sort        INT DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB COMMENT='权限表';

-- 角色权限关联表
CREATE TABLE role_permission (
    id            BIGINT PRIMARY KEY,
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    UNIQUE KEY uk_role_perm (role_id, permission_id)
) ENGINE=InnoDB COMMENT='角色权限关联';

-- 团队表
CREATE TABLE team (
    id          BIGINT PRIMARY KEY,
    name        VARCHAR(50) NOT NULL,
    desc        VARCHAR(255),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delete_flag TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB COMMENT='团队表';
```

#### 3.2.2 Agent 管理

```sql
-- Agent 主表
CREATE TABLE agent_info (
    id            BIGINT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL COMMENT 'Agent名称',
    avatar        VARCHAR(255) COMMENT '头像',
    scene         VARCHAR(50) COMMENT '场景 office/customer-service/...',
    desc          VARCHAR(500) COMMENT '描述',
    tags          VARCHAR(500) COMMENT '标签 JSON 数组',
    status        VARCHAR(20) NOT NULL DEFAULT 'draft' COMMENT 'draft/testing/published/offline',
    model_id      BIGINT COMMENT '默认模型ID',
    call_count    BIGINT DEFAULT 0 COMMENT '累计调用次数',
    success_rate  DECIMAL(5,2) DEFAULT 0 COMMENT '成功率',
    avg_latency   INT DEFAULT 0 COMMENT '平均耗时ms',
    team_id       BIGINT COMMENT '所属团队（数据隔离）',
    creator_id    BIGINT NOT NULL COMMENT '创建人',
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delete_flag   TINYINT NOT NULL DEFAULT 0,
    INDEX idx_status (status),
    INDEX idx_team_id (team_id),
    INDEX idx_creator_id (creator_id)
) ENGINE=InnoDB COMMENT='Agent 信息表';

-- Agent 角色配置
CREATE TABLE agent_role_config (
    id           BIGINT PRIMARY KEY,
    agent_id     BIGINT NOT NULL,
    role_prompt  TEXT COMMENT '身份提示词',
    personality  VARCHAR(500) COMMENT '性格',
    rules        TEXT COMMENT '准则 JSON 数组',
    forbidden    TEXT COMMENT '禁止回答 JSON 数组',
    create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_agent (agent_id)
) ENGINE=InnoDB COMMENT='Agent 角色配置';

-- Agent 能力配置
CREATE TABLE agent_ability_config (
    id               BIGINT PRIMARY KEY,
    agent_id         BIGINT NOT NULL,
    knowledge_ids    VARCHAR(500) COMMENT '知识库ID JSON 数组',
    plugin_ids       VARCHAR(500) COMMENT '插件ID JSON 数组',
    memory_enabled   TINYINT DEFAULT 1,
    memory_duration  INT DEFAULT 30 COMMENT '记忆保留天数',
    sensitive_filter TINYINT DEFAULT 1,
    biz_scope        VARCHAR(255),
    create_time      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_agent (agent_id)
) ENGINE=InnoDB COMMENT='Agent 能力配置';

-- Agent 参数配置
CREATE TABLE agent_param_config (
    id            BIGINT PRIMARY KEY,
    agent_id      BIGINT NOT NULL,
    model_id      BIGINT,
    max_reply     INT DEFAULT 10,
    timeout       INT DEFAULT 60,
    memory_rounds INT DEFAULT 5,
    temperature   DECIMAL(3,2) DEFAULT 0.70,
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_agent (agent_id)
) ENGINE=InnoDB COMMENT='Agent 参数配置';

-- Agent 版本表
CREATE TABLE agent_version (
    id          BIGINT PRIMARY KEY,
    agent_id    BIGINT NOT NULL,
    version     VARCHAR(20) NOT NULL COMMENT '版本号 v1.0.0',
    remark      VARCHAR(500) COMMENT '版本备注',
    status      VARCHAR(20) NOT NULL DEFAULT 'history' COMMENT 'current/history',
    snapshot    TEXT COMMENT '配置快照 JSON',
    operator_id BIGINT NOT NULL,
    operator    VARCHAR(50),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_agent_id (agent_id),
    UNIQUE KEY uk_agent_version (agent_id, version)
) ENGINE=InnoDB COMMENT='Agent 版本表';
```

#### 3.2.3 工作流

```sql
-- 工作流定义
CREATE TABLE workflow_definition (
    id          BIGINT PRIMARY KEY,
    agent_id    BIGINT NOT NULL,
    version     INT NOT NULL DEFAULT 1,
    status      VARCHAR(20) DEFAULT 'draft' COMMENT 'draft/published',
    variables   TEXT COMMENT '全局变量 JSON',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delete_flag TINYINT NOT NULL DEFAULT 0,
    INDEX idx_agent_id (agent_id)
) ENGINE=InnoDB COMMENT='工作流定义';

-- 工作流节点
CREATE TABLE workflow_node (
    id            BIGINT PRIMARY KEY,
    workflow_id   BIGINT NOT NULL,
    node_key      VARCHAR(50) NOT NULL COMMENT '节点唯一标识',
    type          VARCHAR(20) NOT NULL COMMENT 'start/end/llm/tool/knowledge/condition/loop/variable/text',
    label         VARCHAR(100) NOT NULL,
    params        TEXT COMMENT '节点参数 JSON',
    position_x   INT DEFAULT 0,
    position_y   INT DEFAULT 0,
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_workflow_id (workflow_id),
    UNIQUE KEY uk_workflow_node (workflow_id, node_key)
) ENGINE=InnoDB COMMENT='工作流节点';

-- 工作流连线
CREATE TABLE workflow_edge (
    id            BIGINT PRIMARY KEY,
    workflow_id   BIGINT NOT NULL,
    source_node_key VARCHAR(50) NOT NULL,
    target_node_key VARCHAR(50) NOT NULL,
    condition     VARCHAR(255) COMMENT '条件表达式',
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_workflow_id (workflow_id)
) ENGINE=InnoDB COMMENT='工作流连线';
```

#### 3.2.4 知识库

```sql
-- 知识库
CREATE TABLE knowledge_base (
    id                   BIGINT PRIMARY KEY,
    name                 VARCHAR(100) NOT NULL,
    desc                 VARCHAR(500),
    file_count           INT DEFAULT 0,
    slice_count          INT DEFAULT 0,
    status               VARCHAR(20) DEFAULT 'idle' COMMENT 'idle/indexing/ready/error',
    chunk_size           INT DEFAULT 500,
    overlap              INT DEFAULT 50,
    top_k                INT DEFAULT 5,
    similarity_threshold DECIMAL(3,2) DEFAULT 0.70,
    embedding_model_id   BIGINT COMMENT '向量化使用的模型',
    team_id              BIGINT COMMENT '所属团队',
    creator_id           BIGINT NOT NULL,
    create_time          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delete_flag          TINYINT NOT NULL DEFAULT 0,
    INDEX idx_team_id (team_id)
) ENGINE=InnoDB COMMENT='知识库';

-- 知识库文件
CREATE TABLE knowledge_file (
    id          BIGINT PRIMARY KEY,
    kb_id       BIGINT NOT NULL,
    name        VARCHAR(255) NOT NULL,
    type        VARCHAR(20) NOT NULL COMMENT 'pdf/word/excel/txt/markdown/url',
    size        BIGINT COMMENT '字节',
    storage_url VARCHAR(500) COMMENT '对象存储路径',
    slice_count INT DEFAULT 0,
    status      VARCHAR(20) DEFAULT 'pending' COMMENT 'pending/parsing/ready/error',
    error_msg   VARCHAR(500),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delete_flag TINYINT NOT NULL DEFAULT 0,
    INDEX idx_kb_id (kb_id)
) ENGINE=InnoDB COMMENT='知识库文件';

-- 知识库切片（向量元数据，向量本身存 Milvus）
CREATE TABLE knowledge_slice (
    id            BIGINT PRIMARY KEY,
    kb_id         BIGINT NOT NULL,
    file_id       BIGINT NOT NULL,
    content       TEXT NOT NULL COMMENT '切片内容',
    tokens        INT DEFAULT 0,
    vector_status VARCHAR(20) DEFAULT 'pending' COMMENT 'pending/done/error',
    vector_id     VARCHAR(100) COMMENT 'Milvus 中的向量主键',
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_kb_id (kb_id),
    INDEX idx_file_id (file_id)
) ENGINE=InnoDB COMMENT='知识库切片';
```

#### 3.2.5 模型管理

```sql
-- 模型信息
CREATE TABLE model_info (
    id           BIGINT PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    provider     VARCHAR(50) NOT NULL COMMENT 'openai/qwen/wenxin/spark/baichuan/custom',
    group_id     BIGINT,
    api_key      VARCHAR(255) NOT NULL COMMENT '加密存储',
    api_url      VARCHAR(500) NOT NULL,
    temperature  DECIMAL(3,2) DEFAULT 0.70,
    max_tokens   INT DEFAULT 4096,
    timeout      INT DEFAULT 60,
    qps_limit    INT DEFAULT 100,
    daily_limit  INT DEFAULT 0 COMMENT '0 不限',
    call_count   BIGINT DEFAULT 0,
    success_rate DECIMAL(5,2) DEFAULT 0,
    avg_latency  INT DEFAULT 0,
    status       TINYINT DEFAULT 1 COMMENT '1启用 0禁用',
    creator_id   BIGINT NOT NULL,
    create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delete_flag  TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB COMMENT='模型信息';

-- 模型分组
CREATE TABLE model_group (
    id          BIGINT PRIMARY KEY,
    name        VARCHAR(50) NOT NULL,
    desc        VARCHAR(255),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delete_flag TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB COMMENT='模型分组';

-- 模型调用日志（按月分表）
CREATE TABLE model_call_log (
    id           BIGINT PRIMARY KEY,
    model_id     BIGINT NOT NULL,
    agent_id     BIGINT,
    conversation_id BIGINT,
    input_tokens INT DEFAULT 0,
    output_tokens INT DEFAULT 0,
    latency      INT,
    status       VARCHAR(20) COMMENT 'success/fail',
    error_msg    VARCHAR(500),
    create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_model_id_time (model_id, create_time),
    INDEX idx_agent_id_time (agent_id, create_time)
) ENGINE=InnoDB COMMENT='模型调用日志';
```

#### 3.2.6 插件

```sql
-- 插件
CREATE TABLE plugin_info (
    id            BIGINT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    desc          VARCHAR(500),
    type          VARCHAR(20) NOT NULL COMMENT 'builtin/custom',
    icon          VARCHAR(50),
    category      VARCHAR(50),
    method        VARCHAR(10) NOT NULL COMMENT 'GET/POST/PUT/DELETE',
    url           VARCHAR(500) NOT NULL,
    headers       TEXT COMMENT 'JSON',
    input_params  TEXT COMMENT '入参定义 JSON',
    output_params TEXT COMMENT '出参定义 JSON',
    timeout       INT DEFAULT 10,
    agent_count   INT DEFAULT 0,
    call_count    BIGINT DEFAULT 0,
    fail_count    BIGINT DEFAULT 0,
    avg_latency   INT DEFAULT 0,
    status        TINYINT DEFAULT 1,
    creator_id    BIGINT NOT NULL,
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delete_flag   TINYINT NOT NULL DEFAULT 0
) ENGINE=InnoDB COMMENT='插件信息';

-- 插件调用日志
CREATE TABLE plugin_log (
    id          BIGINT PRIMARY KEY,
    plugin_id   BIGINT NOT NULL,
    plugin_name VARCHAR(100),
    agent_id    BIGINT,
    agent_name  VARCHAR(100),
    input       TEXT,
    output      TEXT,
    status      VARCHAR(20) COMMENT 'success/fail',
    latency     INT,
    error_msg   VARCHAR(500),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_plugin_id_time (plugin_id, create_time),
    INDEX idx_agent_id_time (agent_id, create_time)
) ENGINE=InnoDB COMMENT='插件调用日志';
```

#### 3.2.7 会话

```sql
-- 会话
CREATE TABLE conversation (
    id            BIGINT PRIMARY KEY,
    agent_id      BIGINT NOT NULL,
    agent_name    VARCHAR(100),
    user_id       BIGINT NOT NULL,
    user_name     VARCHAR(50),
    message_count INT DEFAULT 0,
    status        VARCHAR(20) DEFAULT 'active' COMMENT 'active/archived',
    marked        TINYINT DEFAULT 0,
    mark_reason   VARCHAR(255),
    satisfaction  DECIMAL(3,2) DEFAULT 0,
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    delete_flag   TINYINT NOT NULL DEFAULT 0,
    INDEX idx_agent_id (agent_id),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB COMMENT='会话';

-- 会话消息
CREATE TABLE conversation_message (
    id              BIGINT PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    role            VARCHAR(20) NOT NULL COMMENT 'user/assistant/system/tool',
    content         TEXT NOT NULL,
    tool_calls      TEXT COMMENT '工具调用 JSON',
    knowledge_refs  TEXT COMMENT '知识引用 JSON',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_conv_id (conversation_id)
) ENGINE=InnoDB COMMENT='会话消息';

-- 会话执行轨迹
CREATE TABLE conversation_trace (
    id              BIGINT PRIMARY KEY,
    conversation_id BIGINT NOT NULL,
    message_id      BIGINT,
    node_id         VARCHAR(50),
    node_type       VARCHAR(20),
    node_label      VARCHAR(100),
    input           TEXT,
    output          TEXT,
    status          VARCHAR(20) COMMENT 'success/fail/skipped',
    latency         INT,
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_conv_id (conversation_id),
    INDEX idx_msg_id (message_id)
) ENGINE=InnoDB COMMENT='会话执行轨迹';
```

#### 3.2.8 监控与系统

```sql
-- 监控指标（按天聚合）
CREATE TABLE monitor_metric (
    id           BIGINT PRIMARY KEY,
    metric_date  DATE NOT NULL,
    dimension    VARCHAR(50) NOT NULL COMMENT 'platform/agent/model/tool',
    target_id    VARCHAR(50) COMMENT '维度ID（平台级为空）',
    target_name  VARCHAR(100),
    metric_key   VARCHAR(50) NOT NULL COMMENT 'visits/sessions/success_rate/...',
    metric_value DECIMAL(20,4),
    create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_date_dim_target_key (metric_date, dimension, target_id, metric_key)
) ENGINE=InnoDB COMMENT='监控指标';

-- 告警
CREATE TABLE alert_info (
    id          BIGINT PRIMARY KEY,
    level       VARCHAR(20) NOT NULL COMMENT 'info/warning/danger',
    title       VARCHAR(200) NOT NULL,
    content     TEXT,
    source      VARCHAR(100) COMMENT '来源',
    status      VARCHAR(20) DEFAULT 'pending' COMMENT 'pending/resolved/ignored',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_status (status),
    INDEX idx_level (level)
) ENGINE=InnoDB COMMENT='告警信息';

-- 操作日志
CREATE TABLE operation_log (
    id          BIGINT PRIMARY KEY,
    user_id     BIGINT NOT NULL,
    user_name   VARCHAR(50),
    module      VARCHAR(50) COMMENT 'Agent管理/工作流/...',
    action      VARCHAR(50) COMMENT '新建/编辑/删除/发布',
    target      VARCHAR(255),
    ip          VARCHAR(50),
    status      VARCHAR(20) COMMENT 'success/fail',
    detail      TEXT,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id_time (user_id, create_time),
    INDEX idx_module_time (module, create_time)
) ENGINE=InnoDB COMMENT='操作日志';

-- 系统配置
CREATE TABLE system_config (
    id          BIGINT PRIMARY KEY,
    category    VARCHAR(50) NOT NULL COMMENT 'basic/security/storage/api',
    config_key  VARCHAR(100) NOT NULL,
    config_value TEXT,
    desc        VARCHAR(255),
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_category_key (category, config_key)
) ENGINE=InnoDB COMMENT='系统配置';
```

## 4. API 接口规范

### 4.1 统一返回结构

```java
@Data
public class ApiResult<T> implements Serializable {
    private Integer code;   // 200 成功 / 4xx 业务 / 5xx 服务
    private T data;
    private String msg;

    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(200, data, "success");
    }
    public static <T> ApiResult<T> fail(Integer code, String msg) {
        return new ApiResult<>(code, null, msg);
    }
}
```

### 4.2 接口前缀规范

| 前缀 | 用途 | 鉴权 |
|------|------|------|
| `/api/` | 内部业务接口（前端控制台调用） | JWT 必校验 |
| `/feign/` | 微服务内部调用 | 网关拦截，仅内网可达 |
| `/open-api/` | 第三方系统调用 | API Key + 签名 |
| `/job/` | 定时任务触发 | 网关拦截，仅调度中心可达 |

### 4.3 错误码规范

| 范围 | 含义 |
|------|------|
| 200 | 成功 |
| 400 | 参数错误 |
| 401 | 未登录 / Token 失效 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 409 | 资源冲突（如重名） |
| 429 | 限流 |
| 500 | 服务异常 |
| 5xx | 服务异常 |
| 业务码 | 4 位自定义，如 `4001` Agent 不存在 |

### 4.4 接口清单（与前端 api 层对齐）

#### 4.4.1 认证服务

| 方法 | 路径 | 说明 | 入参 | 出参 |
|------|------|------|------|------|
| POST | `/api/login` | 登录 | `{ username, password }` | `{ token, userInfo, permissions }` |
| POST | `/api/logout` | 退出 | - | - |
| GET | `/api/user/info` | 当前用户信息 | - | `UserInfoVO` |
| GET | `/api/user/permissions` | 当前用户权限 | - | `List<String>` |

#### 4.4.2 Agent 服务

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/agent-list` | Agent 分页列表（支持 keyword / status / tag） |
| GET | `/api/agent` | Agent 详情（query: id） |
| POST | `/api/agent` | 新建 Agent |
| PUT | `/api/agent` | 更新 Agent 基础信息 |
| DELETE | `/api/agent/{id}` | 删除 Agent（逻辑删） |
| POST | `/api/agent/publish/{id}` | 发布 Agent |
| POST | `/api/agent/offline/{id}` | 下线 Agent |
| GET | `/api/agent/version-list` | 版本列表（query: agentId） |
| POST | `/api/agent/version/save` | 保存版本 |
| POST | `/api/agent/version/rollback` | 回滚到指定版本 |
| GET | `/api/agent/version/compare` | 版本对比 |

#### 4.4.3 工作流服务

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/workflow/get` | 获取工作流定义（query: agentId） |
| POST | `/api/workflow/save` | 保存工作流（节点 + 连线） |
| POST | `/api/workflow/debug` | 调试执行（单步 / 完整） |
| POST | `/api/workflow/execute` | 正式执行（Feign 调用，会话触发） |
| GET | `/api/workflow/templates` | 流程模板列表 |

#### 4.4.4 知识库服务

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/knowledge-list` | 知识库分页 |
| POST | `/api/knowledge` | 新建知识库 |
| GET | `/api/knowledge/file-list` | 文件列表（query: kbId） |
| POST | `/api/knowledge/upload` | 上传文件（multipart） |
| DELETE | `/api/knowledge/file/{id}` | 删除文件 |
| POST | `/api/knowledge/retrieval-test` | 检索测试（`{ kbId, query }`） |
| POST | `/api/knowledge/vectorize` | 触发向量化（异步） |
| GET | `/api/knowledge/slice-list` | 切片列表（query: fileId） |

#### 4.4.5 模型网关

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/model-list` | 模型分页 |
| GET | `/api/model/group-list` | 模型分组 |
| POST | `/api/model` | 接入新模型 |
| PUT | `/api/model` | 更新模型配置 |
| POST | `/api/model/test` | 连通性测试 |
| POST | `/feign/model/chat` | Feign：模型调用（内部） |

#### 4.4.6 插件服务

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/plugin-list` | 插件分页 |
| POST | `/api/plugin` | 新建插件 |
| PUT | `/api/plugin` | 更新插件 |
| DELETE | `/api/plugin/{id}` | 删除插件 |
| POST | `/api/plugin/test` | 在线测试 |
| GET | `/api/plugin/log-list` | 调用日志分页 |
| POST | `/feign/plugin/invoke` | Feign：插件调用（内部） |

#### 4.4.7 会话服务

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/conversation-list` | 会话分页 |
| GET | `/api/conversation/messages` | 消息列表（query: id） |
| POST | `/api/conversation/archive/{id}` | 归档 |
| DELETE | `/api/conversation/{id}` | 删除 |
| POST | `/api/conversation/mark` | 标注（`{ id, markReason }`） |
| POST | `/open-api/conversation/chat` | 对话接口（终端用户/第三方） |

#### 4.4.8 监控服务

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/monitor/overview` | 平台总览 |
| GET | `/api/monitor/agent-metrics` | Agent 维度指标 |
| GET | `/api/monitor/model-metrics` | 模型维度指标 |
| GET | `/api/monitor/tool-metrics` | 工具维度指标 |
| GET | `/api/monitor/alert-list` | 告警列表 |
| POST | `/api/monitor/alert/resolve/{id}` | 处理告警 |

#### 4.4.9 系统服务

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/user-list` | 用户分页 |
| POST | `/api/user` | 新建用户 |
| PUT | `/api/user` | 编辑用户 |
| POST | `/api/user/reset-password/{id}` | 重置密码 |
| POST | `/api/user/toggle-status/{id}` | 启用/禁用 |
| POST | `/api/user/assign-role` | 分配角色 |
| GET | `/api/role-list` | 角色列表 |
| POST | `/api/role` | 新建角色 |
| PUT | `/api/role` | 编辑角色 |
| POST | `/api/role/permissions` | 配置角色权限 |
| GET | `/api/team-list` | 团队列表 |
| GET | `/api/permission-tree` | 权限树 |
| GET | `/api/operation-log-list` | 操作日志分页 |
| GET | `/api/system-config` | 读取配置 |
| PUT | `/api/system-config` | 更新配置 |

### 4.5 接口入参/出参规范

- 所有分页查询入参继承 `PageQuery`：`{ page, pageSize, keyword, ... }`
- 分页出参统一 `PageResult<T>`：`{ list, total, page, pageSize }`
- ID 参数统一 `String` 类型（雪花 ID 转 String，避免 JS 精度问题）
- 时间字段统一 `String` 格式 `yyyy-MM-dd HH:mm:ss`
- 严禁裸奔接口，必须返回 `ApiResult` 包装

## 5. 关键技术方案

### 5.1 鉴权方案（JWT + Sa-Token）

```mermaid
sequenceDiagram
    participant U as 前端
    participant G as 网关
    participant A as auth-service
    participant R as Redis
    participant B as 业务服务

    U->>G: 请求（携带 Bearer Token）
    G->>A: 校验 Token（Feign）
    A->>R: 查询 Token 状态
    R-->>A: 有效 / 无效
    A-->>G: 用户上下文（userId/role/permissions）
    G->>B: 透传用户上下文（Header）
    B-->>U: 业务响应
```

- 登录成功签发 JWT，同时写入 Redis（支持主动登出）
- 网关全局过滤器校验 Token，无效返回 401
- 业务服务通过 `RequestContextHolder` 获取用户上下文
- 按钮级权限：`@SaCheckPermission("agent:create")` 注解
- 数据权限：MyBatis-Plus 拦截器注入 `team_id` 过滤条件

### 5.2 工作流引擎（自研 DAG 调度）

```mermaid
flowchart LR
    A["接收调试/执行请求"] --> B["加载工作流定义"]
    B --> C["拓扑排序校验无环"]
    C --> D["入队起始节点"]
    D --> E{"队列非空"}
    E -->|"是"| F["取节点"]
    F --> G["按类型执行<br/>LLM/工具/检索/条件/循环"]
    G --> H["写入节点输入输出"]
    H --> I["后继节点入队"]
    I --> E
    E -->|"否"| J["汇总结果返回"]
```

**核心实现：**

1. **节点执行器**：策略模式，每种 `NodeType` 对应一个 `NodeExecutor`
   - `LlmNodeExecutor`：Feign 调用 model-gateway
   - `ToolNodeExecutor`：Feign 调用 plugin-service
   - `KnowledgeNodeExecutor`：Feign 调用 knowledge-service
   - `ConditionNodeExecutor`：表达式求值（SpEL）
   - `LoopNodeExecutor`：循环执行子流程
2. **变量上下文**：`FlowContext`，全局变量 + 局部变量，支持 `{{var}}` 插值
3. **调试模式**：
   - 单步：每节点执行后暂停，前端轮询 `/api/workflow/debug/step`
   - 断点：节点配置 `breakpoint: true`，执行到该节点暂停
4. **并发控制**：独立节点并行执行，使用 `CompletableFuture` + 线程池（禁止手动创建线程，统一 `@Async` + 自定义池）
5. **超时控制**：单节点超时 + 整体超时
6. **持久化**：执行轨迹写入 `conversation_trace`

### 5.3 知识库向量化与检索

```mermaid
sequenceDiagram
    participant U as 前端
    participant K as knowledge-service
    participant M as MinIO
    participant E as Embedding 模型
    participant V as Milvus
    participant MQ as RocketMQ

    U->>K: 上传文件
    K->>M: 存储原始文件
    K->>MQ: 发送向量化任务
    MQ->>K: 消费任务
    K->>K: 文件解析 + 切片
    K->>E: 批量向量化
    E-->>K: 向量数组
    K->>V: 写入向量 + 元数据
    K-->>U: 状态更新（ready）
```

**关键点：**

1. **文件解析**：Apache Tika 统一解析 PDF/Word/Excel/TXT/Markdown
2. **切片策略**：按字符长度切片（默认 500）+ 重叠（默认 50），支持按段落、按标题
3. **向量化**：调用 embedding 模型（如 `text-embedding-3-small`），批量请求降低耗时
4. **向量存储**：Milvus 集合按知识库划分，索引类型 IVF_FLAT，距离度量内积
5. **检索**：query 向量化 → Milvus topK 检索 → 过滤相似度阈值 → 返回原文 + 来源 + 分数
6. **状态机**：`idle → indexing → ready / error`，前端轮询状态

### 5.4 模型网关

**职责：** 统一封装多模型调用，提供路由、限流、Token 统计、降级。

```java
@Service
public class ModelGatewayService {

    /**
     * 调用模型（自动路由 + 限流 + 重试）
     */
    public ModelCallResult chat(ModelCallRequest request) {
        // 1. 路由：根据 modelId 选择适配器
        ModelAdapter adapter = adapterFactory.get(request.getModelId());
        // 2. 限流：Sentinel 按 modelId 维度限流
        entry = flowRouter.route(request.getModelId());
        // 3. 重试：失败重试 1 次（仅超时类异常）
        // 4. 调用：adapter.chat(request)
        // 5. 统计：异步写入 model_call_log，累计 token
        // 6. 返回
    }
}
```

**适配器模式：** 每个模型厂商对应一个 `ModelAdapter` 实现，统一 `chat` / `embedding` 接口。

### 5.5 插件调度

**调用流程：**

1. 接收 Feign 调用请求（pluginId + input）
2. 从缓存/DB 加载插件配置（method/url/headers/timeout）
3. 参数校验（按 `inputParams` 定义）
4. HTTP 调用（使用 OkHttp，连接池复用）
5. 响应校验（按 `outputParams` 定义）
6. 异步写入 `plugin_log`
7. 返回结果

**安全：**

- 自定义插件 URL 走白名单校验，禁止访问内网地址
- 请求头注入调用方标识（`X-Plugin-Caller: agent-service`）
- 超时统一控制（默认 10s）

### 5.6 会话执行链路

```mermaid
sequenceDiagram
    participant C as 终端用户/第三方
    participant G as 网关
    participant Conv as conversation-service
    participant WF as workflow-service
    participant Model as model-gateway
    participant Plugin as plugin-service
    participant K as knowledge-service

    C->>G: POST /open-api/conversation/chat
    G->>Conv: 路由
    Conv->>Conv: 创建/获取会话
    Conv->>WF: Feign 调用工作流执行
    WF->>K: 检索知识（如需）
    WF->>Model: 调用 LLM（如需）
    WF->>Plugin: 调用工具（如需）
    WF-->>Conv: 返回结果 + 执行轨迹
    Conv->>Conv: 持久化消息 + 轨迹
    Conv-->>G: 响应
    G-->>C: 流式/非流式返回
```

**流式响应：** 使用 SSE（Server-Sent Events），`produces = MediaType.TEXT_EVENT_STREAM_VALUE`。

### 5.7 监控指标采集

- **采集方式**：各服务通过 RocketMQ 异步上报指标到 monitor-service
- **聚合方式**：XXL-Job 定时任务每小时聚合到 `monitor_metric` 表（按天维度）
- **告警规则**：基于规则引擎（成功率 < 90%、耗时 > 5s、错误数 > 阈值）触发 `alert_info`
- **告警通知**：支持 Webhook、邮件、企微/钉钉

### 5.8 操作日志

- **切面实现**：自定义 `@OperationLog` 注解 + AOP 切面
- **记录内容**：用户、模块、操作、目标、IP、状态、详情
- **异步写入**：通过 RocketMQ 异步落库，避免影响主流程

```java
@OperationLog(module = "Agent管理", action = "发布")
@PostMapping("/api/agent/publish/{id}")
public ApiResult<Void> publish(@PathVariable String id) { ... }
```

## 6. 非功能设计

### 6.1 性能

| 指标 | 目标 |
|------|------|
| 接口平均响应 | < 200ms（非 LLM 调用） |
| LLM 调用响应 | < 5s（首 Token < 1s） |
| 知识库检索 | < 500ms |
| 并发支持 | 单实例 500 QPS |
| 数据库连接池 | HikariCP，最大 20 |

### 6.2 安全

| 项 | 方案 |
|----|------|
| 密码存储 | BCrypt 加盐 |
| 敏感字段 | API Key / Secret 使用 AES 加密存储 |
| 接口防重 | 幂等 Token（Redis） |
| SQL 注入 | MyBatis-Plus 参数化 |
| XSS | 入参过滤 + 输出转义 |
| 越权 | 数据权限拦截器 + 按钮级权限注解 |
| 日志脱敏 | 手机号、身份证、密码、邮箱打码 |

### 6.3 可观测性

| 维度 | 工具 |
|------|------|
| 日志 | ELK（Filebeat 采集） |
| 指标 | Prometheus + Grafana |
| 链路 | SkyWalking |
| 告警 | AlertManager + 企微/钉钉 |

### 6.4 部署

```mermaid
flowchart TB
    subgraph K8s["Kubernetes 集群"]
        subgraph Prod["生产命名空间"]
            GW1["Gateway x2"]
            Auth1["auth-service x2"]
            Agent1["agent-service x2"]
            Other1["其他服务 x2"]
        end
        subgraph Data["数据命名空间"]
            MySQL1[("MySQL 主从")]
            Redis1[("Redis 哨兵")]
            Milvus1[("Milvus 集群")]
            ES1[("ES 集群")]
            MinIO1[("MinIO 集群")]
        end
    end
```

- 容器化：Docker（每个服务一个镜像）
- 编排：Kubernetes，HPA 自动扩缩容
- 配置：Nacos 配置中心，按环境隔离
- CI/CD：GitLab CI + ArgoCD

## 7. 规范遵循清单

遵循用户全局编码规范：

- 命名：类 PascalCase、方法/变量 camelCase、常量全大写下划线、表/字段小写下划线
- 接口前缀：`/api/`、`/feign/`、`/open-api/`、`/job/` 四类
- 统一返回 `ApiResult`：code + data + msg
- 全局异常处理器：`@RestControllerAdvice` + `@ExceptionHandler`
- 业务异常：`ServiceException`，禁止裸 `RuntimeException`
- 日志：SLF4J，入参/出参/异常必打，敏感信息脱敏
- 数据库：禁止 `SELECT *`、必须 `delete_flag`、联表≤3、循环禁止 DB、仅更新变更字段、时间自动管理
- 事务：仅 Service 层 `@Transactional`
- 线程：禁止手动创建，统一线程池 `@Async` + `ThreadPoolTaskExecutor`
- 分页：MyBatis-Plus `Page` 对象 + 分页插件
