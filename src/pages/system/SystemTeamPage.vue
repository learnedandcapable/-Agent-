<template>
  <div class="system-team-page">
    <PageContainer :title="t('system.teamTitle')">
      <template #header>
        <el-button type="primary" :icon="Plus" @click="openCreate">{{ t('system.newTeam') }}</el-button>
      </template>
    </PageContainer>

    <el-table v-loading="loading" :data="list" stripe border style="width: 100%">
      <el-table-column prop="name" :label="t('system.teamName')" min-width="160">
        <template #default="{ row }">
          <div class="team-cell">
            <el-avatar :size="36" class="team-cell__avatar">{{ row.name.charAt(0) }}</el-avatar>
            <span class="team-cell__name">{{ row.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="description" :label="t('system.teamDesc')" min-width="260" show-overflow-tooltip />
      <el-table-column :label="t('system.teamMemberCount')" width="120" align="center">
        <template #default="{ row }">
          <el-tag size="small" round>{{ row.memberCount }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" :label="t('common.createTime')" width="170" />
      <el-table-column :label="t('system.actions')" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openEdit(row as TeamItem)">{{ t('system.edit') }}</el-button>
          <el-popconfirm :title="t('system.confirmDeleteTeam', { name: row.name })" @confirm="handleDelete(row as TeamItem)">
            <template #reference>
              <el-button link type="danger" size="small">{{ t('common.delete') }}</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新建/编辑团队 -->
    <el-drawer v-model="formVisible" :title="editing ? t('system.edit') : t('system.newTeam')" size="420px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item :label="t('system.teamName')" prop="name">
          <el-input v-model="form.name" maxlength="30" show-word-limit />
        </el-form-item>
        <el-form-item :label="t('system.teamDesc')" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitForm">{{ t('common.save') }}</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import { getTeamList, createTeam, updateTeam, deleteTeam } from '@/api/user'
import type { TeamItem } from '@/domain/user'

defineOptions({ name: 'SystemTeamPage' })

const { t } = useI18n()

const loading = ref(false)
const list = ref<TeamItem[]>([])

const load = async () => {
  loading.value = true
  try {
    list.value = await getTeamList()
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
  description: '',
})
const rules = computed<FormRules>(() => ({
  name: [
    { required: true, message: t('system.teamNameRequired'), trigger: 'blur' },
    { max: 30, message: '≤ 30', trigger: 'blur' },
  ],
}))

const openCreate = () => {
  editing.value = false
  Object.assign(form, { id: '', name: '', description: '' })
  formVisible.value = true
}

const openEdit = (row: TeamItem) => {
  editing.value = true
  Object.assign(form, { id: row.id, name: row.name, description: row.description })
  formVisible.value = true
}

const submitForm = async () => {
  await formRef.value?.validate()
  if (editing.value) {
    await updateTeam({ id: form.id, name: form.name, description: form.description })
    ElMessage.success(t('common.updateSuccess'))
  } else {
    await createTeam({ name: form.name, description: form.description })
    ElMessage.success(t('common.createSuccess'))
  }
  formVisible.value = false
  load()
}

const handleDelete = async (row: TeamItem) => {
  await deleteTeam(row.id)
  ElMessage.success(t('common.deleteSuccess'))
  load()
}
</script>

<style scoped>
.system-team-page { display: flex; flex-direction: column; gap: 16px; }
.team-cell { display: flex; align-items: center; gap: 10px; }
.team-cell__avatar { background-color: var(--color-primary); color: #fff; font-weight: 600; }
.team-cell__name { font-weight: 600; color: var(--color-text-primary); }
</style>
