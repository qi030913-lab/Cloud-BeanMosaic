<template>
  <div class="login-page">
    <div class="login-visual panel-card">
      <div class="login-badge">商城运营后台</div>
      <h1 class="login-title">商品、库存、订单和趋势图表，一屏掌控。</h1>
      <p class="login-copy">
        这一版后台采用 Vue3 + Element Plus + ECharts。
        首页重点强化了订单趋势、销售金额、来源分布和库存预警图表。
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
      <el-form label-position="top" :model="form">
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="请输入管理员账号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="验证码">
          <el-input v-model="form.captcha" placeholder="可选，用于后续扩展" />
        </el-form-item>
        <el-button type="primary" size="large" class="login-button" @click="handleLogin">
          登录系统
        </el-button>
      </el-form>
      <p class="login-hint">当前为前端演示版，点击登录直接进入后台首页。</p>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const form = reactive({
  username: 'admin',
  password: '123456',
  captcha: ''
})

function handleLogin() {
  router.push('/admin/dashboard')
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
