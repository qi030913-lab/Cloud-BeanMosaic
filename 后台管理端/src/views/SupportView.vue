<template>
  <div class="support-workspace">
    <SupportConversationList
      v-model:keyword="keyword"
      :conversations="conversations"
      :total-unread="totalUnread"
      :loading="conversationLoading"
      :status="status"
      :selected-id="selectedId"
      :status-options="supportStatusOptions"
      @search="scheduleConversationRefresh"
      @status-change="handleStatusChange"
      @select="selectConversation"
    />

    <SupportChatPanel
      :conversation="selectedConversation"
      :messages="messages"
      :draft="draft"
      :loading="messageLoading"
      :sending="sending"
      :set-message-scroller="supportInbox.assignMessageScroller"
      @update:draft="handleDraftChange"
      @send="handleSend"
      @status-change="changeConversationStatus"
    />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import SupportChatPanel from '../components/support/SupportChatPanel.vue'
import SupportConversationList from '../components/support/SupportConversationList.vue'
import { useSupportInbox } from '../composables/useSupportInbox'
import { supportStatusOptions } from '../lib/supportInbox'

const supportInbox = useSupportInbox()

const conversations = supportInbox.conversations
const selectedId = supportInbox.selectedId
const messages = supportInbox.messages
const keyword = computed({
  get: () => supportInbox.keyword.value,
  set: value => {
    supportInbox.keyword.value = value
  }
})
const status = computed(() => supportInbox.status.value)
const draft = computed({
  get: () => supportInbox.draft.value,
  set: value => {
    supportInbox.draft.value = value
  }
})
const conversationLoading = supportInbox.conversationLoading
const messageLoading = supportInbox.messageLoading
const sending = supportInbox.sending
const selectedConversation = supportInbox.selectedConversation
const totalUnread = supportInbox.totalUnread
const scheduleConversationRefresh = supportInbox.scheduleConversationRefresh
const selectConversation = supportInbox.selectConversation
const handleSend = supportInbox.handleSend
const changeConversationStatus = supportInbox.changeConversationStatus

function handleStatusChange(nextStatus) {
  supportInbox.status.value = nextStatus
  supportInbox.loadConversations()
}

function handleDraftChange(nextDraft) {
  supportInbox.draft.value = nextDraft
}
</script>

<style scoped>
.support-workspace {
  min-height: calc(100vh - 140px);
  display: grid;
  grid-template-columns: minmax(300px, 360px) minmax(0, 1fr);
  gap: 18px;
}

@media (max-width: 980px) {
  .support-workspace {
    grid-template-columns: 1fr;
  }
}
</style>
