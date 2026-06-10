import { ref } from 'vue'

export function useDialogSubmit(submitAction) {
  const dialogRef = ref(null)

  async function handleSubmit() {
    await submitAction(dialogRef.value)
  }

  return {
    dialogRef,
    handleSubmit
  }
}
