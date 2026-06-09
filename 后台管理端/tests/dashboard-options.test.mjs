import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const projectRoot = process.cwd()

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

async function testOrderTrendOptionUsesIncomingSeries() {
  const { createOrderTrendOption } = await importModule('src/lib/dashboardChartOptions.js')

  const option = createOrderTrendOption({
    days: ['06-01', '06-02'],
    orderTrendData: [10, 12],
    paidOrderTrendData: [8, 11]
  })

  assert.deepEqual(option.xAxis.data, ['06-01', '06-02'])
  assert.equal(option.series[0].name, '订单量')
  assert.deepEqual(option.series[0].data, [10, 12])
  assert.equal(option.series[1].name, '支付成功')
  assert.deepEqual(option.series[1].data, [8, 11])
}

async function testCategoryOptionFallsBackToEmptyLists() {
  const { createCategoryOption } = await importModule('src/lib/dashboardChartOptions.js')

  const option = createCategoryOption(null)

  assert.deepEqual(option.yAxis.data, [])
  assert.deepEqual(option.series[0].data, [])
}

async function testFunnelOptionKeepsStepOrder() {
  const { createFunnelOption } = await importModule('src/lib/dashboardChartOptions.js')

  const steps = [
    { name: '下单', value: 120 },
    { name: '支付', value: 96 }
  ]
  const option = createFunnelOption(steps)

  assert.deepEqual(option.series[0].data, steps)
  assert.equal(option.series[0].type, 'funnel')
}

async function run() {
  await testOrderTrendOptionUsesIncomingSeries()
  await testCategoryOptionFallsBackToEmptyLists()
  await testFunnelOptionKeepsStepOrder()
  console.log('dashboard chart option tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
