<template>
  <div class="flow-node" :class="`flow-node--${data.type}`" :style="{ '--node-color': color }">
    <div class="flow-node__head">
      <div class="flow-node__icon">
        <LucideIcon :icon-name="iconInfo.icon" :size="14" />
      </div>
      <span class="flow-node__title">{{ data.label }}</span>
      <div v-if="status" class="flow-node__status" :class="`is-${status}`">
        <LucideIcon :icon-name="statusIcon" :size="12" />
      </div>
    </div>
    <div v-if="desc" class="flow-node__desc">{{ desc }}</div>

    <!-- 输入输出连接点 -->
    <Handle v-if="data.type !== 'start'" type="target" :position="Position.Left" class="flow-node__handle" />
    <Handle v-if="data.type !== 'end'" type="source" :position="Position.Right" class="flow-node__handle" />
    <!-- 条件分支两个出口 -->
    <template v-if="data.type === 'condition'">
      <Handle id="true" type="source" :position="Position.Bottom" style="left: 30%" class="flow-node__handle" />
      <Handle id="false" type="source" :position="Position.Bottom" style="left: 70%" class="flow-node__handle" />
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Handle, Position } from '@vue-flow/core'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { NODE_TYPE_MAP, type NodeType } from '@/domain/workflow'

const props = defineProps<{
  id: string
  data: {
    type: NodeType
    label: string
    params: Record<string, any>
    status?: 'idle' | 'running' | 'success' | 'error'
    desc?: string
  }
}>()

const iconInfo = computed(() => NODE_TYPE_MAP[props.data.type])
const color = computed(() => iconInfo.value.color)
const status = computed(() => props.data.status)
const desc = computed(() => {
  const p = props.data.params
  switch (props.data.type) {
    case 'llm':
      return p.modelId ? `${p.modelId}` : '未配置模型'
    case 'tool':
      return p.pluginId ? `插件: ${p.pluginId}` : '未配置插件'
    case 'knowledge':
      return p.kbId ? `TopK: ${p.topK || 5}` : '未配置知识库'
    case 'condition':
      return p.expression ? `条件: ${p.expression}` : '未配置条件'
    case 'loop':
      return p.iterVar ? `遍历: ${p.iterVar}` : '未配置循环变量'
    case 'variable':
      return p.varKey ? `${p.varKey} = ${p.varValue || ''}` : '未配置变量'
    case 'text':
      return p.template ? '文本模板' : '未配置模板'
    default:
      return props.data.desc || ''
  }
})

const statusIcon = computed(() => {
  switch (status.value) {
    case 'running':
      return 'Loader'
    case 'success':
      return 'Check'
    case 'error':
      return 'X'
    default:
      return 'Circle'
  }
})
</script>

<style scoped>
.flow-node {
  min-width: 160px;
  max-width: 220px;
  background-color: #ffffff;
  border: 2px solid var(--node-color, #2563eb);
  border-radius: 8px;
  padding: 8px 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  font-size: 12px;
}

.flow-node--start,
.flow-node--end {
  border-radius: 32px;
  min-width: 120px;
}

.flow-node__head {
  display: flex;
  align-items: center;
  gap: 6px;
}

.flow-node__icon {
  width: 22px;
  height: 22px;
  border-radius: 4px;
  background-color: color-mix(in srgb, var(--node-color) 12%, transparent);
  color: var(--node-color);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.flow-node__title {
  font-size: 13px;
  font-weight: 600;
  color: #0f172a;
  flex: 1;
}

.flow-node__status {
  display: flex;
  align-items: center;
}

.flow-node__status.is-running {
  color: #2563eb;
  animation: spin 1s linear infinite;
}

.flow-node__status.is-success {
  color: #10b981;
}

.flow-node__status.is-error {
  color: #ef4444;
}

.flow-node__desc {
  margin-top: 4px;
  padding-top: 4px;
  border-top: 1px solid #f1f5f9;
  font-size: 11px;
  color: #64748b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.flow-node__handle {
  width: 8px;
  height: 8px;
  background-color: var(--node-color, #2563eb);
  border: 2px solid #fff;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
