// 会话领域模型

export type MessageRole = 'user' | 'assistant' | 'system' | 'tool'

export interface ConversationMessage {
  id: string
  role: MessageRole
  content: string
  timestamp: string
  toolCalls?: ToolCallRecord[]
  knowledgeRefs?: KnowledgeRef[]
  trace?: TraceNode[]
}

export interface ToolCallRecord {
  id: string
  pluginName: string
  input: string
  output: string
  latency: number
  status: 'success' | 'fail'
}

export interface KnowledgeRef {
  id: string
  source: string
  content: string
  score: number
}

export interface TraceNode {
  id: string
  nodeId: string
  nodeType: string
  nodeLabel: string
  input: string
  output: string
  status: 'success' | 'fail' | 'skipped'
  latency: number
  timestamp: string
}

export interface ConversationItem {
  id: string
  agentId: string
  agentName: string
  agentAvatar: string
  userId: string
  userName: string
  messageCount: number
  status: 'active' | 'archived'
  marked: boolean
  markType?: string
  markReason?: string
  satisfaction: number
  createTime: string
  lastTime: string
}

export type MarkType = 'invalid' | 'wrong' | 'other'

export interface ConversationQuery {
  page?: number
  pageSize?: number
  keyword?: string
  agentId?: string
  status?: 'active' | 'archived'
  startDate?: string
  endDate?: string
}
