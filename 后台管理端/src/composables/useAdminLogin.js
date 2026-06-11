import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute, useRouter } from 'vue-router'
import { login } from '../api/admin'
import { hasLoginSession, persistLoginSession } from '../api/http'

export function useAdminLogin() {
  const route = useRoute()
  const router = useRouter()
  const formRef = ref(null)
  const submitting = ref(false)

  const form = reactive({
    username: 'admin',
    password: '123456'
  })

  const rules = {
    username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
  }

  if (hasLoginSession()) {
    router.replace(resolveRedirectTarget(route.query.redirect))
  }

  async function handleLogin() {
    if (submitting.value) {
      return
    }

    try {
      await formRef.value?.validate()
    } catch {
      return
    }

    submitting.value = true

    try {
      const result = await login({
        username: form.username.trim(),
        password: form.password
      })

      persistLoginSession(result)
      ElMessage.success('登录成功')
      router.push(resolveRedirectTarget(route.query.redirect))
    } catch (error) {
      ElMessage.error(error.message || '登录失败')
    } finally {
      submitting.value = false
    }
  }

  return {
    formRef,
    form,
    rules,
    submitting,
    handleLogin
  }
}

function resolveRedirectTarget(redirect) {
  return typeof redirect === 'string' && redirect.startsWith('/admin/')
    ? redirect
    : '/admin/dashboard'
}
