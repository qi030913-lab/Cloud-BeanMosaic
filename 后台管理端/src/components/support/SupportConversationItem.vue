<template>
  <button
    type="button"
    class="conversation-item"
    :class="{ 'conversation-item-active': selected }"
    @click="$emit('select', item)"
  >
    <span class="conversation-avatar">{{ avatarText(item.userNickname) }}</span>
    <span class="conversation-content">
      <span class="conversation-heading">
        <strong>{{ getConversationDisplayName(item) }}</strong>
        <small>{{ shortTime(item.lastMessageAt) }}</small>
      </span>
      <span class="conversation-preview">{{ getConversationPreview(item) }}</span>
      <span class="conversation-meta">
        <span>{{ getConversationPhone(item) }}</span>
        <el-tag size="small" effect="plain" :type="supportStatusTagType(item.status)">
          {{ supportStatusLabel(item.status) }}
        </el-tag>
      </span>
    </span>
    <span v-if="item.unreadAdminCount" class="unread-badge">
      {{ getUnreadBadgeText(item.unreadAdminCount) }}
    </span>
  </button>
</template>

<script setup>
import {
  avatarText,
  shortTime,
  supportStatusLabel,
  supportStatusTagType
} from '../../lib/supportInbox'
import {
  getConversationDisplayName,
  getConversationPhone,
  getConversationPreview,
  getUnreadBadgeText
} from './supportConversationItemState'

defineProps({
  item: {
    type: Object,
    required: true
  },
  selected: {
    type: Boolean,
    required: true
  }
})

defineEmits(['select'])
</script>

<style scoped>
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
  display: flex;
  align-items: center;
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

@media (prefers-reduced-motion: reduce) {
  .conversation-item {
    transition: none;
  }
}
</style>
