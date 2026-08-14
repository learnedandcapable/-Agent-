<template>
  <header class="app-header">
    <div class="app-header__left">
      <el-button text class="app-header__collapse" @click="appStore.toggleSidebar">
        <LucideIcon icon-name="Menu" :size="20" />
      </el-button>
      <AppBreadcrumb />
    </div>
    <div class="app-header__right">
      <el-tooltip :content="t('header.search')" placement="bottom">
        <el-button text circle>
          <LucideIcon icon-name="Search" :size="18" />
        </el-button>
      </el-tooltip>
      <el-tooltip :content="t('header.notification')" placement="bottom">
        <el-badge :value="3" class="app-header__badge">
          <el-button text circle>
            <LucideIcon icon-name="Bell" :size="18" />
          </el-button>
        </el-badge>
      </el-tooltip>
      <!-- 语言切换器 -->
      <el-dropdown trigger="click" @command="handleLocaleChange">
        <el-button text circle>
          <LucideIcon icon-name="Languages" :size="18" />
        </el-button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="zh-CN" :disabled="configStore.locale === 'zh-CN'">
              简体中文
            </el-dropdown-item>
            <el-dropdown-item command="en-US" :disabled="configStore.locale === 'en-US'">
              English
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="app-header__user">
          <el-avatar :size="32" class="app-header__avatar">
            {{ userStore.userInfo?.nickname?.charAt(0) || 'A' }}
          </el-avatar>
          <span class="app-header__username">{{ userStore.userInfo?.nickname || t('header.user') }}</span>
          <LucideIcon icon-name="ChevronDown" :size="14" />
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <LucideIcon icon-name="User" :size="14" />
              <span style="margin-left: 6px">{{ t('header.profile') }}</span>
            </el-dropdown-item>
            <el-dropdown-item command="settings">
              <LucideIcon icon-name="Settings" :size="14" />
              <span style="margin-left: 6px">{{ t('header.settings') }}</span>
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <LucideIcon icon-name="LogOut" :size="14" />
              <span style="margin-left: 6px">{{ t('header.logout') }}</span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { useConfigStore } from '@/stores/config'
import type { AppLocale } from '@/i18n'
import AppBreadcrumb from './AppBreadcrumb.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'

const appStore = useAppStore()
const userStore = useUserStore()
const configStore = useConfigStore()
const router = useRouter()
const { t } = useI18n()

const handleLocaleChange = (command: AppLocale) => {
  configStore.setLocale(command)
}

const handleCommand = async (command: string) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm(t('header.confirmLogout'), t('common.tip'), {
        type: 'warning',
        confirmButtonText: t('header.logout'),
        cancelButtonText: t('common.cancel'),
      })
      userStore.logout()
      ElMessage.success(t('header.logoutSuccess'))
      router.push('/login')
    } catch {
      // 取消
    }
  }
}
</script>

<style scoped>
.app-header {
  height: 56px;
  background-color: var(--color-bg-elevated);
  border-bottom: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  flex-shrink: 0;
}

.app-header__left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.app-header__collapse {
  padding: 6px;
}

.app-header__right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.app-header__badge {
  margin-right: 4px;
}

.app-header__user {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 4px 8px;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.app-header__user:hover {
  background-color: var(--color-bg);
}

.app-header__avatar {
  background: linear-gradient(135deg, #2563eb, #06b6d4);
  color: #ffffff;
  font-weight: 600;
}

.app-header__username {
  font-size: 14px;
  color: var(--color-text-primary);
}
</style>
