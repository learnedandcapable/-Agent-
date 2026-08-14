<template>
  <div class="knowledge-detail-page">
    <PageContainer :title="kb?.name || t('knowledge.detailTitle')">
      <template #header>
        <el-button :icon="ArrowLeft" @click="$router.back()">{{ t('common.back') }}</el-button>
      </template>
    </PageContainer>

    <div v-if="kb" class="knowledge-detail-page__body">
      <el-tabs v-model="activeTab">
        <el-tab-pane :label="t('knowledge.fileList')" name="files">
          <div class="kb-files__toolbar">
            <el-upload
              :show-file-list="false"
              :auto-upload="true"
              :multiple="true"
              accept=".pdf,.docx,.xlsx,.txt,.md"
              :http-request="handleUpload"
            >
              <el-button type="primary" :icon="Upload">{{ t('knowledge.uploadFile') }}</el-button>
            </el-upload>
            <el-button :icon="Link" @click="urlDialogVisible = true">{{ t('knowledge.inputUrl') }}</el-button>
            <el-button :icon="EditPen" @click="textDialogVisible = true">{{ t('knowledge.inputText') }}</el-button>
            <el-button type="danger" plain :icon="Delete" :disabled="selectedFileIds.length === 0" @click="handleBatchDelete">{{ t('knowledge.batchDelete') }}</el-button>
          </div>
          <el-table :data="files" border v-loading="filesLoading" @selection-change="handleFileSelectionChange">
            <el-table-column type="selection" width="45" />
            <el-table-column :label="t('knowledge.fileName')" prop="name" min-width="240" />
            <el-table-column :label="t('knowledge.fileType')" width="100">
              <template #default="{ row }">
                <el-tag size="small" effect="plain">{{ row.type.toUpperCase() }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="t('knowledge.fileSize')" width="120">
              <template #default="{ row }">{{ formatFileSize(row.size) }}</template>
            </el-table-column>
            <el-table-column :label="t('knowledge.sliceCount')" prop="sliceCount" width="100" align="right" />
            <el-table-column :label="t('knowledge.fileStatus')" width="120">
              <template #default="{ row }">
                <el-tag :type="fileStatusType(row.status)" size="small">{{ fileStatusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column :label="t('common.createTime')" prop="createTime" width="180" />
            <el-table-column :label="t('knowledge.fileActions')" width="200" fixed="right">
              <template #default="{ row }">
                <el-button text type="primary" size="small" :icon="EditPen" @click="handleRename(row as KnowledgeFile)">{{ t('knowledge.rename') }}</el-button>
                <el-upload
                  :show-file-list="false"
                  :auto-upload="true"
                  accept=".pdf,.docx,.xlsx,.txt,.md"
                  :http-request="(opt: any) => handleReplace(row as KnowledgeFile, opt.file as File)"
                >
                  <el-button text type="warning" size="small" :icon="Refresh">{{ t('knowledge.replace') }}</el-button>
                </el-upload>
                <el-button text type="danger" size="small" :icon="Delete" @click="handleDeleteFile(row as KnowledgeFile)">{{ t('common.delete') }}</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane :label="t('knowledge.baseConfig')" name="config">
          <el-form :model="kb" label-width="120px" style="max-width: 600px">
            <el-form-item :label="t('knowledge.name')">
              <el-input v-model="kb.name" :placeholder="t('knowledge.nameRequired')" maxlength="50" show-word-limit />
            </el-form-item>
            <el-form-item :label="t('knowledge.description')">
              <el-input v-model="kb.desc" type="textarea" :rows="2" maxlength="200" show-word-limit />
            </el-form-item>
            <el-form-item :label="t('knowledge.chunkSize')"><el-input-number v-model="kb.chunkSize" :min="100" :max="2000" :step="100" /> tokens</el-form-item>
            <el-form-item :label="t('knowledge.overlap')"><el-input-number v-model="kb.overlap" :min="0" :max="200" :step="10" /> tokens</el-form-item>
            <el-form-item :label="t('knowledge.topK')"><el-input-number v-model="kb.topK" :min="1" :max="20" /></el-form-item>
            <el-form-item :label="t('knowledge.similarityThreshold')"><el-slider v-model="kb.similarityThreshold" :min="0.5" :max="1" :step="0.05" show-input style="max-width: 400px" /></el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSave">{{ t('knowledge.saveConfig') }}</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane :label="t('knowledge.retrievalTest')" name="test">
          <div class="kb-test">
            <div class="kb-test__input">
              <el-input v-model="testQuery" :placeholder="t('knowledge.queryPlaceholder')" @keydown.enter="runTest" />
              <el-button type="primary" :loading="testing" :icon="Search" @click="runTest">{{ t('knowledge.retrieval') }}</el-button>
            </div>
            <div v-if="testResults.length" class="kb-test__results">
              <div class="kb-test__title">{{ t('knowledge.resultCount', { count: testResults.length }) }}</div>
              <div v-for="(r, i) in testResults" :key="r.sliceId" class="kb-test__result">
                <div class="kb-test__result-head">
                  <span class="kb-test__result-no">#{{ i + 1 }}</span>
                  <span class="kb-test__result-source">{{ t('knowledge.slice') }} {{ r.sliceId }}</span>
                  <el-progress :percentage="Math.round(r.score * 100)" :stroke-width="6" style="width: 120px" />
                </div>
                <div class="kb-test__result-content">{{ r.content }}</div>
              </div>
            </div>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 手动录入文本对话框 -->
    <el-dialog v-model="textDialogVisible" :title="t('knowledge.inputText')" width="640px" @closed="resetTextInput">
      <el-form label-position="top">
        <el-form-item :label="t('knowledge.textName')">
          <el-input v-model="textForm.name" :placeholder="t('knowledge.textNamePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('knowledge.textContent')">
          <el-input
            v-model="textForm.content"
            type="textarea"
            :rows="12"
            :placeholder="t('knowledge.textContentPlaceholder')"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="textDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="textSubmitting" @click="submitText">{{ t('common.submit') }}</el-button>
      </template>
    </el-dialog>

    <!-- 录入网页链接对话框 -->
    <el-dialog v-model="urlDialogVisible" :title="t('knowledge.inputUrl')" width="640px" @closed="resetUrlInput">
      <el-form label-position="top">
        <el-form-item :label="t('knowledge.urlName')">
          <el-input v-model="urlForm.name" :placeholder="t('knowledge.urlNamePlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('knowledge.urlLink')">
          <el-input v-model="urlForm.url" :placeholder="t('knowledge.urlLinkPlaceholder')" />
        </el-form-item>
        <div style="color: var(--color-text-secondary); font-size: 12px; line-height: 1.6;">
          {{ t('knowledge.urlFetchFail') }}
        </div>
      </el-form>
      <template #footer>
        <el-button @click="urlDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="urlSubmitting" @click="submitUrl">{{ t('common.submit') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Upload, Link, EditPen, Delete, Search, Refresh } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import { getKnowledgeList, getKnowledgeFiles, retrievalTest, updateKnowledge, createKnowledgeText, createKnowledgeUrl, uploadKnowledgeFile, deleteKnowledgeFile, batchDeleteKnowledgeFiles, updateKnowledgeFile, replaceKnowledgeFile } from '@/api/knowledge'
import type { KnowledgeBase, KnowledgeFile, RetrievalResult } from '@/domain/knowledge'
import { formatFileSize } from '@/utils/format'

const { t } = useI18n()

const route = useRoute()
const id = String(route.params.id)
const activeTab = ref('files')
const kb = ref<KnowledgeBase | null>(null)

const load = async () => {
  const res = await getKnowledgeList({ page: 1, pageSize: 100 })
  kb.value = res.list.find((k) => k.id === id) || null
}
load()

const files = ref<KnowledgeFile[]>([])
const filesLoading = ref(false)
const loadFiles = async () => {
  filesLoading.value = true
  try {
    files.value = await getKnowledgeFiles(id)
  } finally {
    filesLoading.value = false
  }
}
loadFiles()

const fileStatusMap = computed(() => ({
  pending: t('knowledge.statusPending'),
  parsing: t('knowledge.statusParsing'),
  ready: t('knowledge.statusReady'),
  error: t('knowledge.statusError'),
}))
const fileStatusLabel = (s: string) => fileStatusMap.value[s as keyof typeof fileStatusMap.value] || s
const fileStatusType = (s: string): any => ({ pending: 'info', parsing: 'warning', ready: 'success', error: 'danger' }[s] || 'info')

// 上传文件
const handleUpload = async (options: any) => {
  const file = options.file as File
  if (!file) return
  try {
    await uploadKnowledgeFile(id, file)
    ElMessage.success(t('knowledge.uploadSuccess'))
    loadFiles()
    load()
  } catch (e: any) {
    ElMessage.error(e?.msg || e?.message || t('knowledge.uploadFail'))
    throw e
  }
}

// 文件选择
const selectedFileIds = ref<string[]>([])
const handleFileSelectionChange = (rows: KnowledgeFile[]) => {
  selectedFileIds.value = rows.map((r) => r.id)
}

// 删除单个文件
const handleDeleteFile = async (row: KnowledgeFile) => {
  try {
    await ElMessageBox.confirm(t('knowledge.confirmDeleteFile', { name: row.name }), t('common.warning'), {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      type: 'warning',
    })
  } catch {
    return
  }
  await deleteKnowledgeFile(row.id)
  ElMessage.success(t('knowledge.deleteSuccess'))
  loadFiles()
  load()
}

// 批量删除文件
const handleBatchDelete = async () => {
  if (selectedFileIds.value.length === 0) {
    ElMessage.warning(t('knowledge.selectFirst'))
    return
  }
  try {
    await ElMessageBox.confirm(t('knowledge.confirmBatchDelete', { count: selectedFileIds.value.length }), t('common.warning'), {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      type: 'warning',
    })
  } catch {
    return
  }
  await batchDeleteKnowledgeFiles(selectedFileIds.value)
  ElMessage.success(t('knowledge.deleteSuccess'))
  loadFiles()
  load()
}

// 重命名文件
const handleRename = async (row: KnowledgeFile) => {
  try {
    const { value } = await ElMessageBox.prompt(t('knowledge.rename'), row.name, {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      inputValue: row.name,
      inputPlaceholder: t('knowledge.renamePlaceholder'),
      inputValidator: (v: string) => !!v?.trim() || t('knowledge.nameRequired'),
    })
    await updateKnowledgeFile(row.id, value.trim())
    ElMessage.success(t('knowledge.renameSuccess'))
    loadFiles()
  } catch {
    return
  }
}

// 覆盖上传
const handleReplace = async (row: KnowledgeFile, file: File) => {
  if (!file) return
  try {
    await ElMessageBox.confirm(`${t('knowledge.replaceTip')}（${row.name}）`, t('common.warning'), {
      confirmButtonText: t('common.confirm'),
      cancelButtonText: t('common.cancel'),
      type: 'warning',
    })
    await replaceKnowledgeFile(row.id, file)
    ElMessage.success(t('knowledge.replaceSuccess'))
    loadFiles()
    load()
  } catch (e: any) {
    if (e === 'cancel' || e === 'close') return
    ElMessage.error(e?.msg || e?.message || t('common.operationFail'))
  }
}

const handleSave = async () => {
  if (!kb.value) return
  await updateKnowledge({
    id: kb.value.id,
    name: kb.value.name,
    description: kb.value.desc,
    chunkSize: kb.value.chunkSize,
    overlap: kb.value.overlap,
    topK: kb.value.topK,
    similarityThreshold: kb.value.similarityThreshold,
  })
  ElMessage.success(t('knowledge.configSaved'))
}

// 检索测试
const testQuery = ref('')
const testing = ref(false)
const testResults = ref<RetrievalResult[]>([])
const runTest = async () => {
  if (!testQuery.value) return
  testing.value = true
  try {
    const res = await retrievalTest({ kbId: id, query: testQuery.value })
    testResults.value = res || []
  } finally {
    testing.value = false
  }
}

// 手动录入文本
const textDialogVisible = ref(false)
const textSubmitting = ref(false)
const textForm = ref({ name: '', content: '' })
const resetTextInput = () => {
  textForm.value = { name: '', content: '' }
}
const submitText = async () => {
  if (!textForm.value.name.trim()) {
    ElMessage.warning(t('knowledge.nameRequired'))
    return
  }
  if (!textForm.value.content.trim()) {
    ElMessage.warning(t('knowledge.contentRequired'))
    return
  }
  textSubmitting.value = true
  try {
    await createKnowledgeText({
      kbId: id,
      name: textForm.value.name.trim(),
      content: textForm.value.content,
    })
    ElMessage.success(t('knowledge.textSubmitSuccess'))
    textDialogVisible.value = false
    loadFiles()
    load()
  } finally {
    textSubmitting.value = false
  }
}

// 录入网页链接
const urlDialogVisible = ref(false)
const urlSubmitting = ref(false)
const urlForm = ref({ name: '', url: '' })
const resetUrlInput = () => {
  urlForm.value = { name: '', url: '' }
}
const submitUrl = async () => {
  if (!urlForm.value.name.trim()) {
    ElMessage.warning(t('knowledge.nameRequired'))
    return
  }
  if (!urlForm.value.url.trim()) {
    ElMessage.warning(t('knowledge.urlRequired'))
    return
  }
  try {
    new URL(urlForm.value.url)
  } catch {
    ElMessage.warning(t('knowledge.urlFormatError'))
    return
  }
  urlSubmitting.value = true
  try {
    await createKnowledgeUrl({
      kbId: id,
      name: urlForm.value.name.trim(),
      url: urlForm.value.url.trim(),
    })
    ElMessage.success(t('knowledge.urlSubmitSuccess'))
    urlDialogVisible.value = false
    loadFiles()
    load()
  } finally {
    urlSubmitting.value = false
  }
}
</script>

<style scoped>
.knowledge-detail-page { display: flex; flex-direction: column; gap: 16px; }
.knowledge-detail-page__body { background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 20px; }
.kb-files__toolbar { display: flex; gap: 8px; margin-bottom: 16px; }
.kb-test { display: flex; flex-direction: column; gap: 16px; max-width: 800px; }
.kb-test__input { display: flex; gap: 8px; }
.kb-test__title { font-size: 14px; font-weight: 600; color: var(--color-text-primary); margin-bottom: 8px; }
.kb-test__result { background-color: var(--color-bg); border: 1px solid var(--color-border); border-radius: var(--radius-md); padding: 12px; margin-bottom: 8px; }
.kb-test__result-head { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.kb-test__result-no { font-size: 12px; color: var(--color-text-placeholder); }
.kb-test__result-source { font-size: 12px; color: var(--color-primary); flex: 1; }
.kb-test__result-content { font-size: 13px; color: var(--color-text-regular); line-height: 1.6; }
</style>
