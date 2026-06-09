import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const projectRoot = process.cwd()

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

async function testCreateDeliverPayloadTrimsFields() {
  const { createDeliverPayload } = await importModule('src/lib/orderManagement.js')

  const payload = createDeliverPayload({
    orderNo: 'ORDER-1',
    logisticsCompany: '  顺丰速运  ',
    logisticsNo: '  SF123456  '
  })

  assert.deepEqual(payload, {
    orderNo: 'ORDER-1',
    logisticsCompany: '顺丰速运',
    logisticsNo: 'SF123456'
  })
}

async function testOrderTrendOptionUsesSeriesData() {
  const { createOrderTrendOption } = await importModule('src/lib/orderManagement.js')

  const option = createOrderTrendOption({
    days: ['06-01'],
    pendingPay: [1],
    pendingShip: [2],
    pendingReceive: [3],
    completed: [4]
  })

  assert.deepEqual(option.xAxis.data, ['06-01'])
  assert.deepEqual(option.series.map(item => item.data), [[1], [2], [3], [4]])
}

async function testStatusTagTypesAreStable() {
  const { getOrderStatusTagType, getPayStatusTagType } = await importModule('src/lib/orderManagement.js')

  assert.equal(getOrderStatusTagType('已完成'), 'success')
  assert.equal(getOrderStatusTagType('待支付'), 'warning')
  assert.equal(getOrderStatusTagType('待发货'), 'primary')
  assert.equal(getPayStatusTagType('已支付'), 'success')
  assert.equal(getPayStatusTagType('未支付'), 'warning')
}

async function run() {
  await testCreateDeliverPayloadTrimsFields()
  await testOrderTrendOptionUsesSeriesData()
  await testStatusTagTypesAreStable()
  console.log('order management tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
