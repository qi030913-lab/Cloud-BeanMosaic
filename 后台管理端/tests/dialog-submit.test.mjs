import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const projectRoot = process.cwd()

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

async function testHandleSubmitPassesDialogRefValue() {
  const { useDialogSubmit } = await importModule('src/composables/useDialogSubmit.js')
  const received = []
  const dialogSubmit = useDialogSubmit(async value => {
    received.push(value)
  })

  const dialogRefValue = { validate: async () => {} }
  dialogSubmit.dialogRef.value = dialogRefValue

  await dialogSubmit.handleSubmit()

  assert.deepEqual(received, [dialogRefValue])
}

async function testHandleSubmitAllowsMissingRef() {
  const { useDialogSubmit } = await importModule('src/composables/useDialogSubmit.js')
  const received = []
  const dialogSubmit = useDialogSubmit(async value => {
    received.push(value)
  })

  await dialogSubmit.handleSubmit()

  assert.deepEqual(received, [null])
}

async function run() {
  await testHandleSubmitPassesDialogRefValue()
  await testHandleSubmitAllowsMissingRef()
  console.log('dialog submit tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
