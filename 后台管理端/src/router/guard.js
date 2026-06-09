import { hasLoginSession } from '../api/http'

export function resolveAuthRedirect(to) {
  if (to.path === '/login') {
    if (hasLoginSession()) {
      return '/admin/dashboard'
    }

    return true
  }

  if (!hasLoginSession()) {
    return '/login'
  }

  return true
}
