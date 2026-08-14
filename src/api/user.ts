// 用户与权限接口请求
import { request } from '@/utils/http'
import type { UserItem, RoleItem, TeamItem, OperationLog, PermissionNode } from '@/domain/user'
import type { PageResult, PageQuery } from '@/domain/common'

export const getUserList = (params: PageQuery) =>
  request<PageResult<UserItem>>({ url: '/api/user-list', method: 'GET', params })

export const createUser = (data: { username: string; nickname: string; password: string; email: string; phone: string; teamId: string; roleId: string }) =>
  request<string>({ url: '/api/user', method: 'POST', data })

export const updateUser = (data: { id: string; nickname: string; email: string; phone: string; teamId: string }) =>
  request<void>({ url: '/api/user', method: 'PUT', data })

export const toggleUserStatus = (id: string) =>
  request<void>({ url: `/api/user/toggle-status/${id}`, method: 'POST' })

export const deleteUser = (id: string) =>
  request<void>({ url: `/api/user/${id}`, method: 'DELETE' })

export const resetUserPassword = (id: string, newPassword: string) =>
  request<void>({ url: `/api/user/reset-password/${id}`, method: 'POST', data: { newPassword } })

export const assignUserRole = (userId: string, roleIds: string[]) =>
  request<void>({ url: `/api/user/assign-role`, method: 'POST', data: { userId, roleIds } })

export const getRoleList = () =>
  request<RoleItem[]>({ url: '/api/role-list', method: 'GET' })

export const createRole = (data: { name: string; code: string; description: string; dataScope: string }) =>
  request<string>({ url: '/api/role', method: 'POST', data })

export const updateRole = (data: { id: string; name: string; code: string; description: string; dataScope: string }) =>
  request<void>({ url: '/api/role', method: 'PUT', data })

export const deleteRole = (id: string) =>
  request<void>({ url: `/api/role/${id}`, method: 'DELETE' })

export const getRolePermissionIds = (roleId: string) =>
  request<string[]>({ url: `/api/role/permissions/${roleId}`, method: 'GET' })

export const assignRolePermissions = (data: { roleId: string; permissionIds: string[] }) =>
  request<void>({ url: '/api/role/permissions', method: 'POST', data })

export const getTeamList = () =>
  request<TeamItem[]>({ url: '/api/team-list', method: 'GET' })

export const createTeam = (data: { name: string; description: string }) =>
  request<string>({ url: '/api/team', method: 'POST', data })

export const updateTeam = (data: { id: string; name: string; description: string }) =>
  request<void>({ url: '/api/team', method: 'PUT', data })

export const deleteTeam = (id: string) =>
  request<void>({ url: `/api/team/${id}`, method: 'DELETE' })

export const getOperationLogList = (params: PageQuery) =>
  request<PageResult<OperationLog>>({ url: '/api/operation-log-list', method: 'GET', params })

export const getPermissionTree = () =>
  request<PermissionNode[]>({ url: '/api/permission-tree', method: 'GET' })
