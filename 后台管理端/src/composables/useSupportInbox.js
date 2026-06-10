import { useSupportConversationList } from './support/useSupportConversationList'
import { useSupportConversationState } from './support/useSupportConversationState'
import { useSupportConversationStatus } from './support/useSupportConversationStatus'
import { useSupportMessageSession } from './support/useSupportMessageSession'
import { useSupportPolling } from './support/useSupportPolling'

export function useSupportInbox() {
  const state = useSupportConversationState()

  let refreshConversations = async () => {}

  const messageSession = useSupportMessageSession(
    () => state.selectedConversation.value,
    async () => refreshConversations(true)
  )

  const conversationList = useSupportConversationList(state, messageSession)
  refreshConversations = conversationList.loadConversations

  const conversationStatus = useSupportConversationStatus(state, conversationList.loadConversations)

  async function poll() {
    await Promise.all([
      conversationList.loadConversations(true),
      messageSession.loadMessages(false, true)
    ])
  }

  useSupportPolling(conversationList.loadConversations, poll)

  return {
    conversations: state.conversations,
    selectedId: state.selectedId,
    messages: messageSession.messages,
    keyword: state.keyword,
    status: state.status,
    draft: messageSession.draft,
    conversationLoading: state.conversationLoading,
    messageLoading: messageSession.messageLoading,
    sending: messageSession.sending,
    messageScroller: messageSession.messageScroller,
    assignMessageScroller: messageSession.assignMessageScroller,
    selectedConversation: state.selectedConversation,
    totalUnread: state.totalUnread,
    loadConversations: conversationList.loadConversations,
    scheduleConversationRefresh: conversationList.scheduleConversationRefresh,
    selectConversation: conversationList.selectConversation,
    handleSend: messageSession.handleSend,
    changeConversationStatus: conversationStatus.changeConversationStatus
  }
}
