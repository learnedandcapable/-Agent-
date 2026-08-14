// 系统配置接口请求
import { request } from '@/utils/http'

export interface SystemConfigCategory {
    category: string
    configs: Record<string, string>
}

export interface SystemConfigUpdateRequest {
    category: string
    configs: Record<string, string>
}

export const getSystemConfig = (category?: string) =>
  request<SystemConfigCategory[]>({ url: '/api/system-config', method: 'GET', params: { category } })

export const updateSystemConfig = (data: SystemConfigUpdateRequest) =>
  request<void>({ url: '/api/system-config', method: 'PUT', data })
