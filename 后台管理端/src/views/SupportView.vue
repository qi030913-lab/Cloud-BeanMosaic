<template>
  <div class="support-workspace">
    <aside class="conversation-panel panel-card">
      <div class="conversation-toolbar">
        <div>
          <h2 class="panel-title">会话队列</h2>
          <p class="panel-copy">{{ conversations.length }} 个匹配会话</p>
        </div>
        <el-badge :value="totalUnread" :hidden="!totalUnread" />
      </div>

      <el-input
        v-model="keyword"
        clearable
        placeholder="搜索昵称或手机号"
        :prefix-icon="Search"
        @input="scheduleConversationRefresh"
      />

      <el-segmented
        v-model="status"
        class="status-filter"
        :options="statusOptions"
        @change="loadConversations"
      />

      <div v-loading="conversationLoading" class="conversation-list">
        <button
          v-for="item in conversations"
          :key="item.id"
          type="button"
          class="conversation-item"
          :class="{ 'conversation-item-active': item.id === selectedId }"
          @click="selectConversation(item)"
        >
          <span class="conversation-avatar">{{ avatarText(item.userNickname) }}</span>
          <span class="conversation-content">
            <span class="conversation-heading">
              <strong>{{ item.userNickname || `用户 ${item.userId}` }}</strong>
              <small>{{ shortTime(item.lastMessageAt) }}</small>
            </span>
            <span class="conversation-preview">{{ item.lastMessage || '暂无消息' }}</span>
            <span class="conversation-meta">
              <span>{{ item.userPhone || '未留手机号' }}</span>
              <el-tag
                size="small"
                effect="plain"
                :type="item.status === 'OPEN' ? 'success' : 'info'"
              >
                {{ item.status === 'OPEN' ? '进行中' : '已结束' }}
              </el-tag>
            </span>
          </span>
          <span v-if="item.unreadAdminCount" class="unread-badge">
            {{ item.unreadAdminCount > 99 ? '99+' : item.unreadAdminCount }}
          </span>
        </button>

        <el-empty
          v-if="!conversationLoading && !conversations.length"
          description="暂无匹配的客服会话"
          :image-size="88"
        />
      </div>
    </aside>

    <section class="chat-panel panel-card">
      <template v-if="selectedConversation">
        <header class="chat-header">
          <div class="chat-user">
            <span class="conversation-avatar conversation-avatar-large">
              {{ avatarText(selectedConversation.userNickname) }}
            </span>
            <div>
              <div class="chat-user-name">{{ selectedConversation.userNickname }}</div>
              <div class="chat-user-meta">
                {{ selectedConversation.userPhone || '未留手机号' }}
                <span class="meta-divider">·</span>
                会话 #{{ selectedConversation.id }}
              </div>
            </div>
          </div>
          <el-button
            v-if="selectedConversation.status === 'OPEN'"
            plain
            @click="changeConversationStatus('CLOSED')"
          >
            结束会话
          </el-button>
          <el-button v-else type="primary" plain @click="changeConversationStatus('OPEN')">
            重新开启
          </el-button>
        </header>

        <div ref="messageScroller" v-loading="messageLoading" class="message-stream">
          <div v-if="!messageLoading && !messages.length" class="message-empty">
            暂无消息记录
          </div>

          <div
            v-for="message in messages"
            :key="message.id"
            class="message-line"
            :class="{ 'message-line-agent': message.senderType === 'AGENT' }"
          >
            <span v-if="message.senderType !== 'AGENT'" class="message-sender-avatar">
              {{ avatarText(selectedConversation.userNickname) }}
            </span>
            <div class="message-content">
              <div class="message-bubble">{{ message.content }}</div>
              <time>{{ message.createdAt }}</time>
            </div>
            <span v-if="message.senderType === 'AGENT'" class="agent-mark">客服</span>
          </div>
        </div>

        <footer class="composer-area">
          <el-input
            v-model="draft"
            type="textarea"
            resize="none"
            :rows="3"
            maxlength="1000"
            show-word-limit
            :disabled="selectedConversation.status !== 'OPEN'"
            :placeholder="selectedConversation.status === 'OPEN' ? '输入回复，Ctrl + Enter 发送' : '会话已结束，重新开启后可回复'"
            @keydown.ctrl.enter.prevent="handleSend"
          />
          <div class="composer-actions">
            <span>消息每 2 秒自动同步</span>
            <el-button
              type="primary"
              :loading="sending"
              :disabled="!draft.trim() || selectedConversation.status !== 'OPEN'"
              @click="handleSend"
            >
              发送回复
            </el-button>
          </div>
        </footer>
      </template>

      <div v-else class="chat-placeholder">
        <span class="placeholder-icon"><ChatDotRound /></span>
        <h2>选择一个会话开始处理</h2>
        <p>有新消息的会话会优先排列，并显示未读数量。</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { ChatDotRound, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  fetchSupportConversations,
  fetchSupportMessages,
  sendSupportMessage,
  updateSupportConversationStatus
} from '../api/admin'

const statusOptions = [
  { label: '全部', value: 'ALL' },
  { label: '进行中', value: 'OPEN' },
  { label: '已结束', value: 'CLOSED' }
]

