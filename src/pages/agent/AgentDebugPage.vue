<template>
  <div class="agent-debug-page">
    <PageContainer :title="`${t('agent.debugTitle')} - ${agentName}`">
      <template #header>
        <div style="display: flex; gap: 8px">
          <el-button :icon="ArrowLeft" @click="$router.push('/agent/list')">{{ t('common.back') }}</el-button>
          <el-button :icon="RefreshRight" @click="clearMessages">{{ t('agent.clearHistory') }}</el-button>
        </div>
      </template>
    </PageContainer>

    <div class="agent-debug-page__body">
      <!-- 对话区 -->
      <div class="agent-debug-page__chat">
        <div ref="chatRef" class="agent-debug-page__messages">
          <EmptyState v-if="!messages.length" :text="t('agent.debugEmpty')" icon="MessageCircle" />
          <div
            v-for="msg in messages"
            :key="msg.id"
            class="msg"
            :class="`msg--${msg.role}`"
          >
            <div class="msg__avatar">
              <LucideIcon v-if="msg.role === 'user'" icon-name="User" :size="18" />
              <LucideIcon v-else icon-name="Bot" :size="18" />
            </div>
            <div class="msg__content">
              <div class="msg__role">{{ msg.role === 'user' ? t('agent.userRole') : t('agent.assistantRole') }}</div>
              <div class="msg__text">{{ msg.content }}</div>
              <!-- 工具调用 -->
              <div v-if="msg.toolCalls?.length" class="msg__tools">
                <div v-for="tc in msg.toolCalls" :key="tc.id" class="msg__tool">
                  <LucideIcon icon-name="Wrench" :size="12" />
                  <span>{{ tc.pluginName }}</span>
                  <el-tag :type="tc.status === 'success' ? 'success' : 'danger'" size="small" effect="plain">{{ tc.latency }}ms</el-tag>
                </div>
              </div>
              <!-- 知识引用 -->
              <div v-if="msg.knowledgeRefs?.length" class="msg__refs">
                <div class="msg__refs-title">{{ t('agent.knowledgeRef', { count: msg.knowledgeRefs.length }) }}</div>
                <div v-for="ref in msg.knowledgeRefs" :key="ref.id" class="msg__ref">
                  <span class="msg__ref-source">{{ ref.source }}</span>
                  <span class="msg__ref-score">{{ formatPercent(ref.score) }}</span>
                </div>
              </div>
            </div>
          </div>
          <div v-if="thinking" class="msg msg--assistant">
            <div class="msg__avatar"><LucideIcon icon-name="Bot" :size="18" /></div>
            <div class="msg__content">
              <div class="msg__role">{{ t('agent.assistantRole') }}</div>
              <div class="msg__typing">
                <span></span><span></span><span></span>
              </div>
            </div>
          </div>
        </div>
        <div class="agent-debug-page__input">
          <el-input
            v-model="input"
            type="textarea"
            :rows="2"
            :placeholder="t('agent.inputPlaceholder')"
            resize="none"
            @keydown.enter.exact.prevent="send"
          />
          <el-button type="primary" :icon="Promotion" :loading="thinking" @click="send">{{ t('agent.sendMessage') }}</el-button>
        </div>
      </div>

      <!-- 执行轨迹 -->
      <div class="agent-debug-page__trace">
        <div class="agent-debug-page__trace-title">{{ t('agent.traceTitle') }}</div>
        <EmptyState v-if="!lastTrace.length" :text="t('agent.traceEmpty')" icon="Route" />
        <el-timeline v-else>
          <el-timeline-item
            v-for="trace in lastTrace"
            :key="trace.id"
            :type="trace.status === 'success' ? 'success' : trace.status === 'fail' ? 'danger' : 'info'"
            :timestamp="trace.latency + 'ms'"
            placement="top"
          >
            <div class="trace-item">
              <div class="trace-item__head">
                <LucideIcon :icon-name="NODE_TYPE_MAP[trace.nodeType as NodeType]?.icon || 'Circle'" :size="14" />
                <span>{{ trace.nodeLabel }}</span>
              </div>
              <div class="trace-item__io">
                <div v-if="trace.input"><span>{{ t('agent.traceInput') }}:</span> {{ trace.input }}</div>
                <div v-if="trace.output"><span>{{ t('agent.traceOutput') }}:</span> {{ trace.output }}</div>
              </div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ArrowLeft, RefreshRight, Promotion } from '@element-plus/icons-vue'
import PageContainer from '@/components/base/PageContainer.vue'
import EmptyState from '@/components/base/EmptyState.vue'
import LucideIcon from '@/components/base/LucideIcon.vue'
import { NODE_TYPE_MAP, type NodeType } from '@/domain/workflow'
import { formatPercent, genId } from '@/utils/format'
import { getAgentDetail, chatWithAgent } from '@/api/agent'

