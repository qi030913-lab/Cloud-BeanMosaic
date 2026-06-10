export const supportComposerSendText = '发送回复'
export const supportComposerSyncText = '消息每 2 秒自动同步'

export function isSupportConversationReplyEnabled(status) {
  return status === 'OPEN'
}

export function getSupportComposerPlaceholder(status) {
  return isSupportConversationReplyEnabled(status)
    ? '输入回复，Ctrl + Enter 发送'
    : '会话已结束，重新开启后可回复'
}

export function canSendSupportReply(draft, status) {
  return isSupportConversationReplyEnabled(status) && Boolean(draft.trim())
}
