<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    width="420px"
    destroy-on-close
    @update:model-value="updateVisible"
  >
    <el-form ref="formRef" label-width="90px" :model="form" :rules="stockRules">
      <el-form-item label="商品名称">
        <div class="stock-name">{{ form.name }}</div>
      </el-form-item>
      <el-form-item label="库存数量" prop="stock">
        <el-input-number v-model="form.stock" :min="0" :step="1" style="width: 100%" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="closeDialog">取消</el-button>
      <el-button :loading="saving" type="primary" @click="$emit('submit')">{{ confirmText }}</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { useDialogFormExpose } from '../../composables/useDialogFormExpose'
import { useDialogVisibility } from '../../composables/useDialogVisibility'

const stockRules = {
  stock: [{ required: true, message: '请输入库存数量', trigger: 'change' }]
}

defineProps({
  visible: {
    type: Boolean,
    required: true
  },
  title: {
    type: String,
    default: '调整库存'
  },
  confirmText: {
    type: String,
    default: '更新库存'
  },
  form: {
    type: Object,
    required: true
  },
  saving: {
    type: Boolean,
    required: true
  }
})

const emit = defineEmits(['update:visible', 'submit'])

const { formRef, validate } = useDialogFormExpose()
const { closeDialog, updateVisible } = useDialogVisibility(emit)

defineExpose({ validate })
</script>

<style scoped>
.stock-name {
  font-weight: 600;
  color: #172033;
}
</style>
