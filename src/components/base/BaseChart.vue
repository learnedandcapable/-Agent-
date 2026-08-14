<template>
  <div class="base-chart" :style="{ height: typeof height === 'number' ? height + 'px' : height }">
    <v-chart :option="option" :autoresize="true" />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart, PieChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  DataZoomComponent,
} from 'echarts/components'

use([
  CanvasRenderer,
  LineChart,
  BarChart,
  PieChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  DataZoomComponent,
])

const props = withDefaults(
  defineProps<{
    option: Record<string, any>
    height?: number | string
  }>(),
  {
    height: 300,
  },
)

const option = computed(() => props.option)
</script>

<style scoped>
.base-chart {
  width: 100%;
}
</style>
