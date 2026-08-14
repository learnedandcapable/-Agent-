// Agent 接口请求
import { request } from '@/utils/http'
import type { AgentItem, AgentQuery, AgentTemplateInfo, AgentVersion, AgentVersionCompare } from '@/domain/agent'
import type { PageResult } from '@/domain/common'

export const getAgentList = (params: AgentQuery) =>
  request<PageResult<AgentItem>>({ url: '/api/agent-list', method: 'GET', params })

// 模板列表（模板预置）
export const getAgentTemplateList = () =>
  request<AgentTemplateInfo[]>({ url: '/api/agent/template-list', method: 'GET' })

export const getAgentDetail = (id: string) =>
  request<AgentItem>({ url: '/api/agent', method: 'GET', params: { id } })

export const createAgent = (data: Partial<AgentItem>) =>
  request<string>({ url: '/api/agent', method: 'POST', data })

export const updateAgent = (data: Partial<AgentItem>) =>
  request<void>({ url: '/api/agent', method: 'PUT', data })

export const getAgentVersionList = (agentId: string) =>
  request<AgentVersion[]>({ url: '/api/agent/version-list', method: 'GET', params: { agentId } })

export const deleteAgent = (id: string) =>
  request<void>({ url: `/api/agent/${id}`, method: 'DELETE' })

export const publishAgent = (id: string) =>
  request<void>({ url: `/api/agent/publish/${id}`, method: 'POST' })

export const offlineAgent = (id: string) =>
  request<void>({ url: `/api/agent/offline/${id}`, method: 'POST' })

export const testAgent = (id: string) =>
  request<void>({ url: `/api/agent/test/${id}`, method: 'POST' })

export const rollbackAgentVersion = (data: { agentId: string; versionId: string }) =>
  request<void>({ url: '/api/agent/version/rollback', method: 'POST', data })

// 对比两个版本的配置差异
export const compareAgentVersions = (baseId: string, targetId: string) =>
  request<AgentVersionCompare>({ url: '/api/agent/version/compare', method: 'GET', params: { baseId, targetId } })

// 保存当前配置为新版本
export const saveAgentVersion = (data: { agentId: string; version: string; remark?: string }) =>
  request<void>({ url: '/api/agent/version/save', method: 'POST', data })

// ============ 工作流 ============
export interface WorkflowSaveRequest {
    agentId: string
    name?: string
    nodes: string
    edges: string
}

export interface WorkflowDebugTrace {
    nodeId: string
    nodeType: string
    nodeLabel: string
    input: string
    output: string
    status: 'success' | 'fail'
    latency: number
}

// 保存工作流
export const saveWorkflow = (data: WorkflowSaveRequest) =>
    request<void>({ url: '/api/agent/workflow/save', method: 'POST', data })

// 获取工作流
export const getWorkflow = (agentId: string) =>
    request<WorkflowSaveRequest>({ url: '/api/agent/workflow/get', method: 'GET', params: { agentId } })

// 调试工作流
export const debugWorkflow = (data: { agentId: string; input: string; nodes: string; edges: string }) =>
    request<WorkflowDebugTrace[]>({ url: '/api/agent/workflow/debug', method: 'POST', data })

// ============ Agent 对话调试 ============
export interface AgentChatRequest {
    agentId: string
    message: string
    history?: { role: 'user' | 'assistant'; content: string }[]
}

export interface AgentChatVO {
    reply: string
    toolCalls?: { id: string; pluginName: string; status: 'success' | 'fail'; latency: number }[]
    knowledgeRefs?: { id: string; source: string; score: number }[]
    trace?: WorkflowDebugTrace[]
}

// Agent 对话调试
export const chatWithAgent = (data: AgentChatRequest) =>
    request<AgentChatVO>({ url: '/api/agent/debug/chat', method: 'POST', data })

// ============ Agent 记忆管理 ============
export interface AgentMemory {
    id: string
    agentId: string
    type: 'short' | 'long'
    content: string
    keywords: string[]
    summary: string
    importance: number
    expireTime: string
    createTime: string
}

export interface AgentMemorySaveRequest {
    id?: string
    agentId: string
    type: 'short' | 'long'
    content: string
    keywords?: string[]
    summary?: string
    importance?: number
    durationDays?: number
}

// 保存记忆（新增或更新）
export const saveAgentMemory = (data: AgentMemorySaveRequest) =>
    request<string>({ url: '/api/agent/memory', method: 'POST', data })

// 查询记忆列表
export const getAgentMemoryList = (agentId: string, type?: string) =>
    request<AgentMemory[]>({ url: '/api/agent/memory-list', method: 'GET', params: { agentId, type } })

// 删除记忆
export const deleteAgentMemory = (id: string) =>
    request<void>({ url: `/api/agent/memory/${id}`, method: 'DELETE' })

// 批量删除记忆
export const batchDeleteAgentMemory = (ids: string[]) =>
    request<void>({ url: '/api/agent/memory/batch-delete', method: 'POST', data: ids })
