export { get, post, request } from './requestCore.js'
export {
  TOKEN_STORAGE_KEY,
  PROFILE_STORAGE_KEY,
  clearLoginSession,
  persistLoginSession,
  hasLoginSession,
  getStoredProfile
} from './session.js'
import { __testing__ as requestCoreTesting } from './requestCore.js'
import { __testing__ as sessionTesting } from './session.js'

export const __testing__ = {
  ...requestCoreTesting,
  ...sessionTesting
}
