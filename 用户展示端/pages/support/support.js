const api = require('../../utils/api')
const { authReasons } = require('../../utils/constants')
const {
  buildAppendedMessageState,
  buildMessageListState,
  buildPageState,
  createConversationState,
  createDraftState,
  createLoadingState,
  createSendingState,
  mergeMessages,
  resetMessageState
} = require('./support-state')
const { showClosedConversationModal, showErrorToast } = require('./support-actions')

Page({
  data: buildPageState(),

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
      this.setData(createLoadingState(false))
      return
    }

    this.stopPolling()
    this.setData(resetMessageState())

    try {
      const conversation = await api.getSupportConversation()
      this.setData(createConversationState(conversation))
      await this.loadMessages(true)
      this.startPolling()
    } catch (error) {
      showErrorToast(error.message, '客服会话加载失败')
    } finally {
      this.setData(createLoadingState(false))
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
        this.setData(createConversationState(latestConversation))
        if (latestConversation.status === 'CLOSED') {
          this.stopPolling()
        }
      }

      if (!incoming.length) {
        return
      }

      const messages = mergeMessages(currentMessages, incoming)
      this.setData(buildMessageListState(messages))
    } catch (error) {
      if (!silent) {
        showErrorToast(error.message, '消息加载失败')
      }
    } finally {
      this.refreshing = false
    }
  },

  handleDraftInput(event) {
    this.setData(createDraftState(event.detail.value))
  },

  async sendMessage() {
    const content = this.data.draft.trim()
    const conversation = this.data.conversation
    if (!content || !conversation || this.data.sending || conversation.status !== 'OPEN') {
      return
    }

    this.setData(createSendingState(true))

    try {
      const message = await api.sendSupportMessage({
        conversationId: conversation.id,
        content
      })
      this.setData(buildAppendedMessageState(this.data.messages, message))
    } catch (error) {
      showErrorToast(error.message, '消息发送失败')
    } finally {
      this.setData(createSendingState(false))
    }
  },

  closeConversation() {
    const conversation = this.data.conversation
    if (!conversation || conversation.status !== 'OPEN') {
      return
    }

    showClosedConversationModal(async () => {
      try {
        const updated = await api.closeSupportConversation({
          conversationId: conversation.id
        })
        this.stopPolling()
        this.setData(createConversationState(updated))
      } catch (error) {
        showErrorToast(error.message, '会话结束失败')
      }
    })
  },

  startNewConversation() {
    this.bootstrap()
  }
})
