import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const projectRoot = process.cwd()

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

async function testProductTableState() {
  const { getProductSaleActionText, getProductTableStatusTagType } = await importModule(
    'src/components/product/productTableState.js'
  )

  assert.equal(getProductTableStatusTagType('上架中'), 'success')
  assert.equal(getProductTableStatusTagType('已下架'), 'info')
  assert.equal(getProductSaleActionText({ onSale: true }), '下架')
  assert.equal(getProductSaleActionText({ onSale: false }), '上架')
}

async function testOrderTableState() {
  const { canDeliverOrder, getOrderTablePayStatusTagType, getOrderTableStatusTagType } = await importModule(
    'src/components/order/orderTableState.js'
  )

  assert.equal(getOrderTableStatusTagType('待发货'), 'primary')
  assert.equal(getOrderTablePayStatusTagType('已支付'), 'success')
  assert.equal(canDeliverOrder({ orderStatus: '待发货' }), true)
  assert.equal(canDeliverOrder({ orderStatus: '已完成' }), false)
}

async function testUserTableState() {
  const { getUserLevelTagType } = await importModule('src/components/user/userTableState.js')

  assert.equal(getUserLevelTagType('核心客户'), 'success')
  assert.equal(getUserLevelTagType('新客'), 'primary')
}

async function run() {
  await testProductTableState()
  await testOrderTableState()
  await testUserTableState()
  console.log('table component state tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
