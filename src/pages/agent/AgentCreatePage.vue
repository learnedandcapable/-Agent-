<template>
  <div class="agent-create-page">
    <PageContainer :title="t('agent.createTitle')">
      <template #header>
        <el-button :icon="ArrowLeft" @click="$router.back()">{{ t('common.back') }}</el-button>
      </template>
    </PageContainer>

    <div class="agent-create-page__content">
      <div class="agent-create-page__title">{{ t('agent.selectMethod') }}</div>
      <div class="agent-create-page__methods">
        <div
          class="method-card"
          :class="{ 'is-active': method === 'blank' }"
          @click="method = 'blank'"
        >
          <div class="method-card__icon"><LucideIcon icon-name="SquarePlus" :size="32" /></div>
          <div class="method-card__name">{{ t('agent.blankCreate') }}</div>
          <div class="method-card__desc">{{ t('agent.blankCreateDesc') }}</div>
        </div>
        <div
          class="method-card"
          :class="{ 'is-active': method === 'template' }"
          @click="method = 'template'"
        >
          <div class="method-card__icon"><LucideIcon icon-name="LayoutTemplate" :size="32" /></div>
          <div class="method-card__name">{{ t('agent.templateCreate') }}</div>
          <div class="method-card__desc">{{ t('agent.templateCreateDesc') }}</div>
        </div>
      </div>

      <template v-if="method === 'template'">
        <div class="agent-create-page__title">{{ t('agent.selectTemplate') }}</div>
        <div class="agent-create-page__templates">
          <div
            v-for="tpl in templateOptions"
            :key="tpl.value"
            class="template-card"
            :class="{ 'is-active': template === tpl.value }"
            @click="template = tpl.value"
          >
            <div class="template-card__icon">
              <LucideIcon :icon-name="tpl.icon" :size="24" />
            </div>
            <div class="template-card__name">{{ tpl.label }}</div>
            <div class="template-card__desc">{{ tpl.desc }}</div>
            <el-icon v-if="template === tpl.value" class="template-card__check"><Check /></el-icon>
          </div>
        </div>
      </template>

      <div class="agent-create-page__title">{{ t('agent.basicInfo') }}</div>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 600px">
        <el-form-item :label="t('agent.agentName')" prop="name">
          <el-input v-model="form.name" :placeholder="t('agent.agentNamePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('agent.sceneDesc')" prop="desc">
          <el-input v-model="form.desc" type="textarea" :rows="3" :placeholder="t('agent.sceneDescPlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('agent.tagCategory')" prop="tags">
          <el-select v-model="form.tags" multiple filterable allow-create :placeholder="t('agent.tagPlaceholder')" style="width: 100%">
            <el-option v-for="opt in tagOptions" :key="opt" :label="opt" :value="opt" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('agent.avatar')">
          <el-upload
            :show-file-list="false"
            :auto-upload="false"
            accept="image/*"
            :on-change="handleAvatarChange"
          >
            <el-avatar :size="64" :src="form.avatar" class="agent-create-page__avatar">
              <LucideIcon icon-name="Upload" :size="20" />
            </el-avatar>
          </el-upload>
          <span class="agent-create-page__avatar-tip">{{ t('agent.avatarTip') }}</span>
        </el-form-item>
      </el-form>

      <div class="agent-create-page__actions">
        <el-button @click="$router.back()">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">{{ t('agent.createAndConfig') }}</el-button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, type FormInstance, type FormRules, type UploadFile } from 'element-plus'
import { ArrowLeft, Check } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { createAgent, getAgentTemplateList } from '@/api/agent'
import { AGENT_TEMPLATES } from '@/domain/agent'

const router = useRouter()
const { t } = useI18n()
const formRef = ref<FormInstance>()
const loading = ref(false)

const method = ref<'blank' | 'template'>('blank')
const template = ref<string>('')

const form = reactive({
  name: '',
  desc: '',
  tags: [] as string[],
  avatar: '',
})

const rules = computed<FormRules>(() => ({
  name: [{ required: true, message: t('agent.nameRequired'), trigger: 'blur' }],
  desc: [{ required: true, message: t('agent.sceneRequired'), trigger: 'blur' }],
}))

