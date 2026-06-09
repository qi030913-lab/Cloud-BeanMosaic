<template>
  <el-dialog
    :model-value="visible"
    title="订单详情"
    width="520px"
    destroy-on-close
    @update:model-value="value => $emit('update:visible', value)"
  >
    <div v-if="order" class="detail-grid">
      <div><span>订单号：</span>{{ order.orderNo }}</div>
      <div><span>用户：</span>{{ order.userName }}</div>
      <div><span>手机号：</span>{{ order.phone }}</div>
      <div><span>订单状态：</span>{{ order.orderStatus }}</div>
      <div><span>支付状态：</span>{{ order.payStatus }}</div>
      <div><span>下单时间：</span>{{ order.createdAt }}</div>
      <div><span>商品信息：</span>{{ order.productSummary }}</div>
      <div><span>收货地址：</span>{{ order.address }}</div>
      <div><span>支付金额：</span>¥ {{ order.amount }}</div>
    </div>
  </el-dialog>
</template>

<script setup>
defineProps({
  visible: {
    type: Boolean,
    required: true
  },
  order: {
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
