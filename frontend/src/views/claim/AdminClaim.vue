<template>
  <div class="admin-claim-page">
    <el-card>
      <template #header><h3>认领审核管理</h3></template>

      <!-- 状态筛选 -->
      <el-radio-group v-model="filterStatus" @change="handleFilter" style="margin-bottom:16px">
        <el-radio-button :value="undefined">全部</el-radio-button>
        <el-radio-button :value="0">待审核</el-radio-button>
        <el-radio-button :value="1">已通过</el-radio-button>
        <el-radio-button :value="2">已驳回</el-radio-button>
      </el-radio-group>

      <el-table :data="claims" v-loading="loading" stripe>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="itemTitle" label="物品" min-width="120">
          <template #default="{ row }">
            <el-link type="primary" @click="$router.push(`/item/${row.itemId}`)">
              {{ row.itemTitle || '(物品已删除)' }}
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="applyDesc" label="申请描述" min-width="180">
          <template #default="{ row }">
            <span :title="row.applyDesc">{{ truncate(row.applyDesc, 40) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" width="110">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link @click="openAudit(row, 1)">通过</el-button>
              <el-button type="danger" link @click="openAudit(row, 2)">驳回</el-button>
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

    <!-- 审核弹窗 -->
    <el-dialog v-model="auditDialog.visible" :title="auditDialog.title" width="480px">
      <el-form ref="auditFormRef" :model="auditDialog.form" :rules="auditRules">
        <el-form-item label="审核意见" prop="auditComment">
          <el-input
            v-model="auditDialog.form.auditComment"
            type="textarea"
            :rows="3"
            :placeholder="auditDialog.placeholder"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialog.visible = false">取消</el-button>
        <el-button
          :type="auditDialog.action === 1 ? 'success' : 'danger'"
          :loading="auditDialog.submitting"
          @click="handleAudit"
        >
          确认{{ auditDialog.action === 1 ? '通过' : '驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminClaims, auditClaim } from '@/api/claim'
import Pagination from '@/components/Pagination.vue'
import dayjs from 'dayjs'

const loading = ref(false)
const claims = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const filterStatus = ref(0)

const auditFormRef = ref(null)

const auditDialog = reactive({
  visible: false,
  title: '',
  placeholder: '',
  action: 1,
  claimId: null,
  submitting: false,
  form: { auditComment: '' }
})

const auditRules = {
  auditComment: [{ max: 255, message: '审核意见不超过255字', trigger: 'blur' }]
}

async function fetchClaims() {
  loading.value = true
  try {
    const res = await getAdminClaims({
      status: filterStatus.value,
      page: page.value,
      size: size.value
    })
    claims.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleFilter() {
  page.value = 1
  fetchClaims()
}

function onPageChange({ page: p, size: s }) {
  page.value = p
  size.value = s
  fetchClaims()
}

function openAudit(row, action) {
  auditDialog.visible = true
  auditDialog.claimId = row.id
  auditDialog.action = action
  auditDialog.form.auditComment = ''
  if (action === 1) {
    auditDialog.title = '通过认领申请'
    auditDialog.placeholder = '确认通过？请输入审核意见（可选）'
  } else {
    auditDialog.title = '驳回认领申请'
    auditDialog.placeholder = '请输入驳回原因（可选）'
  }
}

async function handleAudit() {
  const valid = await auditFormRef.value?.validate().catch(() => false)
  if (!valid) return

  auditDialog.submitting = true
  try {
    await auditClaim(auditDialog.claimId, {
      status: auditDialog.action,
      auditComment: auditDialog.form.auditComment
    })
    ElMessage.success(auditDialog.action === 1 ? '已通过认领申请' : '已驳回认领申请')
    auditDialog.visible = false
    await fetchClaims()
  } catch (e) {
    // handled by interceptor
  } finally {
    auditDialog.submitting = false
  }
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

function truncate(text, len) {
  if (!text) return ''
  return text.length > len ? text.slice(0, len) + '...' : text
}

onMounted(() => fetchClaims())
</script>
