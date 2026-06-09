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
      <button
        v-for="item in conversations"
        :key="item.id"
        type="button"
        class="conversation-item"
        :class="{ 'conversation-item-active': item.id === selectedId }"
        @click="$emit('select', item)"
      >
        <span class="conversation-avatar">{{ avatarText(item.userNickname) }}</span>
        <span class="conversation-content">
          <span class="conversation-heading">
            <strong>{{ item.userNickname || `用户 ${item.userId}` }}</strong>
            <small>{{ shortTime(item.lastMessageAt) }}</small>
          </span>
          <span class="conversation-preview">{{ item.lastMessage || '暂无消息' }}</span>
          <span class="conversation-meta">
            <span>{{ item.userPhone || '未留手机号' }}</span>
            <el-tag
              size="small"
              effect="plain"
              :type="item.status === 'OPEN' ? 'success' : 'info'"
            >
              {{ item.status === 'OPEN' ? '进行中' : '已结束' }}
            </el-tag>
          </span>
        </span>
        <span v-if="item.unreadAdminCount" class="unread-badge">
          {{ item.unreadAdminCount > 99 ? '99+' : item.unreadAdminCount }}
        </span>
      </button>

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
import { avatarText, shortTime } from '../../composables/useSupportInbox'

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

.conversation-toolbar,
.conversation-heading,
.conversation-meta {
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

.conversation-item {
  position: relative;
  width: 100%;
  display: flex;
  gap: 12px;
  padding: 14px 12px;
  border: 0;
  border-radius: 15px;
  background: transparent;
  color: inherit;
  font: inherit;
  text-align: left;
  cursor: pointer;
  transition: background 160ms ease, transform 160ms ease;
}

.conversation-item:hover,
.conversation-item:focus-visible {
  background: #f3f6fb;
  outline: none;
}

.conversation-item:active {
  transform: scale(0.99);
}

.conversation-item-active {
  background: #eef4ff;
  box-shadow: inset 3px 0 0 #2563eb;
}

.conversation-avatar {
  width: 42px;
  height: 42px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border-radius: 13px;
  background: linear-gradient(135deg, #dbeafe, #eff6ff);
  color: #1d4ed8;
  font-weight: 700;
}

.conversation-content {
  min-width: 0;
  flex: 1;
  display: grid;
  gap: 6px;
}

.conversation-heading,
.conversation-meta {
  justify-content: space-between;
  gap: 8px;
}

.conversation-heading strong {
  min-width: 0;
  overflow: hidden;
  color: #172033;
  font-size: 14px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.conversation-heading small,
.conversation-meta {
  color: #98a2b3;
  font-size: 11px;
}

.conversation-preview {
  overflow: hidden;
  color: #667085;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.unread-badge {
  position: absolute;
  top: 9px;
  left: 42px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 2px solid #ffffff;
  border-radius: 999px;
  background: #ef4444;
  color: #ffffff;
  font-size: 10px;
  font-weight: 700;
}

@media (max-width: 980px) {
  .conversation-panel {
    max-height: 420px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .conversation-item {
    transition: none;
  }
}
</style>
