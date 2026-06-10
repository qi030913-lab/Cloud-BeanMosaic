import { computed } from 'vue'

export const supportConversationSearchPlaceholder = '搜索昵称或手机号'
export const supportConversationListEmptyDescription = '暂无匹配的客服会话'

export function getSupportConversationCountText(conversations = []) {
  return `${conversations.length} 个匹配会话`
}

export function createSupportKeywordModel(props, emit) {
  return computed({
    get: () => props.keyword,
    set: value => emit('update:keyword', value)
  })
}
