function startSupportPolling(page, task, interval = 2000) {
  stopSupportPolling(page)
  page.pollTimer = setInterval(task, interval)
}

function stopSupportPolling(page) {
  if (!page.pollTimer) {
    return
  }

  clearInterval(page.pollTimer)
  page.pollTimer = null
}

module.exports = {
  startSupportPolling,
  stopSupportPolling
}
