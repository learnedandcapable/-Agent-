<template>
  <el-config-provider :locale="elementLocale">
    <router-view v-slot="{ Component }">
      <transition name="fade" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </el-config-provider>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ElConfigProvider } from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import en from 'element-plus/es/locale/lang/en'
import { useConfigStore } from '@/stores/config'

const configStore = useConfigStore()

// Element Plus locale 随当前语言切换
const elementLocale = computed(() => (configStore.locale === 'en-US' ? en : zhCn))
</script>
