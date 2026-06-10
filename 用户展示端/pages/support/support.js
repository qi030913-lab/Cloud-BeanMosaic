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
const {
  canSendSupportMessage,
  fetchSupportConversation,
  fetchSupportMessageBundle,
  finishSupportConversation,
  postSupportMessage,
  requireSupportLogin,
  shouldSkipMessageRefresh
} = require('./support-service')
const { startSupportPolling, stopSupportPolling } = require('./support-polling')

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
    const loggedIn = await requireSupportLogin(getApp())
    if (!loggedIn) {
      this.setData(createLoadingState(false))
      return
    }

    this.stopPolling()
    this.setData(resetMessageState())

    try {
      const conversation = await fetchSupportConversation()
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
    startSupportPolling(this, () => {
      this.loadMessages(false, true)
    })
  },

  stopPolling() {
    stopSupportPolling(this)
  },

  async loadMessages(reset = false, silent = false) {
    const conversation = this.data.conversation
    if (shouldSkipMessageRefresh(conversation, this.refreshing)) {
      return
    }

    this.refreshing = true
    const currentMessages = reset ? [] : this.data.messages

    try {
      const [incoming, latestConversation] = await fetchSupportMessageBundle(
        conversation.id,
        currentMessages
      )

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
    if (!canSendSupportMessage(content, conversation, this.data.sending)) {
      return
    }

    this.setData(createSendingState(true))

    try {
      const message = await postSupportMessage(conversation.id, content)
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
        const updated = await finishSupportConversation(conversation.id)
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
