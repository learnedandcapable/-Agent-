<template>
  <div class="empty-state">
    <div class="empty-state__icon">
      <LucideIcon :icon-name="icon" :size="48" />
    </div>
    <div class="empty-state__text">{{ text }}</div>
    <div v-if="$slots.default" class="empty-state__action">
      <slot />
    </div>
  </div>
</template>

<script setup lang="ts">
import LucideIcon from './LucideIcon.vue'

withDefaults(
  defineProps<{
    text?: string
    icon?: string
  }>(),
  {
    text: '暂无数据',
    icon: 'Inbox',
  },
)
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 48px 16px;
  color: var(--color-text-secondary);
}

.empty-state__icon {
  color: var(--color-text-placeholder);
  margin-bottom: 12px;
}

.empty-state__text {
  font-size: 14px;
}

.empty-state__action {
  margin-top: 16px;
}
</style>
