<template>
  <div class="plugin-detail-page">
    <PageContainer :title="plugin?.name || t('plugin.detail')">
      <template #header>
        <div style="display: flex; gap: 8px">
          <el-button :icon="ArrowLeft" @click="$router.back()">{{ t('common.back') }}</el-button>
          <el-button type="primary" @click="testVisible = true">
            <LucideIcon icon-name="Play" :size="14" />
            <span style="margin-left: 4px">{{ t('plugin.onlineTest') }}</span>
          </el-button>
        </div>
      </template>
    </PageContainer>

    <div v-if="plugin" class="plugin-detail-page__body">
      <el-tabs v-model="activeTab">
        <el-tab-pane :label="t('plugin.basicConfig')" name="basic">
          <el-form :model="plugin" label-width="100px" style="max-width: 640px">
            <el-form-item :label="t('plugin.pluginName')"><el-input v-model="plugin.name" /></el-form-item>
            <el-form-item :label="t('plugin.pluginDesc')"><el-input v-model="plugin.desc" type="textarea" :rows="2" /></el-form-item>
            <el-form-item :label="t('plugin.category')"><el-input v-model="plugin.category" /></el-form-item>
            <el-form-item :label="t('plugin.requestMethod')"><el-input v-model="plugin.method" /></el-form-item>
            <el-form-item :label="t('plugin.requestUrl')"><el-input v-model="plugin.url" /></el-form-item>
            <el-form-item :label="t('plugin.timeout')"><el-input-number v-model="plugin.timeout" :min="1" :max="120" /> s</el-form-item>
            <el-form-item :label="t('common.status')"><el-switch v-model="plugin.status" active-value="enabled" inactive-value="disabled" /></el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane :label="t('plugin.inputParams')" name="input">
          <el-table :data="plugin.inputParams" border>
            <el-table-column :label="t('plugin.paramKey')" prop="key" />
            <el-table-column :label="t('plugin.paramName')" prop="name" />
            <el-table-column :label="t('plugin.type')" prop="type" width="100" />
            <el-table-column :label="t('plugin.required')" prop="required" width="80">
              <template #default="{ row }">{{ row.required ? t('common.yes') : t('common.no') }}</template>
            </el-table-column>
            <el-table-column :label="t('plugin.pluginDesc')" prop="desc" />
            <el-table-column :label="t('plugin.defaultValue')" prop="defaultValue" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane :label="t('plugin.outputParams')" name="output">
          <el-table :data="plugin.outputParams" border>
            <el-table-column :label="t('plugin.paramKey')" prop="key" />
            <el-table-column :label="t('plugin.paramName')" prop="name" />
            <el-table-column :label="t('plugin.type')" prop="type" width="100" />
            <el-table-column :label="t('plugin.required')" prop="required" width="80">
              <template #default="{ row }">{{ row.required ? t('common.yes') : t('common.no') }}</template>
            </el-table-column>
            <el-table-column :label="t('plugin.pluginDesc')" prop="desc" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane :label="t('plugin.callLogs')" name="logs">
          <el-table :data="logs" border v-loading="logsLoading">
            <el-table-column :label="t('plugin.time')" prop="createTime" width="160" />
            <el-table-column label="Agent" prop="agentName" width="160" />
            <el-table-column :label="t('plugin.input')" prop="input" show-overflow-tooltip />
            <el-table-column :label="t('plugin.output')" prop="output" show-overflow-tooltip />
            <el-table-column :label="t('common.status')" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 'success' ? 'success' : 'danger'" size="small">{{ row.status === 'success' ? t('common.success') : t('common.fail') }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="t('plugin.latency')" width="100">
              <template #default="{ row }">{{ row.latency }}ms</template>
            </el-table-column>
            <el-table-column :label="t('plugin.errorMsg')" prop="errorMsg" show-overflow-tooltip width="200">
              <template #default="{ row }">
                <span v-if="row.errorMsg" class="plugin-detail__error">{{ row.errorMsg }}</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>

      <div class="plugin-detail-page__footer">
        <el-button type="primary" @click="handleSave">{{ t('knowledge.saveConfig') }}</el-button>
      </div>
    </div>

    <!-- 测试抽屉 -->
    <el-drawer v-model="testVisible" :title="t('plugin.onlineTest')" size="520px">
      <div class="plugin-test">
        <el-form label-position="top">
          <el-form-item v-for="p in plugin?.inputParams" :key="p.key" :label="`${p.name} (${p.key})`">
            <el-input v-model="testForm[p.key]" :placeholder="p.desc" />
          </el-form-item>
        </el-form>
        <el-button type="primary" :loading="testing" @click="runTest">{{ t('plugin.executeInvoke') }}</el-button>
        <div v-if="testResult" class="plugin-test__result">
          <div class="plugin-test__result-title">
            <el-tag :type="testResult.status === 'success' ? 'success' : 'danger'" size="small" style="margin-right: 8px">{{ testResult.status === 'success' ? t('common.success') : t('common.fail') }}</el-tag>
            {{ t('plugin.latency') }}: {{ testResult.latency }}ms
          </div>
          <div v-if="testResult.errorMsg" class="plugin-test__result-error">{{ testResult.errorMsg }}</div>
          <pre>{{ testResult.output || '{}' }}</pre>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { getPluginList, getPluginLogs, updatePlugin, debugPlugin } from '@/api/plugin'
