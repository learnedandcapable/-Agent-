// 格式化工具函数
import { watch } from 'vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'
import 'dayjs/locale/en'
import i18n from '@/i18n'

dayjs.extend(relativeTime)

/**
 * 根据当前 i18n 语言设置 dayjs locale
 */
function syncDayjsLocale() {
    const locale = i18n.global.locale.value === 'en-US' ? 'en' : 'zh-cn'
    dayjs.locale(locale)
}

// 初始化同步一次
syncDayjsLocale()

// 监听 i18n 语言变化，自动切换 dayjs locale
watch(i18n.global.locale, () => {
    syncDayjsLocale()
})

/** 格式化日期时间 */
export function formatDateTime(value?: string | number | Date, format = 'YYYY-MM-DD HH:mm:ss'): string {
    if (!value) return '-'
    return dayjs(value).format(format)
}

/** 格式化日期 */
export function formatDate(value?: string | number | Date): string {
    return formatDateTime(value, 'YYYY-MM-DD')
}

/** 相对时间（如：3 分钟前） */
export function formatFromNow(value?: string | number | Date): string {
    if (!value) return '-'
    syncDayjsLocale()
    return dayjs(value).fromNow()
}

/** 文件大小格式化 */
export function formatFileSize(bytes: number): string {
    if (!bytes) return '0 B'
    const units = ['B', 'KB', 'MB', 'GB', 'TB']
    const i = Math.floor(Math.log(bytes) / Math.log(1024))
    return `${(bytes / Math.pow(1024, i)).toFixed(2)} ${units[i]}`
}

/** 百分比 */
export function formatPercent(value: number, digits = 1): string {
    return `${(value * 100).toFixed(digits)}%`
}

/** 数字千分位（根据当前语言） */
export function formatNumber(value: number): string {
    const locale = i18n.global.locale.value === 'en-US' ? 'en-US' : 'zh-CN'
    return value.toLocaleString(locale)
}

/** 耗时格式化（ms → s/ms） */
export function formatLatency(ms: number): string {
    if (ms < 1000) return `${Math.round(ms)}ms`
    return `${(ms / 1000).toFixed(2)}s`
}

/** 脱敏（手机号、邮箱） */
export function maskPhone(phone: string): string {
    if (!phone || phone.length < 7) return phone
    return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

export function maskEmail(email: string): string {
    if (!email || !email.includes('@')) return email
    const [name, domain] = email.split('@')
    if (name.length <= 2) return email
    return `${name.slice(0, 2)}***@${domain}`
}

/** 生成唯一 ID */
export function genId(prefix = ''): string {
    return `${prefix}${Date.now().toString(36)}${Math.random().toString(36).slice(2, 8)}`
}
