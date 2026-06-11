<template>
  <el-container class="admin-shell">
    <el-aside width="232px" class="admin-aside">
      <div class="brand-block">
        <div class="brand-logo">珠</div>
        <div class="brand-copy">
          <div class="brand-name">拼豆商城后台</div>
          <div class="brand-subtitle">运营工作台</div>
        </div>
      </div>

      <div class="workspace-status">
        <span class="workspace-status__label">工作区</span>
        <strong class="workspace-status__value">商品 / 库存 / 订单 / 客服</strong>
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
        <div class="header-copy">
          <div class="header-kicker">运营工作台</div>
          <h1 class="header-title">{{ headerTitle }}</h1>
          <p class="header-subtitle">订单、商品、库存和经营趋势统一管理</p>
        </div>
        <div class="header-actions">
          <el-tag type="success" effect="plain">接口已联调</el-tag>
          <div class="admin-user">
            <span class="admin-user__label">当前账号</span>
            <strong>{{ profile?.username || '管理员' }}</strong>
          </div>
          <el-button text @click="goLogin">退出登录</el-button>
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
  display: flex;
  flex-direction: column;
  padding: 14px 12px 12px;
  background: linear-gradient(180deg, #0f172a 0%, #131c31 100%);
  border-right: 1px solid rgba(148, 163, 184, 0.12);
}

.admin-content {
  height: 100vh;
  overflow: hidden;
  background: var(--app-shell-bg);
}

.brand-block {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 10px 16px;
}

.brand-copy {
  min-width: 0;
}

.brand-logo {
  width: 38px;
  height: 38px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: #ffffff;
  font-size: 18px;
  font-weight: 700;
}

.brand-name {
  color: #ffffff;
  font-size: 16px;
  font-weight: 700;
}

.brand-subtitle {
  margin-top: 3px;
  color: #90a1b7;
  font-size: 12px;
}

.workspace-status {
  margin: 0 10px 16px;
  padding: 12px 12px 13px;
  display: grid;
  gap: 4px;
  border-radius: 8px;
  background: rgba(15, 23, 42, 0.24);
  border: 1px solid rgba(148, 163, 184, 0.12);
}

.workspace-status__label {
  color: #94a3b8;
  font-size: 11px;
}

.workspace-status__value {
  color: #e2e8f0;
  font-size: 13px;
  font-weight: 600;
  line-height: 1.5;
}

.aside-menu {
  border-right: none;
  flex: 1;
}

:deep(.el-menu-item) {
  height: 40px;
  margin-bottom: 4px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
}

:deep(.el-menu-item .el-icon) {
  margin-right: 10px;
}

:deep(.el-menu-item:hover) {
  background: rgba(59, 130, 246, 0.1);
}

:deep(.el-menu-item.is-active) {
  background: rgba(59, 130, 246, 0.18);
}

.admin-header {
  height: auto;
  min-height: 68px;
  padding: 14px 20px 12px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  background: rgba(244, 247, 251, 0.92);
  border-bottom: 1px solid var(--app-line);
}

.header-copy {
  min-width: 0;
}

.header-kicker {
  color: #98a2b3;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.header-title {
  margin: 4px 0 0;
  font-size: 24px;
  font-weight: 700;
  color: #172033;
}

.header-subtitle {
  margin: 4px 0 0;
  font-size: 13px;
  color: #667085;
}

.header-actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.admin-user {
  display: grid;
  gap: 2px;
  padding-left: 12px;
  border-left: 1px solid var(--app-line);
  color: #475467;
  font-size: 13px;
}

.admin-user__label {
  color: #98a2b3;
}

.admin-main {
  flex: 1;
  overflow: auto;
  padding: 16px 20px 24px;
  background: var(--app-shell-bg);
}

@media (max-width: 1100px) {
  .admin-header {
    align-items: stretch;
  }
}
</style>
