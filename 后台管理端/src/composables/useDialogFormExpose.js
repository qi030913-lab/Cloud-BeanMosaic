import { ref } from 'vue'

export function useDialogFormExpose() {
  const formRef = ref(null)

  async function validate() {
    await formRef.value?.validate()
  }

  return {
    formRef,
    validate
  }
}
