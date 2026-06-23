<template>
  <div class="pagination-wrapper" v-if="total > 0">
    <el-pagination
      v-model:current-page="current"
      v-model:page-size="pageSizeModel"
      :page-sizes="[10, 20, 50]"
      :total="total"
      layout="total, sizes, prev, pager, next, jumper"
      background
      @size-change="emitChange"
      @current-change="emitChange"
    />
  </div>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  currentPage: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
  total: { type: Number, default: 0 }
})

const emit = defineEmits(['change'])

const current = ref(props.currentPage)
const pageSizeModel = ref(props.pageSize)

watch(() => props.currentPage, v => current.value = v)
watch(() => props.pageSize, v => pageSizeModel.value = v)

function emitChange() {
  emit('change', { page: current.value, size: pageSizeModel.value })
}
</script>

<style scoped>
.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
