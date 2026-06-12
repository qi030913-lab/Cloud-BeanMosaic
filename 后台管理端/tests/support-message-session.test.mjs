import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const projectRoot = process.cwd()

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

function createDeferred() {
  let resolve
  let reject
  const promise = new Promise((res, rej) => {
    resolve = res
    reject = rej
  })
  return { promise, resolve, reject }
}

async function testLoadMessagesIgnoresStaleConversationResponses() {
  const { useSupportMessageSession } = await importModule(
    'src/composables/support/useSupportMessageSession.js'
  )

  let currentConversation = { id: 1 }
  const pendingFetches = new Map()

  const session = useSupportMessageSession(
    () => currentConversation,
    async () => {},
    {
      fetchSupportMessages({ conversationId }) {
        const deferred = createDeferred()
        pendingFetches.set(conversationId, deferred)
        return deferred.promise
      },
      sendSupportMessage() {
        throw new Error('sendSupportMessage should not be called in this test')
      }
    }
  )

  const firstLoad = session.loadMessages(true)

  session.resetSession()
  currentConversation = { id: 2 }
  const secondLoad = session.loadMessages(true)

  pendingFetches.get(2).resolve([
    { id: 202, conversationId: 2, senderType: 'USER', content: 'new conversation' }
  ])
  await secondLoad

  pendingFetches.get(1).resolve([
    { id: 101, conversationId: 1, senderType: 'USER', content: 'stale conversation' }
  ])
  await firstLoad

  assert.deepEqual(
    session.messages.value.map(item => ({
      id: item.id,
      conversationId: item.conversationId,
      content: item.content
    })),
    [{ id: 202, conversationId: 2, content: 'new conversation' }]
  )
  assert.equal(session.messageLoading.value, false)
}

async function testHandleSendIgnoresStaleConversationResponses() {
  const { useSupportMessageSession } = await importModule(
    'src/composables/support/useSupportMessageSession.js'
  )

  let currentConversation = { id: 1 }
  const pendingSends = new Map()
  let refreshCount = 0

  const session = useSupportMessageSession(
    () => currentConversation,
    async () => {
      refreshCount += 1
    },
    {
      fetchSupportMessages() {
        throw new Error('fetchSupportMessages should not be called in this test')
      },
      sendSupportMessage({ conversationId }) {
        const deferred = createDeferred()
        pendingSends.set(conversationId, deferred)
        return deferred.promise
      }
    }
  )

  session.draft.value = 'first reply'
  const firstSend = session.handleSend()

  session.resetSession()
  currentConversation = { id: 2 }
  session.draft.value = 'keep draft'

  pendingSends.get(1).resolve({
    id: 301,
    conversationId: 1,
    senderType: 'AGENT',
    content: 'first reply'
  })
  await firstSend

  assert.deepEqual(session.messages.value, [])
  assert.equal(session.draft.value, 'keep draft')
  assert.equal(session.sending.value, false)
  assert.equal(refreshCount, 1)
}

async function run() {
  await testLoadMessagesIgnoresStaleConversationResponses()
  await testHandleSendIgnoresStaleConversationResponses()
  console.log('support message session tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
