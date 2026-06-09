<template>
  <el-dialog
    :model-value="visible"
    title="用户资料"
    width="420px"
    destroy-on-close
    @update:model-value="value => $emit('update:visible', value)"
  >
    <div v-if="user" class="detail-grid">
      <div><span>用户昵称：</span>{{ user.nickname }}</div>
      <div><span>手机号：</span>{{ user.phone }}</div>
      <div><span>城市：</span>{{ user.city }}</div>
      <div><span>订单数：</span>{{ user.orderCount }}</div>
      <div><span>用户标签：</span>{{ user.level }}</div>
    </div>
  </el-dialog>
</template>

<script setup>
defineProps({
  visible: {
    type: Boolean,
    required: true
  },
  user: {
    type: Object,
    default: null
  }
})

defineEmits(['update:visible'])
</script>

<style scoped>
.detail-grid {
  display: grid;
  gap: 12px;
  line-height: 1.7;
  color: #475467;
}

.detail-grid span {
  color: #172033;
  font-weight: 600;
}
</style>
