<template>
  <div class="login-page">
    <div class="login-shell">
      <div class="login-info">
        <div class="login-badge">商城运营后台</div>
        <h1 class="login-title">登录后直接进入运营工作台</h1>
        <p class="login-copy">
          统一处理商品、库存、订单和客服消息，首屏优先查看待处理事项、库存预警和经营趋势。
        </p>

        <div class="login-brief">
          <div class="login-brief__item">
            <span class="login-brief__label">工作范围</span>
            <strong class="login-brief__value">商品 / 库存 / 订单 / 客服</strong>
          </div>
          <div class="login-brief__item">
            <span class="login-brief__label">当前环境</span>
            <strong class="login-brief__value">Vue3 + Element Plus + Spring Boot</strong>
          </div>
          <div class="login-brief__item">
            <span class="login-brief__label">进入后重点关注</span>
            <strong class="login-brief__value">异常订单、库存预警、今日待处理事项</strong>
          </div>
        </div>
      </div>

      <div class="login-form panel-card">
        <div class="login-form__head">
          <div class="login-form__title">管理员登录</div>
          <p class="login-form__subtitle">使用后台账号进入工作台</p>
        </div>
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
        <div class="login-footnote">
          <span>默认账号：admin</span>
          <span>默认密码：123456</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useAdminLogin } from '../composables/useAdminLogin'

const { formRef, form, rules, submitting, handleLogin } = useAdminLogin()
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  padding: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    radial-gradient(circle at top left, rgba(37, 99, 235, 0.08), transparent 28%),
    linear-gradient(180deg, rgba(255, 255, 255, 0.32), rgba(255, 255, 255, 0)),
    var(--app-bg);
}

.login-shell {
  width: min(1040px, 100%);
  display: grid;
  grid-template-columns: minmax(0, 1fr) 388px;
  gap: 48px;
  align-items: center;
}

.login-info {
  max-width: 560px;
}

.login-badge {
  display: inline-flex;
  padding: 6px 10px;
  border-radius: 999px;
  border: 1px solid #cfe0ff;
  background: rgba(255, 255, 255, 0.72);
  color: #1d4ed8;
  font-size: 12px;
  font-weight: 700;
}

.login-title {
  margin: 18px 0 10px;
  font-size: 34px;
  line-height: 1.24;
}

.login-copy {
  color: var(--app-muted);
  font-size: 15px;
  line-height: 1.75;
}

.login-brief {
  margin-top: 26px;
  display: grid;
  gap: 12px;
}

.login-brief__item {
  padding: 12px 0;
  display: grid;
  gap: 4px;
  border-top: 1px solid var(--app-line);
}

.login-brief__label {
  color: #98a2b3;
  font-size: 12px;
}

.login-brief__value {
  color: var(--app-text);
  font-size: 15px;
  line-height: 1.5;
}

.login-form {
  width: 100%;
  padding: 26px 24px 22px;
  justify-self: end;
}

.login-form__head {
  margin-bottom: 22px;
}

.login-form__title {
  font-size: 22px;
  font-weight: 700;
}

.login-form__subtitle {
  margin: 6px 0 0;
  color: var(--app-muted);
  font-size: 13px;
}

.login-button {
  width: 100%;
  margin-top: 6px;
}

.login-footnote {
  margin-top: 14px;
  display: grid;
  gap: 4px;
  color: var(--app-muted);
  font-size: 13px;
}

@media (max-width: 980px) {
  .login-shell {
    grid-template-columns: 1fr;
    gap: 24px;
  }

  .login-form {
    justify-self: stretch;
  }

  .login-title {
    font-size: 28px;
  }
}
</style>
