export function getConversationDisplayName(item) {
  return item.userNickname || `用户 ${item.userId}`
}

export function getConversationPreview(item) {
  return item.lastMessage || '暂无消息'
}

export function getConversationPhone(item) {
  return item.userPhone || '未留手机号'
}

export function getUnreadBadgeText(count) {
  return count > 99 ? '99+' : count
}