const conversations = ref([])
const selectedId = ref(null)
const messages = ref([])
const keyword = ref('')
const status = ref('OPEN')
const draft = ref('')
const conversationLoading = ref(false)
const messageLoading = ref(false)
const sending = ref(false)
const messageScroller = ref(null)

let pollTimer = null
let searchTimer = null
let refreshingMessages = false

const selectedConversation = computed(() => {
  return conversations.value.find(item => item.id === selectedId.value) || null
})

const totalUnread = computed(() => {
  return conversations.value.reduce((total, item) => total + (item.unreadAdminCount || 0), 0)
})

async function loadConversations(silent = false) {
  if (!silent) {
    conversationLoading.value = true
  }

  try {
    const list = await fetchSupportConversations({
      status: status.value,
      keyword: keyword.value
    })
    conversations.value = list

    if (selectedId.value && !list.some(item => item.id === selectedId.value)) {
      selectedId.value = null
      messages.value = []
    }
  } catch (error) {
    if (!silent) {
      ElMessage.error(error.message || '客服会话加载失败')
    }
  } finally {
    conversationLoading.value = false
  }
}

function scheduleConversationRefresh() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => loadConversations(), 300)
}

async function selectConversation(conversation) {
  selectedId.value = conversation.id
  messages.value = []
  draft.value = ''
  await loadMessages(true)
  await loadConversations(true)
}

async function loadMessages(reset = false, silent = false) {
  if (!selectedId.value || refreshingMessages) {
    return
  }

  refreshingMessages = true
  if (!silent) {
    messageLoading.value = true
  }

  const currentMessages = reset ? [] : messages.value
  const lastMessage = currentMessages[currentMessages.length - 1]

  try {
    const incoming = await fetchSupportMessages({
      conversationId: selectedId.value,
      afterId: lastMessage ? lastMessage.id : 0
    })

    if (incoming.length) {
      const knownIds = new Set(currentMessages.map(item => item.id))
      messages.value = currentMessages.concat(incoming.filter(item => !knownIds.has(item.id)))
      await scrollToBottom()
    }
  } catch (error) {
    if (!silent) {
      ElMessage.error(error.message || '消息记录加载失败')
    }
  } finally {
    refreshingMessages = false
    messageLoading.value = false
  }
}

async function handleSend() {
  const content = draft.value.trim()
  if (!content || !selectedConversation.value || sending.value) {
    return
  }

  sending.value = true
  try {
    const message = await sendSupportMessage({
      conversationId: selectedConversation.value.id,
      content
    })
    messages.value.push(message)
    draft.value = ''
    await scrollToBottom()
    await loadConversations(true)
  } catch (error) {
    ElMessage.error(error.message || '消息发送失败')
  } finally {
    sending.value = false
  }
}

async function changeConversationStatus(nextStatus) {
  if (!selectedConversation.value) {
    return
  }

  if (nextStatus === 'CLOSED') {
    try {
      await ElMessageBox.confirm('结束后用户可重新发起新的咨询。', '结束当前会话', {
        confirmButtonText: '结束会话',
        cancelButtonText: '取消',
        type: 'warning'
      })
    } catch {
      return
    }
  }

  try {
    const updated = await updateSupportConversationStatus({
      conversationId: selectedConversation.value.id,
      status: nextStatus
    })
    const index = conversations.value.findIndex(item => item.id === updated.id)
    if (index >= 0) {
      conversations.value[index] = updated
    }
    ElMessage.success(nextStatus === 'OPEN' ? '会话已重新开启' : '会话已结束')
    await loadConversations(true)
  } catch (error) {
    ElMessage.error(error.message || '会话状态更新失败')
  }
}

async function poll() {
  await Promise.all([
    loadConversations(true),
    loadMessages(false, true)
  ])
}

async function scrollToBottom() {
  await nextTick()
  if (messageScroller.value) {
    messageScroller.value.scrollTop = messageScroller.value.scrollHeight
  }
}

function avatarText(name) {
  return (name || '用').slice(0, 1)
}

function shortTime(value) {
  if (!value) {
    return ''
  }
  return value.length > 10 ? value.slice(5) : value
}

onMounted(async () => {
  await loadConversations()
  pollTimer = setInterval(poll, 2000)
})

onBeforeUnmount(() => {
  clearInterval(pollTimer)
  clearTimeout(searchTimer)
})
</script>

<style scoped>
.support-workspace {
  min-height: calc(100vh - 140px);
  display: grid;
  grid-template-columns: minmax(300px, 360px) minmax(0, 1fr);
  gap: 18px;
}

.conversation-panel,
.chat-panel {
  min-height: 0;
  overflow: hidden;
  border: 1px solid rgba(231, 236, 244, 0.9);
}

.conversation-panel {
  display: flex;
  flex-direction: column;
  padding: 20px 16px 12px;
}

.conversation-toolbar,
.conversation-heading,
.conversation-meta,
.chat-header,
.chat-user,
.composer-actions {
  display: flex;
  align-items: center;
}

.conversation-toolbar,
.chat-header,
.composer-actions {
  justify-content: space-between;
}

