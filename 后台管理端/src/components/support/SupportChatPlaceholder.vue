<template>
  <div class="chat-placeholder">
    <span class="placeholder-icon"><ChatDotRound /></span>
    <h2>选择一个会话开始处理</h2>
    <p>有新消息的会话会优先排列，并显示未读数量。</p>
  </div>
</template>

<script setup>
import { ChatDotRound } from '@element-plus/icons-vue'
</script>

<style scoped>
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
</style>
