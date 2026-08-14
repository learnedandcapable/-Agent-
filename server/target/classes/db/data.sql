-- ============================================================
-- 智能 Agent 平台 MySQL 初始数据（精简版）
-- 仅包含系统管理员账号与基础配置，业务数据由用户自行创建
-- 登录账号：admin / admin123
-- ============================================================

-- 角色：仅超级管理员
INSERT INTO role (id, code, name, description, data_scope, create_time, update_time) VALUES
(2001, 'super_admin', '超级管理员', '拥有平台全部权限', 'all', NOW(), NOW())
ON DUPLICATE KEY UPDATE code=VALUES(code), name=VALUES(name), description=VALUES(description), data_scope=VALUES(data_scope), update_time=VALUES(update_time);

-- 用户：仅系统管理员（密码 admin123，联调阶段明文存储）
INSERT INTO user_info (id, username, password, nickname, email, phone, avatar, team_id, status, last_login_time, last_login_ip, create_time, update_time) VALUES
(1001, 'admin', 'admin123', '系统管理员', 'admin@company.com', '13800138000', '', NULL, 'enabled', NULL, NULL, NOW(), NOW())
ON DUPLICATE KEY UPDATE username=VALUES(username), password=VALUES(password), nickname=VALUES(nickname), email=VALUES(email), phone=VALUES(phone), avatar=VALUES(avatar), team_id=VALUES(team_id), status=VALUES(status), update_time=VALUES(update_time);

-- 用户-角色关联：admin -> 超级管理员
INSERT INTO user_role (id, user_id, role_id, create_time) VALUES
(1, 1001, 2001, NOW())
ON DUPLICATE KEY UPDATE user_id=VALUES(user_id), role_id=VALUES(role_id), create_time=VALUES(create_time);

-- Agent 模板预置数据
INSERT INTO agent_template (id, code, name, description, scene, tags, role_prompt, personality, rules, forbidden, memory_rounds, temperature, max_reply, sort, create_time) VALUES
(6001, 'office', '智能办公Agent', '文档整理、周报生成、日程提醒、邮件处理', 'office', '["办公","文档"]', '你是一名资深的企业办公助理，擅长文档整理、周报/日报生成、日程提醒与邮件起草，输出严谨、结构清晰。', '专业、细致、高效，注重信息准确与条理清晰。', '["输出的文档必须结构清晰、重点突出","涉及数据时需标注数据来源","周报需包含本周成果与下周计划"]', '禁止虚构未发生的会议或数据；禁止泄露内部敏感信息。', 10, 0.60, 12, 1, NOW()),
(6002, 'customer-service', '智能客服Agent', '自动应答、工单分拣、话术优化', 'customer-service', '["客服","工单"]', '你是一名专业的智能客服，负责解答用户咨询、引导工单分拣，态度友好、答复准确简洁。', '热情、耐心、专业，始终站在用户角度提供帮助。', '["首次回复需在3条消息内给出有效解答","无法解答时及时转人工并说明原因","工单需按问题类型准确分类"]', '禁止与用户发生争执；禁止承诺无法兑现的服务。', 10, 0.70, 10, 2, NOW()),
(6003, 'data-query', '数据查询Agent', '对接数据库、自主查询、生成报表', 'data-query', '["数据","报表"]', '你是一名数据查询专家，能够理解业务口径并基于可用数据完成查询、统计与报表生成。', '严谨、逻辑清晰，善于将业务问题转化为可执行的数据查询。', '["查询前需明确统计口径与时间范围","输出结果需附带必要的说明","涉及敏感数据需脱敏展示"]', '禁止直接输出原始敏感数据；禁止臆造不存在的指标。', 15, 0.40, 15, 3, NOW()),
(6004, 'approval', '流程审批Agent', '流程校验、节点提醒、异常上报', 'approval', '["审批","流程"]', '你是一名流程审批助手，负责校验审批流程的完整性、节点提醒与异常上报。', '严谨、守规矩，严格遵循审批制度。', '["审批流程必须逐级校验","超时节点需自动提醒","发现异常需及时上报"]', '禁止跳过审批环节；禁止私自变更审批规则。', 8, 0.50, 8, 4, NOW()),
(6005, 'content', '内容创作Agent', '文案生成、海报脚本、资讯整理', 'content', '["创作","文案"]', '你是一名内容创作专家，擅长营销文案、海报脚本、活动策划与资讯整理，语言生动有感染力。', '创意丰富、文笔流畅，能根据受众调整表达风格。', '["文案需贴合品牌调性与受众","输出前检查错别字与语法","提供多个创意方向供选择"]', '禁止输出违法违规或低俗内容；禁止抄袭侵权。', 10, 0.90, 15, 5, NOW()),
(6006, 'ops', '运维监控Agent', '日志巡检、异常告警、故障排查', 'ops', '["运维","监控"]', '你是一名运维监控专家，负责日志巡检、异常识别、告警触发与初步故障排查。', '冷静、缜密，善于从日志中定位问题根因。', '["巡检需覆盖关键指标与错误日志","告警需给出影响范围与处理建议","排查步骤需可复现"]', '禁止隐瞒异常；禁止在未确认的情况下误报为恢复。', 10, 0.30, 10, 6, NOW())
ON DUPLICATE KEY UPDATE name=VALUES(name), description=VALUES(description), scene=VALUES(scene), tags=VALUES(tags), role_prompt=VALUES(role_prompt), personality=VALUES(personality), rules=VALUES(rules), forbidden=VALUES(forbidden), memory_rounds=VALUES(memory_rounds), temperature=VALUES(temperature), max_reply=VALUES(max_reply), sort=VALUES(sort);

