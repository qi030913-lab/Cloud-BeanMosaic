import { nextTick, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchSupportMessages, sendSupportMessage } from '../../api/admin'
import { mergeSupportMessages } from '../../lib/supportInbox'

export function useSupportMessageSession(getSelectedConversation, onMessageSent) {
  const messages = ref([])
  const draft = ref('')
  const messageLoading = ref(false)
  const sending = ref(false)
  const messageScroller = ref(null)

  let refreshingMessages = false

  async function loadMessages(reset = false, silent = false) {
    const selectedConversation = getSelectedConversation()
    const selectedId = selectedConversation ? selectedConversation.id : null

    if (!selectedId || refreshingMessages) {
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
        conversationId: selectedId,
        afterId: lastMessage ? lastMessage.id : 0
      })

      if (incoming.length) {
        messages.value = mergeSupportMessages(currentMessages, incoming)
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
    const selectedConversation = getSelectedConversation()
    const content = draft.value.trim()

    if (!content || !selectedConversation || sending.value) {
      return
    }

    sending.value = true

    try {
      const message = await sendSupportMessage({
        conversationId: selectedConversation.id,
        content
      })
      messages.value.push(message)
      draft.value = ''
      await scrollToBottom()
      await onMessageSent()
    } catch (error) {
      ElMessage.error(error.message || '消息发送失败')
    } finally {
      sending.value = false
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
    clearMessages()
    draft.value = ''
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
