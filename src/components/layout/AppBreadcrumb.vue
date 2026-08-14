<template>
  <el-breadcrumb class="app-breadcrumb" separator="/">
    <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path" :to="item.path">
      {{ item.title }}
    </el-breadcrumb-item>
  </el-breadcrumb>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'

const route = useRoute()
const { t, locale } = useI18n()

const breadcrumbs = computed(() => {
  // 显式依赖 locale，使面包屑在语言切换时重新计算
  void locale.value
  const matched = route.matched.filter((item) => item.meta && item.meta.titleKey)
  let prefix = ''
  return matched.map((item) => {
    const fullPath = item.path.startsWith('/')
      ? item.path
      : `${prefix}/${item.path}`.replace(/\/+/g, '/')
    prefix = fullPath
    return {
      path: fullPath,
      title: t(item.meta.titleKey as string),
    }
  })
})
</script>

<style scoped>
.app-breadcrumb {
  font-size: 13px;
}
</style>
