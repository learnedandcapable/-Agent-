<template>
  <div class="system-role-page">
    <PageContainer :title="t('system.roleTitle')">
      <template #header>
        <el-button type="primary" :icon="Plus" @click="openCreate">{{ t('system.newRole') }}</el-button>
      </template>
    </PageContainer>

    <el-table v-loading="loading" :data="roleList" stripe border>
      <el-table-column prop="name" :label="t('system.roleName')" width="160">
        <template #default="{ row }">
          <div class="role-name">
            <span class="role-name__dot" :style="{ backgroundColor: ROLE_MAP[row.code as RoleCode]?.color || '#64748b' }"></span>
            <span>{{ row.name }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="code" :label="t('system.roleCode')" width="140" />
      <el-table-column :label="t('system.roleDesc')" min-width="240">
        <template #default="{ row }">
          <span>{{ row.description ?? row.desc }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="userCount" :label="t('system.userCount')" width="100" align="center" />
      <el-table-column :label="t('system.permission')" width="120">
        <template #default="{ row }">
          <el-tag size="small" effect="plain">{{ dataScopeMap[row.dataScope] }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column :label="t('system.permission')" width="100" align="center">
        <template #default="{ row }">
          <span class="perm-count">{{ (row.permissions && row.permissions[0] === '*') ? t('common.all') : (row.permissions ? row.permissions.length : 0) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" :label="t('system.createTime')" width="170" />
      <el-table-column :label="t('system.actions')" width="200" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" :disabled="row.code === 'super_admin'" @click="openEdit(row as RoleItem)">{{ t('system.edit') }}</el-button>
          <el-button link type="primary" size="small" @click="openPermission(row as RoleItem)">{{ t('system.editPermission') }}</el-button>
          <el-popconfirm
            :title="t('system.roleConfirmDelete', { name: row.name })"
            :disabled="row.code === 'super_admin' || row.userCount > 0"
            @confirm="deleteRole(row as RoleItem)"
          >
            <template #reference>
              <el-button link type="danger" size="small" :disabled="row.code === 'super_admin' || row.userCount > 0">{{ t('common.delete') }}</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新建/编辑角色 -->
    <el-drawer v-model="formVisible" :title="editing ? t('system.edit') : t('system.newRole')" size="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item :label="t('system.roleName')" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item :label="t('system.roleCode')" prop="code">
          <el-input v-model="form.code" :disabled="editing" placeholder="ops / dev" />
        </el-form-item>
        <el-form-item :label="t('system.roleDesc')" prop="desc">
          <el-input v-model="form.desc" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item :label="t('system.permission')" prop="dataScope">
          <el-radio-group v-model="form.dataScope">
            <el-radio value="all">{{ t('common.all') }}</el-radio>
            <el-radio value="team">{{ t('system.team') }}</el-radio>
            <el-radio value="self">Self</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitForm">{{ t('common.save') }}</el-button>
      </template>
    </el-drawer>

    <!-- 配置权限 -->
    <el-drawer v-model="permissionVisible" :title="t('system.editPermission')" size="520px">
      <div class="perm-panel">
        <div class="perm-panel__role">
          <span class="perm-panel__name">{{ currentRole?.name }}</span>
          <span class="perm-panel__desc">{{ currentRole?.desc }}</span>
        </div>
        <div class="perm-panel__toolbar">
          <el-button size="small" @click="expandAll(true)">{{ t('common.expand') || t('common.all') }}</el-button>
          <el-button size="small" @click="expandAll(false)">{{ t('common.close') }}</el-button>
          <el-checkbox v-model="checkAll" :indeterminate="isIndeterminate" @change="handleCheckAll">{{ t('common.all') }}</el-checkbox>
        </div>
        <el-tree
          ref="treeRef"
          :data="permissionTree"
          node-key="id"
          show-checkbox
          :default-checked-keys="checkedKeys"
          :props="{ label: 'label', children: 'children' }"
          @check="handleTreeCheck"
        >
          <template #default="{ data }">
            <span class="perm-node">
              <span>{{ data.label }}</span>
              <el-tag v-if="data.type === 'menu'" size="small" type="primary" effect="plain">Menu</el-tag>
              <el-tag v-else size="small" type="info" effect="plain">Button</el-tag>
            </span>
          </template>
        </el-tree>
      </div>
      <template #footer>
        <el-button @click="permissionVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="submitPermission">{{ t('common.save') }}</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage, type ElTree, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import { getRoleList, getPermissionTree, createRole, updateRole, deleteRole as deleteRoleApi, getRolePermissionIds, assignRolePermissions } from '@/api/user'
import type { RoleItem, PermissionNode, RoleCode } from '@/domain/user'
import { ROLE_MAP } from '@/domain/user'

const { t } = useI18n()

const loading = ref(false)
const roleList = ref<RoleItem[]>([])
const permissionTree = ref<PermissionNode[]>([])

const dataScopeMap = computed<Record<string, string>>(() => ({ all: t('common.all'), team: t('system.team'), self: 'Self' }))

const loadRoles = async () => {
  loading.value = true
  try {
    roleList.value = await getRoleList()
  } finally {
    loading.value = false
  }
}
const loadPermissions = async () => {
  permissionTree.value = await getPermissionTree()
}
loadRoles()
loadPermissions()

// 新建/编辑
const formVisible = ref(false)
const editing = ref(false)
const formRef = ref<FormInstance>()
const form = reactive({
  id: '',
  name: '',
  code: '',
  desc: '',
  dataScope: 'team' as 'all' | 'team' | 'self',
})
const rules = computed<FormRules>(() => ({
  name: [{ required: true, message: t('system.roleName'), trigger: 'blur' }],
  code: [
    { required: true, message: t('system.roleCode'), trigger: 'blur' },
    { pattern: /^[a-z_]+$/, message: 'a-z / _', trigger: 'blur' },
  ],
  desc: [{ required: true, message: t('system.roleDesc'), trigger: 'blur' }],
}))

const openCreate = () => {
  editing.value = false
  Object.assign(form, { id: '', name: '', code: '', desc: '', dataScope: 'team' })
  formVisible.value = true
}

const openEdit = (row: RoleItem) => {
  editing.value = true
  Object.assign(form, { id: row.id, name: row.name, code: row.code, desc: row.description ?? row.desc, dataScope: row.dataScope })
  formVisible.value = true
}

const submitForm = async () => {
  await formRef.value?.validate()
  if (editing.value) {
    await updateRole({ id: form.id, name: form.name, code: form.code, description: form.desc, dataScope: form.dataScope })
    ElMessage.success(t('common.updateSuccess'))
  } else {
    await createRole({ name: form.name, code: form.code, description: form.desc, dataScope: form.dataScope })
    ElMessage.success(t('common.createSuccess'))
  }
  formVisible.value = false
  loadRoles()
}

const deleteRole = async (row: RoleItem) => {
  await deleteRoleApi(row.id)
  ElMessage.success(t('common.deleteSuccess'))
  loadRoles()
}

// 配置权限
const permissionVisible = ref(false)
const currentRole = ref<RoleItem>()
const treeRef = ref<InstanceType<typeof ElTree>>()
const checkedKeys = ref<string[]>([])
const checkAll = ref(false)
const isIndeterminate = ref(false)

const openPermission = async (row: RoleItem) => {
  currentRole.value = row
  const ids = await getRolePermissionIds(row.id)
  checkedKeys.value = ids
  permissionVisible.value = true
  nextTick(() => {
    treeRef.value?.setCheckedKeys(checkedKeys.value, false)
    updateCheckAllState()
  })
}

const flattenTreeKeys = (nodes: PermissionNode[]): string[] => {
  const keys: string[] = []
  const walk = (list: PermissionNode[]) => {
    list.forEach((n) => {
      if (n.type === 'button') keys.push(n.id as string)
      if (n.children) walk(n.children)
    })
  }
  walk(nodes)
  return keys
}

const flattenAllKeys = (nodes: PermissionNode[]): string[] => {
  const keys: string[] = []
  const walk = (list: PermissionNode[]) => {
    list.forEach((n) => {
      keys.push(n.id as string)
      if (n.children) walk(n.children)
    })
  }
  walk(nodes)
  return keys
}

const expandAll = (expand: boolean) => {
  const nodes = treeRef.value?.getNode(nodes => true) as any
  // 简化：遍历所有 key
  flattenAllKeys(permissionTree.value).forEach((key) => {
    const node = treeRef.value?.getNode(key)
    if (node) node.expanded = expand
  })
}

const handleTreeCheck = () => {
  updateCheckAllState()
}

const updateCheckAllState = () => {
  const allKeys = flattenTreeKeys(permissionTree.value)
  const checked = treeRef.value?.getCheckedKeys() as string[]
  const checkedButtonKeys = checked.filter((k) => allKeys.includes(k))
  checkAll.value = checkedButtonKeys.length === allKeys.length && allKeys.length > 0
  isIndeterminate.value = checkedButtonKeys.length > 0 && checkedButtonKeys.length < allKeys.length
}

const handleCheckAll = (val: any) => {
  const value = typeof val === 'boolean' ? val : (val as any).target?.checked
  if (value) {
    treeRef.value?.setCheckedKeys(flattenAllKeys(permissionTree.value), false)
  } else {
    treeRef.value?.setCheckedKeys([], false)
  }
  updateCheckAllState()
}

const submitPermission = async () => {
  if (!currentRole.value) return
  const keys = treeRef.value?.getCheckedKeys() as string[]
  const halfKeys = treeRef.value?.getHalfCheckedKeys() as string[]
  await assignRolePermissions({ roleId: currentRole.value.id, permissionIds: [...keys, ...halfKeys] })
  ElMessage.success(t('common.saveSuccess'))
  permissionVisible.value = false
}
</script>

<style scoped>
.system-role-page { display: flex; flex-direction: column; gap: 16px; }
.role-name { display: flex; align-items: center; gap: 8px; font-weight: 500; }
.role-name__dot { width: 8px; height: 8px; border-radius: 50%; }
.perm-count { font-weight: 600; color: var(--color-primary); }
.perm-panel { display: flex; flex-direction: column; gap: 12px; }
.perm-panel__role { padding: 12px 16px; background-color: var(--color-bg-page); border-radius: 8px; }
.perm-panel__name { font-size: 16px; font-weight: 600; color: var(--color-text-primary); margin-right: 12px; }
.perm-panel__desc { font-size: 12px; color: var(--color-text-secondary); }
.perm-panel__toolbar { display: flex; align-items: center; gap: 12px; padding: 8px 0; border-bottom: 1px solid var(--color-border); }
.perm-node { display: flex; align-items: center; gap: 8px; }
</style>
