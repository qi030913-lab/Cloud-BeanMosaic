<template>
  <div class="login-page">
    <div class="login-visual panel-card">
      <div class="login-badge">商城运营后台</div>
      <h1 class="login-title">商品、库存、订单和趋势图表，一屏掌控。</h1>
      <p class="login-copy">
        这一版后台使用 Vue3 + Element Plus + ECharts，
        首页重点展示订单趋势、成交金额、来源分布和库存预警，联调后直接读取 Spring Boot 接口数据。
      </p>
      <div class="login-points">
        <div>订单趋势图</div>
        <div>经营看板</div>
        <div>库存预警</div>
        <div>履约分析</div>
      </div>
    </div>

    <div class="login-form panel-card">
      <div class="login-form__title">管理员登录</div>
      <el-form ref="formRef" label-position="top" :model="form" :rules="rules">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入管理员账号" @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" @keyup.enter="handleLogin" />
        </el-form-item>
        <el-button :loading="submitting" type="primary" size="large" class="login-button" @click="handleLogin">
          登录系统
        </el-button>
      </el-form>
      <p class="login-hint">默认账号：admin，默认密码：123456。</p>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { login } from '../api/admin'
import { hasLoginSession, persistLoginSession } from '../api/http'

const router = useRouter()
const formRef = ref()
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
  router.replace('/admin/dashboard')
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
    router.push('/admin/dashboard')
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  padding: 28px;
  display: grid;
  grid-template-columns: 1.15fr 420px;
  gap: 24px;
  background:
    radial-gradient(circle at top left, rgba(37, 99, 235, 0.12), transparent 30%),
    radial-gradient(circle at bottom right, rgba(22, 163, 74, 0.12), transparent 28%),
    var(--app-bg);
}

.login-visual,
.login-form {
  padding: 28px;
}

.login-visual {
  background: linear-gradient(135deg, #eff6ff, #f8fafc);
}

.login-badge {
  display: inline-flex;
  padding: 8px 14px;
  border-radius: 999px;
  background: #dbeafe;
  color: #1d4ed8;
  font-size: 13px;
  font-weight: 700;
}

.login-title {
  margin: 18px 0 12px;
  max-width: 520px;
  font-size: 42px;
  line-height: 1.18;
}

.login-copy {
  max-width: 560px;
  color: var(--app-muted);
  font-size: 15px;
  line-height: 1.8;
}

.login-points {
  margin-top: 26px;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.login-points > div {
  padding: 10px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.86);
  border: 1px solid #dbe4f0;
  color: #475467;
  font-size: 13px;
}

.login-form__title {
  margin-bottom: 18px;
  font-size: 24px;
  font-weight: 700;
}

.login-button {
  width: 100%;
  margin-top: 8px;
}

.login-hint {
  margin: 16px 0 0;
  color: var(--app-muted);
  font-size: 13px;
}

@media (max-width: 1100px) {
  .login-page {
    grid-template-columns: 1fr;
  }
}
</style>
