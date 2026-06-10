<template>
  <el-dialog
    :model-value="visible"
    title="订单详情"
    width="520px"
    destroy-on-close
    @update:model-value="value => $emit('update:visible', value)"
  >
    <DetailList v-if="order" :items="createOrderDetailItems(order)" />
  </el-dialog>
</template>

<script setup>
import DetailList from '../DetailList.vue'
import { createOrderDetailItems } from './orderDetailState'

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
