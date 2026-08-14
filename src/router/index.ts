// 路由配置
import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useConfigStore } from '@/stores/config'
import i18n from '@/i18n'

// 布局
const AppLayout = () => import('@/components/layout/AppLayout.vue')
const BlankLayout = () => import('@/components/layout/BlankLayout.vue')

// 页面（懒加载）
const LoginPage = () => import('@/pages/login/LoginPage.vue')
const DashboardPage = () => import('@/pages/dashboard/DashboardPage.vue')

const AgentListPage = () => import('@/pages/agent/AgentListPage.vue')
const AgentCreatePage = () => import('@/pages/agent/AgentCreatePage.vue')
const AgentConfigPage = () => import('@/pages/agent/AgentConfigPage.vue')
const AgentWorkflowPage = () => import('@/pages/agent/AgentWorkflowPage.vue')
const AgentDebugPage = () => import('@/pages/agent/AgentDebugPage.vue')
const AgentVersionPage = () => import('@/pages/agent/AgentVersionPage.vue')

const PluginListPage = () => import('@/pages/plugin/PluginListPage.vue')
const PluginDetailPage = () => import('@/pages/plugin/PluginDetailPage.vue')

const KnowledgeListPage = () => import('@/pages/knowledge/KnowledgeListPage.vue')
const KnowledgeDetailPage = () => import('@/pages/knowledge/KnowledgeDetailPage.vue')

const ModelListPage = () => import('@/pages/model/ModelListPage.vue')

const ConversationListPage = () => import('@/pages/conversation/ConversationListPage.vue')
const ConversationDetailPage = () => import('@/pages/conversation/ConversationDetailPage.vue')

const MonitorOverviewPage = () => import('@/pages/monitor/MonitorOverviewPage.vue')

const SystemUserPage = () => import('@/pages/system/SystemUserPage.vue')
const SystemRolePage = () => import('@/pages/system/SystemRolePage.vue')
const SystemTeamPage = () => import('@/pages/system/SystemTeamPage.vue')
const SystemLogPage = () => import('@/pages/system/SystemLogPage.vue')
const SystemConfigPage = () => import('@/pages/system/SystemConfigPage.vue')
const OpenApiKeyPage = () => import('@/pages/system/OpenApiKeyPage.vue')

const NotFoundPage = () => import('@/pages/NotFoundPage.vue')

