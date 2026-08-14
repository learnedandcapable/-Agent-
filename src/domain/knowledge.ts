// 知识库领域模型

export type KnowledgeStatus = 'idle' | 'indexing' | 'ready' | 'error'

export interface KnowledgeBase {
  id: string
  name: string
  desc: string
  fileCount: number
  sliceCount: number
  status: KnowledgeStatus
  chunkSize: number
  overlap: number
  topK: number
  similarityThreshold: number
  agentCount: number
  createTime: string
  updateTime: string
}

export interface KnowledgeFile {
  id: string
  kbId: string
  name: string
  type: 'pdf' | 'word' | 'excel' | 'txt' | 'markdown' | 'url'
  size: number
  sliceCount: number
  status: 'pending' | 'parsing' | 'ready' | 'error'
  createTime: string
}

export interface KnowledgeSlice {
  id: string
  kbId: string
  fileId: string
  content: string
  tokens: number
  vectorStatus: 'pending' | 'done' | 'error'
}

export interface RetrievalResult {
  sliceId: string
  content: string
  score: number
}
