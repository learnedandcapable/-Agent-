<template>
  <div class="system-log-page">
    <PageContainer :title="t('system.logTitle')" />

    <div class="system-log-page__filter">
      <el-input
        v-model="query.keyword"
        :placeholder="t('system.logSearchPlaceholder')"
        clearable
        :prefix-icon="Search"
        style="width: 220px"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />
      <el-select v-model="query.module" :placeholder="t('system.module')" clearable style="width: 160px" @change="handleSearch">
        <el-option :label="t('common.all')" value="" />
        <el-option v-for="m in moduleOptions" :key="m" :label="m" :value="m" />
      </el-select>
      <el-select v-model="query.status" :placeholder="t('system.logStatus')" clearable style="width: 120px" @change="handleSearch">
        <el-option :label="t('common.all')" value="" />
        <el-option :label="t('system.statusSuccess')" value="success" />
        <el-option :label="t('system.statusFail')" value="fail" />
      </el-select>
      <el-date-picker
        v-model="query.range"
        type="daterange"
        range-separator="~"
        start-placeholder="start"
        end-placeholder="end"
        value-format="YYYY-MM-DD"
        style="width: 280px"
        @change="handleSearch"
      />
      <el-button @click="handleReset">{{ t('common.reset') }}</el-button>
      <div class="system-log-page__export">
        <el-button :icon="Download" @click="exportLog">{{ t('common.export') }}</el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="filteredList" stripe border>
      <el-table-column prop="createTime" :label="t('system.createTime')" width="170" />
      <el-table-column :label="t('system.operator')" width="140">
        <template #default="{ row }">
          <div class="log-user">
            <el-avatar :size="28">{{ row.userName.charAt(0) }}</el-avatar>
            <span>{{ row.userName }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="module" :label="t('system.module')" width="120" />
      <el-table-column prop="action" :label="t('system.action')" width="100">
        <template #default="{ row }">
          <el-tag size="small" effect="plain">{{ row.action }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="target" :label="t('system.target')" min-width="220" show-overflow-tooltip />
      <el-table-column prop="ip" :label="t('system.ip')" width="140" />
      <el-table-column :label="t('system.logStatus')" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'success' ? 'success' : 'danger'" size="small" effect="light">
            {{ row.status === 'success' ? t('system.statusSuccess') : t('system.statusFail') }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column :label="t('system.detail')" width="100">
        <template #default="{ row }">
          <el-button v-if="row.detail" link type="primary" size="small" @click="showDetail(row as OperationLog)">{{ t('common.view') }}</el-button>
          <span v-else class="log-empty">-</span>
        </template>
      </el-table-column>
    </el-table>

    <div class="system-log-page__pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>

    <el-dialog v-model="detailVisible" :title="t('system.detail')" width="560px">
      <div v-if="currentLog" class="log-detail">
        <div class="log-detail__row"><span class="log-detail__label">{{ t('system.createTime') }}</span><span>{{ currentLog.createTime }}</span></div>
        <div class="log-detail__row"><span class="log-detail__label">{{ t('system.operator') }}</span><span>{{ currentLog.userName }}</span></div>
        <div class="log-detail__row"><span class="log-detail__label">{{ t('system.module') }}</span><span>{{ currentLog.module }}</span></div>
        <div class="log-detail__row"><span class="log-detail__label">{{ t('system.action') }}</span><span>{{ currentLog.action }}</span></div>
        <div class="log-detail__row"><span class="log-detail__label">{{ t('system.target') }}</span><span>{{ currentLog.target }}</span></div>
        <div class="log-detail__row"><span class="log-detail__label">{{ t('system.ip') }}</span><span>{{ currentLog.ip }}</span></div>
        <div class="log-detail__row"><span class="log-detail__label">{{ t('system.logStatus') }}</span>
          <el-tag :type="currentLog.status === 'success' ? 'success' : 'danger'" size="small">{{ currentLog.status === 'success' ? t('system.statusSuccess') : t('system.statusFail') }}</el-tag>
        </div>
        <div class="log-detail__row log-detail__row--block">
          <span class="log-detail__label">{{ t('system.detail') }}</span>
          <pre class="log-detail__pre">{{ currentLog.detail || '-' }}</pre>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Download, Search } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import { useTable } from '@/composables/useTable'
import { getOperationLogList } from '@/api/user'
import type { OperationLog } from '@/domain/user'

const { t } = useI18n()

const moduleOptions = computed(() => [
  t('menu.agent'),
  t('menu.agentWorkflow'),
  t('menu.knowledge'),
  t('menu.plugin'),
  t('menu.model'),
  t('menu.conversation'),
  t('menu.systemConfig'),
  t('menu.systemUser'),
])

const { loading, list, total, query, handleSearch, handleReset, handlePageChange, handleSizeChange } = useTable<
  OperationLog,
  any
>({
  query: { page: 1, pageSize: 20, keyword: '', module: '', status: '', range: [] as string[] },
  fetchData: (q) => getOperationLogList(q),
})

const filteredList = computed(() => {
  return list.value.filter((log) => {
    if (query.keyword) {
      const kw = query.keyword.toLowerCase()
      if (!log.userName.toLowerCase().includes(kw) && !log.target.toLowerCase().includes(kw)) return false
    }
    if (query.module && log.module !== query.module) return false
    if (query.status && log.status !== query.status) return false
    if (query.range && query.range.length === 2) {
      const t = log.createTime.slice(0, 10)
      if (t < query.range[0] || t > query.range[1]) return false
    }
    return true
  })
})

const detailVisible = ref(false)
const currentLog = ref<OperationLog>()

const showDetail = (row: OperationLog) => {
  currentLog.value = row
  detailVisible.value = true
}

const exportLog = () => {
  ElMessage.success(`${t('common.export')} ${filteredList.value.length}`)
}
</script>

<style scoped>
.system-log-page { display: flex; flex-direction: column; gap: 16px; }
.system-log-page__filter { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 12px 16px; }
.system-log-page__export { margin-left: auto; }
.system-log-page__pager { display: flex; justify-content: flex-end; }
.log-user { display: flex; align-items: center; gap: 8px; }
.log-empty { color: var(--color-text-placeholder); }
.log-detail { display: flex; flex-direction: column; gap: 12px; }
.log-detail__row { display: flex; align-items: center; gap: 16px; }
.log-detail__row--block { flex-direction: column; align-items: flex-start; gap: 8px; }
.log-detail__label { width: 60px; color: var(--color-text-secondary); font-size: 13px; }
.log-detail__pre { margin: 0; padding: 12px; background-color: var(--color-bg-page); border-radius: 6px; font-family: 'Menlo', 'Consolas', monospace; font-size: 12px; width: 100%; box-sizing: border-box; white-space: pre-wrap; word-break: break-all; }
</style>
