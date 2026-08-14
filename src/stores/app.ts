// 应用 Store（侧边栏、标签页等 UI 状态）
import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface TagView {
  path: string
  title: string
  name: string
}

export const useAppStore = defineStore(
  'app',
  () => {
    const sidebarCollapsed = ref<boolean>(false)
    const tagViews = ref<TagView[]>([])

    const toggleSidebar = () => {
      sidebarCollapsed.value = !sidebarCollapsed.value
    }

    const addTagView = (view: TagView) => {
      if (tagViews.value.some((v) => v.path === view.path)) return
      tagViews.value.push(view)
    }

    const removeTagView = (path: string) => {
      const idx = tagViews.value.findIndex((v) => v.path === path)
      if (idx > -1) tagViews.value.splice(idx, 1)
    }

    const removeOtherTagViews = (path: string) => {
      tagViews.value = tagViews.value.filter((v) => v.path === path)
    }

    const removeAllTagViews = () => {
      tagViews.value = []
    }

    return {
      sidebarCollapsed,
      tagViews,
      toggleSidebar,
      addTagView,
      removeTagView,
      removeOtherTagViews,
      removeAllTagViews,
    }
  },
  {
    persist: {
      key: 'agent-platform-app',
      storage: localStorage,
      paths: ['sidebarCollapsed'],
    },
  },
)
