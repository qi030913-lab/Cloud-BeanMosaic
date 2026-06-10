import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const projectRoot = process.cwd()

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

async function testUpdateVisibleEmitsValue() {
  const { useDialogVisibility } = await importModule('src/composables/useDialogVisibility.js')
  const emitted = []
  const dialogVisibility = useDialogVisibility((event, value) => {
    emitted.push([event, value])
  })

  dialogVisibility.updateVisible(true)
  dialogVisibility.updateVisible(false)

  assert.deepEqual(emitted, [
    ['update:visible', true],
    ['update:visible', false]
  ])
}

async function testCloseDialogEmitsFalse() {
  const { useDialogVisibility } = await importModule('src/composables/useDialogVisibility.js')
  const emitted = []
  const dialogVisibility = useDialogVisibility((event, value) => {
    emitted.push([event, value])
  })

  dialogVisibility.closeDialog()

  assert.deepEqual(emitted, [['update:visible', false]])
}

async function run() {
  await testUpdateVisibleEmitsValue()
  await testCloseDialogEmitsFalse()
  console.log('dialog visibility tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
