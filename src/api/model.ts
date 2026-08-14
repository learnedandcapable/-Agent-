// 模型接口请求
import { request } from '@/utils/http'
import type { ModelItem, ModelGroup } from '@/domain/model'
import type { PageResult, PageQuery } from '@/domain/common'

export const getModelList = (params: PageQuery) =>
  request<PageResult<ModelItem>>({ url: '/api/model-list', method: 'GET', params })

export const getModelGroups = () =>
  request<ModelGroup[]>({ url: '/api/model/group-list', method: 'GET' })

export interface ModelRequest {
    id?: string
    modelId?: string
    name: string
    provider: string
    groupId?: string
    apiKey?: string
    apiUrl?: string
    temperature?: number
    maxTokens?: number
    timeoutSec?: number
    qpsLimit?: number
    dailyLimit?: number
    status?: string
}

export const createModel = (data: ModelRequest) =>
  request<string>({ url: '/api/model', method: 'POST', data })

export const updateModel = (data: ModelRequest) =>
  request<void>({ url: '/api/model', method: 'PUT', data })

export const deleteModel = (id: string) =>
  request<void>({ url: `/api/model/${id}`, method: 'DELETE' })

export const toggleModelStatus = (id: string) =>
  request<void>({ url: `/api/model/toggle-status/${id}`, method: 'POST' })

// 模型调用日志
export const getModelCallLogs = (params: PageQuery & { modelId: string }) =>
  request<PageResult<ModelCallLog>>({ url: '/api/model/call-log-list', method: 'GET', params })

export interface ModelCallLog {
  id: string
  modelId: string
  agentId: string
  conversationId: string
  latency: number
  status: 'success' | 'fail' | 'limited'
  errorMsg?: string
  createTime: string
}
