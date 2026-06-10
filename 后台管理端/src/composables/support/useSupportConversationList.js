import { onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchSupportConversations } from '../../api/admin'
import { shouldResetSelectedConversation } from '../../lib/supportInbox'

export function useSupportConversationList(state, messageSession) {
  let searchTimer = null

  async function loadConversations(silent = false) {
    if (!silent) {
      state.conversationLoading.value = true
    }

    try {
      const list = await fetchSupportConversations({
        status: state.status.value,
        keyword: state.keyword.value
      })
      state.conversations.value = list

      if (shouldResetSelectedConversation(list, state.selectedId.value)) {
        state.selectedId.value = null
        messageSession.clearMessages()
      }
    } catch (error) {
      if (!silent) {
        ElMessage.error(error.message || '客服会话加载失败')
      }
    } finally {
      state.conversationLoading.value = false
    }
  }

  function scheduleConversationRefresh() {
    clearTimeout(searchTimer)
    searchTimer = setTimeout(() => loadConversations(), 300)
  }

  async function selectConversation(conversation) {
    state.selectedId.value = conversation.id
    messageSession.resetSession()
    await messageSession.loadMessages(true)
    await loadConversations(true)
  }

  onBeforeUnmount(() => {
    clearTimeout(searchTimer)
  })

  return {
    loadConversations,
    scheduleConversationRefresh,
    selectConversation
  }
}
