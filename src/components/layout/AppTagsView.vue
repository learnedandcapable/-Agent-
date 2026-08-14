<template>
  <div class="app-tags-view">
    <el-scrollbar>
      <div class="app-tags-view__list">
        <div
          v-for="tag in appStore.tagViews"
          :key="tag.path"
          class="app-tags-view__item"
          :class="{ 'is-active': isActive(tag) }"
          @click="goTo(tag)"
          @contextmenu.prevent="openMenu(tag, $event)"
        >
          <span>{{ tag.title }}</span>
          <el-icon v-if="tag.path !== '/dashboard'" class="app-tags-view__close" @click.stop="closeTag(tag)">
            <Close />
          </el-icon>
        </div>
      </div>
    </el-scrollbar>
  </div>
</template>

<script setup lang="ts">
import { watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { Close } from '@element-plus/icons-vue'
import { useAppStore, type TagView } from '@/stores/app'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const { t } = useI18n()

const isActive = (tag: TagView) => tag.path === route.path

const goTo = (tag: TagView) => {
  router.push(tag.path)
}

const closeTag = (tag: TagView) => {
  const wasActive = isActive(tag)
  appStore.removeTagView(tag.path)
  if (wasActive) {
    const last = appStore.tagViews[appStore.tagViews.length - 1]
    router.push(last ? last.path : '/dashboard')
  }
}

const openMenu = (_tag: TagView, _e: MouseEvent) => {
  // 预留右键菜单
}

// 监听路由变化，添加标签
watch(
  () => route.path,
  () => {
    const titleKey = route.meta?.titleKey as string | undefined
    if (titleKey && !route.meta.hidden) {
      appStore.addTagView({
        path: route.path,
        title: t(titleKey),
        name: route.name as string,
      })
    }
  },
  { immediate: true },
)
</script>

<style scoped>
.app-tags-view {
  height: 36px;
  background-color: var(--color-bg-elevated);
  border-bottom: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  padding: 0 8px;
  flex-shrink: 0;
}

.app-tags-view__list {
  display: flex;
  gap: 4px;
  align-items: center;
  white-space: nowrap;
}

.app-tags-view__item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  font-size: 12px;
  color: var(--color-text-regular);
  background-color: var(--color-bg);
  border: 1px solid var(--color-border);
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.app-tags-view__item:hover {
  color: var(--color-primary);
}

.app-tags-view__item.is-active {
  color: #ffffff;
  background-color: var(--color-primary);
  border-color: var(--color-primary);
}

.app-tags-view__close {
  font-size: 12px;
  border-radius: 50%;
}

.app-tags-view__close:hover {
  background-color: rgba(255, 255, 255, 0.2);
}
</style>
