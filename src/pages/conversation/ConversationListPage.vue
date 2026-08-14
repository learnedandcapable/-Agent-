<template>
  <div class="conversation-list-page">
    <PageContainer :title="t('conversation.title')" />

    <div class="conversation-list-page__filter">
      <el-input v-model="query.keyword" :placeholder="t('conversation.searchPlaceholder')" clearable :prefix-icon="Search" style="width: 220px" @keyup.enter="handleSearch" @clear="handleSearch" />
      <el-select v-model="query.agentId" :placeholder="t('conversation.agentName')" clearable style="width: 180px" @change="handleSearch">
        <el-option :label="t('common.all')" value="all" />
        <el-option v-for="agent in agentOptions" :key="agent.value" :label="agent.label" :value="agent.value" />
      </el-select>
      <el-select v-model="query.status" :placeholder="t('conversation.status')" clearable style="width: 120px" @change="handleSearch">
        <el-option :label="t('common.all')" value="all" />
        <el-option :label="t('conversation.statusActive')" value="active" />
        <el-option :label="t('conversation.statusClosed')" value="archived" />
      </el-select>
      <el-date-picker v-model="dateRange" type="daterange" range-separator="~" start-placeholder="start" end-placeholder="end" value-format="YYYY-MM-DD" style="width: 260px" @change="handleDateRangeChange" />
      <el-button :icon="Refresh" @click="handleReset">{{ t('common.reset') }}</el-button>
    </div>

    <div class="conversation-list-page__table">
      <div class="conversation-list-page__toolbar">
        <el-button :icon="Download" size="small" @click="handleExport('excel')">{{ t('common.export') }} Excel</el-button>
        <el-button :icon="Download" size="small" @click="handleExport('json')">{{ t('common.export') }} JSON</el-button>
        <el-button :icon="Delete" type="danger" plain size="small" :disabled="selectedIds.length === 0" @click="handleBatchDelete">{{ t('conversation.batchDelete') }}</el-button>
      </div>
      <el-table v-loading="loading" :data="list" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="45" />
        <el-table-column :label="t('conversation.agentName')" min-width="240">
          <template #default="{ row }">
            <div class="conv-cell">
              <el-avatar :size="32">{{ row.agentName.charAt(0) }}</el-avatar>
              <div>
                <div class="conv-cell__agent">{{ row.agentName }}</div>
                <div class="conv-cell__user">{{ t('conversation.userName') }}: {{ row.userName }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column :label="t('conversation.messageCount')" prop="messageCount" width="90" align="right" />
        <el-table-column :label="t('conversation.satisfaction')" width="140">
          <template #default="{ row }">
            <el-rate v-model="row.satisfaction" disabled size="small" />
          </template>
        </el-table-column>
        <el-table-column :label="t('conversation.mark')" width="130">
          <template #default="{ row }">
            <el-tag v-if="row.marked" :type="markTypeTag(row.markType)" size="small" effect="plain">{{ markTypeLabel(row.markType) }}</el-tag>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column :label="t('conversation.status')" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'" size="small">{{ row.status === 'active' ? t('conversation.statusActive') : t('conversation.statusClosed') }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('common.createTime')" prop="lastTime" width="170" />
        <el-table-column :label="t('conversation.actions')" width="230" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="$router.push(`/conversation/detail/${row.id}`)">{{ t('conversation.detail') }}</el-button>
            <el-button text type="warning" size="small" @click="handleMark(row as ConversationItem)">{{ t('conversation.mark') }}</el-button>
            <el-button text type="info" size="small" @click="handleArchive(row as ConversationItem)">{{ row.status === 'active' ? t('conversation.statusClosed') : t('conversation.statusActive') }}</el-button>
            <el-button text type="danger" size="small" @click="handleDelete(row as ConversationItem)">{{ t('conversation.delete') }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="conversation-list-page__pager">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" :total="total" :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper" background @current-change="handlePageChange" @size-change="handleSizeChange" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Delete, Download } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import { useTable } from '@/composables/useTable'
import { getConversationList, archiveConversation, markConversation, deleteConversation, batchDeleteConversations } from '@/api/conversation'
import { exportData, type ExportFormat } from '@/api/openapi'
import { getAgentList } from '@/api/agent'
import type { ConversationItem, MarkType } from '@/domain/conversation'

const { t } = useI18n()
const dateRange = ref<[string, string] | null>(null)

const { loading, list, total, query, load, handleSearch, handleReset, handlePageChange, handleSizeChange } = useTable<ConversationItem, any>({
  query: { page: 1, pageSize: 10, keyword: '', agentId: 'all', status: 'all', startDate: '', endDate: '' },
  fetchData: (q) => getConversationList(q),
})

const agentOptions = ref<{ label: string; value: string }[]>([])
const selectedIds = ref<string[]>([])

onMounted(async () => {
  try {
    const res = await getAgentList({ page: 1, pageSize: 100 })
    agentOptions.value = (res.list || []).map((a) => ({ label: a.name, value: String(a.id) }))
  } catch {
    // 加载 Agent 列表失败时忽略，保留默认筛选
  }
})

const handleDateRangeChange = (val: [string, string] | null) => {
  query.startDate = val?.[0] || ''
  query.endDate = val?.[1] || ''
  handleSearch()
}

const handleSelectionChange = (rows: ConversationItem[]) => {
  selectedIds.value = rows.map((r) => r.id)
}

const markTypeTag = (type?: string): 'warning' | 'danger' | 'info' => {
  if (type === 'invalid') return 'warning'
  if (type === 'wrong') return 'danger'
  return 'info'
}

const markTypeLabel = (type?: string): string => {
  if (type === 'invalid') return t('conversation.markTypeInvalid')
  if (type === 'wrong') return t('conversation.markTypeWrong')
  return t('conversation.markTypeOther')
}

const handleMark = async (row: ConversationItem) => {
  let markType: MarkType = 'other'
  let markReason = ''
  try {
    const { value: typeVal } = await ElMessageBox.prompt(t('conversation.markType'), row.agentName, {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      inputType: 'select',
      inputValue: 'invalid',
      inputValidator: (v) => !!v || t('conversation.markTypePlaceholder'),
      inputOptions: [
        { value: 'invalid', label: t('conversation.markTypeInvalid') },
        { value: 'wrong', label: t('conversation.markTypeWrong') },
        { value: 'other', label: t('conversation.markTypeOther') },
      ] as any,
    } as any)
    markType = typeVal as MarkType
  } catch {
    return
  }
  try {
    const { value } = await ElMessageBox.prompt(t('conversation.markReason'), row.agentName, {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      inputType: 'textarea',
      inputPlaceholder: t('conversation.markReasonPlaceholder'),
      inputValidator: (v) => !!v?.trim() || t('conversation.markReason'),
    })
    markReason = value.trim()
  } catch {
    return
  }
  await markConversation({ id: row.id, markType, markReason })
  row.marked = true
  row.markType = markType
  row.markReason = markReason
  ElMessage.success(t('common.operationSuccess'))
  load()
}

const handleArchive = async (row: ConversationItem) => {
  if (row.status === 'active') {
    await archiveConversation(row.id)
    row.status = 'archived'
    ElMessage.success(t('common.operationSuccess'))
    load()
  } else {
    ElMessage.warning(t('common.warning'))
  }
}

const handleDelete = async (row: ConversationItem) => {
  try {
    await ElMessageBox.confirm(t('conversation.deleteConfirm'), t('common.warning'), {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      type: 'warning',
    })
  } catch {
    return
  }
  await deleteConversation(row.id)
  ElMessage.success(t('common.operationSuccess'))
  load()
}

const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning(t('conversation.deleteBatchTip'))
    return
  }
  try {
    await ElMessageBox.confirm(t('conversation.deleteConfirm'), t('common.warning'), {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      type: 'warning',
    })
  } catch {
    return
  }
  await batchDeleteConversations(selectedIds.value)
  ElMessage.success(t('common.operationSuccess'))
  load()
}

const handleExport = async (format: ExportFormat) => {
  try {
    await exportData('conversation', format)
    ElMessage.success(t('common.operationSuccess'))
  } catch {
    // 导出失败提示已由拦截器统一处理
  }
}
</script>

<style scoped>
.conversation-list-page { display: flex; flex-direction: column; gap: 16px; }
.conversation-list-page__filter { display: flex; gap: 12px; flex-wrap: wrap; background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 12px 16px; }
.conversation-list-page__table { background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 8px; }
.conversation-list-page__toolbar { display: flex; justify-content: flex-end; margin-bottom: 8px; }
.conv-cell { display: flex; align-items: center; gap: 10px; }
.conv-cell__agent { font-size: 14px; font-weight: 500; color: var(--color-text-primary); }
.conv-cell__user { font-size: 12px; color: var(--color-text-secondary); }
.text-muted { color: var(--color-text-placeholder); font-size: 12px; }
.conversation-list-page__pager { display: flex; justify-content: flex-end; }
</style>
