<template>
  <component :is="iconComp" v-if="iconComp" :size="size" :stroke-width="strokeWidth" />
</template>

<script setup lang="ts">
import { shallowRef, watch } from 'vue'
import * as LucideIcons from 'lucide-vue-next'

const props = withDefaults(
  defineProps<{
    iconName: string
    size?: number | string
    strokeWidth?: number | string
  }>(),
  {
    size: 18,
    strokeWidth: 1.5,
  },
)

const iconComp = shallowRef<any>(null)

const resolveIcon = (name: string) => {
  if (!name) return null
  // 支持 kebab-case / snake_case / PascalCase
  const pascal = name
    .split(/[-_]/)
    .map((s) => s.charAt(0).toUpperCase() + s.slice(1))
    .join('')
  return (LucideIcons as Record<string, any>)[pascal] || null
}

watch(
  () => props.iconName,
  (name) => {
    iconComp.value = resolveIcon(name)
  },
  { immediate: true },
)
</script>
