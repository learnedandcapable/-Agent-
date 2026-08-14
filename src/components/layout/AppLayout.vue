<template>
  <div class="app-layout">
    <!-- 侧边栏 -->
    <AppSidebar :collapsed="appStore.sidebarCollapsed" />

    <!-- 右侧主区域 -->
    <div class="app-layout__main" :class="{ 'is-collapsed': appStore.sidebarCollapsed }">
      <AppHeader />
      <AppTagsView />
      <div class="app-layout__content">
        <router-view v-slot="{ Component, route }">
          <transition name="fade" mode="out-in">
            <keep-alive :max="20">
              <component :is="Component" :key="route.path" />
            </keep-alive>
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import AppSidebar from './AppSidebar.vue'
import AppHeader from './AppHeader.vue'
import AppTagsView from './AppTagsView.vue'
import { useAppStore } from '@/stores/app'
import { useConfigStore } from '@/stores/config'

const appStore = useAppStore()
const configStore = useConfigStore()
configStore.loadBasicConfig()
</script>

<style scoped>
.app-layout {
  display: flex;
  width: 100%;
  height: 100%;
  background-color: var(--color-bg);
}

.app-layout__main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  margin-left: 220px;
  transition: margin-left 0.2s ease;
}

.app-layout__main.is-collapsed {
  margin-left: 64px;
}

.app-layout__content {
  flex: 1;
  overflow: auto;
  padding: 16px;
}
</style>
