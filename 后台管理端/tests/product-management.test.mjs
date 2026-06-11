import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const projectRoot = process.cwd()

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

async function testCreateProductSavePayloadNormalizesFields() {
  const { createProductSavePayload } = await importModule('src/lib/productManagement.js')

  const payload = createProductSavePayload(
    {
      id: '',
      categoryId: 3,
      name: '  珍珠项链  ',
      desc: '  夏日限定  ',
      detailImageUrl: '  https://example.com/detail.jpg  ',
      detailContent: '  适合夏日穿搭  ',
      price: '88',
      stock: '12',
      sales: '5',
      tag: '  爆款  ',
      onSale: 1
    },
    [{ id: 3, name: '项链' }]
  )

  assert.deepEqual(payload, {
    id: undefined,
    categoryId: 3,
    category: '项链',
    name: '珍珠项链',
    desc: '夏日限定',
    detailImageUrl: 'https://example.com/detail.jpg',
    detailContent: '适合夏日穿搭',
    price: '88.00',
    stock: 12,
    sales: 5,
    tag: '爆款',
    onSale: true
  })
}

async function testFillProductFormCopiesIncomingRow() {
  const { createEmptyProductForm, fillProductForm } = await importModule('src/lib/productManagement.js')

  const form = createEmptyProductForm()
  fillProductForm(form, {
    id: 8,
    categoryId: 2,
    name: '耳环',
    desc: '轻奢款',
    detailImageUrl: 'https://example.com/earring.jpg',
    detailContent: '适合通勤和约会佩戴',
    price: '59.90',
    stock: 18,
    sales: 7,
    tag: '新品',
    onSale: false
  })

  assert.deepEqual(form, {
    id: 8,
    categoryId: 2,
    name: '耳环',
    desc: '轻奢款',
    detailImageUrl: 'https://example.com/earring.jpg',
    detailContent: '适合通勤和约会佩戴',
    price: '59.90',
    stock: 18,
    sales: 7,
    tag: '新品',
    onSale: false
  })
}

async function testGetProductStatusTagTypeMatchesStatus() {
  const { getProductStatusTagType } = await importModule('src/lib/productManagement.js')

  assert.equal(getProductStatusTagType('上架中'), 'success')
  assert.equal(getProductStatusTagType('库存预警'), 'warning')
  assert.equal(getProductStatusTagType('已下架'), 'info')
}

async function run() {
  await testCreateProductSavePayloadNormalizesFields()
  await testFillProductFormCopiesIncomingRow()
  await testGetProductStatusTagTypeMatchesStatus()
  console.log('product management tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
