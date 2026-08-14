<template>
  <div class="plugin-list-page">
    <PageContainer :title="t('plugin.title')">
      <template #header>
        <el-button type="primary" :icon="Plus" @click="createVisible = true">{{ t('plugin.newPlugin') }}</el-button>
      </template>
    </PageContainer>

    <div class="plugin-list-page__filter">
      <el-input v-model="query.keyword" :placeholder="t('plugin.searchPlaceholder')" clearable :prefix-icon="Search" style="width: 240px" @keyup.enter="handleSearch" @clear="handleSearch" />
      <el-select v-model="query.type" :placeholder="t('plugin.type')" clearable style="width: 140px" @change="handleSearch">
        <el-option :label="t('plugin.typeAll')" value="all" />
        <el-option :label="t('plugin.typeApi')" value="builtin" />
        <el-option :label="t('plugin.typeFunction')" value="custom" />
      </el-select>
      <el-radio-group v-model="query.category" @change="handleSearch">
        <el-radio-button value="">{{ t('common.all') }}</el-radio-button>
        <el-radio-button value="文档处理">{{ t('plugin.categoryDocument') }}</el-radio-button>
        <el-radio-button value="信息检索">{{ t('plugin.categoryRetrieval') }}</el-radio-button>
        <el-radio-button value="数据处理">{{ t('plugin.categoryData') }}</el-radio-button>
        <el-radio-button value="系统集成">{{ t('plugin.categoryIntegration') }}</el-radio-button>
      </el-radio-group>
    </div>

    <div v-loading="loading" class="plugin-list-page__grid">
      <div v-for="p in list" :key="p.id" class="plugin-card" @click="$router.push(`/plugin/detail/${p.id}`)">
        <div class="plugin-card__head">
          <div class="plugin-card__icon"><LucideIcon :icon-name="p.icon" :size="22" /></div>
          <div class="plugin-card__info">
            <div class="plugin-card__name">{{ p.name }}</div>
            <el-tag :type="p.type === 'builtin' ? 'primary' : 'warning'" size="small" effect="plain">
              {{ p.type === 'builtin' ? t('plugin.typeApi') : t('plugin.typeFunction') }}
            </el-tag>
          </div>
          <el-tag :type="p.status === 'enabled' ? 'success' : 'info'" size="small" effect="light">
            {{ p.status === 'enabled' ? t('plugin.statusEnabled') : t('plugin.statusDisabled') }}
          </el-tag>
        </div>
        <div class="plugin-card__desc">{{ p.desc }}</div>
        <div class="plugin-card__category">{{ p.category }}</div>
        <div class="plugin-card__stats">
          <div><span class="plugin-card__stat-label">{{ t('plugin.callCount') }}</span><span class="plugin-card__stat-value">{{ formatNumber(p.callCount) }}</span></div>
          <div><span class="plugin-card__stat-label">{{ t('plugin.failRate') }}</span><span class="plugin-card__stat-value" :class="p.failCount / p.callCount > 0.02 ? 'is-warn' : ''">{{ p.callCount ? formatPercent(p.failCount / p.callCount) : '0%' }}</span></div>
          <div><span class="plugin-card__stat-label">{{ t('plugin.latency') }}</span><span class="plugin-card__stat-value">{{ formatLatency(p.avgLatency) }}</span></div>
          <div><span class="plugin-card__stat-label">Agent</span><span class="plugin-card__stat-value">{{ p.agentCount }}</span></div>
        </div>
      </div>
      <EmptyState v-if="!loading && !list.length" :text="t('plugin.empty')" />
    </div>

    <div class="plugin-list-page__pager">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.pageSize" :total="total" :page-sizes="[12, 24]" layout="total, sizes, prev, pager, next" background @current-change="handlePageChange" @size-change="handleSizeChange" />
    </div>

    <!-- 新建抽屉 -->
    <el-drawer v-model="createVisible" :title="t('plugin.newPlugin')" size="560px">
      <el-form :model="createForm" label-position="top">
        <el-form-item :label="t('plugin.pluginName')"><el-input v-model="createForm.name" /></el-form-item>
        <el-form-item :label="t('plugin.pluginDesc')"><el-input v-model="createForm.desc" type="textarea" :rows="2" /></el-form-item>
        <el-form-item :label="t('plugin.type')">
          <el-select v-model="createForm.method" style="width: 100%">
            <el-option label="GET" value="GET" /><el-option label="POST" value="POST" /><el-option label="PUT" value="PUT" /><el-option label="DELETE" value="DELETE" />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('plugin.requestUrl')"><el-input v-model="createForm.url" placeholder="https://..." /></el-form-item>
        <el-form-item :label="t('plugin.timeout')"><el-input-number v-model="createForm.timeout" :min="1" :max="120" /> {{ t('common.loading') }}</el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleCreate">{{ t('common.create') }}</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import EmptyState from '@/components/base/EmptyState.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { useTable } from '@/composables/useTable'
