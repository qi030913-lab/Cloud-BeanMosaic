import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'
import { reactive } from 'vue'

const projectRoot = process.cwd()

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

async function testConversationListState() {
  const {
    createSupportKeywordModel,
    getSupportConversationCountText,
    supportConversationListEmptyDescription,
    supportConversationSearchPlaceholder
  } = await importModule('src/components/support/supportConversationListState.js')

  assert.equal(getSupportConversationCountText([{ id: 1 }, { id: 2 }]), '2 个匹配会话')
  assert.equal(supportConversationSearchPlaceholder, '搜索昵称或手机号')
  assert.equal(supportConversationListEmptyDescription, '暂无匹配的客服会话')

  const props = reactive({ keyword: '小珍' })
  const emitted = []
  const model = createSupportKeywordModel(props, (event, value) => {
    emitted.push([event, value])
  })

  assert.equal(model.value, '小珍')
  model.value = '阿青'
  assert.deepEqual(emitted, [['update:keyword', '阿青']])

  props.keyword = '明月'
  assert.equal(model.value, '明月')
}

async function testConversationPanelState() {
  const { getSupportConversationBadgeHidden } = await importModule(
    'src/components/support/supportConversationPanelState.js'
  )

  assert.equal(getSupportConversationBadgeHidden(0), true)
  assert.equal(getSupportConversationBadgeHidden(7), false)
}

async function testConversationResultsState() {
  const { shouldShowSupportConversationEmpty } = await importModule(
    'src/components/support/supportConversationResultsState.js'
  )

  assert.equal(shouldShowSupportConversationEmpty(true, []), false)
  assert.equal(shouldShowSupportConversationEmpty(false, []), true)
  assert.equal(shouldShowSupportConversationEmpty(false, [{ id: 1 }]), false)
}

async function testMessageStreamState() {
  const {
    getSupportMessageAvatarText,
    isSupportAgentMessage,
    supportAgentMarkText,
    supportMessageEmptyText
  } = await importModule('src/components/support/supportMessageStreamState.js')

  assert.equal(isSupportAgentMessage({ senderType: 'AGENT' }), true)
  assert.equal(isSupportAgentMessage({ senderType: 'USER' }), false)
  assert.equal(getSupportMessageAvatarText({ userNickname: '小珍' }), '小')
  assert.equal(getSupportMessageAvatarText({ userNickname: '' }), '用')
  assert.equal(supportAgentMarkText, '客服')
  assert.equal(supportMessageEmptyText, '暂无消息记录')
}

async function testChatHeaderState() {
  const {
    getSupportConversationMetaText,
    getSupportConversationPhoneText,
    getSupportConversationStatusActionLabel,
    getSupportConversationStatusActionNextStatus,
    getSupportConversationStatusActionType,
    isSupportConversationOpen
  } = await importModule('src/components/support/supportChatHeaderState.js')

  assert.equal(getSupportConversationPhoneText({ userPhone: '' }), '未留手机号')
  assert.equal(
    getSupportConversationMetaText({ id: 18, userPhone: '13800138000' }),
    '13800138000 · 会话 #18'
  )
  assert.equal(isSupportConversationOpen('OPEN'), true)
  assert.equal(isSupportConversationOpen('CLOSED'), false)
  assert.equal(getSupportConversationStatusActionLabel('OPEN'), '结束会话')
  assert.equal(getSupportConversationStatusActionLabel('CLOSED'), '重新开启')
  assert.equal(getSupportConversationStatusActionNextStatus('OPEN'), 'CLOSED')
  assert.equal(getSupportConversationStatusActionNextStatus('CLOSED'), 'OPEN')
  assert.equal(getSupportConversationStatusActionType('OPEN'), undefined)
  assert.equal(getSupportConversationStatusActionType('CLOSED'), 'primary')
}

async function testChatComposerState() {
  const {
    canSendSupportReply,
    getSupportComposerPlaceholder,
    isSupportConversationReplyEnabled,
    supportComposerSendText,
    supportComposerSyncText
  } = await importModule('src/components/support/supportChatComposerState.js')

  assert.equal(isSupportConversationReplyEnabled('OPEN'), true)
  assert.equal(isSupportConversationReplyEnabled('CLOSED'), false)
  assert.equal(getSupportComposerPlaceholder('OPEN'), '输入回复，Ctrl + Enter 发送')
  assert.equal(getSupportComposerPlaceholder('CLOSED'), '会话已结束，重新开启后可回复')
  assert.equal(canSendSupportReply(' 好的，马上处理 ', 'OPEN'), true)
  assert.equal(canSendSupportReply('   ', 'OPEN'), false)
  assert.equal(canSendSupportReply('好的', 'CLOSED'), false)
  assert.equal(supportComposerSendText, '发送回复')
  assert.equal(supportComposerSyncText, '消息每 2 秒自动同步')
}

async function run() {
  await testConversationListState()
  await testConversationPanelState()
  await testConversationResultsState()
  await testMessageStreamState()
  await testChatHeaderState()
  await testChatComposerState()
  console.log('support component state tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
