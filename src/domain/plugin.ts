// 插件工具领域模型

export type PluginType = 'builtin' | 'custom'
export type PluginMethod = 'GET' | 'POST' | 'PUT' | 'DELETE'

export interface PluginParam {
  key: string
  name: string
  type: 'string' | 'number' | 'boolean' | 'object' | 'array'
  required: boolean
  desc: string
  defaultValue?: any
}

export interface PluginItem {
  id: string
  name: string
  desc: string
  type: PluginType
  icon: string
  category: string
  method: PluginMethod
  url: string
  headers: Record<string, string>
  inputParams: PluginParam[]
  outputParams: PluginParam[]
  timeout: number
  agentCount: number
  callCount: number
  failCount: number
  avgLatency: number
  status: 'enabled' | 'disabled'
  createTime: string
}

export interface PluginLog {
  id: string
  pluginId: string
  pluginName: string
  agentId: string
  agentName: string
  input: string
  output: string
  status: 'success' | 'fail'
  latency: number
  errorMsg?: string
  createTime: string
}
