<template>
  <el-dialog
    :model-value="visible"
    title="订单详情"
    width="520px"
    destroy-on-close
    @update:model-value="updateVisible"
  >
    <DetailList v-if="order" :items="createOrderDetailItems(order)" />
  </el-dialog>
</template>

<script setup>
import DetailList from '../DetailList.vue'
import { useDialogVisibility } from '../../composables/useDialogVisibility'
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

const emit = defineEmits(['update:visible'])
const { updateVisible } = useDialogVisibility(emit)
</script>
