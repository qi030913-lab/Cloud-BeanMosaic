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
      :set-message-scroller="assignMessageScroller"
      @update:draft="handleDraftChange"
      @send="handleSend"
      @status-change="changeConversationStatus"
    />
  </div>
</template>

<script setup>
import SupportChatPanel from '../components/support/SupportChatPanel.vue'
import SupportConversationList from '../components/support/SupportConversationList.vue'
import { useSupportViewState } from '../composables/support/useSupportViewState'
import { supportStatusOptions } from '../lib/supportInbox'

const supportView = useSupportViewState()

const conversations = supportView.conversations
const selectedId = supportView.selectedId
const messages = supportView.messages
const keyword = supportView.keyword
const status = supportView.status
const draft = supportView.draft
const conversationLoading = supportView.conversationLoading
const messageLoading = supportView.messageLoading
const sending = supportView.sending
const selectedConversation = supportView.selectedConversation
const totalUnread = supportView.totalUnread
const assignMessageScroller = supportView.assignMessageScroller
const scheduleConversationRefresh = supportView.scheduleConversationRefresh
const selectConversation = supportView.selectConversation
const handleSend = supportView.handleSend
const changeConversationStatus = supportView.changeConversationStatus
const handleStatusChange = supportView.handleStatusChange
const handleDraftChange = supportView.handleDraftChange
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
