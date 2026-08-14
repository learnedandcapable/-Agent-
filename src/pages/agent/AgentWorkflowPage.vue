<template>
  <div class="workflow-page">
    <!-- 顶部工具栏 -->
    <div class="workflow-page__toolbar">
      <div class="workflow-page__toolbar-left">
        <el-button text :icon="ArrowLeft" @click="$router.push('/agent/list')">{{ t('common.back') }}</el-button>
        <el-divider direction="vertical" />
        <span class="workflow-page__title">{{ agentName }} - {{ t('agent.workflowTitle') }}</span>
        <el-tag v-if="dirty" type="warning" size="small" effect="plain">{{ t('agent.unsaved') }}</el-tag>
      </div>
      <div class="workflow-page__toolbar-right">
        <el-button @click="handleDebug">
          <LucideIcon icon-name="Play" :size="14" />
          <span style="margin-left: 4px">{{ t('agent.workflowDebug') }}</span>
        </el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">
          <LucideIcon icon-name="Save" :size="14" />
          <span style="margin-left: 4px">{{ t('common.save') }}</span>
        </el-button>
      </div>
    </div>

    <div class="workflow-page__body">
      <!-- 左侧节点库 -->
      <div class="workflow-page__palette">
        <div class="workflow-page__palette-title">{{ t('agent.nodeLibrary') }}</div>
        <div class="workflow-page__palette-groups">
          <div v-for="group in groupedNodes" :key="group.group" class="workflow-page__palette-group">
            <div class="workflow-page__palette-group-title">{{ group.group }}</div>
            <div
              v-for="node in group.nodes"
              :key="node.type"
              class="palette-item"
              draggable="true"
              @dragstart="handleDragStart($event, node.type)"
            >
              <div class="palette-item__icon" :style="{ color: NODE_TYPE_MAP[node.type].color }">
                <LucideIcon :icon-name="NODE_TYPE_MAP[node.type].icon" :size="16" />
              </div>
              <div class="palette-item__text">
                <div class="palette-item__name">{{ nodeLabelMap[node.type] }}</div>
                <div class="palette-item__desc">{{ nodeDescMap[node.type] }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 中间画布 -->
      <div class="workflow-page__canvas" @drop="handleDrop" @dragover.prevent>
        <VueFlow
          v-model:nodes="nodes"
          v-model:edges="edges"
          :node-types="nodeTypes"
          :default-viewport="{ zoom: 1 }"
          :delete-key-code="['Backspace', 'Delete']"
          fit-view-on-init
          class="workflow-page__flow"
        >
          <Background :gap="16" :size="1" pattern-color="#cbd5e1" />
          <Controls />
          <MiniMap />
        </VueFlow>
        <div v-if="!nodes.length" class="workflow-page__empty">
          <LucideIcon icon-name="MousePointerClick" :size="40" />
          <div>{{ t('agent.emptyWorkflow') }}</div>
        </div>
      </div>

      <!-- 右侧属性面板 -->
      <div class="workflow-page__props">
        <div class="workflow-page__props-title">{{ t('agent.propertyConfig') }}</div>
        <div v-if="!selectedNode && !selectedEdge" class="workflow-page__props-empty">
          <LucideIcon icon-name="MousePointer" :size="32" />
          <div>{{ t('agent.selectNodeTip') }}</div>
        </div>
        <div v-else-if="selectedEdge" class="workflow-page__props-form">
          <div class="workflow-page__props-node">
            <div class="workflow-page__props-node-icon" style="color: #64748b">
              <LucideIcon icon-name="Share2" :size="18" />
            </div>
            <div>
              <div class="workflow-page__props-node-type">{{ t('agent.edgeLabel') }}</div>
              <div class="workflow-page__props-node-id">{{ selectedEdge.source }} → {{ selectedEdge.target }}</div>
            </div>
          </div>
          <el-form label-position="top" size="small">
            <el-form-item>
              <el-button type="danger" @click="handleDeleteEdge">
                <LucideIcon icon-name="Trash2" :size="14" />
                <span style="margin-left: 4px">{{ t('agent.deleteEdge') }}</span>
              </el-button>
            </el-form-item>
          </el-form>
        </div>
        <div v-else class="workflow-page__props-form">
          <div class="workflow-page__props-node">
            <div class="workflow-page__props-node-icon" :style="{ color: NODE_TYPE_MAP[selectedNode.data.type as NodeType].color }">
              <LucideIcon :icon-name="NODE_TYPE_MAP[selectedNode.data.type as NodeType].icon" :size="18" />
            </div>
            <div>
              <div class="workflow-page__props-node-type">{{ nodeLabelMap[selectedNode.data.type as NodeType] }}</div>
              <div class="workflow-page__props-node-id">ID: {{ selectedNode.id }}</div>
            </div>
          </div>
          <el-form label-position="top" size="small">
            <el-form-item :label="t('agent.nodeName')">
              <el-input v-model="selectedNode.data.label" />
            </el-form-item>
            <el-form-item v-if="selectedNode.data.type === 'llm'" :label="t('agent.model')">
              <el-select v-model="selectedNode.data.params.modelId" filterable style="width: 100%">
                <el-option v-for="m in modelOptions" :key="m.id" :label="m.name" :value="m.id" />
              </el-select>
            </el-form-item>
            <el-form-item v-if="selectedNode.data.type === 'llm'" :label="t('agent.prompt')">
              <el-input v-model="selectedNode.data.params.prompt" type="textarea" :rows="4" :placeholder="t('agent.promptPlaceholder')" />
            </el-form-item>
            <el-form-item v-if="selectedNode.data.type === 'tool'" :label="t('agent.pluginLabel')">
              <el-select v-model="selectedNode.data.params.pluginId" filterable style="width: 100%">
                <el-option v-for="p in pluginOptions" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>
            </el-form-item>
            <el-form-item v-if="selectedNode.data.type === 'knowledge'" :label="t('agent.kbLabel')">
              <el-select v-model="selectedNode.data.params.kbId" filterable style="width: 100%">
                <el-option v-for="kb in knowledgeOptions" :key="kb.id" :label="kb.name" :value="kb.id" />
              </el-select>
            </el-form-item>
            <el-form-item v-if="selectedNode.data.type === 'knowledge'" :label="t('agent.topK')">
              <el-input-number v-model="selectedNode.data.params.topK" :min="1" :max="20" />
            </el-form-item>
            <el-form-item v-if="selectedNode.data.type === 'condition'" :label="t('agent.expression')">
              <el-input v-model="selectedNode.data.params.expression" :placeholder="t('agent.expressionPlaceholder')" />
            </el-form-item>
            <el-form-item v-if="selectedNode.data.type === 'loop'" :label="t('agent.iterVar')">
              <el-input v-model="selectedNode.data.params.iterVar" :placeholder="t('agent.iterVarPlaceholder')" />
            </el-form-item>
            <el-form-item v-if="selectedNode.data.type === 'variable'" :label="t('agent.varKey')">
              <el-input v-model="selectedNode.data.params.varKey" :placeholder="t('agent.varKeyPlaceholder')" />
            </el-form-item>
            <el-form-item v-if="selectedNode.data.type === 'variable'" :label="t('agent.varValue')">
              <el-input v-model="selectedNode.data.params.varValue" :placeholder="t('agent.varValuePlaceholder')" />
            </el-form-item>
            <el-form-item v-if="selectedNode.data.type === 'text'" :label="t('agent.template')">
              <el-input v-model="selectedNode.data.params.template" type="textarea" :rows="4" :placeholder="t('agent.templatePlaceholder')" />
            </el-form-item>
            <el-form-item>
              <el-button text type="danger" @click="handleDeleteNode">
                <LucideIcon icon-name="Trash2" :size="14" />
                <span style="margin-left: 4px">{{ t('agent.deleteNode') }}</span>
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>

    <!-- 调试抽屉 -->
    <el-drawer v-model="debugVisible" :title="t('agent.workflowDebugTitle')" size="480px" direction="rtl">
      <div class="workflow-debug">
        <div class="workflow-debug__input">
          <el-input v-model="debugInput" type="textarea" :rows="3" :placeholder="t('agent.debugInput')" />
          <el-button type="primary" :loading="debugging" @click="runDebug">
            <LucideIcon icon-name="Play" :size="14" />
            <span style="margin-left: 4px">{{ t('agent.execute') }}</span>
          </el-button>
        </div>
        <div class="workflow-debug__trace">
          <div class="workflow-debug__trace-title">{{ t('agent.traceTitle') }}</div>
          <div v-for="trace in debugTrace" :key="trace.id" class="workflow-debug__trace-item" :class="`is-${trace.status}`">
            <div class="workflow-debug__trace-head">
              <LucideIcon :icon-name="NODE_TYPE_MAP[trace.nodeType as NodeType]?.icon || 'Circle'" :size="14" />
              <span>{{ trace.nodeLabel }}</span>
              <span class="workflow-debug__trace-time">{{ trace.latency }}ms</span>
            </div>
            <div class="workflow-debug__trace-content">
              <div v-if="trace.input"><span class="workflow-debug__trace-label">{{ t('agent.traceInput') }}:</span> {{ trace.input }}</div>
              <div v-if="trace.output"><span class="workflow-debug__trace-label">{{ t('agent.traceOutput') }}:</span> {{ trace.output }}</div>
            </div>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, markRaw, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { VueFlow, useVueFlow, type Node, type Edge } from '@vue-flow/core'
import { Background } from '@vue-flow/background'
import { Controls } from '@vue-flow/controls'
import { MiniMap } from '@vue-flow/minimap'
import LucideIcon from '@/components/base/LucideIcon.vue'
import FlowNodeItem from '@/components/flow/FlowNodeItem.vue'
import { NODE_TYPE_MAP, NODE_LIBRARY, type NodeType } from '@/domain/workflow'
import { genId } from '@/utils/format'
import { getAgentDetail, saveWorkflow, getWorkflow, debugWorkflow } from '@/api/agent'
import { getModelList } from '@/api/model'
import { getKnowledgeList } from '@/api/knowledge'
import { getPluginList } from '@/api/plugin'
import type { ModelItem } from '@/domain/model'
import type { KnowledgeBase } from '@/domain/knowledge'
import type { PluginItem } from '@/domain/plugin'

// 引入 vue-flow 样式
import '@vue-flow/core/dist/style.css'
import '@vue-flow/core/dist/theme-default.css'
import '@vue-flow/controls/dist/style.css'
import '@vue-flow/minimap/dist/style.css'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const agentId = String(route.params.id)

const nodeLabelMap = computed<Record<NodeType, string>>(() => ({
  start: t('agent.startNode'),
  end: t('agent.endNode'),
  llm: t('agent.llmNode'),
  tool: t('agent.toolNode'),
  knowledge: t('agent.knowledgeNode'),
  condition: t('agent.conditionNode'),
  loop: t('agent.loopNode'),
  variable: t('agent.variableNode'),
  text: t('agent.textNode'),
}))

const nodeDescMap = computed<Record<NodeType, string>>(() => ({
  start: t('agent.startNodeDesc'),
  end: t('agent.endNodeDesc'),
  llm: t('agent.llmNodeDesc'),
  tool: t('agent.toolNodeDesc'),
  knowledge: t('agent.knowledgeNodeDesc'),
  condition: t('agent.conditionNodeDesc'),
  loop: t('agent.loopNodeDesc'),
  variable: t('agent.variableNodeDesc'),
  text: t('agent.textNodeDesc'),
}))

const groupLabelMap = computed<Record<string, string>>(() => ({
  '基础': t('agent.nodeGroupBasic'),
  'AI能力': t('agent.nodeGroupAi'),
  '逻辑': t('agent.nodeGroupLogic'),
  '数据处理': t('agent.nodeGroupData'),
}))

const agentName = ref('智能办公助手')
const dirty = ref(false)
const saving = ref(false)

const modelOptions = ref<ModelItem[]>([])
const knowledgeOptions = ref<KnowledgeBase[]>([])
const pluginOptions = ref<PluginItem[]>([])

const loadOptions = async () => {
  const [modelRes, kbRes, pluginRes] = await Promise.all([
    getModelList({ page: 1, pageSize: 100 }),
    getKnowledgeList({ page: 1, pageSize: 100 }),
    getPluginList({ page: 1, pageSize: 100 }),
  ])
  modelOptions.value = modelRes.list
  knowledgeOptions.value = kbRes.list
  pluginOptions.value = pluginRes.list
}
loadOptions()

const { onNodeClick, onEdgeClick, onEdgeDoubleClick, onConnect, removeNodes, removeEdges, project, addNodes, addEdges } = useVueFlow()

// 节点类型注册
const nodeTypes = {
  custom: markRaw(FlowNodeItem),
}

// 初始节点
const nodes = ref<Node[]>([
  { id: 'n1', type: 'custom', position: { x: 80, y: 200 }, data: { type: 'start', label: '开始', params: {} } },
  { id: 'n2', type: 'custom', position: { x: 320, y: 200 }, data: { type: 'knowledge', label: '知识库检索', params: { kbId: 'kb_001', topK: 5 } } },
  { id: 'n3', type: 'custom', position: { x: 560, y: 200 }, data: { type: 'llm', label: '模型推理', params: { modelId: 'model_001', prompt: '根据检索结果回答用户问题' } } },
  { id: 'n4', type: 'custom', position: { x: 800, y: 200 }, data: { type: 'end', label: '结束', params: {} } },
])

const edges = ref<Edge[]>([
  { id: 'e1-2', source: 'n1', target: 'n2', animated: true },
  { id: 'e2-3', source: 'n2', target: 'n3', animated: true },
  { id: 'e3-4', source: 'n3', target: 'n4', animated: true },
])

const selectedNode = ref<Node | null>(null)
const selectedEdge = ref<Edge | null>(null)

onNodeClick(({ node }) => {
  selectedNode.value = node
  selectedEdge.value = null
})

// 点击 edge 选中（取消节点选中）
onEdgeClick(({ edge }) => {
  selectedEdge.value = edge
  selectedNode.value = null
})

// 双击 edge 直接删除
onEdgeDoubleClick(({ edge }) => {
  removeEdges([edge])
  selectedEdge.value = null
  dirty.value = true
})

// 删除选中连线
const handleDeleteEdge = () => {
  if (!selectedEdge.value) return
  removeEdges([selectedEdge.value])
  selectedEdge.value = null
  dirty.value = true
}

// 用户手动拖拽连接：将新连线加入 edges
onConnect((connection) => {
  addEdges({
    ...connection,
    id: genId('e_'),
    animated: true,
  })
  dirty.value = true
})

// 节点库分组
const groupedNodes = computed(() => {
  const groups: Record<string, typeof NODE_LIBRARY> = {}
  NODE_LIBRARY.forEach((n) => {
    const g = n.group
    if (!groups[g]) groups[g] = []
    groups[g].push(n)
  })
  return Object.entries(groups).map(([group, nodes]) => ({ group: groupLabelMap.value[group] || group, nodes }))
})

// 拖拽
const handleDragStart = (e: DragEvent, type: NodeType) => {
  if (!e.dataTransfer) return
  e.dataTransfer.setData('application/vueflow', type)
  e.dataTransfer.effectAllowed = 'move'
}

const handleDrop = (e: DragEvent) => {
  const type = e.dataTransfer?.getData('application/vueflow') as NodeType
  if (!type) return
  const position = project({ x: e.clientX - 280, y: e.clientY - 100 })
  const id = genId('n_')
  const newNode: Node = {
    id,
    type: 'custom',
    position,
    data: {
      type,
      label: NODE_TYPE_MAP[type].label,
      params: {},
    },
  }
  addNodes([newNode])
  // 自动从末尾节点连一条边到新节点，避免节点孤立
  // 末尾节点：出度为 0 且不是 end 类型（end 不应再连出），排除新节点自身
  const sourceIds = new Set(edges.value.map((ed) => ed.source))
  const tail = nodes.value.find(
    (n) => n.id !== id && !sourceIds.has(n.id) && (n.data as any)?.type !== 'end',
  )
  if (tail) {
    edges.value.push({
      id: genId('e_'),
      source: tail.id,
      target: id,
      animated: true,
    })
  }
  dirty.value = true
}

const handleDeleteNode = () => {
  if (!selectedNode.value) return
  removeNodes([selectedNode.value.id])
  selectedNode.value = null
  dirty.value = true
}

const handleSave = async () => {
  if (saving.value) return
  saving.value = true
  try {
    await saveWorkflow({
      agentId,
      name: `${agentName.value} 工作流`,
      nodes: JSON.stringify(nodes.value),
      edges: JSON.stringify(edges.value),
    })
    dirty.value = false
    ElMessage.success(t('agent.workflowSaved'))
  } finally {
    saving.value = false
  }
}

// 调试
const debugVisible = ref(false)
const debugInput = ref('帮我查一下差旅报销标准')
const debugging = ref(false)
const debugTrace = ref<any[]>([])

const handleDebug = () => {
  debugVisible.value = true
  debugTrace.value = []
}

const runDebug = async () => {
  if (!debugInput.value || debugging.value) return
  debugging.value = true
  debugTrace.value = []
  try {
    // 序列化时只取后端需要的字段，避免 vue-flow 内部对象干扰
    const plainNodes = nodes.value.map((n) => ({
      id: n.id,
      type: n.type,
      position: n.position,
      data: n.data,
    }))
    const plainEdges = edges.value.map((e) => ({
      id: e.id,
      source: e.source,
      target: e.target,
    }))
    const trace = await debugWorkflow({
      agentId,
      input: debugInput.value,
      nodes: JSON.stringify(plainNodes),
      edges: JSON.stringify(plainEdges),
    })
    // 逐条追加展示，提升体验
    for (const t of trace) {
      await new Promise((r) => setTimeout(r, 300))
      debugTrace.value.push(t)
    }
  } catch (e) {
    // 错误已由 http 拦截器弹出，这里只需确保 loading 重置
    console.error('工作流调试失败', e)
  } finally {
    debugging.value = false
  }
}

// 进入页面加载 Agent 名称和已保存的工作流
onMounted(async () => {
  try {
    const agent = await getAgentDetail(agentId)
    if (agent?.name) agentName.value = agent.name
  } catch (e) {
    // 忽略，使用默认名称
  }
  try {
    const wf = await getWorkflow(agentId)
    if (wf?.nodes) {
      const savedNodes = JSON.parse(wf.nodes) as Node[]
      const savedEdges = JSON.parse(wf.edges) as Edge[]
      if (Array.isArray(savedNodes) && savedNodes.length) {
        // 清理旧格式 ID（kb_xxx/plugin_xxx/model_xxx），这些是早期硬编码值，需用户重选
        sanitizeLegacyIds(savedNodes)
        nodes.value = savedNodes
        edges.value = Array.isArray(savedEdges) ? savedEdges : []
      }
    }
  } catch (e) {
    // 未保存过工作流，使用默认节点
  }
})

/**
 * 清理节点中旧格式的 ID（带下划线前缀的字符串），避免后端 parseLong 失败
 */
function sanitizeLegacyIds(nodeList: Node[]) {
  for (const n of nodeList) {
    const params = (n.data as any)?.params
    if (!params) continue
    if (typeof params.kbId === 'string' && /\D/.test(params.kbId)) params.kbId = ''
    if (typeof params.pluginId === 'string' && /\D/.test(params.pluginId)) params.pluginId = ''
    if (typeof params.modelId === 'string' && /\D/.test(params.modelId)) params.modelId = ''
  }
}

// 避免 unused
void router

</script>

<style scoped>
.workflow-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  background-color: var(--color-bg);
}

