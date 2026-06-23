<template>
  <div class="user-manage-page">
    <el-card>
      <template #header><h3>用户管理</h3></template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="keyword"
          placeholder="搜索学号/姓名"
          clearable
          style="width:260px"
          @keyup.enter="handleSearch"
        />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>

      <el-table :data="users" v-loading="loading" stripe>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="username" label="学号" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="130">
          <template #default="{ row }">{{ row.phone || '—' }}</template>
        </el-table-column>
        <el-table-column label="角色" width="90">
          <template #default="{ row }">
            <el-tag :type="row.role === 1 ? 'warning' : ''" size="small">
              {{ row.role === 1 ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small">
              {{ row.status === 0 ? '正常' : '已禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="110">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <!-- 管理员自我保护：不显示自己的操作按钮（§6.3） -->
            <template v-if="row.id !== currentUserId">
              <el-popconfirm
                v-if="row.status === 0"
                title="确定禁用该用户？"
                @confirm="handleToggleStatus(row)"
              >
                <template #reference>
                  <el-button type="danger" link>禁用</el-button>
                </template>
              </el-popconfirm>
              <el-popconfirm
                v-else
                title="确定启用该用户？"
                @confirm="handleToggleStatus(row)"
              >
                <template #reference>
                  <el-button type="success" link>启用</el-button>
                </template>
              </el-popconfirm>
            </template>
            <span v-else style="color:#c0c4cc">—</span>
          </template>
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
import { ElMessage } from 'element-plus'
import { getUsers, updateUserStatus } from '@/api/admin'
import { useUserStore } from '@/stores/user'
import Pagination from '@/components/Pagination.vue'
import dayjs from 'dayjs'

const userStore = useUserStore()

const loading = ref(false)
const users = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const keyword = ref('')

const currentUserId = ref(null)
try {
  const token = localStorage.getItem('token')
  if (token) {
    const payload = JSON.parse(atob(token.split('.')[1]))
    currentUserId.value = Number(payload.sub)
  }
} catch (e) { /* ignore */ }

async function fetchUsers() {
  loading.value = true
  try {
    const res = await getUsers({
      page: page.value,
      size: size.value,
      keyword: keyword.value || undefined
    })
    users.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  fetchUsers()
}

function onPageChange({ page: p, size: s }) {
  page.value = p
  size.value = s
  fetchUsers()
}

async function handleToggleStatus(row) {
  try {
    const newStatus = row.status === 0 ? 1 : 0
    await updateUserStatus(row.id, newStatus)
    ElMessage.success(newStatus === 1 ? '已禁用该用户' : '已启用该用户')
    fetchUsers()
  } catch (e) { /* handled */ }
}

function formatTime(t) {
  return t ? dayjs(t).format('YYYY-MM-DD') : ''
}

onMounted(() => fetchUsers())
</script>

<style scoped>
.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
</style>
