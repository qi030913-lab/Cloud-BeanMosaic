export { get, post, request } from './requestCore'
export {
  TOKEN_STORAGE_KEY,
  PROFILE_STORAGE_KEY,
  clearLoginSession,
  persistLoginSession,
  hasLoginSession,
  getStoredProfile
} from './session'
import { __testing__ as requestCoreTesting } from './requestCore'
import { __testing__ as sessionTesting } from './session'

export const __testing__ = {
  ...requestCoreTesting,
  ...sessionTesting
}
