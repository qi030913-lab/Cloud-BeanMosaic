<template>
  <el-container class="admin-shell">
    <el-aside width="250px" class="admin-aside">
      <div class="brand-block">
        <div class="brand-logo">珠</div>
        <div>
          <div class="brand-name">拼豆商城后台</div>
          <div class="brand-subtitle">Vue3 + Element Plus</div>
        </div>
      </div>

      <el-menu
        class="aside-menu"
        :default-active="activePath"
        background-color="transparent"
        text-color="#cbd5e1"
        active-text-color="#ffffff"
        @select="handleSelect"
      >
        <el-menu-item v-for="item in menuItems" :key="item.index" :index="item.index">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.label }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container class="admin-content">
      <el-header class="admin-header">
        <div>
          <h1 class="header-title">{{ headerTitle }}</h1>
          <p class="header-subtitle">订单、商品、库存和经营趋势统一管理</p>
        </div>
        <div class="header-actions">
          <div class="admin-user">
            <span class="admin-user__label">当前账号</span>
            <strong>{{ profile?.username || '管理员' }}</strong>
          </div>
          <el-tag type="success" effect="light">接口已联调</el-tag>
          <el-button round @click="goLogin">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useAdminLayout } from '../composables/useAdminLayout'

const adminLayout = useAdminLayout()
const profile = adminLayout.profile
const activePath = adminLayout.activePath
const headerTitle = adminLayout.headerTitle
const menuItems = adminLayout.menuItems
const handleSelect = adminLayout.handleSelect
const goLogin = adminLayout.goLogin
</script>

<style scoped>
.admin-shell {
  height: 100vh;
  overflow: hidden;
}

.admin-aside {
  height: 100vh;
  overflow: hidden;
  flex-shrink: 0;
  padding: 20px 16px;
  background: linear-gradient(180deg, #0f172a 0%, #131c31 100%);
  border-right: 1px solid rgba(148, 163, 184, 0.08);
}

.admin-content {
  height: 100vh;
  overflow: hidden;
}

.brand-block {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 8px 12px 22px;
}

.brand-logo {
  width: 42px;
  height: 42px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: #ffffff;
  font-size: 20px;
  font-weight: 700;
}

.brand-name {
  color: #ffffff;
  font-size: 18px;
  font-weight: 700;
}

.brand-subtitle {
  margin-top: 4px;
  color: #94a3b8;
  font-size: 12px;
}

.aside-menu {
  border-right: none;
}

:deep(.el-menu-item) {
  margin-bottom: 8px;
  border-radius: 14px;
}

:deep(.el-menu-item.is-active) {
  background: rgba(59, 130, 246, 0.22);
}

.admin-header {
  height: auto;
  min-height: 88px;
  padding: 24px 28px 10px;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  background: transparent;
}

.header-title {
  margin: 0;
  font-size: 30px;
  font-weight: 700;
  color: #172033;
}

.header-subtitle {
  margin: 8px 0 0;
  font-size: 14px;
  color: #667085;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-user {
  display: grid;
  justify-items: end;
  color: #475467;
  font-size: 13px;
}

.admin-user__label {
  color: #98a2b3;
}

.admin-main {
  flex: 1;
  overflow: auto;
  padding: 12px 28px 28px;
  background: var(--app-bg);
}
</style>
