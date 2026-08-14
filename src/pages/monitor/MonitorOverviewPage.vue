<template>
  <div class="monitor-page">
    <PageContainer :title="t('monitor.title')">
      <template #header>
        <el-radio-group v-model="range" size="small">
          <el-radio-button value="7">{{ t('dashboard.last7Days') }}</el-radio-button>
          <el-radio-button value="30">{{ t('dashboard.last30Days') }}</el-radio-button>
        </el-radio-group>
        <el-dropdown trigger="click" @command="handleExport">
          <el-button :icon="Download">
            {{ t('common.export') }}<el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="overview">{{ t('monitor.exportOverview') }}</el-dropdown-item>
              <el-dropdown-item command="agent">{{ t('monitor.exportAgent') }}</el-dropdown-item>
              <el-dropdown-item command="model">{{ t('monitor.exportModel') }}</el-dropdown-item>
              <el-dropdown-item command="tool">{{ t('monitor.exportTool') }}</el-dropdown-item>
              <el-dropdown-item command="alert">{{ t('monitor.exportAlert') }}</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </template>
    </PageContainer>

    <!-- 平台总览 -->
    <div class="monitor-page__stats">
      <StatCard icon="Eye" :label="t('monitor.totalSessions')" :value="overview.totalVisits" color="#2563eb" :trend="0.08" />
      <StatCard icon="MessagesSquare" :label="t('monitor.totalSessions')" :value="overview.totalSessions" color="#06b6d4" :trend="0.12" />
      <StatCard icon="CheckCircle" :label="t('monitor.validSessions')" :value="overview.validSessions" color="#10b981" :trend="0.05" />
      <StatCard icon="Wrench" :label="t('monitor.toolCalls')" :value="overview.toolCalls" color="#f59e0b" :trend="0.06" />
      <StatCard icon="BookOpen" :label="t('knowledge.title')" :value="overview.knowledgeCalls" color="#8b5cf6" :trend="0.04" />
    </div>

    <!-- Agent 维度 -->
    <div class="monitor-page__section">
      <div class="monitor-page__section-title">{{ t('monitor.agentMetrics') }}</div>
      <div class="monitor-page__chart-row">
        <div class="monitor-page__chart-card monitor-page__chart-card--wide">
          <div class="monitor-page__chart-header"><span>{{ t('monitor.callsTrend') }}</span></div>
          <BaseChart :option="agentTrendOption" :height="280" />
        </div>
        <div class="monitor-page__chart-card">
          <div class="monitor-page__chart-header"><span>{{ t('monitor.topAgents') }}</span></div>
          <BaseChart :option="agentPieOption" :height="280" />
        </div>
      </div>
      <div class="monitor-page__table">
        <el-table :data="agentMetrics" stripe size="small">
          <el-table-column :label="t('monitor.topAgents')" type="index" width="60" />
          <el-table-column :label="t('conversation.agentName')" prop="name" min-width="160" />
          <el-table-column :label="t('dashboard.visitsTrend')" prop="visits" width="110" align="right">
            <template #default="{ row }">{{ formatNumber(row.visits) }}</template>
          </el-table-column>
          <el-table-column :label="t('agent.successRate')" width="100" align="right">
            <template #default="{ row }">{{ formatPercent(row.usageRate) }}</template>
          </el-table-column>
          <el-table-column :label="t('agent.successRate')" width="100" align="right">
            <template #default="{ row }"><span :class="row.successRate >= 0.95 ? 'is-good' : 'is-warn'">{{ formatPercent(row.successRate) }}</span></template>
          </el-table-column>
          <el-table-column :label="t('conversation.satisfaction')" width="160">
            <template #default="{ row }"><el-rate v-model="row.satisfaction" disabled size="small" /></template>
          </el-table-column>
          <el-table-column :label="t('monitor.errorCount')" width="100" align="right">
            <template #default="{ row }"><span :class="row.errorRate > 0.05 ? 'is-warn' : 'is-good'">{{ formatPercent(row.errorRate) }}</span></template>
          </el-table-column>
          <el-table-column :label="t('agent.avgLatency')" width="110" align="right">
            <template #default="{ row }">{{ formatLatency(row.avgLatency) }}</template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 模型 + 工具维度 -->
    <div class="monitor-page__section">
      <div class="monitor-page__chart-row">
        <div class="monitor-page__chart-card">
          <div class="monitor-page__chart-header"><span>{{ t('menu.model') }}</span></div>
          <BaseChart :option="modelBarOption" :height="280" />
        </div>
        <div class="monitor-page__chart-card">
          <div class="monitor-page__chart-header"><span>{{ t('monitor.toolCalls') }}</span></div>
          <BaseChart :option="toolBarOption" :height="280" />
        </div>
      </div>
    </div>

    <!-- 异常告警 -->
    <div class="monitor-page__section">
      <div class="monitor-page__section-title">{{ t('monitor.errorTrend') }}</div>
      <div class="monitor-page__alerts">
        <div v-for="a in alerts" :key="a.id" class="alert-item" :class="`alert-item--${a.level}`">
          <div class="alert-item__icon">
            <LucideIcon :icon-name="alertIcon(a.level)" :size="18" />
          </div>
          <div class="alert-item__body">
            <div class="alert-item__title">{{ a.title }}</div>
            <div class="alert-item__content">{{ a.content }}</div>
            <div class="alert-item__meta">
              <span>{{ a.source }}</span>
              <span>{{ formatDateTime(a.createTime) }}</span>
            </div>
          </div>
          <div class="alert-item__right">
            <el-tag :type="alertTagType(a.status)" size="small">{{ alertStatusLabel(a.status) }}</el-tag>
            <div v-if="a.status === 'pending'" class="alert-item__actions">
              <el-button text type="primary" size="small" @click="handleResolve(a)">{{ t('monitor.resolve') }}</el-button>
              <el-button text type="info" size="small" @click="handleIgnore(a)">{{ t('monitor.ignore') }}</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { Download, ArrowDown } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import PageContainer from '@/components/base/PageContainer.vue'
