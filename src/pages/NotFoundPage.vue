<template>
  <div class="not-found-page">
    <div class="not-found-page__content">
      <div class="not-found-page__code">{{ t('notFound.code') }}</div>
      <div class="not-found-page__title">{{ t('notFound.title') }}</div>
      <div class="not-found-page__desc">{{ t('notFound.desc') }}</div>
      <div class="not-found-page__actions">
        <el-button type="primary" @click="$router.push('/dashboard')">{{ t('notFound.backHome') }}</el-button>
        <el-button @click="$router.back()">{{ t('notFound.backPrev') }}</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
</script>

<style scoped>
.not-found-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0f9ff 0%, #eff6ff 100%);
}
.not-found-page__content {
  text-align: center;
  padding: 48px;
}
.not-found-page__code {
  font-size: 120px;
  font-weight: 700;
  line-height: 1;
  background: linear-gradient(135deg, var(--color-primary), #7c3aed);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  letter-spacing: -4px;
}
.not-found-page__title {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-top: 16px;
}
.not-found-page__desc {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-top: 8px;
}
.not-found-page__actions {
  margin-top: 32px;
  display: flex;
  gap: 12px;
  justify-content: center;
}
</style>
