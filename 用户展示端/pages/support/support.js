const api = require('../../utils/api')
const { authReasons } = require('../../utils/constants')

Page({
  data: {
    conversation: null,
    messages: [],
    draft: '',
    loading: true,
    sending: false,
    scrollIntoView: ''
  },

  onLoad() {
    this.bootstrap()
  },

  onShow() {
    if (this.data.conversation) {
      this.startPolling()
    }
  },

  onHide() {
    this.stopPolling()
  },

  onUnload() {
    this.stopPolling()
  },

  async bootstrap() {
    if (!getApp().isLoggedIn()) {
      await getApp().requireLogin({
        reason: authReasons.support,
        redirect: '/pages/support/support'
      })
      this.setData({ loading: false })
      return
    }

    this.stopPolling()
    this.setData({
      loading: true,
      messages: []
    })

    try {
      const conversation = await api.getSupportConversation()
      this.setData({ conversation })
      await this.loadMessages(true)
      this.startPolling()
    } catch (error) {
      wx.showToast({
        title: error.message || '客服会话加载失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  startPolling() {
    this.stopPolling()
    this.pollTimer = setInterval(() => {
      this.loadMessages(false, true)
    }, 2000)
  },

  stopPolling() {
    if (this.pollTimer) {
      clearInterval(this.pollTimer)
      this.pollTimer = null
    }
  },

  async loadMessages(reset = false, silent = false) {
    const conversation = this.data.conversation
    if (!conversation || this.refreshing) {
      return
    }

    this.refreshing = true
    const currentMessages = reset ? [] : this.data.messages
    const lastMessage = currentMessages[currentMessages.length - 1]

    try {
      const [incoming, latestConversation] = await Promise.all([
        api.listSupportMessages({
          conversationId: conversation.id,
          afterId: lastMessage ? lastMessage.id : 0
        }),
        api.getSupportConversationDetail({
          conversationId: conversation.id
        })
      ])

      if (latestConversation.status !== conversation.status) {
        this.setData({ conversation: latestConversation })
        if (latestConversation.status === 'CLOSED') {
          this.stopPolling()
        }
      }

      if (!incoming.length) {
        return
      }

      const knownIds = new Set(currentMessages.map(item => item.id))
      const messages = currentMessages.concat(incoming.filter(item => !knownIds.has(item.id)))
      const newest = messages[messages.length - 1]
      this.setData({
        messages,
        scrollIntoView: newest ? `message-${newest.id}` : ''
      })
    } catch (error) {
      if (!silent) {
        wx.showToast({
          title: error.message || '消息加载失败',
          icon: 'none'
        })
      }
    } finally {
      this.refreshing = false
    }
  },

  handleDraftInput(event) {
    this.setData({
      draft: event.detail.value
    })
  },

  async sendMessage() {
    const content = this.data.draft.trim()
    const conversation = this.data.conversation
    if (!content || !conversation || this.data.sending || conversation.status !== 'OPEN') {
      return
    }

    this.setData({ sending: true })

    try {
      const message = await api.sendSupportMessage({
        conversationId: conversation.id,
        content
      })
      const messages = this.data.messages.concat(message)
      this.setData({
        draft: '',
        messages,
        scrollIntoView: `message-${message.id}`
      })
    } catch (error) {
      wx.showToast({
        title: error.message || '消息发送失败',
        icon: 'none'
      })
    } finally {
      this.setData({ sending: false })
    }
  },

  closeConversation() {
    const conversation = this.data.conversation
    if (!conversation || conversation.status !== 'OPEN') {
      return
    }

    wx.showModal({
      title: '结束本次咨询',
      content: '结束后仍可重新发起新的客服会话。',
      confirmText: '结束咨询',
      success: async result => {
        if (!result.confirm) {
          return
        }
        try {
          const updated = await api.closeSupportConversation({
            conversationId: conversation.id
          })
          this.stopPolling()
          this.setData({ conversation: updated })
        } catch (error) {
          wx.showToast({
            title: error.message || '会话结束失败',
            icon: 'none'
          })
        }
      }
    })
  },

  startNewConversation() {
    this.bootstrap()
  }
})
