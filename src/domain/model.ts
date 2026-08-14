// 大模型领域模型

export type ModelProvider = 'openai' | 'qwen' | 'wenxin' | 'spark' | 'baichuan' | 'moonshot' | 'custom'

export interface ModelItem {
  id: string
  modelId: string
  name: string
  provider: ModelProvider
  groupName: string
  apiKey: string
  apiUrl: string
  temperature: number
  maxTokens: number
  timeout: number
  qpsLimit: number
  dailyLimit: number
  callCount: number
  successRate: number
  avgLatency: number
  status: 'enabled' | 'disabled'
  createTime: string
}

export interface ModelGroup {
  id: string
  name: string
  desc: string
  modelCount: number
}

export const MODEL_PROVIDER_MAP: Record<ModelProvider, { label: string; color: string }> = {
  openai: { label: 'OpenAI', color: '#10a37f' },
  qwen: { label: '通义千问', color: '#615ced' },
  wenxin: { label: '文心一言', color: '#2932e1' },
  spark: { label: '讯飞星火', color: '#ef4146' },
  baichuan: { label: '百川', color: '#f79410' },
  moonshot: { label: '月之暗面', color: '#1a1a1a' },
  custom: { label: '私有化模型', color: '#64748b' },
}
