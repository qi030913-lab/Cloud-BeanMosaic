<template>
  <div class="conversation-filters">
    <el-input
      v-model="localKeyword"
      clearable
      :placeholder="supportConversationSearchPlaceholder"
      :prefix-icon="Search"
      @input="$emit('search')"
    />

    <el-segmented
      :model-value="status"
      class="status-filter"
      :options="statusOptions"
      @change="value => $emit('status-change', value)"
    />
  </div>
</template>

<script setup>
import { Search } from '@element-plus/icons-vue'
import {
  createSupportKeywordModel,
  supportConversationSearchPlaceholder
} from './supportConversationListState'

const props = defineProps({
  keyword: {
    type: String,
    required: true
  },
  status: {
    type: String,
    required: true
  },
  statusOptions: {
    type: Array,
    required: true
  }
})

const emit = defineEmits(['update:keyword', 'search', 'status-change'])

const localKeyword = createSupportKeywordModel(props, emit)
</script>

<style scoped>
.conversation-filters {
  display: grid;
  gap: 14px;
  margin-top: 18px;
}

.status-filter {
  width: 100%;
}
</style>