export const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    component: BlankLayout,
    children: [{ path: '', name: 'Login', component: LoginPage, meta: { titleKey: 'menu.dashboard' } }],
  },
  {
    path: '/',
    component: AppLayout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: DashboardPage, meta: { titleKey: 'menu.dashboard', icon: 'LayoutDashboard', permission: 'dashboard' } },
      {
        path: 'agent',
        meta: { titleKey: 'menu.agent', icon: 'Bot', permission: 'agent' },
        children: [
          { path: 'list', name: 'AgentList', component: AgentListPage, meta: { titleKey: 'menu.agentList', permission: 'agent:view' } },
          { path: 'create', name: 'AgentCreate', component: AgentCreatePage, meta: { titleKey: 'menu.agentCreate', permission: 'agent:create' } },
          { path: 'config/:id', name: 'AgentConfig', component: AgentConfigPage, meta: { titleKey: 'menu.agentConfig', hidden: true, permission: 'agent:edit' } },
          { path: 'workflow/:id', name: 'AgentWorkflow', component: AgentWorkflowPage, meta: { titleKey: 'menu.agentWorkflow', hidden: true, layout: 'fullscreen', permission: 'agent:workflow' } },
          { path: 'debug/:id', name: 'AgentDebug', component: AgentDebugPage, meta: { titleKey: 'menu.agentDebug', hidden: true, permission: 'agent:view' } },
          { path: 'version/:id', name: 'AgentVersion', component: AgentVersionPage, meta: { titleKey: 'menu.agentVersion', hidden: true, permission: 'agent:view' } },
        ],
      },
      {
        path: 'plugin',
        meta: { titleKey: 'menu.plugin', icon: 'Wrench', permission: 'plugin' },
        children: [
          { path: 'list', name: 'PluginList', component: PluginListPage, meta: { titleKey: 'menu.pluginList', permission: 'plugin:view' } },
          { path: 'detail/:id', name: 'PluginDetail', component: PluginDetailPage, meta: { titleKey: 'menu.pluginDetail', hidden: true, permission: 'plugin:view' } },
        ],
      },
      {
        path: 'knowledge',
        meta: { titleKey: 'menu.knowledge', icon: 'BookOpen', permission: 'knowledge' },
        children: [
          { path: 'list', name: 'KnowledgeList', component: KnowledgeListPage, meta: { titleKey: 'menu.knowledgeList', permission: 'knowledge:view' } },
          { path: 'detail/:id', name: 'KnowledgeDetail', component: KnowledgeDetailPage, meta: { titleKey: 'menu.knowledgeDetail', hidden: true, permission: 'knowledge:view' } },
        ],
      },
      {
        path: 'model',
        meta: { titleKey: 'menu.model', icon: 'Cpu', permission: 'model' },
        children: [{ path: 'list', name: 'ModelList', component: ModelListPage, meta: { titleKey: 'menu.modelList', permission: 'model:view' } }],
      },
      {
        path: 'conversation',
        meta: { titleKey: 'menu.conversation', icon: 'MessagesSquare', permission: 'conversation' },
        children: [
          { path: 'list', name: 'ConversationList', component: ConversationListPage, meta: { titleKey: 'menu.conversationList', permission: 'conversation:view' } },
          { path: 'detail/:id', name: 'ConversationDetail', component: ConversationDetailPage, meta: { titleKey: 'menu.conversationDetail', hidden: true, permission: 'conversation:view' } },
        ],
      },
      {
        path: 'monitor',
        meta: { titleKey: 'menu.monitor', icon: 'BarChart3', permission: 'monitor' },
        children: [{ path: 'overview', name: 'MonitorOverview', component: MonitorOverviewPage, meta: { titleKey: 'menu.monitorOverview', permission: 'monitor' } }],
      },
      {
        path: 'system',
        meta: { titleKey: 'menu.system', icon: 'Settings', permission: 'system' },
        children: [
          { path: 'user', name: 'SystemUser', component: SystemUserPage, meta: { titleKey: 'menu.systemUser', permission: 'system:user' } },
          { path: 'role', name: 'SystemRole', component: SystemRolePage, meta: { titleKey: 'menu.systemRole', permission: 'system:role' } },
          { path: 'team', name: 'SystemTeam', component: SystemTeamPage, meta: { titleKey: 'menu.systemTeam', permission: 'system:team' } },
          { path: 'log', name: 'SystemLog', component: SystemLogPage, meta: { titleKey: 'menu.systemLog', permission: 'system:log' } },
          { path: 'config', name: 'SystemConfig', component: SystemConfigPage, meta: { titleKey: 'menu.systemConfig', permission: 'system:config' } },
          { path: 'openapi', name: 'OpenApiKey', component: OpenApiKeyPage, meta: { titleKey: 'menu.systemOpenApi', permission: 'system:openapi' } },
        ],
      },
    ],
  },
  { path: '/:pathMatch(.*)*', name: 'NotFound', component: NotFoundPage, meta: { titleKey: 'notFound.title' } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

// 全局前置守卫：登录校验
router.beforeEach((to, _from, next) => {
  const userStore = useUserStore()
  const configStore = useConfigStore()
  const isLogin = !!userStore.token
  if (to.name === 'Login') {
    if (isLogin) {
      next('/dashboard')
    } else {
      next(true)
    }
    return
  }
  if (!isLogin) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }
  // 权限校验
  const requiredPerm = to.meta?.permission as string | undefined
  if (requiredPerm && !userStore.hasPermission(requiredPerm)) {
    // 无权限：重定向到第一个有权限的页面（避免死循环）
    const firstAllowed = findFirstAllowedRoute()
    if (firstAllowed && firstAllowed !== to.fullPath) {
      next(firstAllowed)
    } else {
      // 完全没有权限，退出登录
      userStore.logout()
      next({ name: 'Login' })
    }
    return
  }
  // 设置标题
  const titleKey = to.meta?.titleKey as string | undefined
  if (titleKey) {
    const pageTitle = i18n.global.t(titleKey)
    document.title = `${pageTitle} - ${configStore.platformName}`
  }
  next()
})

// 查找当前用户第一个有权限的菜单路由
function findFirstAllowedRoute(): string | null {
  const userStore = useUserStore()
  const root = routes.find((r) => r.path === '/')
  const children = root?.children || []
  for (const r of children) {
    if (r.meta?.hidden) continue
    const perm = r.meta?.permission as string | undefined
    if (!perm || userStore.hasPermission(perm)) {
      // 单级菜单直接返回
      if (!r.children || r.children.length <= 1) {
        return resolveMenuPath(r)
      }
      // 多级菜单找第一个可见子项
      for (const child of r.children) {
        if (child.meta?.hidden) continue
        const childPerm = child.meta?.permission as string | undefined
        if (!childPerm || userStore.hasPermission(childPerm)) {
          return `/${r.path}/${child.path}`
        }
      }
    }
  }
  return null
}

function resolveMenuPath(r: RouteRecordRaw): string {
  if (r.children && r.children.length === 1) {
    return `/${r.path}/${r.children[0].path}`
  }
  return `/${r.path}`
}

export default router