import type { PluginInvokeResult } from '@/api/plugin'
import type { PluginItem, PluginLog } from '@/domain/plugin'

const { t } = useI18n()

const route = useRoute()
const id = String(route.params.id)
const activeTab = ref('basic')
const plugin = ref<PluginItem | null>(null)

const load = async () => {
  const res = await getPluginList({ page: 1, pageSize: 100 })
  plugin.value = res.list.find((p) => p.id === id) || null
}
load()

const handleSave = async () => {
  if (!plugin.value) return
  const p = plugin.value
  await updatePlugin({
    id: p.id,
    name: p.name,
    description: p.desc,
    category: p.category,
    method: p.method,
    url: p.url,
    timeoutSec: p.timeout,
    status: p.status,
    headers: JSON.stringify(p.headers || {}),
    inputParams: JSON.stringify(p.inputParams || []),
    outputParams: JSON.stringify(p.outputParams || []),
  })
  ElMessage.success(t('knowledge.configSaved'))
}

// 日志
const logs = ref<PluginLog[]>([])
const logsLoading = ref(false)
const loadLogs = async () => {
  logsLoading.value = true
  try {
    const res = await getPluginLogs({ page: 1, pageSize: 20, pluginId: id })
    logs.value = res.list
  } finally {
    logsLoading.value = false
  }
}
loadLogs()

// 测试
const testVisible = ref(false)
const testForm = reactive<Record<string, any>>({})
const testing = ref(false)
const testResult = ref<PluginInvokeResult | null>(null)

const runTest = async () => {
  testing.value = true
  testResult.value = null
  try {
    testResult.value = await debugPlugin({ pluginId: id, params: { ...testForm } })
    if (testResult.value?.status === 'success') {
      ElMessage.success(t('plugin.invokeSuccess'))
    } else {
      ElMessage.error(t('plugin.invokeFail'))
    }
    loadLogs()
  } catch (e: any) {
    ElMessage.error(e?.msg || e?.message || t('plugin.invokeFail'))
  } finally {
    testing.value = false
  }
}
</script>

<style scoped>
.plugin-detail-page { display: flex; flex-direction: column; gap: 16px; }
.plugin-detail-page__body { background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 20px; }
.plugin-detail__error { color: var(--color-danger); font-size: 12px; }
.plugin-detail-page__footer { margin-top: 24px; padding-top: 16px; border-top: 1px solid var(--color-border); }
.plugin-test { display: flex; flex-direction: column; gap: 16px; }
.plugin-test__result { background-color: var(--color-bg); border-radius: 6px; padding: 12px; }
.plugin-test__result-title { font-weight: 600; margin-bottom: 8px; font-size: 13px; display: flex; align-items: center; }
.plugin-test__result-error { color: var(--color-danger); font-size: 12px; margin-bottom: 8px; }
.plugin-test__result pre { margin: 0; font-size: 12px; white-space: pre-wrap; word-break: break-all; }
</style>
