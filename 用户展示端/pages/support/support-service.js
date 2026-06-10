const { authReasons } = require('../../utils/constants')

function getApi() {
  return require('../../utils/api')
}

function getLastMessageId(messages) {
  const lastMessage = (messages || [])[messages.length - 1]
  return lastMessage ? lastMessage.id : 0
}

async function requireSupportLogin(app) {
  if (app.isLoggedIn()) {
    return true
  }

  await app.requireLogin({
    reason: authReasons.support,
    redirect: '/pages/support/support'
  })

  return false
}

function fetchSupportConversation() {
  return getApi().getSupportConversation()
}

function fetchSupportMessageBundle(conversationId, messages) {
  return Promise.all([
    getApi().listSupportMessages({
      conversationId,
      afterId: getLastMessageId(messages)
    }),
    getApi().getSupportConversationDetail({
      conversationId
    })
  ])
}

function canSendSupportMessage(content, conversation, sending) {
  return Boolean(content && conversation && !sending && conversation.status === 'OPEN')
}

function postSupportMessage(conversationId, content) {
  return getApi().sendSupportMessage({
    conversationId,
    content
  })
}

function finishSupportConversation(conversationId) {
  return getApi().closeSupportConversation({
    conversationId
  })
}

function shouldSkipMessageRefresh(conversation, refreshing) {
  return !conversation || refreshing
}

module.exports = {
  requireSupportLogin,
  fetchSupportConversation,
  fetchSupportMessageBundle,
  canSendSupportMessage,
  postSupportMessage,
  finishSupportConversation,
  shouldSkipMessageRefresh
}