.panel-title {
  margin: 0;
  color: #172033;
  font-size: 20px;
}

.panel-copy {
  margin: 5px 0 0;
  color: #98a2b3;
  font-size: 12px;
}

.status-filter {
  width: 100%;
  margin-top: 14px;
}

.conversation-panel :deep(.el-input) {
  margin-top: 18px;
}

.conversation-list {
  flex: 1;
  min-height: 0;
  margin-top: 12px;
  overflow-y: auto;
}

.conversation-item {
  position: relative;
  width: 100%;
  display: flex;
  gap: 12px;
  padding: 14px 12px;
  border: 0;
  border-radius: 15px;
  background: transparent;
  color: inherit;
  font: inherit;
  text-align: left;
  cursor: pointer;
  transition: background 160ms ease, transform 160ms ease;
}

.conversation-item:hover,
.conversation-item:focus-visible {
  background: #f3f6fb;
  outline: none;
}

.conversation-item:active {
  transform: scale(0.99);
}

.conversation-item-active {
  background: #eef4ff;
  box-shadow: inset 3px 0 0 #2563eb;
}

.conversation-avatar,
.message-sender-avatar,
.agent-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border-radius: 13px;
  font-weight: 700;
}

.conversation-avatar,
.message-sender-avatar {
  width: 42px;
  height: 42px;
  background: linear-gradient(135deg, #dbeafe, #eff6ff);
  color: #1d4ed8;
}

.conversation-avatar-large {
  width: 48px;
  height: 48px;
  border-radius: 16px;
  font-size: 17px;
}

.conversation-content {
  min-width: 0;
  flex: 1;
  display: grid;
  gap: 6px;
}

.conversation-heading,
.conversation-meta {
  justify-content: space-between;
  gap: 8px;
}

.conversation-heading strong {
  min-width: 0;
  overflow: hidden;
  color: #172033;
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.conversation-heading small,
.conversation-meta {
  color: #98a2b3;
  font-size: 11px;
}

.conversation-preview {
  overflow: hidden;
  color: #667085;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.unread-badge {
  position: absolute;
  top: 9px;
  left: 42px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 2px solid #ffffff;
  border-radius: 999px;
  background: #ef4444;
  color: #ffffff;
  font-size: 10px;
  font-weight: 700;
}

.chat-panel {
  display: flex;
  flex-direction: column;
  background: #f7f9fc;
}

.chat-header {
  flex-shrink: 0;
  min-height: 78px;
  padding: 14px 20px;
  border-bottom: 1px solid #e7ecf4;
  background: #ffffff;
}

.chat-user {
  gap: 12px;
}

.chat-user-name {
  color: #172033;
  font-size: 16px;
  font-weight: 700;
}

.chat-user-meta {
  margin-top: 5px;
  color: #98a2b3;
  font-size: 12px;
}

.meta-divider {
  margin: 0 5px;
}

.message-stream {
  flex: 1;
  min-height: 360px;
  overflow-y: auto;
  padding: 28px 24px;
}

.message-line {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  margin-bottom: 22px;
}

.message-line-agent {
  justify-content: flex-end;
}

.message-content {
  max-width: min(70%, 680px);
}

.message-line-agent .message-content {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.message-bubble {
  padding: 12px 15px;
  border-radius: 5px 16px 16px 16px;
  background: #ffffff;
  color: #344054;
  line-height: 1.65;
  white-space: pre-wrap;
  word-break: break-word;
  box-shadow: 0 8px 24px rgba(15, 23, 42, 0.07);
}

.message-line-agent .message-bubble {
  border-radius: 16px 5px 16px 16px;
  background: #2563eb;
  color: #ffffff;
  box-shadow: 0 10px 26px rgba(37, 99, 235, 0.2);
}

.message-content time {
  display: block;
  margin-top: 6px;
  color: #98a2b3;
  font-size: 11px;
}

.message-sender-avatar,
.agent-mark {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  font-size: 12px;
}

.agent-mark {
  background: #172033;
  color: #ffffff;
}

.message-empty {
  margin: 80px auto;
  color: #98a2b3;
  text-align: center;
}

.composer-area {
  flex-shrink: 0;
  padding: 16px 20px 18px;
  border-top: 1px solid #e7ecf4;
  background: #ffffff;
}

.composer-actions {
  margin-top: 12px;
  color: #98a2b3;
  font-size: 12px;
}

.chat-placeholder {
  height: 100%;
  min-height: 520px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #667085;
  text-align: center;
}

.placeholder-icon {
  width: 72px;
  height: 72px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 24px;
  background: #e8f0ff;
  color: #2563eb;
  font-size: 30px;
}

.chat-placeholder h2 {
  margin: 20px 0 8px;
  color: #344054;
  font-size: 20px;
}

.chat-placeholder p {
  margin: 0;
  font-size: 13px;
}

@media (max-width: 980px) {
  .support-workspace {
    grid-template-columns: 1fr;
  }

  .conversation-panel {
    max-height: 420px;
  }

  .chat-panel {
    min-height: 620px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .conversation-item {
    transition: none;
  }
}
</style>
