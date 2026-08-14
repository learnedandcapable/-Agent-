<template>
  <div class="system-config-page">
    <PageContainer :title="t('system.configTitle')" />

    <el-tabs v-model="activeTab" tab-position="left" class="system-config-page__tabs">
      <el-tab-pane :label="t('system.basicConfig')" name="basic">
        <div class="config-section">
          <h3 class="config-section__title">{{ t('system.basicConfig') }}</h3>
          <el-form :model="basicForm" label-width="140px" class="config-form">
            <el-form-item :label="t('system.platformName')">
              <el-input v-model="basicForm.platformName" />
            </el-form-item>
            <el-form-item label="Logo">
              <el-upload action="#" :auto-upload="false" :show-file-list="false" accept="image/*">
                <el-button :icon="Upload">{{ t('common.upload') }}</el-button>
                <template #tip>
                  <div class="config-form__tip">128x128 · PNG/SVG · ≤ 200KB</div>
                </template>
              </el-upload>
            </el-form-item>
            <el-form-item :label="t('system.slogan')">
              <el-input v-model="basicForm.slogan" />
            </el-form-item>
            <el-form-item :label="t('system.defaultLocale')">
              <el-select v-model="basicForm.locale" style="width: 200px">
                <el-option :label="t('system.localeZhCN')" value="zh-CN" />
                <el-option :label="t('system.localeEnUS')" value="en-US" />
              </el-select>
            </el-form-item>
            <el-form-item :label="t('system.timezone')">
              <el-select v-model="basicForm.timezone" style="width: 240px">
                <el-option label="(GMT+08:00) Asia/Shanghai" value="Asia/Shanghai" />
                <el-option label="(GMT+00:00) Europe/London" value="Europe/London" />
                <el-option label="(GMT-08:00) America/Los_Angeles" value="America/Los_Angeles" />
              </el-select>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="安全配置" name="security">
        <div class="config-section">
          <h3 class="config-section__title">密码策略</h3>
          <el-form :model="securityForm" label-width="160px" class="config-form">
            <el-form-item label="最小密码长度">
              <el-input-number v-model="securityForm.minPasswordLength" :min="6" :max="32" />
            </el-form-item>
            <el-form-item label="密码复杂度">
              <el-checkbox-group v-model="securityForm.passwordRules">
                <el-checkbox value="uppercase">大写字母</el-checkbox>
                <el-checkbox value="lowercase">小写字母</el-checkbox>
                <el-checkbox value="number">数字</el-checkbox>
                <el-checkbox value="symbol">特殊字符</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
            <el-form-item label="密码有效期（天）">
              <el-input-number v-model="securityForm.passwordExpireDays" :min="0" :max="365" />
              <span class="config-form__hint">0 表示不限制</span>
            </el-form-item>
            <el-form-item label="历史密码校验">
              <el-input-number v-model="securityForm.passwordHistoryCount" :min="0" :max="24" />
              <span class="config-form__hint">不能与最近 N 次密码相同</span>
            </el-form-item>
          </el-form>

          <h3 class="config-section__title">登录策略</h3>
          <el-form :model="securityForm" label-width="160px" class="config-form">
            <el-form-item label="会话超时（分钟）">
              <el-input-number v-model="securityForm.sessionTimeout" :min="5" :max="1440" />
            </el-form-item>
            <el-form-item label="登录失败锁定">
              <el-switch v-model="securityForm.loginLockEnabled" />
            </el-form-item>
            <el-form-item v-if="securityForm.loginLockEnabled" label="连续失败次数">
              <el-input-number v-model="securityForm.loginFailThreshold" :min="3" :max="10" />
            </el-form-item>
            <el-form-item v-if="securityForm.loginLockEnabled" label="锁定时长（分钟）">
              <el-input-number v-model="securityForm.lockMinutes" :min="5" :max="120" />
            </el-form-item>
            <el-form-item label="二次验证（2FA）">
              <el-switch v-model="securityForm.mfaEnabled" />
            </el-form-item>
            <el-form-item label="IP 白名单">
              <el-input
                v-model="securityForm.ipWhitelist"
                type="textarea"
                :rows="3"
                placeholder="每行一个 IP 或 CIDR，如：192.168.1.0/24"
              />
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="存储配置" name="storage">
        <div class="config-section">
          <h3 class="config-section__title">对象存储</h3>
          <el-form :model="storageForm" label-width="160px" class="config-form">
            <el-form-item label="存储类型">
              <el-radio-group v-model="storageForm.type">
                <el-radio value="local">本地存储</el-radio>
                <el-radio value="oss">阿里云 OSS</el-radio>
                <el-radio value="cos">腾讯云 COS</el-radio>
                <el-radio value="minio">MinIO</el-radio>
              </el-radio-group>
            </el-form-item>
            <template v-if="storageForm.type !== 'local'">
              <el-form-item label="Endpoint">
                <el-input v-model="storageForm.endpoint" placeholder="https://oss-cn-hangzhou.aliyuncs.com" />
              </el-form-item>
              <el-form-item label="Bucket">
                <el-input v-model="storageForm.bucket" />
              </el-form-item>
              <el-form-item label="AccessKey">
                <el-input v-model="storageForm.accessKey" />
              </el-form-item>
              <el-form-item label="SecretKey">
                <el-input v-model="storageForm.secretKey" type="password" show-password />
              </el-form-item>
              <el-form-item label="自定义域名">
                <el-input v-model="storageForm.cdn" placeholder="可选，如 https://cdn.example.com" />
              </el-form-item>
            </template>
            <el-form-item v-else label="本地路径">
              <el-input v-model="storageForm.localPath" placeholder="/data/agent-platform/files" />
            </el-form-item>
            <el-form-item label="单文件上限">
              <el-input-number v-model="storageForm.maxFileSize" :min="1" :max="1024" />
              <span class="config-form__hint">MB</span>
            </el-form-item>
            <el-form-item label="支持格式">
              <el-checkbox-group v-model="storageForm.allowedTypes">
                <el-checkbox value="pdf">PDF</el-checkbox>
                <el-checkbox value="doc">Word</el-checkbox>
                <el-checkbox value="xls">Excel</el-checkbox>
                <el-checkbox value="ppt">PPT</el-checkbox>
                <el-checkbox value="txt">TXT</el-checkbox>
                <el-checkbox value="md">Markdown</el-checkbox>
                <el-checkbox value="csv">CSV</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="接口配置" name="api">
        <div class="config-section">
          <h3 class="config-section__title">对外接口</h3>
          <el-form :model="apiForm" label-width="160px" class="config-form">
            <el-form-item label="开放 API">
              <el-switch v-model="apiForm.openApiEnabled" />
            </el-form-item>
            <el-form-item v-if="apiForm.openApiEnabled" label="API 前缀">
              <el-input v-model="apiForm.openApiPrefix" placeholder="/open-api" />
            </el-form-item>
            <el-form-item label="鉴权方式">
              <el-select v-model="apiForm.authType" style="width: 200px">
                <el-option label="API Key" value="apikey" />
                <el-option label="Bearer Token" value="bearer" />
                <el-option label="HMAC 签名" value="hmac" />
              </el-select>
            </el-form-item>
            <el-form-item label="QPS 限制">
              <el-input-number v-model="apiForm.qpsLimit" :min="0" :max="10000" />
              <span class="config-form__hint">0 表示不限</span>
            </el-form-item>
            <el-form-item label="请求超时（秒）">
              <el-input-number v-model="apiForm.requestTimeout" :min="5" :max="300" />
            </el-form-item>
            <el-form-item label="CORS 域名">
              <el-input v-model="apiForm.corsDomains" type="textarea" :rows="2" placeholder="每行一个域名，* 表示允许所有" />
            </el-form-item>
          </el-form>

          <h3 class="config-section__title">Webhook 通知</h3>
          <el-form :model="apiForm" label-width="160px" class="config-form">
            <el-form-item label="Webhook">
              <el-switch v-model="apiForm.webhookEnabled" />
            </el-form-item>
            <el-form-item v-if="apiForm.webhookEnabled" label="回调地址">
              <el-input v-model="apiForm.webhookUrl" placeholder="https://..." />
            </el-form-item>
            <el-form-item v-if="apiForm.webhookEnabled" label="触发事件">
              <el-checkbox-group v-model="apiForm.webhookEvents">
                <el-checkbox value="agent.publish">Agent 发布</el-checkbox>
                <el-checkbox value="agent.error">Agent 异常</el-checkbox>
                <el-checkbox value="conversation.end">会话结束</el-checkbox>
                <el-checkbox value="system.alert">系统告警</el-checkbox>
              </el-checkbox-group>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
    </el-tabs>

    <div class="system-config-page__footer">
      <el-button @click="resetConfig">{{ t('common.reset') }}</el-button>
      <el-button type="primary" @click="saveConfig">{{ t('system.saveConfig') }}</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import { getSystemConfig, updateSystemConfig } from '@/api/system'
