<template>
  <div class="my-items-page">
    <el-card>
      <template #header><h3>我的发布</h3></template>

      <el-radio-group v-model="filterStatus" @change="handleFilter" style="margin-bottom:16px">
        <el-radio-button :value="undefined">全部</el-radio-button>
        <el-radio-button :value="0">待认领</el-radio-button>
        <el-radio-button :value="1">已认领</el-radio-button>
        <el-radio-button :value="2">已过期</el-radio-button>
      </el-radio-group>

      <el-table :data="items" v-loading="loading" stripe>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="title" label="标题" min-width="120">
          <template #default="{row}">
            <el-link type="primary" @click="$router.push(`/item/${row.id}`)">{{ row.title }}</el-link>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="80">
          <template #default="{row}">
            <el-tag :type="row.type===0?'danger':'success'" size="small">{{ row.type===0?'失物':'拾物' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{row}">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="发布时间" width="110">
          <template #default="{row}">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{row}">
            <template v-if="row.status===0">
              <el-button type="warning" link @click="goEdit(row.id)">编辑</el-button>
              <el-popconfirm title="确定删除？" @confirm="handleDelete(row.id)">
                <template #reference>
                  <el-button type="danger" link>删除</el-button>
                </template>
              </el-popconfirm>
            </template>
            <span v-else style="color:#909399">—</span>
          </template>
        </el-table-column>
      </el-table>

      <Pagination :current-page="page" :page-size="size" :total="total" @change="onPageChange" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getMyItems, deleteItem } from '@/api/item'
import Pagination from '@/components/Pagination.vue'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const items = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const filterStatus = ref(undefined)

async function fetchItems() {
  loading.value = true
  try {
    const res = await getMyItems({
      page: page.value,
      size: size.value,
      status: filterStatus.value
    })
    items.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleFilter() {
  page.value = 1
  fetchItems()
}

function onPageChange({ page: p, size: s }) {
  page.value = p
  size.value = s
  fetchItems()
}

async function handleDelete(id) {
  try {
    await deleteItem(id)
    ElMessage.success('删除成功')
    fetchItems()
  } catch (e) { /* handled */ }
}

function goEdit(id) {
  router.push(`/item/${id}`)
}

function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD') : '' }
function statusType(s) { return s===0?'primary':s===1?'success':'info' }
function statusText(s) { return s===0?'待认领':s===1?'已认领':'已过期' }

onMounted(() => fetchItems())
</script>
