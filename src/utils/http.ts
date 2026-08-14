// HTTP 请求统一封装（基于 axios，对接后端 /api 接口）
import axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
  type InternalAxiosRequestConfig,
} from 'axios'
import { ElMessage } from 'element-plus'
import type { ApiResult } from '@/domain/common'
import { useUserStore } from '@/stores/user'
import router from '@/router'

const service: AxiosInstance = axios.create({
  baseURL: '/',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json;charset=UTF-8' },
})

const AUTH_EXPIRED_PATTERNS = [
  /token\s*无效/i,
  /token\s*失效/i,
  /未登录/i,
  /notloginexception/i,
]

const isAuthExpiredMessage = (message?: string) => {
  if (!message) return false
  return AUTH_EXPIRED_PATTERNS.some((pattern) => pattern.test(message))
}

const handleAuthExpired = (message?: string) => {
  const userStore = useUserStore()
  userStore.logout()
  if (message) {
    ElMessage.error(message)
  }
  router.replace({ name: 'Login', query: { redirect: router.currentRoute.value.fullPath } })
}

// 请求拦截：注入 token
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = userStore.token
    }
    return config
  },
  (error) => Promise.reject(error),
)

// 响应拦截：统一处理 ApiResult
service.interceptors.response.use(
  (response) => {
    // 文件流（blob）直接透传，不做 JSON 解析
    if (response.config.responseType === 'blob') {
      return response
    }
    const result = response.data as ApiResult
    if (result.code === 200) {
      return response
    }
    const message = result.msg || '请求失败'
    if (
      !response.config.url?.includes('/api/login') &&
      (result.code === 401 || isAuthExpiredMessage(message))
    ) {
      handleAuthExpired(message)
      return Promise.reject(new Error(message))
    }
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  },
  (error) => {
    const status = error?.response?.status
    const url = error?.config?.url || ''
    const message = error?.response?.data?.msg || error?.message || '网络异常'
    if (status === 401 && !url.includes('/api/login')) {
      handleAuthExpired(message)
    } else if (!url.includes('/api/login') && isAuthExpiredMessage(message)) {
      handleAuthExpired(message)
    } else if (status === 404) {
      ElMessage.error('接口不存在')
    } else if (status !== 401) {
      ElMessage.error(message)
    }
    return Promise.reject(error)
  },
)

export interface RequestOptions {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  params?: Record<string, any>
  data?: any
  headers?: Record<string, string>
  loading?: boolean
}

/** 统一请求函数：返回 data 字段 */
export function request<T = unknown>(options: RequestOptions): Promise<T> {
  const { url, method = 'GET', params, data, headers } = options
  const config: AxiosRequestConfig = { url, method, params, data, headers }
  return service.request<ApiResult<T>>(config).then((res) => res.data.data as T)
}

/** 兼容直接获取完整 ApiResult 的场景 */
export function requestRaw<T = unknown>(options: RequestOptions): Promise<ApiResult<T>> {
  const { url, method = 'GET', params, data, headers } = options
  const config: AxiosRequestConfig = { url, method, params, data, headers }
  return service.request<ApiResult<T>>(config).then((res) => res.data as ApiResult<T>)
}

/** 文件下载（GET 导出接口，responseType=blob） */
export function downloadFile(url: string, params?: Record<string, any>, filename?: string): Promise<void> {
  return service
    .get(url, { params, responseType: 'blob' })
    .then((res) => {
      const blob = res.data as Blob
      const link = document.createElement('a')
      const objectUrl = URL.createObjectURL(blob)
      link.href = objectUrl
      link.download = filename || 'export.xlsx'
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      URL.revokeObjectURL(objectUrl)
    })
}
