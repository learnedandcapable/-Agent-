<template>
  <div class="stat-card" :style="{ '--stat-color': color }">
    <div class="stat-card__top">
      <div class="stat-card__icon">
        <LucideIcon :icon-name="icon" :size="20" />
      </div>
      <div v-if="trend !== undefined" class="stat-card__trend" :class="trendClass">
        <LucideIcon :icon-name="trendIcon" :size="14" />
        <span>{{ formatPercent(Math.abs(trend)) }}</span>
      </div>
    </div>
    <div class="stat-card__value">{{ formatValue }}</div>
    <div class="stat-card__label">{{ label }}</div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import LucideIcon from './LucideIcon.vue'
import { formatNumber, formatPercent } from '@/utils/format'

const props = withDefaults(
  defineProps<{
    icon: string
    label: string
    value: number
    color?: string
    trend?: number
    unit?: string
    isPercent?: boolean
  }>(),
  {
    color: '#2563eb',
    unit: '',
    isPercent: false,
  },
)

const formatValue = computed(() => {
  if (props.isPercent) return formatPercent(props.value)
  return `${formatNumber(props.value)}${props.unit}`
})

const trendClass = computed(() => (props.trend !== undefined && props.trend >= 0 ? 'is-up' : 'is-down'))

const trendIcon = computed(() => (props.trend !== undefined && props.trend >= 0 ? 'TrendingUp' : 'TrendingDown'))
</script>

<style scoped>
.stat-card {
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 20px;
  transition: all 0.2s ease;
}

.stat-card:hover {
  box-shadow: var(--shadow-card-hover);
  transform: translateY(-2px);
}

.stat-card__top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.stat-card__icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: color-mix(in srgb, var(--stat-color) 12%, transparent);
  color: var(--stat-color);
}

.stat-card__trend {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  font-weight: 500;
}

.stat-card__trend.is-up {
  color: var(--color-success);
}

.stat-card__trend.is-down {
  color: var(--color-danger);
}

.stat-card__value {
  font-size: 26px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1.2;
  margin-bottom: 4px;
}

.stat-card__label {
  font-size: 13px;
  color: var(--color-text-secondary);
}
</style>