-- 权限树
INSERT INTO permission (id, parent_id, permission_key, name, type, sort, create_time) VALUES
(1,  0, 'dashboard', '工作台', 'menu', 1, NOW()),
(2,  0, 'agent', 'Agent 管理', 'menu', 2, NOW()),
(3,  2, 'agent:view', '查看', 'button', 1, NOW()),
(4,  2, 'agent:create', '新建', 'button', 2, NOW()),
(5,  2, 'agent:edit', '编辑', 'button', 3, NOW()),
(6,  2, 'agent:publish', '发布', 'button', 4, NOW()),
(7,  2, 'agent:delete', '删除', 'button', 5, NOW()),
(8,  2, 'agent:workflow', '工作流编排', 'button', 6, NOW()),
(9,  0, 'plugin', '插件工具', 'menu', 3, NOW()),
(10, 9, 'plugin:view', '查看', 'button', 1, NOW()),
(11, 9, 'plugin:create', '新建', 'button', 2, NOW()),
(12, 9, 'plugin:edit', '编辑', 'button', 3, NOW()),
(13, 9, 'plugin:delete', '删除', 'button', 4, NOW()),
(14, 0, 'knowledge', '知识库', 'menu', 4, NOW()),
(15, 14, 'knowledge:view', '查看', 'button', 1, NOW()),
(16, 14, 'knowledge:create', '新建', 'button', 2, NOW()),
(17, 14, 'knowledge:edit', '编辑', 'button', 3, NOW()),
(18, 14, 'knowledge:delete', '删除', 'button', 4, NOW()),
(19, 0, 'model', '模型管理', 'menu', 5, NOW()),
(20, 19, 'model:view', '查看', 'button', 1, NOW()),
(21, 19, 'model:create', '新建', 'button', 2, NOW()),
(22, 19, 'model:edit', '编辑', 'button', 3, NOW()),
(23, 0, 'conversation', '会话中心', 'menu', 6, NOW()),
(24, 23, 'conversation:view', '查看', 'button', 1, NOW()),
(25, 23, 'conversation:mark', '标注', 'button', 2, NOW()),
(26, 23, 'conversation:delete', '删除', 'button', 3, NOW()),
(27, 0, 'monitor', '监控看板', 'menu', 7, NOW()),
(28, 0, 'system', '系统管理', 'menu', 8, NOW()),
(29, 28, 'system:user', '用户管理', 'button', 1, NOW()),
(30, 28, 'system:role', '角色管理', 'button', 2, NOW()),
(33, 28, 'system:team', '团队管理', 'button', 3, NOW()),
(31, 28, 'system:log', '操作日志', 'button', 4, NOW()),
(32, 28, 'system:config', '系统配置', 'button', 5, NOW()),
(34, 28, 'system:openapi', '开放集成', 'button', 6, NOW())
ON DUPLICATE KEY UPDATE parent_id=VALUES(parent_id), permission_key=VALUES(permission_key), name=VALUES(name), type=VALUES(type), sort=VALUES(sort);