import { useConfigStore } from '@/stores/config'

const { t } = useI18n()
const activeTab = ref('basic')
const configStore = useConfigStore()

const basicForm = reactive({
  platformName: '智能 Agent 平台',
  slogan: '让 AI 成为你的得力助手',
  locale: 'zh-CN',
  timezone: 'Asia/Shanghai',
})

const securityForm = reactive({
  minPasswordLength: 8,
  passwordRules: ['uppercase', 'lowercase', 'number'],
  passwordExpireDays: 90,
  passwordHistoryCount: 3,
  sessionTimeout: 120,
  loginLockEnabled: true,
  loginFailThreshold: 5,
  lockMinutes: 30,
  mfaEnabled: false,
  ipWhitelist: '',
})

const storageForm = reactive({
  type: 'oss',
  endpoint: 'https://oss-cn-hangzhou.aliyuncs.com',
  bucket: 'agent-platform-files',
  accessKey: '',
  secretKey: '',
  cdn: '',
  localPath: '/data/agent-platform/files',
  maxFileSize: 50,
  allowedTypes: ['pdf', 'doc', 'xls', 'txt', 'md', 'csv'],
})

const apiForm = reactive({
  openApiEnabled: true,
  openApiPrefix: '/open-api',
  authType: 'apikey',
  qpsLimit: 100,
  requestTimeout: 60,
  corsDomains: '*',
  webhookEnabled: false,
  webhookUrl: '',
  webhookEvents: ['agent.publish', 'system.alert'],
})

