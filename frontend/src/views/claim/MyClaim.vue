<template>
  <div class="my-claim-page">
    <el-card>
      <template #header><h3>我的认领申请</h3></template>

      <el-table :data="claims" v-loading="loading" stripe>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="itemTitle" label="物品标题" min-width="140">
          <template #default="{ row }">
            <el-link type="primary" @click="$router.push(`/item/${row.itemId}`)">
              {{ row.itemTitle || '(物品已删除)' }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="130">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
            <el-tag v-if="row.status === 0 && isTimeout(row.createTime)" type="warning" size="small" style="margin-left:4px">
              超时待审
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" width="110">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="审核意见" min-width="160">
          <template #default="{ row }">
            <span v-if="row.auditComment" style="color:#606266">{{ row.auditComment }}</span>
            <span v-else style="color:#c0c4cc">—</span>
          </template>
        </el-table-column>
        <el-table-column label="审核时间" width="110">
          <template #default="{ row }">{{ formatTime(row.auditTime) || '—' }}</template>
        </el-table-column>
      </el-table>

      <Pagination
        :current-page="page"
        :page-size="size"
        :total="total"
        @change="onPageChange"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyClaims } from '@/api/claim'
import Pagination from '@/components/Pagination.vue'
import dayjs from 'dayjs'

const loading = ref(false)
const claims = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

async function fetchClaims() {
  loading.value = true
  try {
    const res = await getMyClaims({ page: page.value, size: size.value })
    claims.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function onPageChange({ page: p, size: s }) {
  page.value = p
  size.value = s
  fetchClaims()
}

function formatTime(t) {
  return t ? dayjs(t).format('YYYY-MM-DD') : ''
}

function statusType(s) {
  if (s === 0) return 'warning'
  if (s === 1) return 'success'
  return 'danger'
}

function statusText(s) {
  if (s === 0) return '待审核'
  if (s === 1) return '已通过'
  return '已驳回'
}

function isTimeout(createTime) {
  return createTime && dayjs().diff(dayjs(createTime), 'day') > 7
}

onMounted(() => fetchClaims())
</script>
