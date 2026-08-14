// 插件接口请求
import { request } from '@/utils/http'
import type { PluginItem, PluginLog } from '@/domain/plugin'
import type { PageResult, PageQuery } from '@/domain/common'

export const getPluginList = (params: PageQuery & { type?: string }) =>
  request<PageResult<PluginItem>>({ url: '/api/plugin-list', method: 'GET', params })

export const getPluginDetail = (id: string) =>
  request<PluginItem>({ url: `/api/plugin/${id}`, method: 'GET' })

export const getPluginLogs = (params: PageQuery & { pluginId?: string }) =>
  request<PageResult<PluginLog>>({ url: '/api/plugin/log-list', method: 'GET', params })

export interface PluginRequest {
    id?: string
    name: string
    description?: string
    type?: string
    icon?: string
    category?: string
    method?: string
    url?: string
    headers?: string
    inputParams?: string
    outputParams?: string
    timeoutSec?: number
    status?: string
}

export const createPlugin = (data: PluginRequest) =>
  request<string>({ url: '/api/plugin', method: 'POST', data })

export const updatePlugin = (data: PluginRequest) =>
  request<void>({ url: '/api/plugin', method: 'PUT', data })

export const deletePlugin = (id: string) =>
  request<void>({ url: `/api/plugin/${id}`, method: 'DELETE' })

export const togglePluginStatus = (id: string) =>
  request<void>({ url: `/api/plugin/toggle-status/${id}`, method: 'POST' })

// 执行插件调用（写入日志并更新统计）
export const invokePlugin = (data: { pluginId: string; params: Record<string, any>; agentId?: string; agentName?: string }) =>
  request<PluginInvokeResult>({ url: '/api/plugin/invoke', method: 'POST', data })

// 在线调试插件
export const debugPlugin = (data: { pluginId: string; params: Record<string, any> }) =>
  request<PluginInvokeResult>({ url: '/api/plugin/debug', method: 'POST', data })

export interface PluginInvokeResult {
  success: boolean
  status: 'success' | 'fail'
  output: string
  latency: number
  errorMsg?: string
}
