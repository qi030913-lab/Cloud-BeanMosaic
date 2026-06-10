export function getSupportConversationPhoneText(conversation) {
  return conversation.userPhone || '未留手机号'
}

export function getSupportConversationMetaText(conversation) {
  return `${getSupportConversationPhoneText(conversation)} · 会话 #${conversation.id}`
}

export function isSupportConversationOpen(status) {
  return status === 'OPEN'
}

export function getSupportConversationStatusActionLabel(status) {
  return isSupportConversationOpen(status) ? '结束会话' : '重新开启'
}

export function getSupportConversationStatusActionNextStatus(status) {
  return isSupportConversationOpen(status) ? 'CLOSED' : 'OPEN'
}

export function getSupportConversationStatusActionType(status) {
  return isSupportConversationOpen(status) ? undefined : 'primary'
}
