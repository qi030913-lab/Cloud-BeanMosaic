import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const projectRoot = process.cwd()

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

async function testOrderDetailItems() {
  const { createOrderDetailItems } = await importModule('src/components/order/orderDetailState.js')

  const items = createOrderDetailItems({
    orderNo: 'ORDER-1001',
    userName: '小珍',
    phone: '13800138000',
    orderStatus: '待发货',
    payStatus: '已支付',
    createdAt: '2026-06-10 10:30:00',
    productSummary: '珍珠耳钉 x1',
    address: '上海市浦东新区',
    amount: '88.00'
  })

  assert.equal(items.length, 9)
  assert.deepEqual(items[0], { label: '订单号', value: 'ORDER-1001' })
  assert.deepEqual(items[8], { label: '支付金额', value: '¥ 88.00' })
}

async function testUserDetailItems() {
  const { createUserDetailItems } = await importModule('src/components/user/userDetailState.js')

  const items = createUserDetailItems({
    nickname: '阿青',
    phone: '13900139000',
    city: '杭州',
    orderCount: 6,
    level: '核心客户'
  })

  assert.equal(items.length, 5)
  assert.deepEqual(items[0], { label: '用户昵称', value: '阿青' })
  assert.deepEqual(items[4], { label: '用户标签', value: '核心客户' })
}

async function run() {
  await testOrderDetailItems()
  await testUserDetailItems()
  console.log('detail state tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
