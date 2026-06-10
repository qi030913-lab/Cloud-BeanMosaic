function showErrorToast(message, fallback) {
  wx.showToast({
    title: message || fallback,
    icon: 'none'
  })
}

function showClosedConversationModal(onConfirm) {
  wx.showModal({
    title: '结束本次咨询',
    content: '结束后仍可重新发起新的客服会话。',
    confirmText: '结束咨询',
    success: async result => {
      if (!result.confirm) {
        return
      }

      await onConfirm()
    }
  })
}

module.exports = {
  showErrorToast,
  showClosedConversationModal
}