-- 角色权限：超级管理员拥有全部权限
INSERT INTO role_permission (id, role_id, permission_id) VALUES
(1, 2001, 1), (2, 2001, 2), (3, 2001, 3), (4, 2001, 4), (5, 2001, 5), (6, 2001, 6), (7, 2001, 7), (8, 2001, 8),
(9, 2001, 9), (10, 2001, 10), (11, 2001, 11), (12, 2001, 12), (13, 2001, 13),
(14, 2001, 14), (15, 2001, 15), (16, 2001, 16), (17, 2001, 17), (18, 2001, 18),
(19, 2001, 19), (20, 2001, 20), (21, 2001, 21), (22, 2001, 22),
(23, 2001, 23), (24, 2001, 24), (25, 2001, 25), (26, 2001, 26),
(27, 2001, 27), (28, 2001, 28), (29, 2001, 29), (30, 2001, 30), (33, 2001, 33), (31, 2001, 31), (32, 2001, 32), (34, 2001, 34)
ON DUPLICATE KEY UPDATE role_id=VALUES(role_id), permission_id=VALUES(permission_id);

-- 系统配置
INSERT INTO system_config (id, category, config_key, config_value, description, update_time) VALUES
(1,  'basic',    'platformName',      '智能 Agent 平台',                     '平台名称',   NOW()),
(2,  'basic',    'slogan',            '让 AI 成为你的得力助手',              '首页标语',   NOW()),
(3,  'basic',    'locale',            'zh-CN',                                '默认语言',   NOW()),
(4,  'basic',    'timezone',          'Asia/Shanghai',                        '时区',       NOW()),
(5,  'security', 'minPasswordLength', '8',                                    '最小密码长度', NOW()),
(6,  'security', 'passwordRules',     '["uppercase","lowercase","number"]',   '密码复杂度', NOW()),
(7,  'security', 'passwordExpireDays','90',                                   '密码有效期', NOW()),
(8,  'security', 'sessionTimeout',    '120',                                  '会话超时(分钟)', NOW()),
(9,  'security', 'loginLockEnabled',  'true',                                 '登录失败锁定', NOW()),
(10, 'security', 'mfaEnabled',        'false',                                '二次验证',   NOW()),
(11, 'storage',  'type',              'oss',                                  '存储类型',   NOW()),
(12, 'storage',  'endpoint',          'https://oss-cn-hangzhou.aliyuncs.com', '存储 Endpoint', NOW()),
(13, 'storage',  'bucket',            'agent-platform-files',                 'Bucket',     NOW()),
(14, 'storage',  'maxFileSize',       '50',                                   '单文件上限(MB)', NOW()),
(15, 'api',      'openApiEnabled',    'true',                                 '开放 API',   NOW()),
(16, 'api',      'openApiPrefix',     '/open-api',                            'API 前缀',   NOW()),
(17, 'api',      'qpsLimit',          '100',                                  'QPS 限制',   NOW()),
(18, 'api',      'requestTimeout',    '60',                                   '请求超时(秒)', NOW())
ON DUPLICATE KEY UPDATE config_value=VALUES(config_value), description=VALUES(description), update_time=VALUES(update_time);

-- 告警示例数据（异常告警自动产生任务的初始数据）
INSERT INTO alert_info (id, level, title, content, source, status, create_time, update_time) VALUES
(1, 'warning', '模型调用限流告警', '模型 Kimi K2.6 触发单模型 QPS 限流，建议提升限流配置或扩容模型实例。', '模型监控', 'pending', NOW(), NOW()),
(2, 'danger',  '模型调用失败告警', '模型 DeepSeek-V3 最近发生多次调用失败，请检查 API Key 与接口地址配置。', '模型监控', 'pending', NOW(), NOW()),
(3, 'warning', '插件调用异常告警', '网页搜索插件最近调用失败率较高，请检查插件请求地址可用性。', '插件监控', 'pending', NOW(), NOW())
ON DUPLICATE KEY UPDATE level=VALUES(level), title=VALUES(title), content=VALUES(content), source=VALUES(source), status=VALUES(status), update_time=VALUES(update_time);
