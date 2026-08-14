import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getSystemConfig } from '@/api/system'
import { setLocale as setI18nLocale, getLocale, type AppLocale } from '@/i18n'

export const useConfigStore = defineStore('config', () => {
    const platformName = ref('智能 Agent 平台')
    const slogan = ref('让 AI 成为你的得力助手')
    // 初始值从 i18n 读取（i18n 会从 localStorage 恢复）
    const locale = ref<AppLocale>(getLocale())
    const timezone = ref('Asia/Shanghai')

    const loadBasicConfig = async () => {
        try {
            const categories = await getSystemConfig('basic')
            if (!Array.isArray(categories) || categories.length === 0) return
            const configs = categories[0].configs || {}
            if (configs.platformName) platformName.value = configs.platformName
            if (configs.slogan !== undefined) slogan.value = configs.slogan
            // 注意：系统配置中的 locale 仅作为后端默认值记录，不覆盖用户本地选择
            if (configs.timezone) timezone.value = configs.timezone
        } catch (e) {
            // 加载失败使用默认值
        }
    }

    /**
     * 切换当前 UI 语言（前端本地生效，不写后端）
     */
    const setLocale = (l: AppLocale) => {
        locale.value = l
        setI18nLocale(l)
    }

    return {
        platformName,
        slogan,
        locale,
        timezone,
        loadBasicConfig,
        setLocale,
    }
})
