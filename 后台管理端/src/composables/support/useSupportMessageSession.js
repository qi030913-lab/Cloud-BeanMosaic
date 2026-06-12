import { nextTick, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchSupportMessages, sendSupportMessage } from '../../api/admin.js'
import { mergeSupportMessages } from '../../lib/supportInbox.js'

export function useSupportMessageSession(
  getSelectedConversation,
  onMessageSent,
  api = {
    fetchSupportMessages,
    sendSupportMessage
  }
) {
  const messages = ref([])
  const draft = ref('')
  const messageLoading = ref(false)
  const sending = ref(false)
  const messageScroller = ref(null)

  let activeSessionVersion = 0
  let refreshingScopeKey = null

  function createSessionScope() {
    const selectedConversation = getSelectedConversation()
    if (!selectedConversation || !selectedConversation.id) {
      return null
    }

    return {
      conversationId: selectedConversation.id,
      version: activeSessionVersion,
      key: `${selectedConversation.id}:${activeSessionVersion}`
    }
  }

  function isActiveScope(scope) {
    const selectedConversation = getSelectedConversation()
    return (
      scope &&
      selectedConversation &&
      selectedConversation.id === scope.conversationId &&
      scope.version === activeSessionVersion
    )
  }

  async function loadMessages(reset = false, silent = false) {
    const scope = createSessionScope()

    if (!scope || refreshingScopeKey === scope.key) {
      return
    }

    refreshingScopeKey = scope.key
    if (!silent) {
      messageLoading.value = true
    }

    const currentMessages = reset ? [] : messages.value
    const lastMessage = currentMessages[currentMessages.length - 1]

    try {
      const incoming = await api.fetchSupportMessages({
        conversationId: scope.conversationId,
        afterId: lastMessage ? lastMessage.id : 0
      })

      if (!isActiveScope(scope)) {
        return
      }

      if (incoming.length) {
        messages.value = mergeSupportMessages(currentMessages, incoming)
        await scrollToBottom()
      }
    } catch (error) {
      if (!silent) {
        ElMessage.error(error.message || '消息记录加载失败')
      }
    } finally {
      if (refreshingScopeKey === scope.key) {
        refreshingScopeKey = null
      }
      if (isActiveScope(scope)) {
        messageLoading.value = false
      }
    }
  }

  async function handleSend() {
    const scope = createSessionScope()
    const selectedConversation = getSelectedConversation()
    const content = draft.value.trim()

    if (!content || !selectedConversation || !scope || sending.value) {
      return
    }

    sending.value = true

    try {
      const message = await api.sendSupportMessage({
        conversationId: scope.conversationId,
        content
      })
      if (isActiveScope(scope)) {
        messages.value.push(message)
        draft.value = ''
        await scrollToBottom()
      }
      await onMessageSent()
    } catch (error) {
      ElMessage.error(error.message || '消息发送失败')
    } finally {
      if (isActiveScope(scope)) {
        sending.value = false
      }
    }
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

  function clearMessages() {
    messages.value = []
  }

  function resetSession() {
    activeSessionVersion += 1
    clearMessages()
    draft.value = ''
    messageLoading.value = false
    sending.value = false
  }

  return {
    messages,
    draft,
    messageLoading,
    sending,
    messageScroller,
    loadMessages,
    handleSend,
    assignMessageScroller,
    clearMessages,
    resetSession
  }
}
