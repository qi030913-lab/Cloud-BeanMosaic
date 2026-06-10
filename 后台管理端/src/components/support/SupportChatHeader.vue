<template>
  <header class="chat-header">
    <div class="chat-user">
      <span class="conversation-avatar conversation-avatar-large">
        {{ avatarText(conversation.userNickname) }}
      </span>
      <div>
        <div class="chat-user-name">{{ conversation.userNickname }}</div>
        <div class="chat-user-meta">{{ getSupportConversationMetaText(conversation) }}</div>
      </div>
    </div>
    <el-button
      plain
      :type="getSupportConversationStatusActionType(conversation.status)"
      @click="$emit('status-change', getSupportConversationStatusActionNextStatus(conversation.status))"
    >
      {{ getSupportConversationStatusActionLabel(conversation.status) }}
    </el-button>
  </header>
</template>

<script setup>
import { avatarText } from '../../lib/supportInbox'
import {
  getSupportConversationMetaText,
  getSupportConversationStatusActionLabel,
  getSupportConversationStatusActionNextStatus,
  getSupportConversationStatusActionType
} from './supportChatHeaderState'

defineProps({
  conversation: {
    type: Object,
    required: true
  }
})

defineEmits(['status-change'])
</script>

<style scoped>
.chat-header,
.chat-user {
  display: flex;
  align-items: center;
}

.chat-header {
  flex-shrink: 0;
  min-height: 78px;
  justify-content: space-between;
  padding: 14px 20px;
  border-bottom: 1px solid #e7ecf4;
  background: #ffffff;
}

.chat-user {
  gap: 12px;
}

.conversation-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 42px;
  height: 42px;
  border-radius: 13px;
  background: linear-gradient(135deg, #dbeafe, #eff6ff);
  color: #1d4ed8;
  font-weight: 700;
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
</style>
