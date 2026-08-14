// 按钮级权限指令 v-permission
import type { Directive, DirectiveBinding } from 'vue'
import { useUserStore } from '@/stores/user'

export const permission: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const { value } = binding
    if (!value) return
    const userStore = useUserStore()
    if (!userStore.hasPermission(String(value))) {
      el.parentNode?.removeChild(el)
    }
  },
}
