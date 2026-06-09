import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  fetchSupportConversations,
  fetchSupportMessages,
  sendSupportMessage,
  updateSupportConversationStatus
} from '../api/admin'

export const supportStatusOptions = [
  { label: '全部', value: 'ALL' },
  { label: '进行中', value: 'OPEN' },
  { label: '已结束', value: 'CLOSED' }
]

export function avatarText(name) {
  return (name || '用').slice(0, 1)
}

export function shortTime(value) {
  if (!value) {
    return ''
  }
  return value.length > 10 ? value.slice(5) : value
}

export function useSupportInbox() {
  const conversations = ref([])
  const selectedId = ref(null)
  const messages = ref([])
  const keyword = ref('')
  const status = ref('OPEN')
  const draft = ref('')
  const conversationLoading = ref(false)
  const messageLoading = ref(false)
  const sending = ref(false)
  const messageScroller = ref(null)

  let pollTimer = null
  let searchTimer = null
  let refreshingMessages = false

  const selectedConversation = computed(() => {
    return conversations.value.find(item => item.id === selectedId.value) || null
  })

  const totalUnread = computed(() => {
    return conversations.value.reduce((total, item) => total + (item.unreadAdminCount || 0), 0)
  })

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

      if (selectedId.value && !list.some(item => item.id === selectedId.value)) {
        selectedId.value = null
        messages.value = []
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
    messages.value = []
    draft.value = ''
    await loadMessages(true)
    await loadConversations(true)
  }

  async function loadMessages(reset = false, silent = false) {
    if (!selectedId.value || refreshingMessages) {
      return
    }

    refreshingMessages = true
    if (!silent) {
      messageLoading.value = true
    }

    const currentMessages = reset ? [] : messages.value
    const lastMessage = currentMessages[currentMessages.length - 1]

    try {
      const incoming = await fetchSupportMessages({
        conversationId: selectedId.value,
        afterId: lastMessage ? lastMessage.id : 0
      })

      if (incoming.length) {
        const knownIds = new Set(currentMessages.map(item => item.id))
        messages.value = currentMessages.concat(incoming.filter(item => !knownIds.has(item.id)))
        await scrollToBottom()
      }
    } catch (error) {
      if (!silent) {
        ElMessage.error(error.message || '消息记录加载失败')
      }
    } finally {
      refreshingMessages = false
      messageLoading.value = false
    }
  }

  async function handleSend() {
    const content = draft.value.trim()
    if (!content || !selectedConversation.value || sending.value) {
      return
    }

    sending.value = true
    try {
      const message = await sendSupportMessage({
        conversationId: selectedConversation.value.id,
        content
      })
      messages.value.push(message)
      draft.value = ''
      await scrollToBottom()
      await loadConversations(true)
    } catch (error) {
      ElMessage.error(error.message || '消息发送失败')
    } finally {
      sending.value = false
    }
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
      loadMessages(false, true)
    ])
  }

  async function scrollToBottom() {
    await nextTick()
    if (messageScroller.value) {
      messageScroller.value.scrollTop = messageScroller.value.scrollHeight
    }
  }

  function assignMessageScroller(element) {
    messageScroller.value = element
  }

  onMounted(async () => {
    await loadConversations()
    pollTimer = setInterval(poll, 2000)
  })

  onBeforeUnmount(() => {
    clearInterval(pollTimer)
    clearTimeout(searchTimer)
  })

  return {
    conversations,
    selectedId,
    messages,
    keyword,
    status,
    draft,
    conversationLoading,
    messageLoading,
    sending,
    messageScroller,
    assignMessageScroller,
    selectedConversation,
    totalUnread,
    loadConversations,
    scheduleConversationRefresh,
    selectConversation,
    handleSend,
    changeConversationStatus
  }
}
