import { createI18n } from 'vue-i18n'
import zhCN from './locales/zh-CN'
import enUS from './locales/en-US'

export type AppLocale = 'zh-CN' | 'en-US'

const STORAGE_KEY = 'app-locale'

/**
 * 从 localStorage 读取语言设置，默认中文
 */
function getInitialLocale(): AppLocale {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved === 'zh-CN' || saved === 'en-US') {
        return saved
    }
    return 'zh-CN'
}

const i18n = createI18n({
    legacy: false,
    locale: getInitialLocale(),
    fallbackLocale: 'zh-CN',
    messages: {
        'zh-CN': zhCN,
        'en-US': enUS,
    },
})

/**
 * 切换语言并持久化
 */
export function setLocale(locale: AppLocale) {
    i18n.global.locale.value = locale
    localStorage.setItem(STORAGE_KEY, locale)
    // 同步设置 HTML lang 属性
    document.documentElement.lang = locale
}

/**
 * 获取当前语言
 */
export function getLocale(): AppLocale {
    return i18n.global.locale.value as AppLocale
}

export default i18n
