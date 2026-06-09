<template>
  <div :ref="setScroller" v-loading="loading" class="message-stream">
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
</template>

<script setup>
import { avatarText } from '../../lib/supportInbox'

defineProps({
  conversation: {
    type: Object,
    required: true
  },
  messages: {
    type: Array,
    required: true
  },
  loading: {
    type: Boolean,
    required: true
  },
  setScroller: {
    type: Function,
    required: true
  }
})
</script>

<style scoped>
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
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 34px;
  height: 34px;
  border-radius: 11px;
  font-size: 12px;
  font-weight: 700;
}

.message-sender-avatar {
  background: linear-gradient(135deg, #dbeafe, #eff6ff);
  color: #1d4ed8;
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
</style>
