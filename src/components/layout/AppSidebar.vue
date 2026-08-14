<template>
  <aside class="app-sidebar" :class="{ 'is-collapsed': collapsed }">
    <!-- Logo -->
    <div class="app-sidebar__logo">
      <div class="app-sidebar__logo-icon">
        <LucideComponent icon-name="Bot" :size="24" />
      </div>
      <span v-show="!collapsed" class="app-sidebar__logo-text">{{ configStore.platformName }}</span>
    </div>

    <!-- 菜单 -->
    <el-scrollbar class="app-sidebar__scroll">
      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :collapse-transition="false"
        background-color="transparent"
        text-color="#cbd5e1"
        active-text-color="#ffffff"
        router
      >
        <template v-for="route in menuRoutes" :key="route.path">
          <!-- 单级菜单 -->
          <el-menu-item v-if="visibleChildren(route).length <= 1" :index="resolvePath(route)">
            <LucideComponent :icon-name="singleIcon(route)" :size="18" />
            <template #title>{{ singleTitle(route) }}</template>
          </el-menu-item>

          <!-- 多级菜单 -->
          <el-sub-menu v-else :index="route.path">
            <template #title>
              <LucideComponent :icon-name="String(route.meta?.icon || 'Folder')" :size="18" />
              <span>{{ t(route.meta?.titleKey as string) }}</span>
            </template>
            <el-menu-item
              v-for="child in visibleChildren(route)"
              :key="child.path"
              :index="`/${route.path}/${child.path}`"
            >
              {{ t(child.meta?.titleKey as string) }}
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-scrollbar>
  </aside>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, type RouteRecordRaw } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { routes } from '@/router'
import LucideComponent from '@/components/base/LucideIcon.vue'
import { useConfigStore } from '@/stores/config'
import { useUserStore } from '@/stores/user'

const configStore = useConfigStore()
const userStore = useUserStore()
const { t } = useI18n()

defineProps<{
  collapsed: boolean
}>()

const route = useRoute()

// 菜单按权限过滤
const filterByPerm = (r: RouteRecordRaw): boolean => {
  if (r.meta?.hidden) return false
  const perm = r.meta?.permission as string | undefined
  if (!perm) return true
  return userStore.hasPermission(perm)
}

// 获取可见子菜单（过滤 hidden 和无权限项）
const visibleChildren = (r: RouteRecordRaw): RouteRecordRaw[] => {
  if (!r.children) return []
  return r.children.filter(filterByPerm)
}

// 顶层菜单路由（排除登录、404）
const menuRoutes = computed(() => {
  const root = routes.find((r) => r.path === '/')
  return (root?.children || []).filter(filterByPerm)
})

const activeMenu = computed(() => route.path)

const resolvePath = (r: RouteRecordRaw) => {
  const children = visibleChildren(r)
  if (children.length === 1) {
    return `/${r.path}/${children[0].path}`
  }
  return r.path.startsWith('/') ? r.path : `/${r.path}`
}

const singleTitle = (r: RouteRecordRaw) => {
  const children = visibleChildren(r)
  const key = (children.length === 1
    ? children[0].meta?.titleKey
    : r.meta?.titleKey) as string | undefined
  return key ? t(key) : ''
}

const singleIcon = (r: RouteRecordRaw) => {
  const children = visibleChildren(r)
  if (children.length === 1) {
    return String(children[0].meta?.icon || r.meta?.icon || 'Circle')
  }
  return String(r.meta?.icon || 'Circle')
}
</script>

<style scoped>
.app-sidebar {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  width: 220px;
  background-color: var(--color-sidebar-bg);
  display: flex;
  flex-direction: column;
  z-index: 1001;
  transition: width 0.2s ease;
}

.app-sidebar.is-collapsed {
  width: 64px;
}

.app-sidebar__logo {
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 10px;
  border-bottom: 1px solid #1e293b;
  flex-shrink: 0;
}

.app-sidebar__logo-icon {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #2563eb, #06b6d4);
  border-radius: 8px;
  color: #ffffff;
  flex-shrink: 0;
}

.app-sidebar__logo-text {
  font-size: 15px;
  font-weight: 600;
  color: #ffffff;
  white-space: nowrap;
}

.app-sidebar__scroll {
  flex: 1;
  overflow: hidden;
}

:deep(.el-menu) {
  border-right: none;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  height: 44px;
  line-height: 44px;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background-color: var(--color-sidebar-hover) !important;
}

:deep(.el-menu-item.is-active) {
  background-color: var(--color-sidebar-active) !important;
  color: #ffffff !important;
}
</style>
