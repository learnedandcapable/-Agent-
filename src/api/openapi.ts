// 开放集成接口请求（API Key 管理 + 数据导出）
import { request, downloadFile } from '@/utils/http'

export interface OpenApiKeyItem {
  id: string
  name: string
  appId: string
  apiKeyMask: string
  qpsLimit: number
  dailyLimit: number
  status: string
  expireTime: string
  creatorName: string
  createTime: string
  updateTime: string
}

export interface OpenApiKeyCreateResult {
  id: string
  key: string
}

export interface OpenApiKeyRequest {
  id?: string
  name: string
  appId?: string
  qpsLimit?: number
  dailyLimit?: number
  expireDays?: number
}

export const getOpenApiKeyList = () =>
  request<OpenApiKeyItem[]>({ url: '/api/open-api-key-list', method: 'GET' })

export const createOpenApiKey = (data: OpenApiKeyRequest) =>
  request<OpenApiKeyCreateResult>({ url: '/api/open-api-key', method: 'POST', data })

export const updateOpenApiKey = (data: OpenApiKeyRequest) =>
  request<void>({ url: '/api/open-api-key', method: 'PUT', data })

export const deleteOpenApiKey = (id: string) =>
  request<void>({ url: `/api/open-api-key/${id}`, method: 'DELETE' })

export const toggleOpenApiKeyStatus = (id: string) =>
  request<void>({ url: `/api/open-api-key/toggle-status/${id}`, method: 'POST' })

export const regenerateOpenApiKey = (id: string) =>
  request<OpenApiKeyCreateResult>({ url: `/api/open-api-key/regenerate/${id}`, method: 'POST' })

// ==================== 数据导出 ====================

export type ExportType = 'conversation' | 'agent' | 'model' | 'log'
export type ExportFormat = 'json' | 'excel'

export const exportData = (type: ExportType, format: ExportFormat) =>
  downloadFile('/api/export', { type, format }, `${type}-export.${format === 'excel' ? 'xlsx' : 'json'}`)
