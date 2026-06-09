import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const projectRoot = process.cwd()

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

async function testInventoryStatusHelpersRespectStockAndSaleState() {
  const { getInventoryStatusText, getInventoryStatusTagType } = await importModule('src/lib/productManagement.js')

  assert.equal(getInventoryStatusText({ onSale: false, stock: 9 }), '已下架')
  assert.equal(getInventoryStatusText({ onSale: true, stock: 10 }), '库存预警')
  assert.equal(getInventoryStatusText({ onSale: true, stock: 48 }), '库存充足')

  assert.equal(getInventoryStatusTagType({ onSale: false, stock: 9 }), 'info')
  assert.equal(getInventoryStatusTagType({ onSale: true, stock: 10 }), 'warning')
  assert.equal(getInventoryStatusTagType({ onSale: true, stock: 48 }), 'success')
}

async function testInventoryStatusOptionsExposeExpectedValues() {
  const { inventoryStatusFilterOptions } = await importModule('src/lib/productManagement.js')

  assert.deepEqual(
    inventoryStatusFilterOptions.map(item => item.value),
    ['', '上架中', '库存预警', '已下架']
  )
}

async function run() {
  await testInventoryStatusHelpersRespectStockAndSaleState()
  await testInventoryStatusOptionsExposeExpectedValues()
  console.log('inventory management tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
