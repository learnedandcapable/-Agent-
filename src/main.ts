import { createApp } from 'vue'
import { createPinia } from 'pinia'
import piniaPluginPersistedstate from 'pinia-plugin-persistedstate'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import './style.css'
import App from './App.vue'
import router from './router'
import i18n from './i18n'
import { permission } from './composables/usePermission'
import { useUserStore } from './stores/user'

// 创建 Vue 应用实例
const app = createApp(App)

// Pinia 状态管理
const pinia = createPinia()
pinia.use(piniaPluginPersistedstate)
app.use(pinia)

// 路由
app.use(router)

// i18n 国际化
app.use(i18n)

// Element Plus（locale 由 App.vue 中的 el-config-provider 动态控制）
app.use(ElementPlus)

// Element Plus 图标（全量注册）
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 权限指令
app.directive('permission', permission)

const bootstrap = async () => {
  const userStore = useUserStore()
  if (userStore.token) {
    try {
      await userStore.refreshSession()
    } catch {
      // 登录失效由 http 拦截器统一清理并跳转
    }
  }
  app.mount('#app')
}

void bootstrap()
