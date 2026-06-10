export function shouldShowSupportConversationEmpty(loading, conversations = []) {
  return !loading && !conversations.length
}
