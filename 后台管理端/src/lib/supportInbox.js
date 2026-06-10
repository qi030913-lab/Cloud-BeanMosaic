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

export function supportStatusTagType(status) {
  return status === 'OPEN' ? 'success' : 'info'
}

export function supportStatusLabel(status) {
  return status === 'OPEN' ? '进行中' : '已结束'
}

export function mergeSupportMessages(currentMessages, incomingMessages) {
  if (!incomingMessages || !incomingMessages.length) {
    return currentMessages
  }

  const knownIds = new Set((currentMessages || []).map(item => item.id))
  return (currentMessages || []).concat(incomingMessages.filter(item => !knownIds.has(item.id)))
}

export function findSelectedConversation(conversations, selectedId) {
  return (conversations || []).find(item => item.id === selectedId) || null
}

export function countUnreadConversations(conversations) {
  return (conversations || []).reduce((total, item) => total + (item.unreadAdminCount || 0), 0)
}

export function shouldResetSelectedConversation(conversations, selectedId) {
  return Boolean(selectedId) && !(conversations || []).some(item => item.id === selectedId)
}
