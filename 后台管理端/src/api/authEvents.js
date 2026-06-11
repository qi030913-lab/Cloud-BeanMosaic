const authExpiredListeners = new Set()
let authExpiredPending = false

export function onAuthExpired(listener) {
  authExpiredListeners.add(listener)

  return () => {
    authExpiredListeners.delete(listener)
  }
}

export function notifyAuthExpired(payload = {}) {
  if (authExpiredPending) {
    return
  }

  authExpiredPending = true
  authExpiredListeners.forEach(listener => {
    listener(payload)
  })
}

export function resetAuthExpiredState() {
  authExpiredPending = false
}

export const __testing__ = {
  getListenerCount() {
    return authExpiredListeners.size
  },
  isAuthExpiredPending() {
    return authExpiredPending
  }
}
