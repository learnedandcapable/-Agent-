// 登录接口请求
import { request } from '@/utils/http'

export interface LoginPayload {
  username: string
  password: string
}

export interface LoginResult {
  token: string
  userInfo: {
    id: string
    username: string
    nickname: string
    avatar: string
    roleCode: string
    roleName: string
    teamId: string
    teamName: string
  }
  permissions: string[]
}

export const login = (data: LoginPayload) =>
  request<LoginResult>({ url: '/api/login', method: 'POST', data })

export const getCurrentUserInfo = () =>
  request<LoginResult['userInfo']>({ url: '/api/user/info', method: 'GET' })

export const getCurrentPermissions = () =>
  request<string[]>({ url: '/api/user/permissions', method: 'GET' })
