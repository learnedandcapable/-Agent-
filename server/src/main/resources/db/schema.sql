-- ============================================================
-- 智能 Agent 平台 H2 (MySQL 兼容模式) 数据库 Schema
-- 临时替代本地 MySQL，等 MySQL 服务可用后切回
-- ============================================================

SET FOREIGN_KEY_CHECKS = 0;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS user_info (
    id              BIGINT       NOT NULL,
    username        VARCHAR(50)  NOT NULL,
    password        VARCHAR(128) NOT NULL,
    nickname        VARCHAR(50)  NOT NULL,
    email           VARCHAR(100),
    phone           VARCHAR(20),
    avatar          VARCHAR(255),
    team_id         BIGINT,
    status          VARCHAR(20)  NOT NULL DEFAULT 'enabled',
    last_login_time DATETIME,
    last_login_ip   VARCHAR(50),
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag     TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
);

-- 2. 角色表
CREATE TABLE IF NOT EXISTS role (
    id          BIGINT       NOT NULL,
    code        VARCHAR(50)  NOT NULL,
    name        VARCHAR(50)  NOT NULL,
    description VARCHAR(255),
    data_scope  VARCHAR(20)  NOT NULL DEFAULT 'self',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_code (code)
);

-- 3. 用户角色关联表
CREATE TABLE IF NOT EXISTS user_role (
    id          BIGINT NOT NULL,
    user_id     BIGINT NOT NULL,
    role_id     BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id)
);

-- 4. 权限表
CREATE TABLE IF NOT EXISTS permission (
    id              BIGINT NOT NULL,
    parent_id       BIGINT DEFAULT 0,
    permission_key  VARCHAR(100) NOT NULL,
    name            VARCHAR(50)  NOT NULL,
    type            VARCHAR(20)  NOT NULL,
    sort            INT DEFAULT 0,
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag     TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_permission_key (permission_key)
);

-- 5. 角色权限关联表
CREATE TABLE IF NOT EXISTS role_permission (
    id            BIGINT NOT NULL,
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_perm (role_id, permission_id)
);

