# 智能Agent平台 技术架构文档（前端）

> 本文档对应 PRD.md，定义前端控制台的技术选型、目录结构、路由、Mock 数据约定与组件设计。

## 1. 架构设计

```mermaid
flowchart TB
    subgraph Frontend["前端控制台（Vue3 + Vite + TS）"]
        Router["Vue Router 路由"]
        Store["Pinia 状态管理"]
        Views["pages 页面"]
        Comps["components 组件"]
        API["src/api Mock 请求层"]
        Flow["@vue-flow 工作流引擎"]
        Chart["echarts 图表"]
    end
    subgraph Mock["Mock 数据层"]
        MockData["mock/ 静态数据"]
    end
    Router --> Views
    Views --> Comps
    Views --> API
    Views --> Flow
    Views --> Chart
    Views <--> Store
    API --> MockData
```

## 2. 技术说明

- **框架**：Vue 3 + `<script setup lang="ts">`（符合用户 Vue2/Vue3 双兼容规范中的 Vue3 写法）
- **构建**：Vite
- **语言**：TypeScript
- **路由**：vue-router@4（路由懒加载，符合规范）
- **状态**：Pinia
- **UI 库**：Element Plus（中后台通用，契合企业级视觉规范）
- **样式**：Tailwind CSS + SCSS（scoped，BEM 命名，CSS 变量管理颜色）
- **图标**：`lucide-vue-next`（线性图标，统一描边）+ Element Plus 图标
- **工作流画布**：`@vue-flow/core` + `@vue-flow/background` + `@vue-flow/controls` + `@vue-flow/minimap`
- **图表**：echarts + vue-echarts
- **HTTP**：axios（统一封装于 `src/api/`，符合"网络请求必须走 src/api/"规范）
- **工具**：dayjs（时间）、lodash-es（按需）
- **初始化工具**：vite-init（vue-ts 模板）

> 说明：根据 web-dev 技能要求，使用 vite-init 的 vue-ts 模板初始化；项目仅前端，后端能力以 Mock 静态数据模拟。

## 3. 目录结构

```
agent-new/
├── src/
│   ├── api/              # 接口请求（axios 封装 + Mock）
│   ├── assets/           # 静态资源（图片、字体）
│   ├── components/       # 公共组件
│   │   ├── base/         # 基础组件（BaseButton/BaseCard 等）
│   │   ├── layout/       # 布局（AppLayout/Sidebar/Header）
│   │   ├── flow/         # 工作流节点与画布组件
│   │   └── chart/        # 图表封装
│   ├── composables/      # 组合式函数（useTable/usePermission 等）
│   ├── domain/           # 领域模型 / TS 类型
│   ├── pages/            # 页面（按模块分目录）
│   │   ├── login/
│   │   ├── dashboard/
│   │   ├── agent/
│   │   ├── plugin/
│   │   ├── knowledge/
│   │   ├── model/
│   │   ├── conversation/
│   │   ├── monitor/
│   │   └── system/
│   ├── router/           # 路由
│   ├── stores/           # Pinia store
│   ├── styles/           # 全局样式 / CSS 变量
│   ├── utils/            # 工具函数
│   ├── App.vue
│   └── main.ts
├── mock/                 # Mock 静态数据
├── .env.development
├── .env.production
├── tailwind.config.js
├── vite.config.ts
├── tsconfig.json
└── package.json
```

## 4. 路由定义

| 路由 | 名称 | 页面 | 布局 |
|------|------|------|------|
| /login | Login | 登录 | 空白布局 |
| / | 重定向 → /dashboard | - | AppLayout |
| /dashboard | Dashboard | 工作台总览 | AppLayout |
| /agent/list | AgentList | Agent 列表 | AppLayout |
| /agent/create | AgentCreate | Agent 创建 | AppLayout |
| /agent/config/:id | AgentConfig | Agent 配置 | AppLayout |
| /agent/workflow/:id | AgentWorkflow | 工作流编排 | 全屏布局 |
| /agent/debug/:id | AgentDebug | Agent 调试 | AppLayout |
| /agent/version/:id | AgentVersion | Agent 版本 | AppLayout |
| /plugin/list | PluginList | 插件中心 | AppLayout |
| /plugin/detail/:id | PluginDetail | 插件详情 | AppLayout |
| /knowledge/list | KnowledgeList | 知识库列表 | AppLayout |
| /knowledge/detail/:id | KnowledgeDetail | 知识库详情 | AppLayout |
| /model/list | ModelList | 模型管理 | AppLayout |
| /conversation/list | ConversationList | 会话中心 | AppLayout |
| /conversation/detail/:id | ConversationDetail | 会话详情 | AppLayout |
| /monitor/overview | MonitorOverview | 监控看板 | AppLayout |
| /system/user | SystemUser | 用户管理 | AppLayout |
| /system/role | SystemRole | 角色管理 | AppLayout |
| /system/log | SystemLog | 操作日志 | AppLayout |
| /system/config | SystemConfig | 系统配置 | AppLayout |

