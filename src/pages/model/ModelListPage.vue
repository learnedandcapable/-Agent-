<template>
  <div class="model-list-page">
    <PageContainer :title="t('model.title')">
      <template #header>
        <el-button type="primary" :icon="Plus" @click="openCreate">{{ t('model.accessModel') }}</el-button>
      </template>
    </PageContainer>

    <div class="model-list-page__filter">
      <el-input v-model="query.keyword" :placeholder="t('model.searchPlaceholder')" clearable :prefix-icon="Search" style="width: 240px" @keyup.enter="handleSearch" @clear="handleSearch" />
      <el-select v-model="query.group" :placeholder="t('model.group')" clearable style="width: 160px" @change="handleSearch">
        <el-option :label="t('common.all')" value="" />
        <el-option v-for="g in groups" :key="g.id" :label="g.name" :value="g.name" />
      </el-select>
    </div>

    <div v-loading="loading" class="model-list-page__table">
      <el-table :data="list" stripe>
        <el-table-column :label="t('model.modelName')" min-width="200">
          <template #default="{ row }">
            <div class="model-list-page__name">
              <div class="model-list-page__provider" :style="{ background: MODEL_PROVIDER_MAP[row.provider].color }">
                {{ MODEL_PROVIDER_MAP[row.provider].label.charAt(0) }}
              </div>
              <div>
                <div class="model-list-page__title">{{ row.name }}</div>
                <div class="model-list-page__sub">{{ MODEL_PROVIDER_MAP[row.provider].label }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column :label="t('model.group')" prop="groupName" width="120" />
        <el-table-column label="模型标识" prop="modelId" width="180" />
        <el-table-column :label="t('model.callVolume')" width="120" align="right">
          <template #default="{ row }">{{ formatNumber(row.callCount) }}</template>
        </el-table-column>
        <el-table-column :label="t('model.successRate')" width="100" align="right">
          <template #default="{ row }">
            <span :class="row.successRate >= 0.97 ? 'is-good' : 'is-warn'">{{ formatPercent(row.successRate) }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="t('model.avgLatency')" width="110" align="right">
          <template #default="{ row }">{{ formatLatency(row.avgLatency) }}</template>
        </el-table-column>
        <el-table-column :label="t('model.qpsDailyLimit')" width="140">
          <template #default="{ row }">{{ row.qpsLimit }} / {{ formatNumber(row.dailyLimit) }}</template>
        </el-table-column>
        <el-table-column :label="t('model.status')" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'enabled' ? 'success' : 'info'" size="small">{{ row.status === 'enabled' ? t('model.statusEnabled') : t('model.statusDisabled') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('model.actions')" width="200" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="handleEdit(row as ModelItem)">{{ t('model.config') }}</el-button>
            <el-button text type="info" size="small" @click="openCallLogs(row as ModelItem)">{{ t('model.callLogs') }}</el-button>
            <el-button text :type="row.status === 'enabled' ? 'danger' : 'primary'" size="small" @click="handleToggle(row as ModelItem)">{{ row.status === 'enabled' ? t('common.disable') : t('common.enable') }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="model-list-page__pager">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" :total="total" :page-sizes="[10, 20]" layout="total, sizes, prev, pager, next" background @current-change="handlePageChange" @size-change="handleSizeChange" />
    </div>

    <el-drawer v-model="createVisible" :title="editingModel ? t('model.editModel') : t('model.accessNewModel')" size="560px">
      <el-form :model="form" label-position="top">
        <el-form-item :label="t('model.modelName')"><el-input v-model="form.name" /></el-form-item>
        <el-form-item :label="t('model.provider')">
          <el-select v-model="form.provider" style="width: 100%">
            <el-option v-for="(v, k) in MODEL_PROVIDER_MAP" :key="k" :label="v.label" :value="k" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('model.group')"><el-input v-model="form.groupName" /></el-form-item>
        <el-form-item :label="t('model.apiKey')"><el-input v-model="form.apiKey" type="password" show-password /></el-form-item>
        <el-form-item :label="t('model.apiUrl')"><el-input v-model="form.apiUrl" /></el-form-item>
        <el-form-item :label="t('model.temperature')"><el-slider v-model="form.temperature" :min="0" :max="2" :step="0.1" show-input /></el-form-item>
        <el-form-item :label="t('model.maxGenLength')"><el-input-number v-model="form.maxTokens" :min="256" :max="32768" /></el-form-item>
        <el-form-item :label="t('plugin.timeout')"><el-input-number v-model="form.timeout" :min="5" :max="120" /> s</el-form-item>
        <el-form-item :label="t('model.qpsLimit')"><el-input-number v-model="form.qpsLimit" :min="1" :max="1000" /></el-form-item>
        <el-form-item :label="t('model.dailyCallLimit')"><el-input-number v-model="form.dailyLimit" :min="100" :max="10000000" :step="1000" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleSave">{{ t('common.save') }}</el-button>
      </template>
    </el-drawer>

    <!-- 调用日志 -->
    <el-dialog v-model="callLogVisible" :title="`${t('model.callLogs')} - ${callLogModelName}`" width="860px">
      <el-table :data="callLogs" border v-loading="callLogLoading" max-height="480">
        <el-table-column :label="t('model.callLogTime')" prop="createTime" width="180" />
        <el-table-column :label="t('model.callLogStatus')" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('plugin.latency')" width="110" align="right">
          <template #default="{ row }">{{ row.latency }}ms</template>
        </el-table-column>
        <el-table-column :label="t('plugin.errorMsg')" prop="errorMsg" show-overflow-tooltip min-width="200">
          <template #default="{ row }">
            <span v-if="row.errorMsg" class="model-list__error">{{ row.errorMsg }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import { useTable } from '@/composables/useTable'
import { getModelList, getModelGroups, createModel, updateModel, toggleModelStatus, getModelCallLogs } from '@/api/model'
import type { ModelCallLog } from '@/api/model'
import { MODEL_PROVIDER_MAP, type ModelItem, type ModelProvider } from '@/domain/model'
import { formatNumber, formatPercent, formatLatency } from '@/utils/format'

const { t } = useI18n()

const createVisible = ref(false)
const editingModel = ref<ModelItem | null>(null)
const groups = ref<any[]>([])

// 调用日志
const callLogVisible = ref(false)
const callLogModelName = ref('')
const callLogs = ref<ModelCallLog[]>([])
const callLogLoading = ref(false)

const openCallLogs = async (row: ModelItem) => {
  callLogModelName.value = row.name
  callLogVisible.value = true
  callLogLoading.value = true
  try {
    const res = await getModelCallLogs({ page: 1, pageSize: 50, modelId: row.id })
    callLogs.value = res.list
  } finally {
    callLogLoading.value = false
  }
}

const statusType = (s: string): any => ({ success: 'success', fail: 'danger', limited: 'warning' }[s] || 'info')
const statusLabel = (s: string): string => {
  if (s === 'success') return t('model.callLogStatusSuccess')
  if (s === 'fail') return t('model.callLogStatusFail')
  if (s === 'limited') return t('model.callLogStatusLimited')
  return s
}

const form = reactive({
  name: '', modelId: '', provider: 'openai' as ModelProvider, groupName: '', apiKey: '', apiUrl: '',
  temperature: 0.7, maxTokens: 4096, timeout: 30, qpsLimit: 50, dailyLimit: 100000,
})

const { loading, list, total, query, load, handleSearch, handlePageChange, handleSizeChange } = useTable<ModelItem, any>({
  query: { page: 1, pageSize: 10, keyword: '', group: '' },
  fetchData: (q) => getModelList(q),
})

const loadGroups = async () => { groups.value = await getModelGroups() }
loadGroups()

const openCreate = () => {
  editingModel.value = null
  Object.assign(form, {
    name: '', modelId: '', provider: 'openai' as ModelProvider, groupName: '', apiKey: '', apiUrl: '',
    temperature: 0.7, maxTokens: 4096, timeout: 30, qpsLimit: 50, dailyLimit: 100000,
  })
  createVisible.value = true
}

const handleEdit = (row: ModelItem) => {
  editingModel.value = row
  Object.assign(form, row)
  createVisible.value = true
}

const handleToggle = async (row: ModelItem) => {
  await toggleModelStatus(row.id)
  row.status = row.status === 'enabled' ? 'disabled' : 'enabled'
  ElMessage.success(row.status === 'enabled' ? t('model.enableSuccess') : t('model.disableSuccess'))
}

const handleSave = async () => {
  if (!form.name) { ElMessage.warning(t('model.nameRequired')); return }
  const groupId = groups.value.find((g) => g.name === form.groupName)?.id
  const payload = {
    name: form.name,
    modelId: form.modelId,
    provider: form.provider,
    groupId,
    apiKey: form.apiKey,
    apiUrl: form.apiUrl,
    temperature: form.temperature,
    maxTokens: form.maxTokens,
    timeoutSec: form.timeout,
    qpsLimit: form.qpsLimit,
    dailyLimit: form.dailyLimit,
  }
  if (editingModel.value) {
    await updateModel({ id: editingModel.value.id, ...payload })
  } else {
    await createModel(payload)
  }
  ElMessage.success(t('common.saveSuccess'))
  createVisible.value = false
  load()
}
</script>

<style scoped>
.model-list-page { display: flex; flex-direction: column; gap: 16px; }
.model-list-page__filter { display: flex; gap: 12px; background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 12px 16px; }
.model-list-page__table { background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 8px; }
.model-list-page__name { display: flex; align-items: center; gap: 10px; }
.model-list-page__provider { width: 36px; height: 36px; border-radius: 8px; color: #fff; display: flex; align-items: center; justify-content: center; font-weight: 600; font-size: 13px; }
.model-list-page__title { font-size: 14px; font-weight: 500; color: var(--color-text-primary); }
.model-list-page__sub { font-size: 12px; color: var(--color-text-secondary); }
.is-good { color: var(--color-success); font-weight: 600; }
.is-warn { color: var(--color-warning); font-weight: 600; }
.model-list__error { color: var(--color-danger); font-size: 12px; }
.model-list-page__pager { display: flex; justify-content: flex-end; }
</style>
