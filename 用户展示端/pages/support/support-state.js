function buildPageState(overrides = {}) {
  return {
    conversation: null,
    messages: [],
    draft: '',
    loading: true,
    sending: false,
    scrollIntoView: '',
    ...overrides
  }
}

function resetMessageState() {
  return {
    loading: true,
    messages: [],
    scrollIntoView: ''
  }
}

function createDraftState(draft) {
  return {
    draft
  }
}

function createConversationState(conversation) {
  return {
    conversation
  }
}

function createSendingState(sending) {
  return {
    sending
  }
}

function createLoadingState(loading) {
  return {
    loading
  }
}

function mergeMessages(currentMessages, incoming) {
  if (!incoming || !incoming.length) {
    return currentMessages
  }

  const knownIds = new Set((currentMessages || []).map(item => item.id))
  return (currentMessages || []).concat(incoming.filter(item => !knownIds.has(item.id)))
}

function buildMessageListState(messages) {
  const newest = messages && messages.length ? messages[messages.length - 1] : null

  return {
    messages,
    scrollIntoView: newest ? `message-${newest.id}` : ''
  }
}

function buildAppendedMessageState(currentMessages, message) {
  return {
    draft: '',
    ...buildMessageListState((currentMessages || []).concat(message))
  }
}

module.exports = {
  buildPageState,
  resetMessageState,
  createDraftState,
  createConversationState,
  createSendingState,
  createLoadingState,
  mergeMessages,
  buildMessageListState,
  buildAppendedMessageState
}
