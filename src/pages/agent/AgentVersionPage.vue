<template>
  <div class="agent-version-page">
    <PageContainer :title="t('agent.versionTitle')">
      <template #header>
        <el-button :icon="ArrowLeft" @click="$router.push('/agent/list')">{{ t('common.back') }}</el-button>
        <el-button type="primary" :icon="Plus" @click="openSaveDialog">{{ t('agent.saveVersion') }}</el-button>
      </template>
    </PageContainer>

    <div class="agent-version-page__body">
      <el-empty v-if="!loading && !versions.length" :description="t('agent.emptyVersion')" />
      <el-timeline v-else>
        <el-timeline-item
          v-for="ver in versions"
          :key="ver.id"
          :type="ver.status === 'current' ? 'primary' : 'info'"
          :hollow="ver.status !== 'current'"
          :timestamp="ver.createTime"
          placement="top"
        >
          <div class="version-card">
            <div class="version-card__head">
              <span class="version-card__version">{{ ver.version }}</span>
              <el-tag v-if="ver.status === 'current'" type="success" size="small" effect="dark">{{ t('agent.currentVersion') }}</el-tag>
              <el-tag v-else type="info" size="small" effect="plain">{{ t('agent.historyVersion') }}</el-tag>
            </div>
            <div class="version-card__remark">{{ ver.remark || t('agent.noRemark') }}</div>
            <div class="version-card__meta">
              <span>{{ t('agent.operator') }}：{{ ver.operator || '-' }}</span>
            </div>
            <div v-if="ver.status !== 'current'" class="version-card__actions">
              <el-button text type="primary" size="small" @click="handleRollback(ver)">
                <LucideIcon icon-name="History" :size="14" />
                <span style="margin-left: 4px">{{ t('agent.rollbackToVersion') }}</span>
              </el-button>
              <el-button text type="primary" size="small" :icon="View" @click="handleCompare(ver)">{{ t('agent.versionCompare') }}</el-button>
            </div>
          </div>
        </el-timeline-item>
      </el-timeline>
    </div>

    <!-- 保存版本对话框 -->
    <el-dialog v-model="saveDialogVisible" :title="t('agent.saveVersion')" width="460px">
      <el-form label-position="top">
        <el-form-item :label="t('agent.versionNo')">
          <el-input v-model="saveForm.version" :placeholder="t('agent.versionNoPlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('agent.remark')">
          <el-input v-model="saveForm.remark" type="textarea" :rows="3" :placeholder="t('agent.remarkPlaceholder')" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="saveDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="saving" @click="submitSave">{{ t('common.save') }}</el-button>
      </template>
    </el-dialog>

    <!-- 对比抽屉 -->
    <el-drawer v-model="compareVisible" :title="t('agent.versionCompare')" size="680px" direction="rtl">
      <div v-if="compareData" class="version-compare">
        <div class="version-compare__header">
          <div class="version-compare__header-item">
            <span class="version-compare__tag version-compare__tag--base">{{ compareData.baseVersion }}</span>
            <span>{{ t('agent.compareBase') }}</span>
          </div>
          <LucideIcon icon-name="ArrowRight" :size="18" />
          <div class="version-compare__header-item">
            <span class="version-compare__tag version-compare__tag--target">{{ compareData.targetVersion }}</span>
            <span>{{ t('agent.compareTarget') }}</span>
          </div>
        </div>
        <el-empty v-if="!compareData.changes.length" :description="t('agent.compareNoDiff')" />
        <el-table v-else :data="compareData.changes" border size="small">
          <el-table-column :label="t('agent.changeType')" width="90">
            <template #default="{ row }">
              <el-tag :type="changeTypeMap[row.changeType].type" size="small" effect="light">
                {{ changeTypeMap[row.changeType].label }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="field" :label="t('agent.configField')" min-width="160" />
          <el-table-column :label="t('agent.compareBaseValue')" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">
              <span :class="{ 'is-empty': !row.baseValue }">{{ row.baseValue ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column :label="t('agent.compareTargetValue')" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">
              <span :class="{ 'is-empty': !row.targetValue }">{{ row.targetValue ?? '-' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus, View } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { getAgentVersionList, rollbackAgentVersion, saveAgentVersion, compareAgentVersions } from '@/api/agent'
import type { AgentVersion, AgentVersionCompare, VersionChange } from '@/domain/agent'

const route = useRoute()
const { t } = useI18n()
const id = String(route.params.id)

const versions = ref<AgentVersion[]>([])
const loading = ref(false)
const compareVisible = ref(false)
const compareData = ref<AgentVersionCompare | null>(null)

const changeTypeMap: Record<VersionChange['changeType'], { label: string; type: 'success' | 'danger' | 'warning' }> = {
  added: { label: t('agent.changeAdded'), type: 'success' },
  removed: { label: t('agent.changeRemoved'), type: 'danger' },
  modified: { label: t('agent.changeModified'), type: 'warning' },
}

const saveDialogVisible = ref(false)
const saving = ref(false)
const saveForm = ref({ version: '', remark: '' })

const load = async () => {
  loading.value = true
  try {
    versions.value = await getAgentVersionList(id)
  } finally {
    loading.value = false
  }
}
load()

const openSaveDialog = () => {
  saveForm.value = { version: '', remark: '' }
  saveDialogVisible.value = true
}

const submitSave = async () => {
  if (!saveForm.value.version.trim()) {
    ElMessage.warning(t('agent.versionNoRequired'))
    return
  }
  saving.value = true
  try {
    await saveAgentVersion({
      agentId: id,
      version: saveForm.value.version.trim(),
      remark: saveForm.value.remark.trim(),
    })
    ElMessage.success(t('agent.versionSaveSuccess'))
    saveDialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const handleRollback = async (ver: AgentVersion) => {
  try {
    await ElMessageBox.confirm(t('agent.confirmRollbackVersion', { version: ver.version }), t('common.tip'), { type: 'warning' })
  } catch {
    return
  }
  await rollbackAgentVersion({ agentId: id, versionId: ver.id })
  ElMessage.success(t('agent.rollbackSuccess'))
  load()
}

const handleCompare = async (ver: AgentVersion) => {
  const current = versions.value.find((v) => v.status === 'current')
  if (!current) {
    ElMessage.warning(t('agent.compareNeedCurrent'))
    return
  }
  if (current.id === ver.id) {
    ElMessage.warning(t('agent.compareNeedCurrent'))
    return
  }
  compareData.value = await compareAgentVersions(ver.id, current.id)
  compareVisible.value = true
}
</script>

<style scoped>
.agent-version-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.agent-version-page__body {
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 24px;
}

.version-card {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 16px;
  background-color: var(--color-bg);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
}

.version-card__head {
  display: flex;
  align-items: center;
  gap: 8px;
}

.version-card__version {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.version-card__remark {
  font-size: 13px;
  color: var(--color-text-regular);
  line-height: 1.6;
}

.version-card__meta {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.version-card__actions {
  display: flex;
  gap: 4px;
  margin-top: 4px;
}

.version-compare__header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background-color: var(--color-bg);
  border-radius: 6px;
  margin-bottom: 12px;
}

.version-compare__header-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--color-text-regular);
}

.version-compare__tag {
  font-size: 13px;
  font-weight: 600;
  padding: 2px 10px;
  border-radius: 4px;
}

.version-compare__tag--base {
  background-color: rgba(245, 158, 11, 0.12);
  color: #d97706;
}

.version-compare__tag--target {
  background-color: rgba(37, 99, 235, 0.12);
  color: #2563eb;
}

.version-compare .is-empty {
  color: var(--color-text-placeholder);
}
</style>
