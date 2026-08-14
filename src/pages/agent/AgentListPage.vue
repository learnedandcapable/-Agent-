<template>
  <div class="agent-list-page">
    <PageContainer :title="t('agent.title')">
      <template #header>
        <el-button type="primary" :icon="Plus" @click="$router.push('/agent/create')">{{ t('agent.newAgent') }}</el-button>
      </template>
    </PageContainer>

    <!-- 筛选栏 -->
    <div class="agent-list-page__filter">
      <el-input
        v-model="query.keyword"
        :placeholder="t('agent.searchPlaceholder')"
        clearable
        style="width: 240px"
        :prefix-icon="Search"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />
      <el-select v-model="query.status" :placeholder="t('common.status')" clearable style="width: 140px" @change="handleSearch">
        <el-option :label="t('common.all')" value="all" />
        <el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
      </el-select>
      <el-button :icon="Refresh" @click="() => handleReset()">{{ t('common.reset') }}</el-button>
      <div class="agent-list-page__view">
        <el-tooltip :content="t('agent.cardView')">
          <el-button text :type="viewMode === 'card' ? 'primary' : ''" @click="viewMode = 'card'">
            <LucideIcon icon-name="LayoutGrid" :size="18" />
          </el-button>
        </el-tooltip>
        <el-tooltip :content="t('agent.tableView')">
          <el-button text :type="viewMode === 'table' ? 'primary' : ''" @click="viewMode = 'table'">
            <LucideIcon icon-name="List" :size="18" />
          </el-button>
        </el-tooltip>
      </div>
    </div>

    <!-- 卡片视图 -->
    <div v-if="viewMode === 'card'" v-loading="loading" class="agent-list-page__cards">
      <div v-for="agent in list" :key="agent.id" class="agent-card">
        <div class="agent-card__head">
          <el-avatar :size="48" :src="agent.avatar" class="agent-card__avatar">
            {{ (agent.name || '?').charAt(0) }}
          </el-avatar>
          <div class="agent-card__info">
            <div class="agent-card__name">{{ agent.name }}</div>
            <el-tag :type="statusLabelMap[agent.status].type" size="small" effect="light">
              {{ statusLabelMap[agent.status].label }}
            </el-tag>
          </div>
          <el-dropdown trigger="click" @command="(c: string) => handleCommand(c, agent)">
            <el-button text circle><LucideIcon icon-name="MoreHorizontal" :size="18" /></el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="config">{{ t('agent.config') }}</el-dropdown-item>
                <el-dropdown-item command="workflow">{{ t('agent.workflow') }}</el-dropdown-item>
                <el-dropdown-item command="debug">{{ t('agent.debug') }}</el-dropdown-item>
                <el-dropdown-item command="version">{{ t('agent.version') }}</el-dropdown-item>
                <el-dropdown-item divided command="test">{{ t('common.test') }}</el-dropdown-item>
                <el-dropdown-item command="offline">{{ t('agent.offline') }}</el-dropdown-item>
                <el-dropdown-item command="delete">{{ t('agent.delete') }}</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        <div class="agent-card__desc">{{ agent.desc }}</div>
        <div class="agent-card__tags">
          <el-tag v-for="tag in agent.tags" :key="tag" size="small" type="info" effect="plain">{{ tag }}</el-tag>
        </div>
        <div class="agent-card__stats">
          <div class="agent-card__stat">
            <span class="agent-card__stat-label">{{ t('agent.callCount') }}</span>
            <span class="agent-card__stat-value">{{ formatNumber(agent.callCount) }}</span>
          </div>
          <div class="agent-card__stat">
            <span class="agent-card__stat-label">{{ t('agent.successRate') }}</span>
            <span class="agent-card__stat-value" :class="agent.successRate >= 0.95 ? 'is-good' : 'is-warn'">
              {{ formatPercent(agent.successRate) }}
            </span>
          </div>
          <div class="agent-card__stat">
            <span class="agent-card__stat-label">{{ t('agent.avgLatency') }}</span>
            <span class="agent-card__stat-value">{{ formatLatency(agent.avgLatency) }}</span>
          </div>
        </div>
        <div class="agent-card__footer">
          <span class="agent-card__time">{{ t('agent.updated') }} {{ formatFromNow(agent.updateTime) }}</span>
          <el-button type="primary" text size="small" @click="$router.push(`/agent/config/${agent.id}`)">
            {{ t('agent.enterConfig') }} <LucideIcon icon-name="ArrowRight" :size="14" />
          </el-button>
        </div>
      </div>
      <EmptyState v-if="!loading && !list.length" :text="t('agent.empty')" />
    </div>

    <!-- 列表视图 -->
    <div v-else class="agent-list-page__table">
      <el-table v-loading="loading" :data="list" stripe>
        <el-table-column label="Agent" min-width="220">
          <template #default="{ row }">
            <div class="agent-list-page__table-name">
              <el-avatar :size="32" :src="row.avatar">{{ (row.name || '?').charAt(0) }}</el-avatar>
              <div>
                <div class="agent-list-page__table-title">{{ row.name }}</div>
                <div class="agent-list-page__table-desc">{{ row.scene }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column :label="t('common.status')" width="100">
          <template #default="{ row }">
            <el-tag :type="statusLabelMap[row.status].type" size="small">{{ statusLabelMap[row.status].label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('agent.tagCategory')" min-width="160">
          <template #default="{ row }">
            <el-tag v-for="tag in row.tags" :key="tag" size="small" type="info" effect="plain" style="margin-right: 4px">{{ tag }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('agent.callCount')" width="120" align="right">
          <template #default="{ row }">{{ formatNumber(row.callCount) }}</template>
        </el-table-column>
        <el-table-column :label="t('agent.successRate')" width="100" align="right">
          <template #default="{ row }">{{ formatPercent(row.successRate) }}</template>
        </el-table-column>
        <el-table-column :label="t('common.updateTime')" width="160">
          <template #default="{ row }">{{ formatDateTime(row.updateTime) }}</template>
        </el-table-column>
        <el-table-column :label="t('common.actions')" width="240" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" size="small" @click="$router.push(`/agent/config/${row.id}`)">{{ t('agent.config') }}</el-button>
            <el-button text type="primary" size="small" @click="$router.push(`/agent/workflow/${row.id}`)">{{ t('agent.workflow') }}</el-button>
            <el-button text type="primary" size="small" @click="$router.push(`/agent/debug/${row.id}`)">{{ t('agent.debug') }}</el-button>
            <el-dropdown trigger="click" @command="(c: string) => handleCommand(c, row as AgentItem)">
              <el-button text type="primary" size="small">{{ t('common.more') }}<el-icon class="el-icon--right"><ArrowDown /></el-icon></el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="version">{{ t('agent.version') }}</el-dropdown-item>
                  <el-dropdown-item divided command="test">{{ t('common.test') }}</el-dropdown-item>
                  <el-dropdown-item command="offline">{{ t('agent.offline') }}</el-dropdown-item>
                  <el-dropdown-item command="delete">{{ t('agent.delete') }}</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分页 -->
    <div class="agent-list-page__pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[12, 24, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        background
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Refresh, ArrowDown } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import EmptyState from '@/components/base/EmptyState.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { useTable } from '@/composables/useTable'
import { getAgentList, offlineAgent, deleteAgent, testAgent } from '@/api/agent'
import { type AgentItem, type AgentQuery, type AgentStatus } from '@/domain/agent'
import { formatNumber, formatPercent, formatLatency, formatDateTime, formatFromNow } from '@/utils/format'

const router = useRouter()
const { t } = useI18n()
const viewMode = ref<'card' | 'table'>('card')

const statusLabelMap = computed<Record<AgentStatus, { label: string; type: 'info' | 'warning' | 'success' | 'danger' }>>(() => ({
  draft: { label: t('agent.statusDraft'), type: 'info' },
  testing: { label: t('agent.statusTesting'), type: 'warning' },
  published: { label: t('agent.statusPublished'), type: 'success' },
  offline: { label: t('agent.statusOffline'), type: 'danger' },
}))

const statusOptions = computed(() => [
  { label: t('agent.statusDraft'), value: 'draft' },
  { label: t('agent.statusTesting'), value: 'testing' },
  { label: t('agent.statusPublished'), value: 'published' },
  { label: t('agent.statusOffline'), value: 'offline' },
])

const { loading, list, total, query, load, handleSearch, handleReset, handlePageChange, handleSizeChange } = useTable<
  AgentItem,
  AgentQuery
>({
  query: { page: 1, pageSize: 12, keyword: '', status: 'all' as any },
  fetchData: (q) => getAgentList(q as AgentQuery),
})

const handleCommand = async (command: string, agent: AgentItem) => {
  const map: Record<string, string> = {
    config: `/agent/config/${agent.id}`,
    workflow: `/agent/workflow/${agent.id}`,
    debug: `/agent/debug/${agent.id}`,
    version: `/agent/version/${agent.id}`,
  }
  if (map[command]) {
    router.push(map[command])
    return
  }
  if (command === 'offline' || command === 'delete' || command === 'test') {
    try {
      if (command === 'offline') {
        await ElMessageBox.confirm(t('agent.confirmOfflineAgent', { name: agent.name }), t('common.tip'), { type: 'warning' })
      } else if (command === 'delete') {
        await ElMessageBox.confirm(t('agent.confirmDeleteAgent', { name: agent.name }), t('common.tip'), { type: 'warning' })
      } else {
        await ElMessageBox.confirm(t('agent.confirmTestAgent', { name: agent.name }), t('common.tip'), { type: 'warning' })
      }
    } catch {
      return
    }
    if (command === 'offline') {
      await offlineAgent(agent.id)
      ElMessage.success(t('agent.offlineSuccess'))
    } else if (command === 'delete') {
      await deleteAgent(agent.id)
      ElMessage.success(t('agent.deleteSuccess'))
    } else {
      await testAgent(agent.id)
      ElMessage.success(t('agent.testSuccess'))
      // 进入测试后跳转调试页
      router.push(`/agent/debug/${agent.id}`)
    }
    load()
  }
}
</script>

<style scoped>
.agent-list-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.agent-list-page__filter {
  display: flex;
  align-items: center;
  gap: 12px;
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 12px 16px;
}

.agent-list-page__view {
  margin-left: auto;
  display: flex;
  gap: 4px;
}

.agent-list-page__cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
  min-height: 200px;
}

.agent-card {
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 18px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  transition: all 0.2s ease;
}

.agent-card:hover {
  box-shadow: var(--shadow-card-hover);
  transform: translateY(-2px);
  border-color: var(--color-primary);
}

.agent-card__head {
  display: flex;
  align-items: center;
  gap: 12px;
}

.agent-card__avatar {
  background: linear-gradient(135deg, #2563eb, #06b6d4);
  color: #fff;
  font-weight: 600;
  flex-shrink: 0;
}

.agent-card__info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.agent-card__name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.agent-card__desc {
  font-size: 12px;
  color: var(--color-text-secondary);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 36px;
}

.agent-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.agent-card__stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  padding: 12px 0;
  border-top: 1px solid var(--color-border);
  border-bottom: 1px solid var(--color-border);
}

.agent-card__stat {
  display: flex;
  flex-direction: column;
  gap: 2px;
  text-align: center;
}

.agent-card__stat-label {
  font-size: 11px;
  color: var(--color-text-secondary);
}

.agent-card__stat-value {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.agent-card__stat-value.is-good {
  color: var(--color-success);
}

.agent-card__stat-value.is-warn {
  color: var(--color-warning);
}

.agent-card__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.agent-card__time {
  font-size: 12px;
  color: var(--color-text-placeholder);
}

.agent-list-page__table {
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 8px;
}

.agent-list-page__table-name {
  display: flex;
  align-items: center;
  gap: 10px;
}

.agent-list-page__table-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.agent-list-page__table-desc {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.agent-list-page__pager {
  display: flex;
  justify-content: flex-end;
}
</style>
