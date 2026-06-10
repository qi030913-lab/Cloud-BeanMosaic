import { avatarText } from '../../lib/supportInbox.js'

export const supportAgentMarkText = '客服'
export const supportMessageEmptyText = '暂无消息记录'

export function isSupportAgentMessage(message) {
  return message.senderType === 'AGENT'
}

export function getSupportMessageAvatarText(conversation) {
  return avatarText(conversation.userNickname)
}