import StatCard from '@/components/base/StatCard.vue'
import BaseChart from '@/components/base/BaseChart.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import {
  getPlatformOverview,
  getAgentMetrics,
  getModelMetrics,
  getToolMetrics,
  getAlertList,
  resolveAlert,
  ignoreAlert,
  exportMonitorData,
} from '@/api/monitor'
import { formatNumber, formatPercent, formatLatency, formatDateTime } from '@/utils/format'

const { t } = useI18n()
const range = ref('7')
const overview = ref<any>({ totalVisits: 0, totalSessions: 0, validSessions: 0, toolCalls: 0, knowledgeCalls: 0 })
const agentMetrics = ref<any[]>([])
const modelMetrics = ref<any[]>([])
const toolMetrics = ref<any[]>([])
const alerts = ref<any[]>([])

const load = async () => {
  const [o, am, mm, tm, al] = await Promise.all([getPlatformOverview(), getAgentMetrics(), getModelMetrics(), getToolMetrics(), getAlertList()])
  overview.value = o
  agentMetrics.value = am
  modelMetrics.value = mm
  toolMetrics.value = tm
  alerts.value = al
}
load()

const handleExport = (type: string) => {
  exportMonitorData(type)
    .then(() => ElMessage.success(t('common.export') + ' ' + t('common.success')))
    .catch(() => ElMessage.error(t('common.fail')))
}

const handleResolve = async (alert: any) => {
  await resolveAlert(alert.id)
  ElMessage.success(t('common.success'))
  load()
}

const handleIgnore = async (alert: any) => {
  await ignoreAlert(alert.id)
  ElMessage.success(t('common.success'))
  load()
}

const agentTrendOption = computed(() => {
  const top = agentMetrics.value.slice(0, 4)
  const days = top[0]?.trend?.map((d: any) => d.date) || []
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: top.map((a) => a.name), bottom: 0 },
    grid: { left: 40, right: 20, top: 20, bottom: 40 },
    xAxis: { type: 'category', data: days },
    yAxis: { type: 'value' },
    series: top.map((a, i) => ({
      name: a.name,
      type: 'line',
      smooth: true,
      data: a.trend.map((d: any) => d.value),
      itemStyle: { color: ['#2563eb', '#06b6d4', '#8b5cf6', '#f59e0b'][i] },
    })),
  }
})

const agentPieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, type: 'scroll' },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    data: agentMetrics.value.map((a) => ({ name: a.name, value: a.visits })),
    itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
    label: { show: false },
  }],
}))

const modelBarOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 40, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: modelMetrics.value.map((m) => m.name), axisLabel: { rotate: 20 } },
  yAxis: { type: 'value' },
  series: [{
    type: 'bar',
    data: modelMetrics.value.map((m) => m.callCount),
    barWidth: '40%',
    itemStyle: { borderRadius: [4, 4, 0, 0], color: '#2563eb' },
  }],
}))

const toolBarOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 40, right: 20, top: 20, bottom: 30 },
  xAxis: { type: 'category', data: toolMetrics.value.map((t) => t.name), axisLabel: { rotate: 20 } },
  yAxis: { type: 'value' },
  series: [{
    type: 'bar',
    data: toolMetrics.value.map((t) => t.callCount),
    barWidth: '40%',
    itemStyle: { borderRadius: [4, 4, 0, 0], color: '#06b6d4' },
  }],
}))

const alertIcon = (level: string) => ({ info: 'Info', warning: 'AlertTriangle', danger: 'AlertOctagon' }[level] || 'Info')
const alertStatusLabel = (s: string) => ({ pending: t('common.pending'), resolved: t('common.success'), ignored: t('common.close') }[s] || s)
const alertTagType = (s: string): any => ({ pending: 'danger', resolved: 'success', ignored: 'info' }[s] || 'info')
</script>

<style scoped>
.monitor-page { display: flex; flex-direction: column; gap: 16px; }
.monitor-page__stats { display: grid; grid-template-columns: repeat(5, 1fr); gap: 16px; }
.monitor-page__section { display: flex; flex-direction: column; gap: 12px; }
.monitor-page__section-title { font-size: 15px; font-weight: 600; color: var(--color-text-primary); }
.monitor-page__chart-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.monitor-page__chart-card { background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 16px; }
.monitor-page__chart-card--wide { grid-column: span 1; }
.monitor-page__chart-header { font-size: 14px; font-weight: 600; color: var(--color-text-primary); margin-bottom: 12px; }
.monitor-page__table { background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 8px; }
.is-good { color: var(--color-success); font-weight: 600; }
.is-warn { color: var(--color-warning); font-weight: 600; }
.monitor-page__alerts { display: flex; flex-direction: column; gap: 8px; }
.alert-item { display: flex; align-items: flex-start; gap: 12px; padding: 14px; background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-left-width: 4px; border-radius: var(--radius-md); }
.alert-item--info { border-left-color: var(--color-info); }
.alert-item--warning { border-left-color: var(--color-warning); }
.alert-item--danger { border-left-color: var(--color-danger); }
.alert-item__icon { width: 32px; height: 32px; border-radius: 6px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.alert-item--info .alert-item__icon { background-color: #dbeafe; color: #2563eb; }
.alert-item--warning .alert-item__icon { background-color: #fef3c7; color: #d97706; }
.alert-item--danger .alert-item__icon { background-color: #fee2e2; color: #dc2626; }
.alert-item__body { flex: 1; min-width: 0; }
.alert-item__title { font-size: 14px; font-weight: 600; color: var(--color-text-primary); margin-bottom: 4px; }
.alert-item__content { font-size: 12px; color: var(--color-text-secondary); line-height: 1.5; margin-bottom: 6px; }
.alert-item__meta { display: flex; gap: 16px; font-size: 11px; color: var(--color-text-placeholder); }
.alert-item__right { display: flex; flex-direction: column; align-items: flex-end; gap: 8px; flex-shrink: 0; }
.alert-item__actions { display: flex; gap: 4px; }
</style>
