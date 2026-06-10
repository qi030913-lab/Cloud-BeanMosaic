import { computed } from 'vue'
import { useSupportInbox } from '../useSupportInbox'

export function useSupportViewState() {
  const supportInbox = useSupportInbox()

  const keyword = computed({
    get: () => supportInbox.keyword.value,
    set: value => {
      supportInbox.keyword.value = value
    }
  })

  const draft = computed({
    get: () => supportInbox.draft.value,
    set: value => {
      supportInbox.draft.value = value
    }
  })

  function handleStatusChange(nextStatus) {
    supportInbox.status.value = nextStatus
    supportInbox.loadConversations()
  }

  function handleDraftChange(nextDraft) {
    supportInbox.draft.value = nextDraft
  }

  return {
    conversations: supportInbox.conversations,
    selectedId: supportInbox.selectedId,
    messages: supportInbox.messages,
    keyword,
    status: computed(() => supportInbox.status.value),
    draft,
    conversationLoading: supportInbox.conversationLoading,
    messageLoading: supportInbox.messageLoading,
    sending: supportInbox.sending,
    selectedConversation: supportInbox.selectedConversation,
    totalUnread: supportInbox.totalUnread,
    assignMessageScroller: supportInbox.assignMessageScroller,
    scheduleConversationRefresh: supportInbox.scheduleConversationRefresh,
    selectConversation: supportInbox.selectConversation,
    handleSend: supportInbox.handleSend,
    changeConversationStatus: supportInbox.changeConversationStatus,
    handleStatusChange,
    handleDraftChange
  }
}
