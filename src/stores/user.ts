// 用户 Store
import { defineStore } from 'pinia'
import { ref } from 'vue'
import {
  login as loginApi,
  getCurrentPermissions,
  getCurrentUserInfo,
  type LoginPayload,
} from '@/api/auth'

export interface UserInfo {
  id: string
  username: string
  nickname: string
  avatar: string
  roleCode: string
  roleName: string
  teamId: string
  teamName: string
}

export const useUserStore = defineStore(
  'user',
  () => {
    const token = ref<string>('')
    const userInfo = ref<UserInfo | null>(null)
    const permissions = ref<string[]>([])

    const login = async (payload: LoginPayload) => {
      const res = await loginApi(payload)
      token.value = res.token
      userInfo.value = res.userInfo
      permissions.value = res.permissions
      return res
    }

    const logout = () => {
      token.value = ''
      userInfo.value = null
      permissions.value = []
    }

    const refreshSession = async () => {
      if (!token.value) {
        return false
      }
      const [currentUserInfo, currentPermissionList] = await Promise.all([
        getCurrentUserInfo(),
        getCurrentPermissions(),
      ])
      userInfo.value = currentUserInfo
      permissions.value = currentPermissionList
      return true
    }

    const hasPermission = (perm: string) => {
      if (!perm) return true
      const perms = permissions.value
      if (perms.includes('*')) return true
      if (perms.includes(perm)) return true
      // 父级权限放行子级：拥有 agent 视为拥有 agent:view/agent:create 等
      const parent = perm.split(':')[0]
      if (parent && perms.includes(parent)) return true
      return false
    }

    return {
      token,
      userInfo,
      permissions,
      login,
      logout,
      refreshSession,
      hasPermission,
    }
  },
  {
    persist: {
      key: 'agent-platform-user',
      storage: localStorage,
    },
  },
)
