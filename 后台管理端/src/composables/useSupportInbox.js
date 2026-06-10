import { computed, onBeforeUnmount, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  fetchSupportConversations,
  updateSupportConversationStatus
} from '../api/admin'
import {
  countUnreadConversations,
  findSelectedConversation,
  shouldResetSelectedConversation
} from '../lib/supportInbox'
import { useSupportMessageSession } from './support/useSupportMessageSession'
import { useSupportPolling } from './support/useSupportPolling'

export function useSupportInbox() {
  const conversations = ref([])
  const selectedId = ref(null)
  const keyword = ref('')
  const status = ref('OPEN')
  const conversationLoading = ref(false)

  let searchTimer = null

  const selectedConversation = computed(() => {
    return findSelectedConversation(conversations.value, selectedId.value)
  })

  const totalUnread = computed(() => {
    return countUnreadConversations(conversations.value)
  })

  const messageSession = useSupportMessageSession(
    () => selectedConversation.value,
    async () => loadConversations(true)
  )

  async function loadConversations(silent = false) {
    if (!silent) {
      conversationLoading.value = true
    }

    try {
      const list = await fetchSupportConversations({
        status: status.value,
        keyword: keyword.value
      })
      conversations.value = list

      if (shouldResetSelectedConversation(list, selectedId.value)) {
        selectedId.value = null
        messageSession.clearMessages()
      }
    } catch (error) {
      if (!silent) {
        ElMessage.error(error.message || '客服会话加载失败')
      }
    } finally {
      conversationLoading.value = false
    }
  }

  function scheduleConversationRefresh() {
    clearTimeout(searchTimer)
    searchTimer = setTimeout(() => loadConversations(), 300)
  }

  async function selectConversation(conversation) {
    selectedId.value = conversation.id
    messageSession.resetSession()
    await messageSession.loadMessages(true)
    await loadConversations(true)
  }

  async function changeConversationStatus(nextStatus) {
    if (!selectedConversation.value) {
      return
    }

    if (nextStatus === 'CLOSED') {
      try {
        await ElMessageBox.confirm('结束后用户可重新发起新的咨询。', '结束当前会话', {
          confirmButtonText: '结束会话',
          cancelButtonText: '取消',
          type: 'warning'
        })
      } catch {
        return
      }
    }

    try {
      const updated = await updateSupportConversationStatus({
        conversationId: selectedConversation.value.id,
        status: nextStatus
      })
      const index = conversations.value.findIndex(item => item.id === updated.id)
      if (index >= 0) {
        conversations.value[index] = updated
      }
      ElMessage.success(nextStatus === 'OPEN' ? '会话已重新开启' : '会话已结束')
      await loadConversations(true)
    } catch (error) {
      ElMessage.error(error.message || '会话状态更新失败')
    }
  }

  async function poll() {
    await Promise.all([
      loadConversations(true),
      messageSession.loadMessages(false, true)
    ])
  }

  onBeforeUnmount(() => {
    clearTimeout(searchTimer)
  })

  useSupportPolling(loadConversations, poll)

  return {
    conversations,
    selectedId,
    messages: messageSession.messages,
    keyword,
    status,
    draft: messageSession.draft,
    conversationLoading,
    messageLoading: messageSession.messageLoading,
    sending: messageSession.sending,
    messageScroller: messageSession.messageScroller,
    assignMessageScroller: messageSession.assignMessageScroller,
    selectedConversation,
    totalUnread,
    loadConversations,
    scheduleConversationRefresh,
    selectConversation,
    handleSend: messageSession.handleSend,
    changeConversationStatus
  }
}