const resetConfig = () => {
  ElMessage.info(t('common.reset'))
}

const formMap: Record<string, Record<string, any>> = {
  basic: basicForm,
  security: securityForm,
  storage: storageForm,
  api: apiForm,
}

// 数组类型字段（保存时逗号分隔，加载时拆成数组）
const arrayFields: Record<string, string[]> = {
  security: ['passwordRules'],
  storage: ['allowedTypes'],
  api: ['webhookEvents'],
}

const loadConfig = async () => {
  try {
    const categories = await getSystemConfig()
    if (!Array.isArray(categories)) return
    categories.forEach((cat) => {
      const form = formMap[cat.category]
      if (!form || !cat.configs) return
      const arrFields = arrayFields[cat.category] || []
      Object.keys(cat.configs).forEach((key) => {
        if (!(key in form)) return
        const val = cat.configs[key]
        if (arrFields.includes(key)) {
          // 数组字段
          form[key] = val ? val.split(',').map((s: string) => s.trim()).filter(Boolean) : []
        } else if (typeof form[key] === 'number') {
          // 数字字段
          const n = Number(val)
          form[key] = isNaN(n) ? form[key] : n
        } else if (typeof form[key] === 'boolean') {
          // 布尔字段
          form[key] = val === 'true' || val === '1'
        } else {
          form[key] = val
        }
      })
    })
  } catch (e: any) {
    ElMessage.error(t('common.error') + ': ' + (e?.message || ''))
  }
}

onMounted(() => {
  loadConfig()
})

const saveConfig = async () => {
  const form = formMap[activeTab.value]
  if (!form) {
    ElMessage.warning(t('common.noData'))
    return
  }
  const configs: Record<string, string> = {}
  Object.keys(form).forEach((key) => {
    const val = form[key]
    configs[key] = Array.isArray(val) ? val.join(',') : String(val)
  })
  await updateSystemConfig({ category: activeTab.value, configs })
  await configStore.loadBasicConfig()
  // 基础配置保存后，若 locale 变化则同步切换前端 UI 语言
  if (activeTab.value === 'basic' && basicForm.locale !== configStore.locale) {
    configStore.setLocale(basicForm.locale as 'zh-CN' | 'en-US')
  }
  ElMessage.success(t('system.configSaved'))
}
</script>

<style scoped>
.system-config-page { display: flex; flex-direction: column; gap: 16px; }
.system-config-page__tabs { background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 16px 24px; min-height: 600px; }
.config-section { max-width: 720px; }
.config-section__title { font-size: 15px; font-weight: 600; color: var(--color-text-primary); margin: 0 0 16px 0; padding-bottom: 8px; border-bottom: 1px solid var(--color-border); }
.config-section__title:not(:first-child) { margin-top: 32px; }
.config-form__tip { font-size: 12px; color: var(--color-text-secondary); margin-top: 4px; }
.config-form__hint { margin-left: 8px; font-size: 12px; color: var(--color-text-secondary); }
.system-config-page__footer { display: flex; justify-content: flex-end; gap: 8px; padding: 12px 16px; background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); }
</style>
