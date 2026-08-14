// 知识库接口请求
import { request } from '@/utils/http'
import type { KnowledgeBase, KnowledgeFile, RetrievalResult } from '@/domain/knowledge'
import type { PageResult, PageQuery } from '@/domain/common'

export const getKnowledgeList = (params: PageQuery) =>
  request<PageResult<KnowledgeBase>>({ url: '/api/knowledge-list', method: 'GET', params })

export const getKnowledgeDetail = (id: string) =>
  request<KnowledgeBase>({ url: `/api/knowledge/${id}`, method: 'GET' })

export const getKnowledgeFiles = (kbId: string) =>
  request<KnowledgeFile[]>({ url: '/api/knowledge/file-list', method: 'GET', params: { kbId } })

export const retrievalTest = (data: { kbId: string; query: string }) =>
  request<RetrievalResult[]>({ url: '/api/knowledge/retrieval-test', method: 'POST', data })

export interface KnowledgeBaseRequest {
    id?: string
    name: string
    description?: string
    chunkSize?: number
    overlap?: number
    topK?: number
    similarityThreshold?: number
    embeddingModelId?: string
    teamId?: string
}

export const createKnowledge = (data: KnowledgeBaseRequest) =>
  request<string>({ url: '/api/knowledge', method: 'POST', data })

export const updateKnowledge = (data: KnowledgeBaseRequest) =>
  request<void>({ url: '/api/knowledge', method: 'PUT', data })

export const deleteKnowledge = (id: string) =>
  request<void>({ url: `/api/knowledge/${id}`, method: 'DELETE' })

// 手动录入文本
export const createKnowledgeText = (data: { kbId: string; name: string; content: string }) =>
  request<string>({ url: '/api/knowledge/file/text', method: 'POST', data })

// 录入网页链接
export const createKnowledgeUrl = (data: { kbId: string; name: string; url: string }) =>
  request<string>({ url: '/api/knowledge/file/url', method: 'POST', data })

// 上传文件
export const uploadKnowledgeFile = (kbId: string, file: File) => {
  const formData = new FormData()
  formData.append('kbId', kbId)
  formData.append('file', file)
  return request<string>({
    url: '/api/knowledge/file/upload',
    method: 'POST',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

// 删除文件
export const deleteKnowledgeFile = (id: string) =>
  request<void>({ url: `/api/knowledge/file/${id}`, method: 'DELETE' })

// 批量删除文件
export const batchDeleteKnowledgeFiles = (ids: string[]) =>
  request<void>({ url: '/api/knowledge/file/batch-delete', method: 'POST', data: ids })

// 编辑文件名称
export const updateKnowledgeFile = (id: string, name: string) =>
  request<void>({ url: '/api/knowledge/file', method: 'PUT', params: { id, name } })

// 覆盖上传文件
export const replaceKnowledgeFile = (fileId: string, file: File) => {
  const formData = new FormData()
  formData.append('fileId', fileId)
  formData.append('file', file)
  return request<void>({
    url: '/api/knowledge/file/replace',
    method: 'POST',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
