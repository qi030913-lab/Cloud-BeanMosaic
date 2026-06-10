export const TOKEN_STORAGE_KEY = 'pearlshop-admin-token'
export const PROFILE_STORAGE_KEY = 'pearlshop-admin-profile'

function parseStoredJson(key) {
  const raw = localStorage.getItem(key)
  if (!raw) {
    return null
  }

  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}

export function clearLoginSession() {
  localStorage.removeItem(TOKEN_STORAGE_KEY)
  localStorage.removeItem(PROFILE_STORAGE_KEY)
}

export function persistLoginSession(payload) {
  localStorage.setItem(TOKEN_STORAGE_KEY, payload.token)
  localStorage.setItem(
    PROFILE_STORAGE_KEY,
    JSON.stringify({
      username: payload.username,
      roles: payload.roles || []
    })
  )
}

export function hasLoginSession() {
  return Boolean(localStorage.getItem(TOKEN_STORAGE_KEY))
}

export function getStoredProfile() {
  return parseStoredJson(PROFILE_STORAGE_KEY)
}

export function getStoredToken() {
  return localStorage.getItem(TOKEN_STORAGE_KEY)
}

export const __testing__ = {
  parseStoredJson
}
