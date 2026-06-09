<template>
  <aside class="conversation-panel panel-card">
    <div class="conversation-toolbar">
      <div>
        <h2 class="panel-title">会话队列</h2>
        <p class="panel-copy">{{ conversations.length }} 个匹配会话</p>
      </div>
      <el-badge :value="totalUnread" :hidden="!totalUnread" />
    </div>

    <el-input
      v-model="localKeyword"
      clearable
      placeholder="搜索昵称或手机号"
      :prefix-icon="Search"
      @input="$emit('search')"
    />

    <el-segmented
      :model-value="status"
      class="status-filter"
      :options="statusOptions"
      @change="value => $emit('status-change', value)"
    />

    <div v-loading="loading" class="conversation-list">
      <SupportConversationItem
        v-for="item in conversations"
        :key="item.id"
        :item="item"
        :selected="item.id === selectedId"
        @select="$emit('select', $event)"
      />

      <el-empty
        v-if="!loading && !conversations.length"
        description="暂无匹配的客服会话"
        :image-size="88"
      />
    </div>
  </aside>
</template>

<script setup>
import { Search } from '@element-plus/icons-vue'
import { computed } from 'vue'
import SupportConversationItem from './SupportConversationItem.vue'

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

const localKeyword = computed({
  get: () => props.keyword,
  set: value => emit('update:keyword', value)
})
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

.conversation-toolbar {
  display: flex;
  align-items: center;
}

.conversation-toolbar {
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

@media (max-width: 980px) {
  .conversation-panel {
    max-height: 420px;
  }
}
</style>
