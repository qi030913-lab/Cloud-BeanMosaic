<template>
  <el-dialog
    :model-value="visible"
    title="用户资料"
    width="420px"
    destroy-on-close
    @update:model-value="updateVisible"
  >
    <DetailList v-if="user" :items="createUserDetailItems(user)" />
  </el-dialog>
</template>

<script setup>
import DetailList from '../DetailList.vue'
import { useDialogVisibility } from '../../composables/useDialogVisibility'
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

const emit = defineEmits(['update:visible'])
const { updateVisible } = useDialogVisibility(emit)
</script>
