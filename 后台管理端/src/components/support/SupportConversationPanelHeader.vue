<template>
  <div class="conversation-toolbar">
    <div>
      <h2 class="panel-title">会话队列</h2>
      <p class="panel-copy">{{ countText }}</p>
    </div>
    <el-badge :value="totalUnread" :hidden="badgeHidden" />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { getSupportConversationBadgeHidden } from './supportConversationPanelState'

const props = defineProps({
  countText: {
    type: String,
    required: true
  },
  totalUnread: {
    type: Number,
    required: true
  }
})

const badgeHidden = computed(() => getSupportConversationBadgeHidden(props.totalUnread))
</script>

<style scoped>
.conversation-toolbar {
  display: flex;
  align-items: center;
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
</style>