const { t } = useI18n()
const route = useRoute()
const agentId = String(route.params.id)
const agentName = ref('智能办公助手')

const input = ref('')
const thinking = ref(false)
const messages = ref<any[]>([])
const lastTrace = ref<any[]>([])
const chatRef = ref<HTMLElement>()

const send = async () => {
  if (!input.value.trim() || thinking.value) return
  const userMsg = { id: genId('m_'), role: 'user', content: input.value, timestamp: new Date().toISOString() }
  messages.value.push(userMsg)
  const userContent = input.value
  input.value = ''
  thinking.value = true
  await scrollBottom()

  try {
    // 构造历史对话（最多带最近 6 条，不含刚 push 的当前消息）
    const history = messages.value
      .slice(0, -1)
      .slice(-6)
      .map((m) => ({ role: m.role as 'user' | 'assistant', content: m.content }))

    const resp = await chatWithAgent({
      agentId,
      message: userContent,
      history,
    })
    messages.value.push({
      id: genId('m_'),
      role: 'assistant',
      content: resp.reply,
      toolCalls: resp.toolCalls || [],
      knowledgeRefs: resp.knowledgeRefs || [],
      timestamp: new Date().toISOString(),
    })
    lastTrace.value = resp.trace || []
  } catch {
    // 请求失败时移除已 push 的用户消息，避免单条消息无回复残留
    messages.value = messages.value.filter((m) => m.id !== userMsg.id)
  } finally {
    thinking.value = false
    await scrollBottom()
  }
}

const clearMessages = () => {
  messages.value = []
  lastTrace.value = []
}

const scrollBottom = async () => {
  await nextTick()
  if (chatRef.value) chatRef.value.scrollTop = chatRef.value.scrollHeight
}

onMounted(async () => {
  try {
    const agent = await getAgentDetail(agentId)
    if (agent?.name) agentName.value = agent.name
  } catch (e) {
    // 忽略，使用默认名称
  }
})
</script>

<style scoped>
.agent-debug-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: 100%;
}

.agent-debug-page__body {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 16px;
  flex: 1;
  min-height: 0;
}

.agent-debug-page__chat {
  display: flex;
  flex-direction: column;
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.agent-debug-page__messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.msg {
  display: flex;
  gap: 10px;
  max-width: 80%;
}

.msg--user {
  flex-direction: row-reverse;
  align-self: flex-end;
}

.msg__avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #fff;
}

.msg--user .msg__avatar {
  background: linear-gradient(135deg, #2563eb, #06b6d4);
}

.msg--assistant .msg__avatar {
  background: linear-gradient(135deg, #10b981, #06b6d4);
}

.msg__content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.msg--user .msg__content {
  align-items: flex-end;
}

.msg__role {
  font-size: 11px;
  color: var(--color-text-secondary);
}

.msg__text {
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
}

.msg--user .msg__text {
  background-color: var(--color-primary);
  color: #fff;
}

.msg--assistant .msg__text {
  background-color: var(--color-bg);
  color: var(--color-text-primary);
}

.msg__tools {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 4px;
}

.msg__tool {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 3px 8px;
  background-color: #fffbeb;
  border: 1px solid #fde68a;
  border-radius: 4px;
  font-size: 11px;
  color: #92400e;
}

.msg__refs {
  margin-top: 6px;
  padding: 8px;
  background-color: var(--color-bg);
  border-radius: 6px;
  font-size: 11px;
}

.msg__refs-title {
  font-weight: 600;
  color: var(--color-text-secondary);
  margin-bottom: 4px;
}

.msg__ref {
  display: flex;
  justify-content: space-between;
  padding: 2px 0;
  color: var(--color-text-regular);
}

.msg__ref-score {
  color: var(--color-primary);
}

.msg__typing {
  display: inline-flex;
  gap: 4px;
  padding: 12px 16px;
  background-color: var(--color-bg);
  border-radius: 8px;
}

.msg__typing span {
  width: 6px;
  height: 6px;
  background-color: var(--color-text-placeholder);
  border-radius: 50%;
  animation: typing 1.4s infinite ease-in-out;
}

.msg__typing span:nth-child(2) {
  animation-delay: 0.2s;
}

.msg__typing span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.5;
  }
  30% {
    transform: translateY(-4px);
    opacity: 1;
  }
}

.agent-debug-page__input {
  display: flex;
  gap: 8px;
  padding: 12px;
  border-top: 1px solid var(--color-border);
}

.agent-debug-page__trace {
  background-color: var(--color-bg-elevated);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 16px;
  overflow-y: auto;
}

.agent-debug-page__trace-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 16px;
}

.trace-item__head {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.trace-item__io {
  margin-top: 4px;
  font-size: 12px;
  color: var(--color-text-secondary);
  line-height: 1.6;
}

.trace-item__io span {
  color: var(--color-text-primary);
  font-weight: 500;
}
</style>
