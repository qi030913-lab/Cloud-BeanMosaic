<template>
  <el-dialog
    :model-value="visible"
    title="用户资料"
    width="420px"
    destroy-on-close
    @update:model-value="value => $emit('update:visible', value)"
  >
    <DetailList v-if="user" :items="createUserDetailItems(user)" />
  </el-dialog>
</template>

<script setup>
import DetailList from '../DetailList.vue'
import { createUserDetailItems } from './userDetailState'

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
