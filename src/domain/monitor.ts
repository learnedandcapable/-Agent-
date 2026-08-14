// 监控统计领域模型

export interface PlatformOverview {
  totalVisits: number
  totalSessions: number
  validSessions: number
  toolCalls: number
  knowledgeCalls: number
  activeAgents: number
  totalUsers: number
  visitsTrend: TrendPoint[]
  sessionsTrend: TrendPoint[]
}

export interface TrendPoint {
  date: string
  value: number
}

export interface AgentMetric {
  id: string
  name: string
  avatar: string
  visits: number
  usageRate: number
  successRate: number
  satisfaction: number
  errorRate: number
  avgLatency: number
  trend: TrendPoint[]
}

export interface ModelMetric {
  id: string
  name: string
  provider: string
  callCount: number
  successRate: number
  avgLatency: number
  tokenUsage: number
  errorCount: number
}

export interface ToolMetric {
  id: string
  name: string
  callCount: number
  failCount: number
  failRate: number
  avgLatency: number
}

export interface AlertItem {
  id: string
  level: 'info' | 'warning' | 'danger'
  title: string
  content: string
  source: string
  status: 'pending' | 'resolved' | 'ignored'
  createTime: string
}
