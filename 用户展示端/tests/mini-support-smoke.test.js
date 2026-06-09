const assert = require('node:assert/strict')
const path = require('node:path')

const projectRoot = path.resolve(__dirname, '..')

function clearModule(modulePath) {
  const resolved = require.resolve(modulePath)
  delete require.cache[resolved]
}

function createPageInstance(definition, app) {
  const instance = {
    data: JSON.parse(JSON.stringify(definition.data || {})),
    setData(update) {
      Object.entries(update).forEach(([key, value]) => {
        this.data[key] = value
      })
    }
  }

  Object.entries(definition).forEach(([key, value]) => {
    if (key === 'data') {
      return
    }
    instance[key] = typeof value === 'function' ? value.bind(instance) : value
  })

  global.getApp = () => app
  return instance
}

function loadPage(pageRelativePath, app, wxStub, apiStub) {
  const pagePath = path.join(projectRoot, pageRelativePath)
  const apiPath = path.join(projectRoot, 'utils', 'api.js')

  clearModule(apiPath)
  require.cache[require.resolve(apiPath)] = {
    id: require.resolve(apiPath),
    filename: require.resolve(apiPath),
    loaded: true,
    exports: apiStub
  }

  clearModule(pagePath)
  global.wx = wxStub
  global.Page = definition => {
    global.__lastPageDefinition = definition
  }
  require(pagePath)
  return createPageInstance(global.__lastPageDefinition, app)
}

async function testBootstrapRedirectsWhenLoggedOut() {
  const calls = []
  const app = {
    isLoggedIn: () => false,
    requireLogin: async options => {
      calls.push(options)
      return false
    }
  }
  const apiStub = {}
  const wxStub = {
    showToast() {
      throw new Error('should not toast when redirecting to login')
    }
  }

  const page = loadPage(path.join('pages', 'support', 'support.js'), app, wxStub, apiStub)
  await page.bootstrap()

  assert.equal(page.data.loading, false)
  assert.deepEqual(calls[0], {
    reason: '登录后可联系在线客服并查看历史消息。',
    redirect: '/pages/support/support'
  })
}

async function testBootstrapLoadsConversationAndStartsPolling() {
  const calls = []
  const app = {
    isLoggedIn: () => true,
    requireLogin: async () => true
  }
  const apiStub = {
    getSupportConversation: async () => ({ id: 7, status: 'OPEN' }),
    listSupportMessages: async payload => {
      calls.push({ type: 'listSupportMessages', payload })
      return [
        { id: 1, senderType: 'AGENT', content: '您好', createdAt: '10:00' }
      ]
    },
    getSupportConversationDetail: async () => ({ id: 7, status: 'OPEN' })
  }
  const wxStub = {
    showToast(options) {
      calls.push({ type: 'toast', options })
    }
  }

  const originalSetInterval = global.setInterval
  const originalClearInterval = global.clearInterval
  global.setInterval = (fn, ms) => {
    calls.push({ type: 'setInterval', ms, fn })
    return 77
  }
  global.clearInterval = value => {
    calls.push({ type: 'clearInterval', value })
  }

  try {
    const page = loadPage(path.join('pages', 'support', 'support.js'), app, wxStub, apiStub)
    await page.bootstrap()

    assert.deepEqual(page.data.conversation, { id: 7, status: 'OPEN' })
    assert.equal(page.data.messages.length, 1)
    assert.equal(page.data.scrollIntoView, 'message-1')
    assert.equal(page.pollTimer, 77)
    assert.equal(calls.find(item => item.type === 'listSupportMessages').payload.afterId, 0)
    assert.equal(calls.find(item => item.type === 'setInterval').ms, 2000)
  } finally {
    global.setInterval = originalSetInterval
    global.clearInterval = originalClearInterval
  }
}

async function testSendMessageAppendsMessageAndClearsDraft() {
  const calls = []
  const app = {
    isLoggedIn: () => true,
    requireLogin: async () => true
  }
  const apiStub = {
    sendSupportMessage: async payload => {
      calls.push(payload)
      return { id: 2, senderType: 'USER', content: payload.content, createdAt: '10:01' }
    }
  }
  const wxStub = {
    showToast() {}
  }

  const page = loadPage(path.join('pages', 'support', 'support.js'), app, wxStub, apiStub)
  page.setData({
    conversation: { id: 7, status: 'OPEN' },
    messages: [{ id: 1, senderType: 'AGENT', content: '您好', createdAt: '10:00' }],
    draft: '  我想咨询订单  ',
    sending: false
  })

  await page.sendMessage()

  assert.deepEqual(calls[0], {
    conversationId: 7,
    content: '我想咨询订单'
  })
  assert.equal(page.data.draft, '')
  assert.equal(page.data.messages.length, 2)
  assert.equal(page.data.scrollIntoView, 'message-2')
  assert.equal(page.data.sending, false)
}

async function testCloseConversationUpdatesStatusAfterConfirm() {
  const calls = []
  const app = {
    isLoggedIn: () => true,
    requireLogin: async () => true
  }
  const apiStub = {
    closeSupportConversation: async payload => {
      calls.push(payload)
      return { id: 7, status: 'CLOSED' }
    }
  }
  const wxStub = {
    showModal(options) {
      options.success({ confirm: true })
    },
    showToast() {}
  }

  const originalClearInterval = global.clearInterval
  global.clearInterval = value => {
    calls.push({ cleared: value })
  }

  try {
    const page = loadPage(path.join('pages', 'support', 'support.js'), app, wxStub, apiStub)
    page.pollTimer = 55
    page.setData({
      conversation: { id: 7, status: 'OPEN' }
    })

    page.closeConversation()
    await Promise.resolve()

    assert.deepEqual(calls[0], { conversationId: 7 })
    assert.equal(page.data.conversation.status, 'CLOSED')
    assert.equal(page.pollTimer, null)
  } finally {
    global.clearInterval = originalClearInterval
  }
}

async function run() {
  await testBootstrapRedirectsWhenLoggedOut()
  await testBootstrapLoadsConversationAndStartsPolling()
  await testSendMessageAppendsMessageAndClearsDraft()
  await testCloseConversationUpdatesStatusAfterConfirm()
  console.log('mini support smoke tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
