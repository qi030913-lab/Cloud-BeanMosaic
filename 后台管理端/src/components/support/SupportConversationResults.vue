<template>
  <div v-loading="loading" class="conversation-list">
    <SupportConversationItem
      v-for="item in conversations"
      :key="item.id"
      :item="item"
      :selected="item.id === selectedId"
      @select="$emit('select', $event)"
    />

    <el-empty
      v-if="showEmpty"
      :description="supportConversationListEmptyDescription"
      :image-size="88"
    />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import SupportConversationItem from './SupportConversationItem.vue'
import { supportConversationListEmptyDescription } from './supportConversationListState'
import { shouldShowSupportConversationEmpty } from './supportConversationResultsState'

const props = defineProps({
  conversations: {
    type: Array,
    required: true
  },
  loading: {
    type: Boolean,
    required: true
  },
  selectedId: {
    type: Number,
    default: null
  }
})

defineEmits(['select'])

const showEmpty = computed(() =>
  shouldShowSupportConversationEmpty(props.loading, props.conversations)
)
</script>

<style scoped>
.conversation-list {
  flex: 1;
  min-height: 0;
  margin-top: 12px;
  overflow-y: auto;
}
</style>