const tagOptions = computed(() => [
  t('agent.tagOffice'),
  t('agent.tagCustomerService'),
  t('agent.tagData'),
  t('agent.tagContent'),
  t('agent.tagOps'),
  t('agent.tagApproval'),
  t('agent.tagRd'),
  t('agent.tagHr'),
])

// 模板卡片：默认回退到静态模板，优先使用后端模板列表
const templateOptions = ref<Array<{ value: string; label: string; desc: string; icon: string }>>([])

// 模板编码 -> 图标映射
const TEMPLATE_ICON_MAP: Record<string, string> = {
  office: 'Briefcase',
  'customer-service': 'Headphones',
  'data-query': 'Database',
  approval: 'ClipboardCheck',
  content: 'PenTool',
  ops: 'Activity',
}

const loadTemplates = async () => {
  try {
    const list = await getAgentTemplateList()
    if (list && list.length) {
      templateOptions.value = list.map((tpl) => ({
        value: tpl.code,
        label: tpl.name,
        desc: tpl.description,
        icon: TEMPLATE_ICON_MAP[tpl.code] || 'LayoutTemplate',
      }))
      return
    }
  } catch {
    // 接口异常时忽略，使用静态模板兜底
  }
  templateOptions.value = AGENT_TEMPLATES.map((tpl) => ({ ...tpl }))
}

onMounted(loadTemplates)

const handleAvatarChange = (file: UploadFile) => {
  if (!file.raw) return
  if (file.raw.size > 2 * 1024 * 1024) {
    ElMessage.warning(t('agent.avatarTooLarge'))
    return
  }
  const reader = new FileReader()
  reader.onload = (e) => {
    form.avatar = e.target?.result as string
  }
  reader.readAsDataURL(file.raw)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  if (method.value === 'template' && !template.value) {
    ElMessage.warning(t('agent.selectTemplateRequired'))
    return
  }
  loading.value = true
  try {
    const res = await createAgent({
      name: form.name,
      desc: form.desc,
      tags: form.tags,
      avatar: form.avatar,
      scene: template.value || 'office',
      // 选择模板时传入模板编码，后端据此预置角色/能力/参数配置
      template: method.value === 'template' ? template.value : undefined,
    } as any)
    ElMessage.success(t('agent.createSuccess'))
    router.push(`/agent/config/${res}`)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.agent-create-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.agent-create-page__content {
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 24px;
}

.agent-create-page__title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 24px 0 12px;
}

.agent-create-page__title:first-child {
  margin-top: 0;
}

.agent-create-page__methods {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.method-card {
  border: 2px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 24px;
  cursor: pointer;
  transition: all 0.2s;
  text-align: center;
}

.method-card:hover {
  border-color: var(--color-primary);
}

.method-card.is-active {
  border-color: var(--color-primary);
  background-color: var(--color-primary-light);
}

.method-card__icon {
  color: var(--color-primary);
  margin-bottom: 12px;
}

.method-card__name {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 4px;
}

.method-card__desc {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.agent-create-page__templates {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.template-card {
  position: relative;
  border: 2px solid var(--color-border);
  border-radius: var(--radius-md);
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.template-card:hover {
  border-color: var(--color-primary);
}

.template-card.is-active {
  border-color: var(--color-primary);
  background-color: var(--color-primary-light);
}

.template-card__icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  background-color: var(--color-primary-light);
  color: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 10px;
}

.template-card__name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 4px;
}

.template-card__desc {
  font-size: 12px;
  color: var(--color-text-secondary);
  line-height: 1.5;
}

.template-card__check {
  position: absolute;
  top: 10px;
  right: 10px;
  color: var(--color-primary);
}

.agent-create-page__avatar {
  background: linear-gradient(135deg, #2563eb, #06b6d4);
  color: #fff;
  cursor: pointer;
}

.agent-create-page__avatar-tip {
  margin-left: 12px;
  font-size: 12px;
  color: var(--color-text-secondary);
}

.agent-create-page__actions {
  margin-top: 32px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
