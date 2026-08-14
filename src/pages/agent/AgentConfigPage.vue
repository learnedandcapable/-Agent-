<template>
  <div class="agent-config-page">
    <PageContainer :title="agent?.name || t('agent.configTitle')">
      <template #header>
        <div class="agent-config-page__header-actions">
          <el-button :icon="ArrowLeft" @click="$router.push('/agent/list')">{{ t('common.back') }}</el-button>
          <el-button @click="$router.push(`/agent/workflow/${id}`)">
            <LucideIcon icon-name="Workflow" :size="14" />
            <span style="margin-left: 4px">{{ t('agent.workflowTitle') }}</span>
          </el-button>
          <el-button @click="$router.push(`/agent/debug/${id}`)">
            <LucideIcon icon-name="Bug" :size="14" />
            <span style="margin-left: 4px">{{ t('agent.debug') }}</span>
          </el-button>
          <el-button @click="$router.push(`/agent/version/${id}`)">
            <LucideIcon icon-name="GitBranch" :size="14" />
            <span style="margin-left: 4px">{{ t('agent.version') }}</span>
          </el-button>
          <el-button type="primary" :icon="Promotion" @click="handlePublish">{{ t('common.publish') }}</el-button>
        </div>
      </template>
    </PageContainer>

    <div class="agent-config-page__body">
      <!-- 左侧 Tab -->
      <div class="agent-config-page__tabs">
        <div
          v-for="t in tabs"
          :key="t.value"
          class="agent-config-page__tab"
          :class="{ 'is-active': activeTab === t.value }"
          @click="activeTab = t.value"
        >
          <LucideIcon :icon-name="t.icon" :size="18" />
          <span>{{ t.label }}</span>
        </div>
      </div>

      <!-- 右侧内容 -->
      <div class="agent-config-page__content">
        <!-- 基础信息 -->
        <div v-if="activeTab === 'basic'" class="config-panel">
          <div class="config-panel__title">{{ t('agent.basicConfig') }}</div>
          <el-form :model="basicForm" label-width="100px" style="max-width: 640px">
            <el-form-item :label="t('agent.agentName')">
              <el-input v-model="basicForm.name" />
            </el-form-item>
            <el-form-item :label="t('agent.sceneDesc')">
              <el-input v-model="basicForm.desc" type="textarea" :rows="3" />
            </el-form-item>
            <el-form-item :label="t('agent.bizScope')">
              <el-input v-model="basicForm.scene" />
            </el-form-item>
            <el-form-item :label="t('agent.tagCategory')">
              <el-select v-model="basicForm.tags" multiple filterable allow-create style="width: 100%">
                <el-option v-for="tag in tagOptions" :key="tag" :label="tag" :value="tag" />
              </el-select>
            </el-form-item>
            <el-form-item :label="t('agent.avatar')">
              <el-avatar :size="56" :src="basicForm.avatar" />
            </el-form-item>
          </el-form>
        </div>

        <!-- 角色设定 -->
        <div v-else-if="activeTab === 'role'" class="config-panel">
          <div class="config-panel__title">{{ t('agent.roleConfig') }}</div>
          <el-form :model="roleForm" label-width="100px" style="max-width: 640px">
            <el-form-item :label="t('agent.rolePrompt')">
              <el-input v-model="roleForm.rolePrompt" type="textarea" :rows="3" :placeholder="t('agent.rolePromptPlaceholder')" />
            </el-form-item>
            <el-form-item :label="t('agent.personality')">
              <el-input v-model="roleForm.personality" :placeholder="t('agent.personalityPlaceholder')" />
            </el-form-item>
            <el-form-item :label="t('agent.rules')">
              <div v-for="(r, i) in roleForm.rules" :key="i" class="agent-config-page__list-item">
                <el-input v-model="roleForm.rules[i]" :placeholder="t('agent.rulesPlaceholder')" />
                <el-button text :icon="Delete" @click="roleForm.rules.splice(i, 1)" />
              </div>
              <el-button text type="primary" :icon="Plus" @click="roleForm.rules.push('')">{{ t('common.add') }}</el-button>
            </el-form-item>
            <el-form-item :label="t('agent.forbidden')">
              <el-input v-model="roleForm.forbidden" type="textarea" :rows="2" :placeholder="t('agent.forbiddenPlaceholder')" />
            </el-form-item>
          </el-form>
        </div>

        <!-- 能力绑定 -->
        <div v-else-if="activeTab === 'ability'" class="config-panel">
          <div class="config-panel__title">{{ t('agent.abilityConfig') }}</div>
          <el-form label-width="100px" style="max-width: 640px">
            <el-form-item :label="t('agent.model')">
              <el-select v-model="abilityForm.modelId" :placeholder="t('agent.modelPlaceholder')" filterable style="width: 100%">
                <el-option v-for="m in modelOptions" :key="m.id" :label="m.name" :value="m.id" />
              </el-select>
            </el-form-item>
            <el-form-item :label="t('agent.knowledgeBase')">
              <el-select v-model="abilityForm.knowledgeIds" multiple filterable style="width: 100%">
                <el-option v-for="kb in knowledgeOptions" :key="kb.id" :label="kb.name" :value="kb.id" />
              </el-select>
            </el-form-item>
            <el-form-item :label="t('agent.plugin')">
              <el-select v-model="abilityForm.pluginIds" multiple filterable style="width: 100%">
                <el-option v-for="p in pluginOptions" :key="p.id" :label="p.name" :value="p.id" />
              </el-select>
            </el-form-item>
            <el-form-item :label="t('agent.memoryRounds')">
              <el-input-number v-model="abilityForm.memoryRounds" :min="0" :max="50" />
              <span style="margin-left: 8px; color: var(--color-text-secondary); font-size: 12px">{{ t('agent.memoryRoundsTip') }}</span>
            </el-form-item>
            <el-form-item :label="t('agent.sensitiveFilter')">
              <el-switch v-model="abilityForm.sensitiveFilter" />
            </el-form-item>
            <el-form-item :label="t('agent.bizScope')">
              <el-input v-model="abilityForm.bizScope" type="textarea" :rows="2" :placeholder="t('agent.bizScopePlaceholder')" />
            </el-form-item>
          </el-form>
        </div>

        <!-- 基础参数 -->
        <div v-else-if="activeTab === 'param'" class="config-panel">
          <div class="config-panel__title">{{ t('agent.paramConfig') }}</div>
          <el-form :model="paramForm" label-width="120px" style="max-width: 640px">
            <el-form-item :label="t('agent.temperature')">
              <el-slider v-model="paramForm.temperature" :min="0" :max="2" :step="0.1" show-input style="max-width: 400px" />
              <span style="margin-left: 8px; color: var(--color-text-secondary); font-size: 12px">{{ t('agent.temperatureTip') }}</span>
            </el-form-item>
            <el-form-item :label="t('agent.maxReply')">
              <el-input-number v-model="paramForm.maxReply" :min="1" :max="10000" /> tokens
            </el-form-item>
            <el-form-item :label="t('agent.timeoutSec')">
              <el-input-number v-model="paramForm.timeout" :min="5" :max="120" /> {{ t('agent.timeoutUnit') }}
            </el-form-item>
          </el-form>
        </div>

        <!-- 记忆管理 -->
        <div v-else-if="activeTab === 'memory'" class="config-panel">
          <div class="config-panel__title">{{ t('agent.memoryTitle') }}</div>
          <div class="memory-panel">
            <div class="memory-panel__toolbar">
              <el-radio-group v-model="memoryType" size="small" @change="loadMemories">
                <el-radio-button value="all">{{ t('agent.memoryAll') }}</el-radio-button>
                <el-radio-button value="short">{{ t('agent.memoryShort') }}</el-radio-button>
                <el-radio-button value="long">{{ t('agent.memoryLong') }}</el-radio-button>
              </el-radio-group>
              <el-button type="primary" size="small" :icon="Plus" @click="openMemoryDialog()">{{ t('agent.addMemory') }}</el-button>
            </div>

            <el-table v-loading="memoryLoading" :data="memoryList" border stripe>
              <el-table-column :label="t('agent.memoryType')" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.type === 'long' ? 'warning' : 'info'" size="small" effect="light">
                    {{ row.type === 'long' ? t('agent.memoryLong') : t('agent.memoryShort') }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column :label="t('agent.memoryContent')" min-width="220" show-overflow-tooltip>
                <template #default="{ row }">{{ row.content }}</template>
              </el-table-column>
              <el-table-column :label="t('agent.memoryKeywords')" min-width="140">
                <template #default="{ row }">
                  <el-tag v-for="kw in row.keywords" :key="kw" size="small" style="margin-right: 4px">{{ kw }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column :label="t('agent.memoryImportance')" width="120">
                <template #default="{ row }">
                  <el-rate :model-value="row.importance" disabled :max="5" />
                </template>
              </el-table-column>
              <el-table-column :label="t('agent.memoryExpire')" width="160">
                <template #default="{ row }">
                  <span v-if="row.expireTime">{{ formatDate(row.expireTime) }}</span>
                  <span v-else>-</span>
                </template>
              </el-table-column>
              <el-table-column :label="t('common.actions')" width="140" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="openMemoryDialog(row as AgentMemory)">{{ t('common.edit') }}</el-button>
                  <el-button link type="danger" size="small" @click="handleDeleteMemory(row.id)">{{ t('common.delete') }}</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!memoryLoading && !memoryList.length" :description="t('common.noData')" />
          </div>
        </div>

        <div class="agent-config-page__footer">
          <el-button type="primary" :loading="saving" @click="handleSave">{{ t('agent.saveConfig') }}</el-button>
        </div>
      </div>
    </div>

    <!-- 记忆编辑弹窗 -->
    <el-dialog v-model="memoryDialogVisible" :title="memoryForm.id ? t('agent.editMemory') : t('agent.addMemory')" width="520px" destroy-on-close>
      <el-form :model="memoryForm" label-width="90px">
        <el-form-item :label="t('agent.memoryType')" required>
          <el-radio-group v-model="memoryForm.type">
            <el-radio value="short">{{ t('agent.memoryShort') }}</el-radio>
            <el-radio value="long">{{ t('agent.memoryLong') }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="t('agent.memoryContent')" required>
          <el-input v-model="memoryForm.content" type="textarea" :rows="3" :placeholder="t('agent.memoryContentPlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('agent.memoryKeywords')">
          <el-select v-model="memoryForm.keywords" multiple filterable allow-create default-first-option style="width: 100%" :placeholder="t('agent.memoryKeywordsPlaceholder')">
            <el-option v-for="kw in memoryKeywordOptions" :key="kw" :label="kw" :value="kw" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('agent.memorySummary')">
          <el-input v-model="memoryForm.summary" :placeholder="t('agent.memorySummaryPlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('agent.memoryImportance')">
          <el-rate v-model="memoryForm.importance" :max="5" />
        </el-form-item>
        <el-form-item v-if="memoryForm.type === 'long'" :label="t('agent.memoryDuration')">
          <el-input-number v-model="memoryForm.durationDays" :min="1" :max="3650" /> {{ t('agent.durationDaysUnit') }}
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="memoryDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="memorySaving" @click="handleSaveMemory">{{ t('common.confirm') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus, Delete, Promotion } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { getAgentDetail, publishAgent, updateAgent } from '@/api/agent'
import { saveAgentMemory, getAgentMemoryList, deleteAgentMemory, type AgentMemory } from '@/api/agent'
import { getModelList } from '@/api/model'
import { getKnowledgeList } from '@/api/knowledge'
import { getPluginList } from '@/api/plugin'
import type { AgentItem } from '@/domain/agent'
import type { ModelItem } from '@/domain/model'
import type { KnowledgeBase } from '@/domain/knowledge'
import type { PluginItem } from '@/domain/plugin'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const id = String(route.params.id)

const agent = ref<AgentItem | null>(null)
const activeTab = ref<'basic' | 'role' | 'ability' | 'param' | 'memory'>('basic')

const tabs = computed(() => [
  { value: 'basic' as const, label: t('agent.basicConfig'), icon: 'Info' },
  { value: 'role' as const, label: t('agent.roleConfig'), icon: 'UserCircle' },
  { value: 'ability' as const, label: t('agent.abilityConfig'), icon: 'Plug' },
  { value: 'param' as const, label: t('agent.paramConfig'), icon: 'SlidersHorizontal' },
  { value: 'memory' as const, label: t('agent.memoryTitle'), icon: 'Brain' },
])

const tagOptions = ['办公', '客服', '数据', '内容', '运维']

const basicForm = reactive({
  name: '',
  desc: '',
  scene: '',
  tags: [] as string[],
  avatar: '',
})

const roleForm = reactive({
  rolePrompt: '',
  personality: '',
  rules: ['回答前先理解用户意图', '不确定时主动澄清'],
  forbidden: '',
})

const abilityForm = reactive({
  modelId: '',
  knowledgeIds: [] as string[],
  pluginIds: [] as string[],
  memoryRounds: 10,
  sensitiveFilter: true,
  bizScope: '',
})

const paramForm = reactive({
  temperature: 0.7,
  maxReply: 4096,
  timeout: 30,
})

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

const load = async () => {
  const res = await getAgentDetail(id)
  agent.value = res
  if (res) {
    basicForm.name = res.name
    basicForm.desc = res.desc
    basicForm.scene = res.scene
    basicForm.tags = [...res.tags]
    basicForm.avatar = res.avatar
    abilityForm.modelId = res.modelId
    abilityForm.knowledgeIds = [...res.knowledgeIds]
    abilityForm.pluginIds = [...res.pluginIds]
    abilityForm.memoryRounds = res.memoryRounds ?? 10
    abilityForm.sensitiveFilter = res.sensitiveFilter ?? true
    abilityForm.bizScope = res.bizScope || ''
    roleForm.rolePrompt = res.rolePrompt || ''
    roleForm.personality = res.personality || ''
    roleForm.rules = res.rules?.length ? [...res.rules] : ['回答前先理解用户意图', '不确定时主动澄清']
    roleForm.forbidden = res.forbidden || ''
    paramForm.temperature = res.temperature ?? 0.7
    paramForm.maxReply = res.maxReply ?? 4096
    paramForm.timeout = res.timeoutSec ?? 30
  }
}
load()

const saving = ref(false)
const handleSave = async () => {
  saving.value = true
  try {
    await updateAgent({
      id,
      name: basicForm.name,
      desc: basicForm.desc,
      scene: basicForm.scene,
      tags: basicForm.tags,
      avatar: basicForm.avatar,
      modelId: abilityForm.modelId,
      knowledgeIds: abilityForm.knowledgeIds,
      pluginIds: abilityForm.pluginIds,
      memoryRounds: abilityForm.memoryRounds,
      sensitiveFilter: abilityForm.sensitiveFilter,
      bizScope: abilityForm.bizScope,
      rolePrompt: roleForm.rolePrompt,
      personality: roleForm.personality,
      rules: roleForm.rules,
      forbidden: roleForm.forbidden,
      temperature: paramForm.temperature,
      maxReply: paramForm.maxReply,
      timeoutSec: paramForm.timeout,
    } as any)
    ElMessage.success(t('agent.configSaved'))
  } finally {
    saving.value = false
  }
}

const handlePublish = async () => {
  try {
    await publishAgent(id)
    ElMessage.success(t('agent.published'))
    router.push('/agent/list')
  } catch {
    /* error handled by http interceptor */
  }
}

// ==================== 记忆管理 ====================
const memoryType = ref<'all' | 'short' | 'long'>('all')
const memoryList = ref<AgentMemory[]>([])
const memoryLoading = ref(false)
const memorySaving = ref(false)
const memoryDialogVisible = ref(false)
const memoryKeywordOptions = ['客户偏好', '业务规则', '任务进度', '用户画像', '决策结论']

const memoryForm = reactive({
  id: '',
  type: 'short' as 'short' | 'long',
  content: '',
  keywords: [] as string[],
  summary: '',
  importance: 3,
  durationDays: 30,
})

const loadMemories = async () => {
  memoryLoading.value = true
  try {
    const typeParam = memoryType.value === 'all' ? undefined : memoryType.value
    memoryList.value = await getAgentMemoryList(id, typeParam)
  } finally {
    memoryLoading.value = false
  }
}

const openMemoryDialog = (row?: AgentMemory) => {
  memoryForm.id = row?.id || ''
  memoryForm.type = row?.type || 'short'
  memoryForm.content = row?.content || ''
  memoryForm.keywords = row?.keywords ? [...row.keywords] : []
  memoryForm.summary = row?.summary || ''
  memoryForm.importance = row?.importance ?? 3
  memoryForm.durationDays = 30
  memoryDialogVisible.value = true
}

const handleSaveMemory = async () => {
  if (!memoryForm.content.trim()) {
    ElMessage.warning(t('agent.memoryContentRequired'))
    return
  }
  memorySaving.value = true
  try {
    await saveAgentMemory({
      id: memoryForm.id || undefined,
      agentId: id,
      type: memoryForm.type,
      content: memoryForm.content.trim(),
      keywords: memoryForm.keywords,
      summary: memoryForm.summary,
      importance: memoryForm.importance,
      durationDays: memoryForm.type === 'long' ? memoryForm.durationDays : undefined,
    })
    ElMessage.success(t('common.success'))
    memoryDialogVisible.value = false
    loadMemories()
  } finally {
    memorySaving.value = false
  }
}

const handleDeleteMemory = async (memoryId: string) => {
  try {
    await ElMessageBox.confirm(t('common.deleteConfirm'), t('common.warning'), { type: 'warning' })
  } catch {
    return
  }
  await deleteAgentMemory(memoryId)
  ElMessage.success(t('common.success'))
  loadMemories()
}

const formatDate = (value: string) => {
  if (!value) return '-'
  return value.replace('T', ' ').substring(0, 16)
}
</script>

<style scoped>
.agent-config-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.agent-config-page__header-actions {
  display: flex;
  gap: 8px;
}

.agent-config-page__body {
  display: flex;
  gap: 16px;
}

.agent-config-page__tabs {
  width: 200px;
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 8px;
  height: fit-content;
  flex-shrink: 0;
}

.agent-config-page__tab {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: var(--radius-md);
  cursor: pointer;
  color: var(--color-text-regular);
  transition: all 0.2s;
  font-size: 14px;
}

.agent-config-page__tab:hover {
  background-color: var(--color-bg);
}

.agent-config-page__tab.is-active {
  background-color: var(--color-primary);
  color: #fff;
}

.agent-config-page__content {
  flex: 1;
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 24px;
  min-width: 0;
}

.config-panel__title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--color-border);
}

.agent-config-page__list-item {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
  width: 100%;
}

.agent-config-page__footer {
  margin-top: 32px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
}

.memory-panel__toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
</style>
