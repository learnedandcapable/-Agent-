<template>
  <div class="dashboard-page">
    <!-- 欢迎条 -->
    <div class="dashboard-page__welcome">
      <div>
        <h2 class="dashboard-page__greeting">{{ greeting }}, {{ userStore.userInfo?.nickname || t('dashboard.admin') }}</h2>
        <p class="dashboard-page__date">{{ todayStr }} · {{ configStore.slogan || t('dashboard.defaultSlogan') }}</p>
      </div>
      <div class="dashboard-page__welcome-actions">
        <el-button type="primary" :icon="Plus" @click="$router.push('/agent/create')">{{ t('dashboard.newAgent') }}</el-button>
        <el-button :icon="Plus" @click="$router.push('/knowledge/list')">{{ t('dashboard.newKnowledge') }}</el-button>
      </div>
    </div>

    <!-- 指标卡片 -->
    <div class="dashboard-page__stats">
      <StatCard
        v-for="stat in stats"
        :key="stat.label"
        :icon="stat.icon"
        :label="stat.label"
        :value="stat.value"
        :color="stat.color"
        :trend="stat.trend"
        :unit="stat.unit"
      />
    </div>

    <!-- 趋势图 -->
    <div class="dashboard-page__charts">
      <div class="dashboard-page__chart-card">
        <div class="dashboard-page__chart-header">
          <span class="dashboard-page__chart-title">{{ t('dashboard.visitsTrend') }}</span>
          <el-radio-group v-model="trendDays" size="small">
            <el-radio-button :value="7">{{ t('dashboard.last7Days') }}</el-radio-button>
            <el-radio-button :value="30">{{ t('dashboard.last30Days') }}</el-radio-button>
          </el-radio-group>
        </div>
        <BaseChart :option="visitsOption" :height="280" />
      </div>
      <div class="dashboard-page__chart-card">
        <div class="dashboard-page__chart-header">
          <span class="dashboard-page__chart-title">{{ t('dashboard.sessionsTrend') }}</span>
        </div>
        <BaseChart :option="sessionsOption" :height="280" />
      </div>
    </div>

    <!-- 快捷入口 & Agent 排名 -->
    <div class="dashboard-page__bottom">
      <div class="dashboard-page__quick">
        <div class="dashboard-page__section-title">{{ t('dashboard.quickEntry') }}</div>
        <div class="dashboard-page__quick-grid">
          <div
            v-for="q in quickEntries"
            :key="q.title"
            class="dashboard-page__quick-item"
            @click="$router.push(q.path)"
          >
            <div class="dashboard-page__quick-icon" :style="{ background: q.bg, color: q.color }">
              <LucideIcon :icon-name="q.icon" :size="22" />
            </div>
            <div class="dashboard-page__quick-text">{{ q.title }}</div>
          </div>
        </div>
      </div>
      <div class="dashboard-page__ranking">
        <div class="dashboard-page__section-title">{{ t('dashboard.agentRanking') }}</div>
        <div class="dashboard-page__ranking-list">
          <div
            v-for="(item, idx) in agentRanking"
            :key="item.id"
            class="dashboard-page__ranking-item"
            @click="$router.push(`/agent/config/${item.id}`)"
          >
            <span class="dashboard-page__ranking-no" :class="{ 'is-top': idx < 3 }">{{ idx + 1 }}</span>
            <span class="dashboard-page__ranking-name">{{ item.name }}</span>
            <span class="dashboard-page__ranking-value">{{ formatNumber(item.visits) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { Plus } from '@element-plus/icons-vue'
import StatCard from '@/components/base/StatCard.vue'
import BaseChart from '@/components/base/BaseChart.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { useUserStore } from '@/stores/user'
import { useConfigStore } from '@/stores/config'
import { getPlatformOverview, getAgentMetrics } from '@/api/monitor'
import { formatNumber, formatDateTime } from '@/utils/format'

const userStore = useUserStore()
const configStore = useConfigStore()
const { t } = useI18n()

const overview = ref<any>(null)
const agentRanking = ref<any[]>([])

const load = async () => {
  const [o, m] = await Promise.all([getPlatformOverview(), getAgentMetrics()])
  overview.value = o
  agentRanking.value = [...m].sort((a, b) => b.visits - a.visits).slice(0, 6)
}
load()

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return t('dashboard.greetingEarlyMorning')
  if (h < 9) return t('dashboard.greetingMorning')
  if (h < 12) return t('dashboard.greetingForenoon')
  if (h < 14) return t('dashboard.greetingNoon')
  if (h < 18) return t('dashboard.greetingAfternoon')
  return t('dashboard.greetingEvening')
})

const todayStr = formatDateTime(new Date(), 'YYYY年MM月DD日 dddd')

const trendDays = ref(7)