.workflow-page__toolbar {
  height: 52px;
  background-color: var(--color-bg-elevated);
  border-bottom: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  flex-shrink: 0;
}

.workflow-page__toolbar-left,
.workflow-page__toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.workflow-page__title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.workflow-page__body {
  flex: 1;
  display: flex;
  min-height: 0;
}

.workflow-page__palette {
  width: 240px;
  background-color: var(--color-bg-elevated);
  border-right: 1px solid var(--color-border);
  overflow-y: auto;
  flex-shrink: 0;
}

.workflow-page__palette-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
  padding: 14px 16px 8px;
}

.workflow-page__palette-group {
  padding: 0 8px 8px;
}

.workflow-page__palette-group-title {
  font-size: 11px;
  color: var(--color-text-placeholder);
  padding: 8px 8px 4px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.palette-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px;
  border-radius: var(--radius-md);
  cursor: grab;
  border: 1px solid transparent;
  transition: all 0.15s;
}

.palette-item:hover {
  background-color: var(--color-bg);
  border-color: var(--color-border);
}

.palette-item:active {
  cursor: grabbing;
}

.palette-item__icon {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  background-color: var(--color-bg);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.palette-item__name {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.palette-item__desc {
  font-size: 11px;
  color: var(--color-text-secondary);
  line-height: 1.4;
  margin-top: 2px;
}

.workflow-page__canvas {
  flex: 1;
  position: relative;
  background-color: var(--color-bg);
}

.workflow-page__flow {
  width: 100%;
  height: 100%;
}

.workflow-page__empty {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: var(--color-text-placeholder);
  text-align: center;
  pointer-events: none;
}

.workflow-page__empty div {
  margin-top: 8px;
  font-size: 13px;
}

.workflow-page__props {
  width: 320px;
  background-color: var(--color-bg-elevated);
  border-left: 1px solid var(--color-border);
  overflow-y: auto;
  flex-shrink: 0;
}

.workflow-page__props-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
  padding: 14px 16px;
  border-bottom: 1px solid var(--color-border);
}

.workflow-page__props-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 48px 0;
  color: var(--color-text-placeholder);
  font-size: 12px;
}

.workflow-page__props-form {
  padding: 16px;
}

.workflow-page__props-node {
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 12px;
  margin-bottom: 16px;
  border-bottom: 1px solid var(--color-border);
}

.workflow-page__props-node-icon {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  background-color: var(--color-bg);
  display: flex;
  align-items: center;
  justify-content: center;
}

.workflow-page__props-node-type {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.workflow-page__props-node-id {
  font-size: 11px;
  color: var(--color-text-placeholder);
}

.workflow-debug {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.workflow-debug__input {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.workflow-debug__trace-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.workflow-debug__trace-item {
  background-color: var(--color-bg);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  padding: 10px;
  margin-bottom: 8px;
  font-size: 12px;
}

.workflow-debug__trace-item.is-success {
  border-left: 3px solid var(--color-success);
}

.workflow-debug__trace-item.is-fail {
  border-left: 3px solid var(--color-danger);
}

.workflow-debug__trace-head {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.workflow-debug__trace-time {
  margin-left: auto;
  color: var(--color-text-secondary);
}

.workflow-debug__trace-content {
  margin-top: 6px;
  color: var(--color-text-secondary);
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

.workflow-debug__trace-label {
  color: var(--color-text-primary);
  font-weight: 500;
}
</style>
