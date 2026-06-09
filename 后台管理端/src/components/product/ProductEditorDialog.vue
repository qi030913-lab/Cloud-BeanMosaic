<template>
  <el-dialog
    :model-value="visible"
    :title="title"
    width="640px"
    destroy-on-close
    @update:model-value="value => $emit('update:visible', value)"
  >
    <el-form ref="formRef" label-width="90px" :model="form" :rules="productRules">
      <el-form-item label="分类" prop="categoryId">
        <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
          <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="商品名称" prop="name">
        <el-input v-model="form.name" maxlength="60" show-word-limit />
      </el-form-item>
      <el-form-item label="商品描述" prop="desc">
        <el-input v-model="form.desc" type="textarea" :rows="3" maxlength="200" show-word-limit />
      </el-form-item>
      <div class="form-grid">
        <el-form-item label="售价" prop="price">
          <el-input v-model="form.price" placeholder="例如 32.00" />
        </el-form-item>
        <el-form-item label="标签" prop="tag">
          <el-input v-model="form.tag" maxlength="20" />
        </el-form-item>
      </div>
      <div class="form-grid">
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" :step="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="销量" prop="sales">
          <el-input-number v-model="form.sales" :min="0" :step="1" style="width: 100%" />
        </el-form-item>
      </div>
      <el-form-item label="上架状态" prop="onSale">
        <el-switch v-model="form.onSale" inline-prompt active-text="上架" inactive-text="下架" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="$emit('update:visible', false)">取消</el-button>
      <el-button :loading="saving" type="primary" @click="$emit('submit')">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'

const productRules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  desc: [{ required: true, message: '请输入商品描述', trigger: 'blur' }],
  price: [
    { required: true, message: '请输入售价', trigger: 'blur' },
    { pattern: /^\d+(\.\d{1,2})?$/, message: '售价格式应为数字，最多两位小数', trigger: 'blur' }
  ],
  stock: [{ required: true, message: '请输入库存', trigger: 'change' }],
  sales: [{ required: true, message: '请输入销量', trigger: 'change' }],
  tag: [{ required: true, message: '请输入标签', trigger: 'blur' }]
}

defineProps({
  visible: {
    type: Boolean,
    required: true
  },
  title: {
    type: String,
    required: true
  },
  form: {
    type: Object,
    required: true
  },
  categories: {
    type: Array,
    required: true
  },
  saving: {
    type: Boolean,
    required: true
  }
})

defineEmits(['update:visible', 'submit'])

const formRef = ref(null)

async function validate() {
  await formRef.value?.validate()
}

defineExpose({ validate })
</script>

<style scoped>
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

@media (max-width: 1100px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
