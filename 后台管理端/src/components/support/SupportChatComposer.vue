<template>
  <footer class="composer-area">
    <el-input
      :model-value="draft"
      type="textarea"
      resize="none"
      :rows="3"
      maxlength="1000"
      show-word-limit
      :disabled="conversationStatus !== 'OPEN'"
      :placeholder="conversationStatus === 'OPEN' ? '输入回复，Ctrl + Enter 发送' : '会话已结束，重新开启后可回复'"
      @update:model-value="value => $emit('update:draft', value)"
      @keydown.ctrl.enter.prevent="$emit('send')"
    />
    <div class="composer-actions">
      <span>消息每 2 秒自动同步</span>
      <el-button
        type="primary"
        :loading="sending"
        :disabled="!draft.trim() || conversationStatus !== 'OPEN'"
        @click="$emit('send')"
      >
        发送回复
      </el-button>
    </div>
  </footer>
</template>

<script setup>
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
