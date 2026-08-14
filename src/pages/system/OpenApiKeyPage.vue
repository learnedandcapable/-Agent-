<template>
  <div class="open-api-key-page">
    <PageContainer :title="t('openapi.title')">
      <template #header>
        <el-button type="primary" :icon="Plus" @click="openCreate">{{ t('openapi.newKey') }}</el-button>
      </template>
    </PageContainer>

    <!-- 使用说明 -->
    <el-alert type="info" :closable="false" show-icon>
      <template #title>
        <span>{{ t('openapi.usageTip') }}：</span>
        <el-tag size="small" effect="plain">X-API-Key: &lt;your-key&gt;</el-tag>
        <span class="open-api-key-page__endpoint">POST /open-api/agent/chat</span>
        <span class="open-api-key-page__endpoint">GET /open-api/agent/status</span>
      </template>
    </el-alert>

    <el-table v-loading="loading" :data="list" stripe border style="width: 100%">
      <el-table-column prop="name" :label="t('openapi.keyName')" min-width="150" />
      <el-table-column :label="t('openapi.apiKey')" min-width="180">
        <template #default="{ row }">
          <el-tag size="small" effect="plain" class="open-api-key-page__mask">{{ row.apiKeyMask }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="appId" :label="t('openapi.appId')" width="120">
        <template #default="{ row }">{{ row.appId || '-' }}</template>
      </el-table-column>
      <el-table-column :label="t('openapi.qpsLimit')" width="110" align="center">
        <template #default="{ row }">{{ row.qpsLimit > 0 ? row.qpsLimit : t('common.all') }}</template>
      </el-table-column>
      <el-table-column :label="t('openapi.dailyLimit')" width="110" align="center">
        <template #default="{ row }">{{ row.dailyLimit > 0 ? row.dailyLimit : t('common.noLimit') }}</template>
      </el-table-column>
      <el-table-column :label="t('openapi.status')" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 'enabled' ? 'success' : 'info'" size="small">
            {{ row.status === 'enabled' ? t('openapi.statusEnabled') : t('openapi.statusDisabled') }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column :label="t('openapi.expireTime')" width="160">
        <template #default="{ row }">{{ row.expireTime || t('openapi.neverExpire') }}</template>
      </el-table-column>
      <el-table-column prop="creatorName" :label="t('openapi.creator')" width="120" />
      <el-table-column prop="createTime" :label="t('common.createTime')" width="170" />
      <el-table-column :label="t('common.actions')" width="230" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openEdit(row as OpenApiKeyItem)">{{ t('common.edit') }}</el-button>
          <el-button link type="warning" size="small" @click="handleRegenerate(row as OpenApiKeyItem)">{{ t('openapi.regenerate') }}</el-button>
          <el-button link :type="row.status === 'enabled' ? 'danger' : 'success'" size="small" @click="handleToggle(row as OpenApiKeyItem)">
            {{ row.status === 'enabled' ? t('openapi.disable') : t('openapi.enable') }}
          </el-button>
          <el-popconfirm :title="t('openapi.confirmDelete', { name: row.name })" @confirm="handleDelete(row as OpenApiKeyItem)">
            <template #reference>
              <el-button link type="danger" size="small">{{ t('common.delete') }}</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新建/编辑 -->
    <el-drawer v-model="formVisible" :title="editing ? t('openapi.editKey') : t('openapi.newKey')" size="420px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item :label="t('openapi.keyName')" prop="name">
          <el-input v-model="form.name" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item :label="t('openapi.appId')">
          <el-input v-model="form.appId" :placeholder="t('openapi.appIdPlaceholder')" maxlength="50" />
        </el-form-item>
        <el-form-item :label="t('openapi.qpsLimit')">
          <el-input-number v-model="form.qpsLimit" :min="0" :max="100000" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item :label="t('openapi.dailyLimit')">
          <el-input-number v-model="form.dailyLimit" :min="0" :max="10000000" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item :label="t('openapi.expireDays')">
          <el-input-number v-model="form.expireDays" :min="0" :max="3650" controls-position="right" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitForm">{{ t('common.save') }}</el-button>
      </template>
    </el-drawer>

    <!-- 明文 Key 展示（仅一次） -->
    <el-dialog v-model="keyVisible" :title="t('openapi.keyGenerated')" width="520px" :close-on-click-modal="false">
      <el-alert type="warning" :closable="false" show-icon>
        {{ t('openapi.keySaveTip') }}
      </el-alert>
      <div class="open-api-key-page__plain">
        <el-input :model-value="plainKey" readonly>
          <template #append>
            <el-button :icon="CopyDocument" @click="copyKey">{{ t('common.copy') }}</el-button>
          </template>
        </el-input>
      </div>
      <div class="open-api-key-page__usage">
        <div class="open-api-key-page__usage-title">{{ t('openapi.usageTitle') }}</div>
        <pre class="open-api-key-page__usage-code">{{ usageCode }}</pre>
      </div>
      <template #footer>
        <el-button type="primary" @click="keyVisible = false">{{ t('common.confirm') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, CopyDocument } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import {
  getOpenApiKeyList,
  createOpenApiKey,
  updateOpenApiKey,
  deleteOpenApiKey,
  toggleOpenApiKeyStatus,
  regenerateOpenApiKey,
  type OpenApiKeyItem,
} from '@/api/openapi'

defineOptions({ name: 'OpenApiKeyPage' })

const { t } = useI18n()

const loading = ref(false)
const list = ref<OpenApiKeyItem[]>([])

const load = async () => {
  loading.value = true
  try {
    list.value = await getOpenApiKeyList()
  } finally {
    loading.value = false
  }
}
load()

// 新建/编辑
const formVisible = ref(false)
const editing = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({
  id: '',
  name: '',
  appId: '',
  qpsLimit: 100,
  dailyLimit: 0,
  expireDays: 0,
})
const rules = computed<FormRules>(() => ({
  name: [
    { required: true, message: t('openapi.nameRequired'), trigger: 'blur' },
    { max: 50, message: '≤ 50', trigger: 'blur' },
  ],
}))

const openCreate = () => {
  editing.value = false
  Object.assign(form, { id: '', name: '', appId: '', qpsLimit: 100, dailyLimit: 0, expireDays: 0 })
  formVisible.value = true
}

const openEdit = (row: OpenApiKeyItem) => {
  editing.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    appId: row.appId || '',
    qpsLimit: row.qpsLimit || 100,
    dailyLimit: row.dailyLimit || 0,
    expireDays: 0,
  })
  formVisible.value = true
}

const submitForm = async () => {
  await formRef.value?.validate()
  const payload = {
    name: form.name,
    appId: form.appId || undefined,
    qpsLimit: form.qpsLimit,
    dailyLimit: form.dailyLimit,
    expireDays: form.expireDays,
  }
  if (editing.value) {
    await updateOpenApiKey({ id: form.id, ...payload })
    ElMessage.success(t('common.updateSuccess'))
    formVisible.value = false
    load()
  } else {
    const result = await createOpenApiKey(payload)
    formVisible.value = false
    showKey(result.id, result.key)
    load()
  }
}

const handleToggle = async (row: OpenApiKeyItem) => {
  await toggleOpenApiKeyStatus(row.id)
  ElMessage.success(t('common.operationSuccess'))
  load()
}

const handleDelete = async (row: OpenApiKeyItem) => {
  await deleteOpenApiKey(row.id)
  ElMessage.success(t('common.deleteSuccess'))
  load()
}

const handleRegenerate = async (row: OpenApiKeyItem) => {
  try {
    await ElMessageBox.confirm(t('openapi.confirmRegenerate', { name: row.name }), t('common.warning'), {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      type: 'warning',
    })
  } catch {
    return
  }
  const result = await regenerateOpenApiKey(row.id)
  showKey(result.id, result.key)
  load()
}

// 明文 Key 展示
const keyVisible = ref(false)
const plainKey = ref('')
const generatedKeyId = ref('')

const showKey = (id: string, key: string) => {
  generatedKeyId.value = id
  plainKey.value = key
  keyVisible.value = true
}

const copyKey = async () => {
  try {
    await navigator.clipboard.writeText(plainKey.value)
    ElMessage.success(t('common.operationSuccess'))
  } catch {
    ElMessage.error(t('common.operationFail'))
  }
}

const usageCode = computed(() => {
  const key = plainKey.value || 'YOUR_API_KEY'
  return [
    `# Agent 对话`,
    `curl -X POST http://localhost:8080/open-api/agent/chat \\`,
    `  -H "X-API-Key: ${key}" \\`,
    `  -H "Content-Type: application/json" \\`,
    `  -d '{"agentId": "1", "message": "你好"}'`,
    ``,
    `# Agent 状态查询`,
    `curl "http://localhost:8080/open-api/agent/status?agentId=1" \\`,
    `  -H "X-API-Key: ${key}"`,
  ].join('\n')
})
</script>

<style scoped>
.open-api-key-page { display: flex; flex-direction: column; gap: 16px; }
.open-api-key-page__endpoint { margin-left: 12px; font-family: var(--font-mono, monospace); font-size: 12px; color: var(--color-text-secondary); }
.open-api-key-page__mask { font-family: var(--font-mono, monospace); }
.open-api-key-page__plain { margin-top: 12px; }
.open-api-key-page__usage { margin-top: 16px; }
.open-api-key-page__usage-title { font-size: 13px; font-weight: 600; color: var(--color-text-primary); margin-bottom: 8px; }
.open-api-key-page__usage-code { background-color: var(--color-bg-subtle, #f5f5f5); border: 1px solid var(--color-border); border-radius: var(--radius-md, 6px); padding: 12px; font-size: 12px; line-height: 1.6; overflow: auto; white-space: pre-wrap; word-break: break-all; }
</style>
