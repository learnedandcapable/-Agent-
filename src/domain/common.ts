// 通用类型定义

/** 统一接口返回结构 */
export interface ApiResult<T = unknown> {
  code: number
  data: T
  msg: string
}

/** 分页查询参数 */
export interface PageQuery {
  page?: number
  pageSize?: number
  keyword?: string
}

/** 分页返回结果 */
export interface PageResult<T = unknown> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

/** 通用状态 */
export type CommonStatus = 'enabled' | 'disabled'

/** 操作选项 */
export interface SelectOption {
  label: string
  value: string | number
}
