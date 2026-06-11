import { hasLoginSession } from '../api/http.js'

export function resolveAuthRedirect(to) {
  if (to.path === '/login') {
    if (hasLoginSession()) {
      return typeof to.query?.redirect === 'string' && to.query.redirect
        ? to.query.redirect
        : '/admin/dashboard'
    }

    return true
  }

  if (!hasLoginSession()) {
    return {
      path: '/login',
      query: {
        redirect: to.fullPath
      }
    }
  }

  return true
}
