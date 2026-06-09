<template>
  <section class="chat-panel panel-card">
    <template v-if="conversation">
      <header class="chat-header">
        <div class="chat-user">
          <span class="conversation-avatar conversation-avatar-large">
            {{ avatarText(conversation.userNickname) }}
          </span>
          <div>
            <div class="chat-user-name">{{ conversation.userNickname }}</div>
            <div class="chat-user-meta">
              {{ conversation.userPhone || '未留手机号' }}
              <span class="meta-divider">·</span>
              会话 #{{ conversation.id }}
            </div>
          </div>
        </div>
        <el-button
          v-if="conversation.status === 'OPEN'"
          plain
          @click="$emit('status-change', 'CLOSED')"
        >
          结束会话
        </el-button>
        <el-button v-else type="primary" plain @click="$emit('status-change', 'OPEN')">
          重新开启
        </el-button>
      </header>

      <div :ref="setMessageScroller" v-loading="loading" class="message-stream">
        <div v-if="!loading && !messages.length" class="message-empty">
          暂无消息记录
        </div>

        <div
          v-for="message in messages"
          :key="message.id"
          class="message-line"
          :class="{ 'message-line-agent': message.senderType === 'AGENT' }"
        >
          <span v-if="message.senderType !== 'AGENT'" class="message-sender-avatar">
            {{ avatarText(conversation.userNickname) }}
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
          :model-value="draft"
          type="textarea"
          resize="none"
          :rows="3"
          maxlength="1000"
          show-word-limit
          :disabled="conversation.status !== 'OPEN'"
          :placeholder="conversation.status === 'OPEN' ? '输入回复，Ctrl + Enter 发送' : '会话已结束，重新开启后可回复'"
          @update:model-value="value => $emit('update:draft', value)"
          @keydown.ctrl.enter.prevent="$emit('send')"
        />
        <div class="composer-actions">
          <span>消息每 2 秒自动同步</span>
          <el-button
            type="primary"
            :loading="sending"
            :disabled="!draft.trim() || conversation.status !== 'OPEN'"
            @click="$emit('send')"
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
</template>

<script setup>
import { ChatDotRound } from '@element-plus/icons-vue'
import { avatarText } from '../../composables/useSupportInbox'

defineProps({
  conversation: {
    type: Object,
    default: null
  },
  messages: {
    type: Array,
    required: true
  },
  draft: {
    type: String,
    required: true
  },
  loading: {
    type: Boolean,
    required: true
  },
  sending: {
    type: Boolean,
    required: true
  },
  setMessageScroller: {
    type: Function,
    required: true
  }
})

defineEmits(['update:draft', 'send', 'status-change'])
</script>

<style scoped>
.chat-panel {
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
  border: 1px solid rgba(231, 236, 244, 0.9);
  background: #f7f9fc;
}

.chat-header,
.chat-user,
.composer-actions {
  display: flex;
  align-items: center;
}

.chat-header,
.composer-actions {
  justify-content: space-between;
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
  max-width: 340px;
  margin: 0;
  line-height: 1.7;
}

@media (max-width: 980px) {
  .chat-panel {
    min-height: 620px;
  }
}
</style>
