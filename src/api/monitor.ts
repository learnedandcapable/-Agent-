// 监控接口请求
import { request, downloadFile } from '@/utils/http'
import type {
  PlatformOverview,
  AgentMetric,
  ModelMetric,
  ToolMetric,
  AlertItem,
} from '@/domain/monitor'

export const getPlatformOverview = () =>
  request<PlatformOverview>({ url: '/api/monitor/overview', method: 'GET' })

export const getAgentMetrics = () =>
  request<AgentMetric[]>({ url: '/api/monitor/agent-metrics', method: 'GET' })

export const getModelMetrics = () =>
  request<ModelMetric[]>({ url: '/api/monitor/model-metrics', method: 'GET' })

export const getToolMetrics = () =>
  request<ToolMetric[]>({ url: '/api/monitor/tool-metrics', method: 'GET' })

export const getAlertList = () =>
  request<AlertItem[]>({ url: '/api/monitor/alert-list', method: 'GET' })

export const resolveAlert = (id: string) =>
  request<void>({ url: `/api/monitor/alert/resolve/${id}`, method: 'POST' })

export const ignoreAlert = (id: string) =>
  request<void>({ url: `/api/monitor/alert/ignore/${id}`, method: 'POST' })

/** 导出统计报表 Excel（type: overview/agent/model/tool/alert） */
export const exportMonitorData = (type: string) =>
  downloadFile('/api/monitor/export', { type }, `monitor_${type}_${Date.now()}.xlsx`)
