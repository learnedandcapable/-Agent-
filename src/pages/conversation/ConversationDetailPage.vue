<template>
  <div class="conversation-detail-page">
    <PageContainer :title="t('conversation.detailTitle')">
      <template #header>
        <el-button :icon="ArrowLeft" @click="$router.back()">{{ t('common.back') }}</el-button>
      </template>
    </PageContainer>

    <div class="conversation-detail-page__body">
      <!-- 对话流 -->
      <div class="conversation-detail-page__chat">
        <div class="conversation-detail-page__chat-title">{{ t('conversation.messageList') }}</div>
        <div class="conversation-detail-page__messages">
          <div v-for="msg in messages" :key="msg.id" class="msg" :class="`msg--${msg.role}`">
            <div class="msg__avatar">
              <LucideIcon v-if="msg.role === 'user'" icon-name="User" :size="16" />
              <LucideIcon v-else icon-name="Bot" :size="16" />
            </div>
            <div class="msg__content">
              <div class="msg__head">
                <span class="msg__role">{{ msg.role === 'user' ? t('conversation.userMessage') : t('conversation.assistantMessage') }}</span>
                <span class="msg__time">{{ msg.timestamp }}</span>
              </div>
              <div class="msg__text">{{ msg.content }}</div>
              <div v-if="msg.toolCalls?.length" class="msg__tools">
                <div v-for="tc in msg.toolCalls" :key="tc.id" class="msg__tool">
                  <LucideIcon icon-name="Wrench" :size="12" />
                  <span>{{ tc.pluginName }}</span>
                  <el-tag :type="tc.status === 'success' ? 'success' : 'danger'" size="small" effect="plain">{{ tc.latency }}ms</el-tag>
                </div>
              </div>
              <el-collapse v-if="msg.knowledgeRefs?.length" class="msg__refs-collapse">
                <el-collapse-item :title="`${t('knowledge.title')} (${msg.knowledgeRefs.length})`">
                  <div v-for="ref in msg.knowledgeRefs" :key="ref.id" class="msg__ref">
                    <div class="msg__ref-head">
                      <span class="msg__ref-source">{{ ref.source }}</span>
                      <span class="msg__ref-score">{{ formatPercent(ref.score) }}</span>
                    </div>
                    <div class="msg__ref-content">{{ ref.content }}</div>
                  </div>
                </el-collapse-item>
              </el-collapse>
            </div>
          </div>
        </div>
      </div>

      <!-- 执行轨迹 -->
      <div class="conversation-detail-page__trace">
        <div class="conversation-detail-page__trace-title">{{ t('agent.traceTitle') }}</div>
        <el-timeline>
          <el-timeline-item
            v-for="t in allTraces"
            :key="t.id"
            :type="t.status === 'success' ? 'success' : t.status === 'fail' ? 'danger' : 'info'"
            :timestamp="`${t.latency}ms`"
            placement="top"
          >
            <div class="trace-node">
              <div class="trace-node__head">
                <LucideIcon :icon-name="NODE_TYPE_MAP[t.nodeType as NodeType]?.icon || 'Circle'" :size="14" />
                <span>{{ t.nodeLabel }}</span>
              </div>
              <div class="trace-node__io">
                <div><span>{{ t('agent.traceInput') }}:</span> {{ t.input }}</div>
                <div><span>{{ t('agent.traceOutput') }}:</span> {{ t.output }}</div>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { getConversationMessages } from '@/api/conversation'
import { NODE_TYPE_MAP, type NodeType } from '@/domain/workflow'
import { formatPercent } from '@/utils/format'

const { t } = useI18n()
const route = useRoute()
const _id = String(route.params.id)

const messages = ref<any[]>([])
const load = async () => { messages.value = await getConversationMessages(_id) }
load()

const allTraces = computed(() => messages.value.flatMap((m) => m.trace || []))
</script>

<style scoped>
.conversation-detail-page { display: flex; flex-direction: column; gap: 16px; height: 100%; }
.conversation-detail-page__body { display: grid; grid-template-columns: 1fr 360px; gap: 16px; flex: 1; min-height: 0; }
.conversation-detail-page__chat, .conversation-detail-page__trace { background-color: var(--color-bg-elevated); border: 1px solid var(--color-border); border-radius: var(--radius-lg); display: flex; flex-direction: column; overflow: hidden; }
.conversation-detail-page__chat-title, .conversation-detail-page__trace-title { font-size: 14px; font-weight: 600; color: var(--color-text-primary); padding: 14px 16px; border-bottom: 1px solid var(--color-border); }
.conversation-detail-page__messages { flex: 1; overflow-y: auto; padding: 16px; display: flex; flex-direction: column; gap: 16px; }
.conversation-detail-page__trace { overflow-y: auto; padding: 16px; }
.msg { display: flex; gap: 10px; max-width: 80%; }
.msg--user { flex-direction: row-reverse; align-self: flex-end; }
.msg__avatar { width: 28px; height: 28px; border-radius: 50%; display: flex; align-items: center; justify-content: center; color: #fff; flex-shrink: 0; }
.msg--user .msg__avatar { background: linear-gradient(135deg, #2563eb, #06b6d4); }
.msg--assistant .msg__avatar { background: linear-gradient(135deg, #10b981, #06b6d4); }
.msg__content { display: flex; flex-direction: column; gap: 4px; }
.msg--user .msg__content { align-items: flex-end; }
.msg__head { display: flex; gap: 8px; align-items: center; font-size: 11px; color: var(--color-text-secondary); }
.msg--user .msg__head { flex-direction: row-reverse; }
.msg__text { padding: 10px 14px; border-radius: 8px; font-size: 13px; line-height: 1.6; white-space: pre-wrap; }
.msg--user .msg__text { background-color: var(--color-primary); color: #fff; }
.msg--assistant .msg__text { background-color: var(--color-bg); color: var(--color-text-primary); }
.msg__tools { display: flex; flex-wrap: wrap; gap: 6px; }
.msg__tool { display: inline-flex; align-items: center; gap: 4px; padding: 3px 8px; background-color: #fffbeb; border: 1px solid #fde68a; border-radius: 4px; font-size: 11px; color: #92400e; }
.msg__refs-collapse { margin-top: 4px; }
.msg__ref { padding: 6px; background-color: var(--color-bg); border-radius: 4px; margin-bottom: 4px; }
.msg__ref-head { display: flex; justify-content: space-between; font-size: 11px; margin-bottom: 2px; }
.msg__ref-source { color: var(--color-primary); }
.msg__ref-score { color: var(--color-text-secondary); }
.msg__ref-content { font-size: 12px; color: var(--color-text-regular); line-height: 1.5; }
.trace-node__head { display: flex; align-items: center; gap: 6px; font-size: 13px; font-weight: 500; color: var(--color-text-primary); }
.trace-node__io { margin-top: 4px; font-size: 12px; color: var(--color-text-secondary); line-height: 1.6; }
.trace-node__io span { color: var(--color-text-primary); font-weight: 500; }
</style>
