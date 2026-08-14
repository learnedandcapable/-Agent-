<template>
  <div class="knowledge-list-page">
    <PageContainer :title="t('knowledge.title')">
      <template #header>
        <el-button type="primary" :icon="Plus" @click="createVisible = true">{{ t('knowledge.newKnowledge') }}</el-button>
      </template>
    </PageContainer>

    <div class="knowledge-list-page__filter">
      <el-input v-model="query.keyword" :placeholder="t('knowledge.searchPlaceholder')" clearable :prefix-icon="Search" style="width: 240px" @keyup.enter="handleSearch" @clear="handleSearch" />
    </div>

    <div v-loading="loading" class="knowledge-list-page__grid">
      <div v-for="kb in list" :key="kb.id" class="kb-card" @click="$router.push(`/knowledge/detail/${kb.id}`)">
        <div class="kb-card__head">
          <div class="kb-card__icon"><LucideIcon icon-name="BookOpen" :size="22" /></div>
          <div class="kb-card__info">
            <div class="kb-card__name">{{ kb.name }}</div>
            <el-tag :type="statusType(kb.status)" size="small" effect="light">{{ statusLabel(kb.status) }}</el-tag>
          </div>
        </div>
        <div class="kb-card__desc">{{ kb.desc }}</div>
        <div class="kb-card__stats">
          <div><span class="kb-card__stat-label">{{ t('knowledge.fileCount') }}</span><span class="kb-card__stat-value">{{ kb.fileCount }}</span></div>
          <div><span class="kb-card__stat-label">{{ t('knowledge.sliceCount') }}</span><span class="kb-card__stat-value">{{ kb.sliceCount }}</span></div>
          <div><span class="kb-card__stat-label">Agent</span><span class="kb-card__stat-value">{{ kb.agentCount }}</span></div>
        </div>
        <div class="kb-card__footer">
          <span class="kb-card__time">{{ t('common.updateTime') }} {{ formatFromNow(kb.updateTime) }}</span>
          <el-button text type="primary" size="small">{{ t('common.view') }} <LucideIcon icon-name="ArrowRight" :size="14" /></el-button>
        </div>
      </div>
      <EmptyState v-if="!loading && !list.length" :text="t('knowledge.empty')" />
    </div>

    <div class="knowledge-list-page__pager">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" :total="total" :page-sizes="[12, 24]" layout="total, sizes, prev, pager, next" background @current-change="handlePageChange" @size-change="handleSizeChange" />
    </div>

    <el-drawer v-model="createVisible" :title="t('knowledge.newKnowledge')" size="480px">
      <el-form :model="createForm" label-position="top">
        <el-form-item :label="t('knowledge.title')"><el-input v-model="createForm.name" /></el-form-item>
        <el-form-item :label="t('plugin.pluginDesc')"><el-input v-model="createForm.desc" type="textarea" :rows="3" /></el-form-item>
        <el-form-item :label="t('knowledge.chunkSize')"><el-input-number v-model="createForm.chunkSize" :min="100" :max="2000" :step="100" /> tokens</el-form-item>
        <el-form-item :label="t('knowledge.overlap')"><el-input-number v-model="createForm.overlap" :min="0" :max="200" :step="10" /> tokens</el-form-item>
        <el-form-item :label="t('knowledge.topK')"><el-input-number v-model="createForm.topK" :min="1" :max="20" /></el-form-item>
        <el-form-item :label="t('knowledge.similarityThreshold')"><el-slider v-model="createForm.similarityThreshold" :min="0.5" :max="1" :step="0.05" show-input /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleCreate">{{ t('common.create') }}</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import EmptyState from '@/components/base/EmptyState.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { useTable } from '@/composables/useTable'
import { getKnowledgeList, createKnowledge } from '@/api/knowledge'
import type { KnowledgeBase } from '@/domain/knowledge'
import { formatFromNow } from '@/utils/format'

const { t } = useI18n()

const createVisible = ref(false)
const createForm = reactive({ name: '', desc: '', chunkSize: 500, overlap: 50, topK: 5, similarityThreshold: 0.75 })

const { loading, list, total, query, load, handleSearch, handlePageChange, handleSizeChange } = useTable<KnowledgeBase, any>({
  query: { page: 1, pageSize: 12, keyword: '' },
  fetchData: (q) => getKnowledgeList(q),
})

const statusMap = computed(() => ({
  idle: t('knowledge.statusPending'),
  indexing: t('knowledge.statusParsing'),
  ready: t('knowledge.statusReady'),
  error: t('knowledge.statusError'),
}))
const statusLabel = (s: string) => statusMap.value[s as keyof typeof statusMap.value] || s
const statusType = (s: string): any => ({ idle: 'info', indexing: 'warning', ready: 'success', error: 'danger' }[s] || 'info')

const handleCreate = async () => {
  if (!createForm.name) { ElMessage.warning(t('knowledge.nameRequired')); return }
  await createKnowledge({
    name: createForm.name,
    description: createForm.desc,
    chunkSize: createForm.chunkSize,
    overlap: createForm.overlap,
    topK: createForm.topK,
    similarityThreshold: createForm.similarityThreshold,
  })
  ElMessage.success(t('common.createSuccess'))
  createVisible.value = false
  createForm.name = ''
  createForm.desc = ''
  load()
}
</script>

<style scoped>
.knowledge-list-page { display: flex; flex-direction: column; gap: 16px; }
.knowledge-list-page__filter { background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 12px 16px; }
.knowledge-list-page__grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 16px; min-height: 200px; }
.kb-card { background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 18px; cursor: pointer; transition: all 0.2s; display: flex; flex-direction: column; gap: 12px; }
.kb-card:hover { box-shadow: var(--shadow-card-hover); transform: translateY(-2px); border-color: var(--color-primary); }
.kb-card__head { display: flex; align-items: center; gap: 12px; }
.kb-card__icon { width: 40px; height: 40px; border-radius: 8px; background: linear-gradient(135deg, #f5f3ff, #ede9fe); color: #8b5cf6; display: flex; align-items: center; justify-content: center; }
.kb-card__info { flex: 1; display: flex; flex-direction: column; gap: 4px; }
.kb-card__name { font-size: 15px; font-weight: 600; color: var(--color-text-primary); }
.kb-card__desc { font-size: 12px; color: var(--color-text-secondary); line-height: 1.5; min-height: 36px; }
.kb-card__stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; padding-top: 12px; border-top: 1px solid var(--color-border); }
.kb-card__stats > div { text-align: center; }
.kb-card__stat-label { display: block; font-size: 11px; color: var(--color-text-secondary); margin-bottom: 2px; }
.kb-card__stat-value { font-size: 15px; font-weight: 600; color: var(--color-text-primary); }
.kb-card__footer { display: flex; align-items: center; justify-content: space-between; }
.kb-card__time { font-size: 12px; color: var(--color-text-placeholder); }
.knowledge-list-page__pager { display: flex; justify-content: flex-end; }
</style>