> 全部路由懒加载（`import()` + `defineAsyncComponent`），路由元信息携带 `title` / `icon` / `permission`。登录、404、无权限页面独立配置。

## 5. API 定义（Mock 约定）

由于本期为纯前端 + Mock，`src/api/` 下统一封装请求函数，内部返回 Promise + 静态/mock 数据，保持与真实后端一致的调用签名，便于后续无缝替换。

```ts
// src/api/agent.ts 示例
import { request } from '@/utils/http'
import type { AgentItem, AgentCreatePayload } from '@/domain/agent'

export const getAgentList = (params: AgentQuery) =>
  request<PageResult<AgentItem>>({ url: '/api/agent-list', method: 'get', params })

export const createAgent = (data: AgentCreatePayload) =>
  request<AgentItem>({ url: '/api/agent', method: 'post', data })
```

统一返回结构遵循用户规范：

```ts
interface ApiResult<T> {
  code: number    // 200 成功 / 4xx 业务 / 5xx 服务
  data: T
  msg: string
}
```

## 6. 状态管理（Pinia Store）

| Store | 职责 |
|-------|------|
| useUserStore | 用户信息、token、权限列表、当前团队 |
| useAppStore | 侧边栏折叠、主题、面包屑、标签页 |
| useAgentStore | Agent 列表缓存、当前编辑 Agent |
| useConversationStore | 会话筛选条件、当前会话 |
| usePermissionStore | 动态路由、按钮权限 |

## 7. 数据模型（核心类型）

```ts
// src/domain/agent.ts
export type AgentStatus = 'draft' | 'testing' | 'published' | 'offline'

export interface AgentItem {
  id: string
  name: string
  avatar: string
  scene: string
  tags: string[]
  status: AgentStatus
  modelId: string
  knowledgeIds: string[]
  pluginIds: string[]
  callCount: number
  successRate: number
  createTime: string
  updateTime: string
}

export interface AgentConfig {
  id: string
  rolePrompt: string
  personality: string
  rules: string[]
  forbidden: string[]
  maxReply: number
  timeout: number
  memoryRounds: number
}
```

```ts
// src/domain/workflow.ts
export type NodeType =
  | 'start' | 'end' | 'llm' | 'tool' | 'knowledge'
  | 'condition' | 'loop' | 'variable' | 'text'

export interface FlowNode {
  id: string
  type: NodeType
  label: string
  params: Record<string, any>
  position: { x: number; y: number }
}
```

```ts
// src/domain/knowledge.ts
export interface KnowledgeBase {
  id: string
  name: string
  desc: string
  fileCount: number
  sliceCount: number
  status: 'idle' | 'indexing' | 'ready'
  chunkSize: number
  overlap: number
  createTime: string
}
```

## 8. 关键实现要点

### 8.1 工作流画布

- 使用 `@vue-flow/core` 的 `VueFlow` 组件，自定义节点 `FlowNodeItem.vue` 渲染不同 `type`。
- 左侧节点库支持 `dragstart`，画布 `@drop` + `addNodes`。
- 右侧属性面板根据选中节点动态渲染表单（`component :is`）。
- 调试面板通过 `useFlowDebug` composable 控制节点高亮与输入输出展示。

### 8.2 权限路由

- `router.beforeEach` 校验 token，未登录跳 `/login`。
- `usePermissionStore.generateRoutes` 根据角色过滤路由表，`router.addRoute` 动态注入。
- 按钮级权限指令 `v-permission="'agent:create'"`。

### 8.3 Mock 拦截

- 简单方案：`src/utils/http` 内根据 `import.meta.env.DEV` 直接返回 `mock/` 下数据。
- 保持函数签名一致，后续切换为真实 axios 请求仅改 `http` 实现。

### 8.4 规范遵循

- SFC 顺序：template → script → style；样式 scoped + BEM；属性分行；v-for 带 key；请求走 `src/api/`；定时器在 `onBeforeUnmount` 清理；路由懒加载；loading / 空态 / 错误态三态处理。