const stats = computed(() => {
  const o = overview.value
  if (!o) return []
  return [
    { icon: 'Bot', label: t('dashboard.statAgents'), value: o.activeAgents, color: '#2563eb', trend: 0.05, unit: t('dashboard.unit') },
    { icon: 'MessagesSquare', label: t('dashboard.statSessions'), value: o.totalSessions, color: '#06b6d4', trend: 0.12 },
    { icon: 'Wrench', label: t('dashboard.statToolCalls'), value: o.toolCalls, color: '#f59e0b', trend: 0.08 },
    { icon: 'TrendingUp', label: t('dashboard.statValidRate'), value: o.totalSessions ? o.validSessions / o.totalSessions : 0, color: '#10b981', trend: 0.03, isPercent: true },
  ]
})

const visitsOption = computed(() => {
  const o = overview.value
  if (!o) return {}
  const data = trendDays.value === 7 ? o.visitsTrend : o.visitsTrend
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: data.map((d: any) => d.date), boundaryGap: false },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f1f5f9' } } },
    series: [
      {
        type: 'line',
        data: data.map((d: any) => d.value),
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 2, color: '#2563eb' },
        itemStyle: { color: '#2563eb' },
        areaStyle: {
          color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [
            { offset: 0, color: 'rgba(37,99,235,0.25)' },
            { offset: 1, color: 'rgba(37,99,235,0.01)' },
          ] },
        },
      },
    ],
  }
})

const sessionsOption = computed(() => {
  const o = overview.value
  if (!o) return {}
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'category', data: o.sessionsTrend.map((d: any) => d.date) },
    yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f1f5f9' } } },
    series: [
      {
        type: 'bar',
        data: o.sessionsTrend.map((d: any) => d.value),
        barWidth: '50%',
        itemStyle: {
          borderRadius: [4, 4, 0, 0],
          color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [
            { offset: 0, color: '#06b6d4' },
            { offset: 1, color: '#0891b2' },
          ] },
        },
      },
    ],
  }
})

const quickEntries = computed(() => [
  { title: t('menu.agentList'), icon: 'Bot', path: '/agent/list', bg: '#eff6ff', color: '#2563eb' },
  { title: t('menu.agentWorkflow'), icon: 'Workflow', path: '/agent/list', bg: '#f0fdfa', color: '#14b8a6' },
  { title: t('menu.pluginList'), icon: 'Wrench', path: '/plugin/list', bg: '#fffbeb', color: '#f59e0b' },
  { title: t('menu.knowledge'), icon: 'BookOpen', path: '/knowledge/list', bg: '#f5f3ff', color: '#8b5cf6' },
  { title: t('menu.modelList'), icon: 'Cpu', path: '/model/list', bg: '#ecfdf5', color: '#10b981' },
  { title: t('menu.monitorOverview'), icon: 'BarChart3', path: '/monitor/overview', bg: '#fef2f2', color: '#ef4444' },
  { title: t('menu.conversationList'), icon: 'MessagesSquare', path: '/conversation/list', bg: '#f0f9ff', color: '#0ea5e9' },
  { title: t('menu.systemConfig'), icon: 'Settings', path: '/system/config', bg: '#f8fafc', color: '#64748b' },
])
</script>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.dashboard-page__welcome {
  background: linear-gradient(135deg, #ffffff 0%, #f0f9ff 100%);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.dashboard-page__greeting {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 6px;
}

.dashboard-page__date {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin: 0;
}

.dashboard-page__welcome-actions {
  display: flex;
  gap: 8px;
}

.dashboard-page__stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.dashboard-page__charts {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 16px;
}

.dashboard-page__chart-card {
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 20px;
}

.dashboard-page__chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.dashboard-page__chart-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.dashboard-page__bottom {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.dashboard-page__quick,
.dashboard-page__ranking {
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 20px;
}

.dashboard-page__section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 16px;
}

.dashboard-page__quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.dashboard-page__quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px 8px;
  border-radius: 8px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.dashboard-page__quick-item:hover {
  background-color: var(--color-bg);
}

.dashboard-page__quick-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.dashboard-page__quick-text {
  font-size: 12px;
  color: var(--color-text-regular);
}

.dashboard-page__ranking-list {
  display: flex;
  flex-direction: column;
}

.dashboard-page__ranking-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 8px;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.dashboard-page__ranking-item:hover {
  background-color: var(--color-bg);
}

.dashboard-page__ranking-no {
  width: 22px;
  height: 22px;
  border-radius: 4px;
  background-color: var(--color-bg);
  color: var(--color-text-secondary);
  font-size: 12px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
}

.dashboard-page__ranking-no.is-top {
  background: linear-gradient(135deg, #f59e0b, #ef4444);
  color: #fff;
}

.dashboard-page__ranking-name {
  flex: 1;
  font-size: 13px;
  color: var(--color-text-primary);
}

.dashboard-page__ranking-value {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-primary);
}
</style>
