<template>
  <div class="page-container">
    <div v-if="title || $slots.header" class="page-container__header">
      <div class="page-container__title">
        <slot name="title">{{ title }}</slot>
      </div>
      <div v-if="$slots.header" class="page-container__actions">
        <slot name="header" />
      </div>
    </div>
    <div class="page-container__body">
      <slot />
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  title?: string
}>()
</script>

<style scoped>
.page-container {
  width: 100%;
}

.page-container__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.page-container__title {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.page-container__actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
