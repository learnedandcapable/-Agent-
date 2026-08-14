// 权限与用户领域模型

import type { AgentStatus } from './agent'

export type RoleCode = 'super_admin' | 'ops' | 'dev' | 'user' | 'terminal'

export interface UserItem {
  id: string
  username: string
  nickname: string
  email: string
  phone: string
  teamId: string
  teamName: string
  roleCode: RoleCode
  roleName: string
  avatar: string
  status: 'enabled' | 'disabled'
  lastLoginTime: string
  createTime: string
}

export interface RoleItem {
  id: string
  code: RoleCode
  name: string
  /** 后端字段为 description，前端原 desc 保留兼容 */
  desc: string
  description?: string
  userCount: number
  permissions: string[]
  dataScope: 'all' | 'team' | 'self'
  createTime: string
}

export interface TeamItem {
  id: string
  name: string
  /** 团队描述（后端字段 description） */
  description: string
  /** 成员数量（后端字段 memberCount） */
  memberCount: number
  createTime: string
}

export interface OperationLog {
  id: string
  userId: string
  userName: string
  module: string
  action: string
  target: string
  ip: string
  status: 'success' | 'fail'
  detail?: string
  createTime: string
}

export interface PermissionNode {
  id?: string
  key: string
  label: string
  type: 'menu' | 'button'
  children?: PermissionNode[]
}

export const ROLE_MAP: Record<RoleCode, { label: string; color: string }> = {
  super_admin: { label: '超级管理员', color: '#ef4444' },
  ops: { label: '运营/实施', color: '#2563eb' },
  dev: { label: '研发', color: '#10b981' },
  user: { label: '普通用户', color: '#f59e0b' },
  terminal: { label: '终端用户', color: '#64748b' },
}

export type { AgentStatus }
