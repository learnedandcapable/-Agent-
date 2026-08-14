// 会话接口请求
import { request } from '@/utils/http'
import type { ConversationItem, ConversationMessage, ConversationQuery } from '@/domain/conversation'
import type { PageResult } from '@/domain/common'

export const getConversationList = (params: ConversationQuery) =>
  request<PageResult<ConversationItem>>({ url: '/api/conversation-list', method: 'GET', params })

export const getConversationMessages = (id: string) =>
  request<ConversationMessage[]>({ url: '/api/conversation/messages', method: 'GET', params: { id } })

export const archiveConversation = (id: string) =>
  request<void>({ url: `/api/conversation/archive/${id}`, method: 'POST' })

export const deleteConversation = (id: string) =>
  request<void>({ url: `/api/conversation/${id}`, method: 'DELETE' })

export const batchDeleteConversations = (ids: string[]) =>
  request<void>({ url: '/api/conversation/batch-delete', method: 'POST', data: ids })

export interface ConversationMarkRequest {
    id: string
    markType?: string
    markReason: string
}

export const markConversation = (data: ConversationMarkRequest) =>
  request<void>({ url: '/api/conversation/mark', method: 'POST', data })