-- 6. 团队表
CREATE TABLE IF NOT EXISTS team (
    id          BIGINT NOT NULL,
    name        VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- 7. Agent 信息表
CREATE TABLE IF NOT EXISTS agent_info (
    id            BIGINT NOT NULL,
    name          VARCHAR(100) NOT NULL,
    avatar        VARCHAR(255),
    scene         VARCHAR(50),
    description   VARCHAR(500),
    tags          VARCHAR(500),
    status        VARCHAR(20) NOT NULL DEFAULT 'draft',
    model_id      BIGINT,
    call_count    BIGINT DEFAULT 0,
    success_rate  DECIMAL(5,2) DEFAULT 0,
    avg_latency   INT DEFAULT 0,
    team_id       BIGINT,
    creator_id    BIGINT NOT NULL,
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag   TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- 8. Agent 角色配置
CREATE TABLE IF NOT EXISTS agent_role_config (
    id           BIGINT NOT NULL,
    agent_id     BIGINT NOT NULL,
    role_prompt  TEXT,
    personality  VARCHAR(500),
    rules        TEXT,
    forbidden    TEXT,
    create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_agent_role (agent_id)
);

-- 9. Agent 能力配置
CREATE TABLE IF NOT EXISTS agent_ability_config (
    id               BIGINT NOT NULL,
    agent_id         BIGINT NOT NULL,
    knowledge_ids    VARCHAR(500),
    plugin_ids       VARCHAR(500),
    memory_enabled   TINYINT DEFAULT 1,
    memory_duration  INT DEFAULT 30,
    sensitive_filter TINYINT DEFAULT 1,
    biz_scope        VARCHAR(255),
    create_time      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_agent_ability (agent_id)
);

-- 10. Agent 参数配置
CREATE TABLE IF NOT EXISTS agent_param_config (
    id            BIGINT NOT NULL,
    agent_id      BIGINT NOT NULL,
    model_id      BIGINT,
    max_reply     INT DEFAULT 10,
    timeout_sec   INT DEFAULT 60,
    memory_rounds INT DEFAULT 5,
    temperature   DECIMAL(3,2) DEFAULT 0.70,
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_agent_param (agent_id)
);

-- 11. Agent 版本表
CREATE TABLE IF NOT EXISTS agent_version (
    id          BIGINT NOT NULL,
    agent_id    BIGINT NOT NULL,
    version     VARCHAR(20) NOT NULL,
    remark      VARCHAR(500),
    status      VARCHAR(20) NOT NULL DEFAULT 'history',
    snapshot    TEXT,
    operator_id BIGINT NOT NULL,
    operator    VARCHAR(50),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_agent_version (agent_id, version)
);

-- 11.1 Agent 模板表（模板预置：角色/能力/参数一键预设）
CREATE TABLE IF NOT EXISTS agent_template (
    id            BIGINT NOT NULL,
    code          VARCHAR(50) NOT NULL,
    name          VARCHAR(100) NOT NULL,
    description   VARCHAR(500),
    scene         VARCHAR(50),
    tags          VARCHAR(500),
    role_prompt   TEXT,
    personality   VARCHAR(500),
    rules         TEXT,
    forbidden     VARCHAR(500),
    memory_rounds INT DEFAULT 5,
    temperature   DECIMAL(4,2) DEFAULT 0.70,
    max_reply     INT DEFAULT 10,
    sort          INT DEFAULT 0,
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_template_code (code)
);

-- 12. 知识库
CREATE TABLE IF NOT EXISTS knowledge_base (
    id                   BIGINT NOT NULL,
    name                 VARCHAR(100) NOT NULL,
    description          VARCHAR(500),
    file_count           INT DEFAULT 0,
    slice_count          INT DEFAULT 0,
    status               VARCHAR(20) DEFAULT 'idle',
    chunk_size           INT DEFAULT 500,
    overlap              INT DEFAULT 50,
    top_k                INT DEFAULT 5,
    similarity_threshold DECIMAL(3,2) DEFAULT 0.70,
    embedding_model_id   BIGINT,
    team_id              BIGINT,
    creator_id           BIGINT NOT NULL,
    create_time          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag          TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- 13. 知识库文件
CREATE TABLE IF NOT EXISTS knowledge_file (
    id          BIGINT NOT NULL,
    kb_id       BIGINT NOT NULL,
    name        VARCHAR(255) NOT NULL,
    type        VARCHAR(20) NOT NULL,
    size        BIGINT,
    content     TEXT,
    storage_url VARCHAR(500),
    slice_count INT DEFAULT 0,
    status      VARCHAR(20) DEFAULT 'pending',
    error_msg   VARCHAR(500),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- 14. 知识库切片
CREATE TABLE IF NOT EXISTS knowledge_slice (
    id            BIGINT NOT NULL,
    kb_id         BIGINT NOT NULL,
    file_id       BIGINT NOT NULL,
    content       TEXT NOT NULL,
    tokens        INT DEFAULT 0,
    vector_status VARCHAR(20) DEFAULT 'pending',
    vector_id     VARCHAR(100),
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- 15. 模型信息
CREATE TABLE IF NOT EXISTS model_info (
    id           BIGINT NOT NULL,
    name         VARCHAR(100) NOT NULL,
    model_id     VARCHAR(100) NOT NULL,
    provider     VARCHAR(50) NOT NULL,
    group_id     BIGINT,
    api_key      VARCHAR(255) NOT NULL,
    api_url      VARCHAR(500) NOT NULL,
    temperature  DECIMAL(3,2) DEFAULT 0.70,
    max_tokens   INT DEFAULT 4096,
    timeout_sec  INT DEFAULT 60,
    qps_limit    INT DEFAULT 100,
    daily_limit  INT DEFAULT 0,
    call_count   BIGINT DEFAULT 0,
    success_rate DECIMAL(5,2) DEFAULT 0,
    avg_latency  INT DEFAULT 0,
    status       VARCHAR(20) DEFAULT 'enabled',
    creator_id   BIGINT NOT NULL,
    create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag  TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- 16. 模型分组
CREATE TABLE IF NOT EXISTS model_group (
    id          BIGINT NOT NULL,
    name        VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- 17. 模型调用日志
CREATE TABLE IF NOT EXISTS model_call_log (
    id               BIGINT NOT NULL,
    model_id         BIGINT NOT NULL,
    agent_id         BIGINT,
    conversation_id  BIGINT,
    input_tokens     INT DEFAULT 0,
    output_tokens    INT DEFAULT 0,
    latency          INT,
    status           VARCHAR(20),
    error_msg        VARCHAR(500),
    create_time      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- 18. 插件
CREATE TABLE IF NOT EXISTS plugin_info (
    id            BIGINT NOT NULL,
    name          VARCHAR(100) NOT NULL,
    description   VARCHAR(500),
    type          VARCHAR(20) NOT NULL,
    icon          VARCHAR(50),
    category      VARCHAR(50),
    method        VARCHAR(10) NOT NULL,
    url           VARCHAR(500) NOT NULL,
    headers       TEXT,
    input_params  TEXT,
    output_params TEXT,
    timeout_sec   INT DEFAULT 10,
    agent_count   INT DEFAULT 0,
    call_count    BIGINT DEFAULT 0,
    fail_count    BIGINT DEFAULT 0,
    avg_latency   INT DEFAULT 0,
    status        VARCHAR(20) DEFAULT 'enabled',
    creator_id    BIGINT NOT NULL,
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag   TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- 19. 插件调用日志
CREATE TABLE IF NOT EXISTS plugin_log (
    id          BIGINT NOT NULL,
    plugin_id   BIGINT NOT NULL,
    plugin_name VARCHAR(100),
    agent_id    BIGINT,
    agent_name  VARCHAR(100),
    input       TEXT,
    output      TEXT,
    status      VARCHAR(20),
    latency     INT,
    error_msg   VARCHAR(500),
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- 20. 会话
CREATE TABLE IF NOT EXISTS conversation (
    id            BIGINT NOT NULL,
    agent_id      BIGINT NOT NULL,
    agent_name    VARCHAR(100),
    user_id       BIGINT NOT NULL,
    user_name     VARCHAR(50),
    message_count INT DEFAULT 0,
    status        VARCHAR(20) DEFAULT 'active',
    marked        TINYINT DEFAULT 0,
    mark_type     VARCHAR(20),
    mark_reason   VARCHAR(255),
    satisfaction  DECIMAL(3,2) DEFAULT 0,
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag   TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- 21. 会话消息
CREATE TABLE IF NOT EXISTS conversation_message (
    id              BIGINT NOT NULL,
    conversation_id BIGINT NOT NULL,
    role            VARCHAR(20) NOT NULL,
    content         TEXT NOT NULL,
    tool_calls      TEXT,
    knowledge_refs  TEXT,
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- 22. 会话执行轨迹
CREATE TABLE IF NOT EXISTS conversation_trace (
    id              BIGINT NOT NULL,
    conversation_id BIGINT NOT NULL,
    message_id      BIGINT,
    node_id         VARCHAR(50),
    node_type       VARCHAR(20),
    node_label      VARCHAR(100),
    input           TEXT,
    output          TEXT,
    status          VARCHAR(20),
    latency         INT,
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- 23. 监控指标
CREATE TABLE IF NOT EXISTS monitor_metric (
    id           BIGINT NOT NULL,
    metric_date  DATE NOT NULL,
    dimension    VARCHAR(50) NOT NULL,
    target_id    VARCHAR(50),
    target_name  VARCHAR(100),
    metric_key   VARCHAR(50) NOT NULL,
    metric_value DECIMAL(20,4),
    create_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_date_dim_target_key (metric_date, dimension, target_id, metric_key)
);

-- 24. 告警
CREATE TABLE IF NOT EXISTS alert_info (
    id          BIGINT NOT NULL,
    level       VARCHAR(20) NOT NULL,
    title       VARCHAR(200) NOT NULL,
    content     TEXT,
    source      VARCHAR(100),
    status      VARCHAR(20) DEFAULT 'pending',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- 25. 操作日志
CREATE TABLE IF NOT EXISTS operation_log (
    id          BIGINT NOT NULL,
    user_id     BIGINT NOT NULL,
    user_name   VARCHAR(50),
    module      VARCHAR(50),
    action      VARCHAR(50),
    target      VARCHAR(255),
    ip          VARCHAR(50),
    status      VARCHAR(20),
    detail      TEXT,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- 26. 系统配置
CREATE TABLE IF NOT EXISTS system_config (
    id           BIGINT NOT NULL,
    category     VARCHAR(50) NOT NULL,
    config_key   VARCHAR(100) NOT NULL,
    config_value TEXT,
    description  VARCHAR(255),
    update_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_category_key (category, config_key)
);

-- 27. Agent 工作流
CREATE TABLE IF NOT EXISTS agent_workflow (
    id          BIGINT NOT NULL,
    agent_id    BIGINT NOT NULL,
    name        VARCHAR(100),
    nodes       TEXT,
    edges       TEXT,
    creator_id  BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id)
);

-- 28. Agent 记忆（短期会话记忆 / 长期归档记忆）
CREATE TABLE IF NOT EXISTS agent_memory (
    id          BIGINT NOT NULL,
    agent_id    BIGINT NOT NULL,
    user_id     BIGINT,
    type        VARCHAR(20) NOT NULL DEFAULT 'short',
    content     TEXT NOT NULL,
    keywords    VARCHAR(500),
    summary     VARCHAR(500),
    importance  INT DEFAULT 3,
    expire_time DATETIME,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_agent_memory_agent (agent_id),
    KEY idx_agent_memory_type (type)
);

-- 29. 开放 API Key（第三方系统集成鉴权）
CREATE TABLE IF NOT EXISTS open_api_key (
    id          BIGINT NOT NULL,
    name        VARCHAR(100) NOT NULL,
    api_key     VARCHAR(128) NOT NULL,
    app_id      VARCHAR(50),
    qps_limit   INT DEFAULT 100,
    daily_limit INT DEFAULT 0,
    status      VARCHAR(20) DEFAULT 'enabled',
    expire_time DATETIME,
    creator_id  BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    delete_flag TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_api_key (api_key)
);

SET FOREIGN_KEY_CHECKS = 1;
