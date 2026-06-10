import { ElMessage, ElMessageBox } from 'element-plus'
import { updateSupportConversationStatus } from '../../api/admin'

export function useSupportConversationStatus(state, refreshConversations) {
  async function changeConversationStatus(nextStatus) {
    if (!state.selectedConversation.value) {
      return
    }

    if (nextStatus === 'CLOSED') {
      try {
        await ElMessageBox.confirm('结束后用户可重新发起新的咨询。', '结束当前会话', {
          confirmButtonText: '结束会话',
          cancelButtonText: '取消',
          type: 'warning'
        })
      } catch {
        return
      }
    }

    try {
      const updated = await updateSupportConversationStatus({
        conversationId: state.selectedConversation.value.id,
        status: nextStatus
      })
      const index = state.conversations.value.findIndex(item => item.id === updated.id)
      if (index >= 0) {
        state.conversations.value[index] = updated
      }
      ElMessage.success(nextStatus === 'OPEN' ? '会话已重新开启' : '会话已结束')
      await refreshConversations(true)
    } catch (error) {
      ElMessage.error(error.message || '会话状态更新失败')
    }
  }

  return {
    changeConversationStatus
  }
}
