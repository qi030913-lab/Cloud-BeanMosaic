<template>
  <div class="message-line" :class="{ 'message-line-agent': agentMessage }">
    <span v-if="!agentMessage" class="message-sender-avatar">
      {{ userAvatarText }}
    </span>
    <div class="message-content">
      <div class="message-bubble">{{ message.content }}</div>
      <time>{{ message.createdAt }}</time>
    </div>
    <span v-if="agentMessage" class="agent-mark">{{ supportAgentMarkText }}</span>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { isSupportAgentMessage, supportAgentMarkText } from './supportMessageStreamState'

const props = defineProps({
  message: {
    type: Object,
    required: true
  },
  userAvatarText: {
    type: String,
    required: true
  }
})

const agentMessage = computed(() => isSupportAgentMessage(props.message))
</script>

<style scoped>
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
</style>
