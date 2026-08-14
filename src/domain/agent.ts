// Agent 智能体领域模型

export type AgentStatus = 'draft' | 'testing' | 'published' | 'offline'

export type AgentTemplate = 'office' | 'customer-service' | 'data-query' | 'approval' | 'content' | 'ops'

// Agent 模板预置信息（来自后端 agent_template 表）
export interface AgentTemplateInfo {
  code: string
  name: string
  description: string
  scene: string
  tags: string[]
  rolePrompt: string
  personality: string
  rules: string[]
  forbidden: string
  memoryRounds: number
  temperature: number
  maxReply: number
}

export interface AgentItem {
  id: string
  name: string
  avatar: string
  scene: string
  desc: string
  tags: string[]
  status: AgentStatus
  modelId: string
  knowledgeIds: string[]
  pluginIds: string[]
  callCount: number
  successRate: number
  avgLatency: number
  createTime: string
  updateTime: string
  // 角色配置
  rolePrompt?: string
  personality?: string
  rules?: string[]
  forbidden?: string
  // 能力配置
  memoryRounds?: number
  sensitiveFilter?: boolean
  bizScope?: string
  // 参数配置
  temperature?: number
  maxReply?: number
  timeoutSec?: number
}

export interface AgentBaseForm {
  id?: string
  name: string
  avatar: string
  scene: string
  desc: string
  tags: string[]
}

export interface AgentRoleConfig {
  id: string
  rolePrompt: string
  personality: string
  rules: string[]
  forbidden: string[]
}

export interface AgentParamConfig {
  id: string
  modelId: string
  maxReply: number
  timeout: number
  memoryRounds: number
  temperature: number
}

export interface AgentAbilityConfig {
  id: string
  knowledgeIds: string[]
  pluginIds: string[]
  memoryEnabled: boolean
  memoryDuration: number
  sensitiveFilter: boolean
  bizScope: string
}

export interface AgentVersion {
  id: string
  agentId: string
  version: string
  remark: string
  status: 'current' | 'history'
  operator: string
  createTime: string
}

export interface VersionChange {
  changeType: 'added' | 'removed' | 'modified'
  field: string
  baseValue: string | null
  targetValue: string | null
}

export interface AgentVersionCompare {
  baseVersion: string
  targetVersion: string
  changes: VersionChange[]
}

export interface AgentQuery {
  page?: number
  pageSize?: number
  keyword?: string
  status?: AgentStatus
  tag?: string
}

export const AGENT_STATUS_MAP: Record<AgentStatus, { label: string; type: 'info' | 'warning' | 'success' | 'danger' }> = {
  draft: { label: '草稿', type: 'info' },
  testing: { label: '测试中', type: 'warning' },
  published: { label: '已发布', type: 'success' },
  offline: { label: '已下线', type: 'danger' },
}

export const AGENT_TEMPLATES: Array<{ value: AgentTemplate; label: string; desc: string; icon: string }> = [
  { value: 'office', label: '智能办公Agent', desc: '文档整理、周报生成、日程提醒、邮件处理', icon: 'Briefcase' },
  { value: 'customer-service', label: '智能客服Agent', desc: '自动应答、工单分拣、话术优化', icon: 'Headphones' },
  { value: 'data-query', label: '数据查询Agent', desc: '对接数据库、自主查询、生成报表', icon: 'Database' },
  { value: 'approval', label: '流程审批Agent', desc: '流程校验、节点提醒、异常上报', icon: 'ClipboardCheck' },
  { value: 'content', label: '内容创作Agent', desc: '文案生成、海报脚本、资讯整理', icon: 'PenTool' },
  { value: 'ops', label: '运维监控Agent', desc: '日志巡检、异常告警、故障排查', icon: 'Activity' },
]
