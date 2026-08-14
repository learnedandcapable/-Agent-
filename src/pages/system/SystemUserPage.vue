<template>
  <div class="system-user-page">
    <PageContainer :title="t('system.userTitle')">
      <template #header>
        <el-button type="primary" :icon="Plus" @click="openCreate">{{ t('system.newUser') }}</el-button>
      </template>
    </PageContainer>

    <div class="system-user-page__filter">
      <el-input
        v-model="query.keyword"
        :placeholder="t('system.searchPlaceholder')"
        clearable
        :prefix-icon="Search"
        style="width: 240px"
        @keyup.enter="handleSearch"
        @clear="handleSearch"
      />
      <el-select v-model="query.roleCode" :placeholder="t('system.role')" clearable style="width: 160px" @change="handleSearch">
        <el-option :label="t('common.all')" value="" />
        <el-option v-for="r in roleList" :key="r.code" :label="r.name" :value="r.code" />
      </el-select>
      <el-select v-model="query.teamId" :placeholder="t('system.team')" clearable style="width: 160px" @change="handleSearch">
        <el-option :label="t('common.all')" value="" />
        <el-option v-for="t in teamList" :key="t.id" :label="t.name" :value="t.id" />
      </el-select>
      <el-select v-model="query.status" :placeholder="t('system.status')" clearable style="width: 120px" @change="handleSearch">
        <el-option :label="t('common.all')" value="" />
        <el-option :label="t('system.statusEnabled')" value="enabled" />
        <el-option :label="t('system.statusDisabled')" value="disabled" />
      </el-select>
      <el-button @click="handleReset">{{ t('common.reset') }}</el-button>
    </div>

    <el-table v-loading="loading" :data="filteredList" stripe border style="width: 100%">
      <el-table-column :label="t('system.username')" min-width="200">
        <template #default="{ row }">
          <div class="user-cell">
            <el-avatar :size="36" :src="row.avatar">{{ row.nickname.charAt(0) }}</el-avatar>
            <div class="user-cell__info">
              <div class="user-cell__name">{{ row.nickname }}</div>
              <div class="user-cell__account">@{{ row.username }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column :label="t('system.role')" width="140">
        <template #default="{ row }">
          <el-tag :color="ROLE_MAP[row.roleCode].color" effect="dark" size="small" round>{{ row.roleName }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="teamName" :label="t('system.team')" width="140" />
      <el-table-column :label="t('system.email')" min-width="200">
        <template #default="{ row }">
          <div class="contact-cell">
            <div>{{ maskEmail(row.email) }}</div>
            <div class="contact-cell__phone">{{ maskPhone(row.phone) }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column :label="t('system.status')" width="100">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status === 'enabled'"
            @change="(v: boolean) => toggleStatus(row as UserItem, v)"
          />
        </template>
      </el-table-column>
      <el-table-column :label="t('common.createTime')" width="170">
        <template #default="{ row }">
          <span :title="row.lastLoginTime">{{ formatFromNow(row.lastLoginTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" :label="t('system.createTime')" width="170" />
      <el-table-column :label="t('system.actions')" width="240" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openEdit(row as UserItem)">{{ t('system.edit') }}</el-button>
          <el-button link type="primary" size="small" @click="openRoleAssign(row as UserItem)">{{ t('system.role') }}</el-button>
          <el-popconfirm :title="t('system.resetPassword') + '？'" @confirm="resetPassword(row as UserItem)">
            <template #reference>
              <el-button link type="warning" size="small">{{ t('system.resetPassword') }}</el-button>
            </template>
          </el-popconfirm>
          <el-popconfirm :title="t('common.confirmDelete')" @confirm="handleDelete(row as UserItem)" :disabled="row.username === 'admin'">
            <template #reference>
              <el-button link type="danger" size="small" :disabled="row.username === 'admin'">{{ t('common.delete') }}</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="system-user-page__pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        background
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>

    <!-- 新建/编辑用户 -->
    <el-drawer v-model="formVisible" :title="editing ? t('system.edit') : t('system.newUser')" size="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item :label="t('system.username')" prop="username">
          <el-input v-model="form.username" :disabled="editing" placeholder="4-20" />
        </el-form-item>
        <el-form-item :label="t('system.nickname')" prop="nickname">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item v-if="!editing" :label="t('login.password')" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="≥ 8" />
        </el-form-item>
        <el-form-item :label="t('system.email')" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item :label="t('system.phone')" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item :label="t('system.team')" prop="teamId">
          <el-select v-model="form.teamId" style="width: 100%">
            <el-option v-for="t in teamList" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!editing" :label="t('system.role')" prop="roleId">
          <el-select v-model="form.roleId" style="width: 100%">
            <el-option v-for="r in roleList" :key="r.id" :label="r.name" :value="r.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitForm">{{ t('common.save') }}</el-button>
      </template>
    </el-drawer>

    <!-- 分配角色 -->
    <el-dialog v-model="roleAssignVisible" :title="t('system.role')" width="420px">
      <div class="role-assign">
        <div class="role-assign__user">{{ currentUser?.nickname }} (@{{ currentUser?.username }})</div>
        <el-radio-group v-model="assignRoleCode" class="role-assign__group">
          <el-radio v-for="r in roleList" :key="r.code" :value="r.code" border>
            {{ r.name }}
            <span class="role-assign__desc">{{ r.desc }}</span>
          </el-radio>
        </el-radio-group>
      </div>
      <template #footer>
        <el-button @click="roleAssignVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitRoleAssign">{{ t('common.confirm') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import { useTable } from '@/composables/useTable'
import { getUserList, getRoleList, getTeamList, createUser, updateUser, toggleUserStatus, deleteUser, resetUserPassword, assignUserRole } from '@/api/user'
import type { UserItem, RoleItem, TeamItem, RoleCode } from '@/domain/user'
import { ROLE_MAP } from '@/domain/user'
import { maskPhone, maskEmail, formatFromNow } from '@/utils/format'

const { t } = useI18n()

const roleList = ref<RoleItem[]>([])
const teamList = ref<TeamItem[]>([])

const { loading, list, total, query, load, handleSearch, handleReset, handlePageChange, handleSizeChange } = useTable<
  UserItem,
  any
>({
  query: { page: 1, pageSize: 10, keyword: '', roleCode: '', teamId: '', status: '' },
  fetchData: (q) => getUserList(q),
})

// 前端再次过滤（mock 数据未按 roleCode/teamId/status 过滤）
const filteredList = computed(() => {
  return list.value.filter((u) => {
    if (query.roleCode && u.roleCode !== query.roleCode) return false
    if (query.teamId && u.teamId !== query.teamId) return false
    if (query.status && u.status !== query.status) return false
    return true
  })
})

// 初始化下拉数据
;(async () => {
  const [r, t] = await Promise.all([getRoleList(), getTeamList()])
  roleList.value = r
  teamList.value = t
})()

// 新建/编辑
const formVisible = ref(false)
const editing = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({
  id: '',
  username: '',
  nickname: '',
  password: '',
  email: '',
  phone: '',
  teamId: '',
  roleId: '',
})
const rules = computed<FormRules>(() => ({
  username: [
    { required: true, message: t('system.username'), trigger: 'blur' },
    { min: 4, max: 20, message: '4-20', trigger: 'blur' },
  ],
  nickname: [{ required: true, message: t('system.nickname'), trigger: 'blur' }],
  password: [{ required: true, min: 8, message: '≥ 8', trigger: 'blur' }],
  email: [{ type: 'email', message: t('system.email'), trigger: 'blur' }],
}))

const openCreate = () => {
  editing.value = false
  Object.assign(form, { id: '', username: '', nickname: '', password: '', email: '', phone: '', teamId: '', roleId: '' })
  formVisible.value = true
}

const openEdit = (row: UserItem) => {
  editing.value = true
  Object.assign(form, { id: row.id, username: row.username, nickname: row.nickname, password: '', email: row.email, phone: row.phone, teamId: row.teamId })
  formVisible.value = true
}

const submitForm = async () => {
  await formRef.value?.validate()
  if (editing.value) {
    await updateUser({ id: form.id, nickname: form.nickname, email: form.email, phone: form.phone, teamId: form.teamId })
    ElMessage.success(t('common.updateSuccess'))
  } else {
    await createUser(form)
    ElMessage.success(t('common.createSuccess'))
  }
  formVisible.value = false
  load()
}

const toggleStatus = async (row: UserItem, enabled: boolean) => {
  await toggleUserStatus(row.id)
  row.status = enabled ? 'enabled' : 'disabled'
  ElMessage.success(`${row.nickname} ${enabled ? t('common.enable') : t('common.disable')}`)
}

const resetPassword = async (row: UserItem) => {
  await resetUserPassword(row.id, '12345678')
  ElMessage.success(t('system.resetPasswordSuccess'))
}

const handleDelete = async (row: UserItem) => {
  await deleteUser(row.id)
  ElMessage.success(t('common.deleteSuccess'))
  load()
}

// 分配角色
const roleAssignVisible = ref(false)
const currentUser = ref<UserItem>()
const assignRoleCode = ref<RoleCode>('user')

const openRoleAssign = (row: UserItem) => {
  currentUser.value = row
  assignRoleCode.value = row.roleCode
  roleAssignVisible.value = true
}

const submitRoleAssign = async () => {
  if (!currentUser.value) return
  const role = roleList.value.find((r) => r.code === assignRoleCode.value)
  if (!role) return
  await assignUserRole(currentUser.value.id, [role.id])
  currentUser.value.roleCode = role.code
  currentUser.value.roleName = role.name
  ElMessage.success(t('common.operationSuccess'))
  roleAssignVisible.value = false
}
</script>

<style scoped>
.system-user-page { display: flex; flex-direction: column; gap: 16px; }
.system-user-page__filter { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 12px 16px; }
.system-user-page__pager { display: flex; justify-content: flex-end; }
.user-cell { display: flex; align-items: center; gap: 10px; }
.user-cell__info { display: flex; flex-direction: column; }
.user-cell__name { font-weight: 600; color: var(--color-text-primary); }
.user-cell__account { font-size: 12px; color: var(--color-text-secondary); }
.contact-cell { font-size: 13px; color: var(--color-text-secondary); }
.contact-cell__phone { margin-top: 2px; }
.role-assign__user { padding: 8px 12px; background-color: var(--color-bg-page); border-radius: 6px; margin-bottom: 12px; font-weight: 500; }
.role-assign__group { display: flex; flex-direction: column; gap: 8px; }
.role-assign__desc { display: block; font-size: 12px; color: var(--color-text-secondary); margin-top: 4px; font-weight: normal; }
</style>
