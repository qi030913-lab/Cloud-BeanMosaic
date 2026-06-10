<template>
  <aside class="conversation-panel panel-card">
    <SupportConversationPanelHeader :count-text="countText" :total-unread="totalUnread" />

    <SupportConversationFilters
      :keyword="keyword"
      :status="status"
      :status-options="statusOptions"
      @update:keyword="value => emit('update:keyword', value)"
      @search="$emit('search')"
      @status-change="value => $emit('status-change', value)"
    />

    <SupportConversationResults
      :conversations="conversations"
      :loading="loading"
      :selected-id="selectedId"
      @select="$emit('select', $event)"
    />
  </aside>
</template>

<script setup>
import { computed } from 'vue'
import SupportConversationFilters from './SupportConversationFilters.vue'
import SupportConversationPanelHeader from './SupportConversationPanelHeader.vue'
import SupportConversationResults from './SupportConversationResults.vue'
import { getSupportConversationCountText } from './supportConversationListState'

const props = defineProps({
  conversations: {
    type: Array,
    required: true
  },
  totalUnread: {
    type: Number,
    required: true
  },
  loading: {
    type: Boolean,
    required: true
  },
  keyword: {
    type: String,
    required: true
  },
  status: {
    type: String,
    required: true
  },
  selectedId: {
    type: Number,
    default: null
  },
  statusOptions: {
    type: Array,
    required: true
  }
})

const emit = defineEmits(['update:keyword', 'search', 'status-change', 'select'])

const countText = computed(() => getSupportConversationCountText(props.conversations))
</script>

<style scoped>
.conversation-panel {
  display: flex;
  flex-direction: column;
  min-height: 0;
  padding: 20px 16px 12px;
  overflow: hidden;
  border: 1px solid rgba(231, 236, 244, 0.9);
}

@media (max-width: 980px) {
  .conversation-panel {
    max-height: 420px;
  }
}
</style>