import { getPluginList, createPlugin } from '@/api/plugin'
import type { PluginItem } from '@/domain/plugin'
import { formatNumber, formatPercent, formatLatency } from '@/utils/format'

const { t } = useI18n()

const createVisible = ref(false)
const createForm = reactive({ name: '', desc: '', method: 'POST', url: '', timeout: 10 })

const { loading, list, total, query, load, handleSearch, handlePageChange, handleSizeChange } = useTable<
  PluginItem,
  any
>({
  query: { page: 1, pageSize: 12, keyword: '', type: 'all', category: '' },
  fetchData: (q) => getPluginList(q),
})

const handleCreate = async () => {
  if (!createForm.name) {
    ElMessage.warning(t('plugin.nameRequired'))
    return
  }
  await createPlugin({
    name: createForm.name,
    description: createForm.desc,
    method: createForm.method,
    url: createForm.url,
    timeoutSec: createForm.timeout,
  })
  ElMessage.success(t('plugin.createSuccess'))
  createVisible.value = false
  createForm.name = ''
  createForm.desc = ''
  createForm.url = ''
  load()
}
</script>

<style scoped>
.plugin-list-page { display: flex; flex-direction: column; gap: 16px; }
.plugin-list-page__filter { display: flex; align-items: center; gap: 12px; background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 12px 16px; }
.plugin-list-page__grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 16px; min-height: 200px; }
.plugin-card { background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 18px; cursor: pointer; transition: all 0.2s; display: flex; flex-direction: column; gap: 12px; }
.plugin-card:hover { box-shadow: var(--shadow-card-hover); transform: translateY(-2px); border-color: var(--color-primary); }
.plugin-card__head { display: flex; align-items: center; gap: 10px; }
.plugin-card__icon { width: 40px; height: 40px; border-radius: 8px; background: linear-gradient(135deg, #eff6ff, #f0f9ff); color: var(--color-primary); display: flex; align-items: center; justify-content: center; }
.plugin-card__info { flex: 1; display: flex; flex-direction: column; gap: 4px; }
.plugin-card__name { font-size: 15px; font-weight: 600; color: var(--color-text-primary); }
.plugin-card__desc { font-size: 12px; color: var(--color-text-secondary); line-height: 1.5; min-height: 36px; }
.plugin-card__category { font-size: 11px; color: var(--color-text-placeholder); }
.plugin-card__stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; padding-top: 12px; border-top: 1px solid var(--color-border); }
.plugin-card__stats > div { text-align: center; }
.plugin-card__stat-label { display: block; font-size: 11px; color: var(--color-text-secondary); margin-bottom: 2px; }
.plugin-card__stat-value { font-size: 14px; font-weight: 600; color: var(--color-text-primary); }
.plugin-card__stat-value.is-warn { color: var(--color-warning); }
.plugin-list-page__pager { display: flex; justify-content: flex-end; }
</style>
