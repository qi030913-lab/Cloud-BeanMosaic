export function useDialogVisibility(emit) {
  function updateVisible(value) {
    emit('update:visible', value)
  }

  function closeDialog() {
    updateVisible(false)
  }

  return {
    updateVisible,
    closeDialog
  }
}
