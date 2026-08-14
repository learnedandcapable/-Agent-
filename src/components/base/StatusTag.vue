<template>
  <el-tag :type="type" :effect="effect" size="small" round>
    {{ label }}
  </el-tag>
</template>

<script setup lang="ts">
import type { PropType } from 'vue'

defineProps({
  label: { type: String, required: true },
  type: {
    type: String as PropType<'primary' | 'success' | 'warning' | 'danger' | 'info'>,
    default: 'info',
  },
  effect: {
    type: String as PropType<'light' | 'dark' | 'plain'>,
    default: 'light',
  },
})
</script>
