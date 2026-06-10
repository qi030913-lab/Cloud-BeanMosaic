import { computed, ref } from 'vue'
import { countUnreadConversations, findSelectedConversation } from '../../lib/supportInbox'

export function useSupportConversationState() {
  const conversations = ref([])
  const selectedId = ref(null)
  const keyword = ref('')
  const status = ref('OPEN')
  const conversationLoading = ref(false)

  const selectedConversation = computed(() => {
    return findSelectedConversation(conversations.value, selectedId.value)
  })

  const totalUnread = computed(() => {
    return countUnreadConversations(conversations.value)
  })

  return {
    conversations,
    selectedId,
    keyword,
    status,
    conversationLoading,
    selectedConversation,
    totalUnread
  }
}
