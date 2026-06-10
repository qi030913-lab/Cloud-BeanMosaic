import { onBeforeUnmount, onMounted } from 'vue'

export function useSupportPolling(loadInitial, poll, interval = 2000) {
  let pollTimer = null

  function startPolling() {
    stopPolling()
    pollTimer = setInterval(poll, interval)
  }

  function stopPolling() {
    if (pollTimer) {
      clearInterval(pollTimer)
      pollTimer = null
    }
  }

  onMounted(async () => {
    await loadInitial()
    startPolling()
  })

  onBeforeUnmount(() => {
    stopPolling()
  })

  return {
    startPolling,
    stopPolling
  }
}
