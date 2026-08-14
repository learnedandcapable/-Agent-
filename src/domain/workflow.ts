// 工作流领域模型

export type NodeType =
  | 'start'
  | 'end'
  | 'llm'
  | 'tool'
  | 'knowledge'
  | 'condition'
  | 'loop'
  | 'variable'
  | 'text'

export interface FlowNodeData {
  type: NodeType
  label: string
  desc?: string
  params: Record<string, any>
  status?: 'idle' | 'running' | 'success' | 'error'
  input?: any
  output?: any
}

export interface FlowNodeVariable {
  key: string
  name: string
  type: 'string' | 'number' | 'boolean' | 'object' | 'array'
  scope: 'global' | 'local'
  value: any
}

export interface FlowTemplate {
  id: string
  name: string
  desc: string
  category: string
  nodeCount: number
  updateTime: string
}

export const NODE_TYPE_MAP: Record<
  NodeType,
  { label: string; desc: string; icon: string; color: string }
> = {
  start: { label: '开始', desc: '流程起点，定义入参变量', icon: 'Play', color: '#10b981' },
  end: { label: '结束', desc: '流程终点，输出最终结果', icon: 'Square', color: '#64748b' },
  llm: { label: '模型推理', desc: '调用大模型生成回复', icon: 'Sparkles', color: '#2563eb' },
  tool: { label: '工具调用', desc: '调用插件工具执行任务', icon: 'Wrench', color: '#f59e0b' },
  knowledge: { label: '知识库检索', desc: '向量检索私有知识', icon: 'BookOpen', color: '#8b5cf6' },
  condition: { label: '条件判断', desc: '根据条件分支流转', icon: 'GitBranch', color: '#06b6d4' },
  loop: { label: '循环', desc: '遍历列表或重复执行', icon: 'Repeat', color: '#ec4899' },
  variable: { label: '变量赋值', desc: '设置或修改变量值', icon: 'Variable', color: '#14b8a6' },
  text: { label: '文本处理', desc: '拼接、截取、替换文本', icon: 'Type', color: '#f97316' },
}

export const NODE_LIBRARY: Array<{ type: NodeType; group: string }> = [
  { type: 'start', group: '基础' },
  { type: 'end', group: '基础' },
  { type: 'llm', group: 'AI能力' },
  { type: 'knowledge', group: 'AI能力' },
  { type: 'tool', group: 'AI能力' },
  { type: 'condition', group: '逻辑' },
  { type: 'loop', group: '逻辑' },
  { type: 'variable', group: '数据处理' },
  { type: 'text', group: '数据处理' },
]
