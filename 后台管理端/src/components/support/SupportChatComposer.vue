<template>
  <footer class="composer-area">
    <el-input
      :model-value="draft"
      type="textarea"
      resize="none"
      :rows="3"
      maxlength="1000"
      show-word-limit
      :disabled="!isSupportConversationReplyEnabled(conversationStatus)"
      :placeholder="getSupportComposerPlaceholder(conversationStatus)"
      @update:model-value="value => $emit('update:draft', value)"
      @keydown.ctrl.enter.prevent="$emit('send')"
    />
    <div class="composer-actions">
      <span>{{ supportComposerSyncText }}</span>
      <el-button
        type="primary"
        :loading="sending"
        :disabled="!canSendSupportReply(draft, conversationStatus)"
        @click="$emit('send')"
      >
        {{ supportComposerSendText }}
      </el-button>
    </div>
  </footer>
</template>

<script setup>
import {
  canSendSupportReply,
  getSupportComposerPlaceholder,
  isSupportConversationReplyEnabled,
  supportComposerSendText,
  supportComposerSyncText
} from './supportChatComposerState'

defineProps({
  draft: {
    type: String,
    required: true
  },
  sending: {
    type: Boolean,
    required: true
  },
  conversationStatus: {
    type: String,
    required: true
  }
})

defineEmits(['update:draft', 'send'])
</script>

<style scoped>
.composer-area {
  flex-shrink: 0;
  padding: 16px 20px 18px;
  border-top: 1px solid #e7ecf4;
  background: #ffffff;
}

.composer-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  color: #98a2b3;
  font-size: 12px;
}
</style>
