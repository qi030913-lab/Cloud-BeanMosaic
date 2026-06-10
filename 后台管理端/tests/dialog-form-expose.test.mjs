import assert from 'node:assert/strict'
import path from 'node:path'
import { pathToFileURL } from 'node:url'

const projectRoot = process.cwd()

async function importModule(relativePath) {
  const fullPath = path.join(projectRoot, relativePath)
  return import(pathToFileURL(fullPath).href)
}

async function testValidateCallsFormRefValidate() {
  const { useDialogFormExpose } = await importModule('src/composables/useDialogFormExpose.js')
  const dialogForm = useDialogFormExpose()

  let validated = false
  dialogForm.formRef.value = {
    async validate() {
      validated = true
    }
  }

  await dialogForm.validate()

  assert.equal(validated, true)
}

async function testValidateAllowsMissingFormRef() {
  const { useDialogFormExpose } = await importModule('src/composables/useDialogFormExpose.js')
  const dialogForm = useDialogFormExpose()

  await assert.doesNotReject(() => dialogForm.validate())
}

async function run() {
  await testValidateCallsFormRefValidate()
  await testValidateAllowsMissingFormRef()
  console.log('dialog form expose tests passed')
}

run().catch(error => {
  console.error(error)
  process.exitCode = 1
})
