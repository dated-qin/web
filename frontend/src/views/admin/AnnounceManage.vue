<template>
  <div class="announce-manage-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>公告管理</h3>
          <el-button type="primary" @click="openCreate">+ 发布公告</el-button>
        </div>
      </template>

      <el-table :data="announcements" v-loading="loading" stripe>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column label="发布时间" width="110">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '展示中' : '已隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '隐藏' : '展示' }}
            </el-button>
            <el-popconfirm title="确定删除该公告？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialog.visible"
      :title="dialog.isEdit ? '编辑公告' : '发布公告'"
      width="560px"
    >
      <el-form ref="formRef" :model="dialog.form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="dialog.form.title" maxlength="100" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="dialog.form.content"
            type="textarea"
            :rows="5"
            placeholder="请输入公告内容"
          />
        </el-form-item>
        <el-form-item label="展示状态" prop="status" v-if="dialog.isEdit">
          <el-switch
            v-model="dialog.form.statusBoolean"
            active-text="展示"
            inactive-text="隐藏"
            :active-value="true"
            :inactive-value="false"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="dialog.submitting" @click="handleSubmit">
          {{ dialog.isEdit ? '保存' : '发布' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getAnnouncements,
  createAnnouncement,
  updateAnnouncement,
  deleteAnnouncement
} from '@/api/announcement'
import Pagination from '@/components/Pagination.vue'
import dayjs from 'dayjs'

const loading = ref(false)
const announcements = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const formRef = ref(null)

const dialog = reactive({
  visible: false,
  isEdit: false,
  editId: null,
  submitting: false,
  form: {
    title: '',
    content: '',
    statusBoolean: true
  }
})

const rules = {
  title: [
    { required: true, message: '标题不能为空', trigger: 'blur' },
    { min: 1, max: 100, message: '标题长度为1-100字符', trigger: 'blur' }
  ]
}

async function fetchList() {
  loading.value = true
  try {
    // 管理员查看全部公告，不传 status 参数
    const res = await getAnnouncements({ page: page.value, size: size.value })
    announcements.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function onPageChange({ page: p, size: s }) {
  page.value = p
  size.value = s
  fetchList()
}

function openCreate() {
  dialog.isEdit = false
  dialog.editId = null
  dialog.form = { title: '', content: '', statusBoolean: true }
  dialog.visible = true
}

function openEdit(row) {
  dialog.isEdit = true
  dialog.editId = row.id
  dialog.form = {
    title: row.title,
    content: row.content || '',
    statusBoolean: row.status === 1
  }
  dialog.visible = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  dialog.submitting = true
  try {
    if (dialog.isEdit) {
      await updateAnnouncement(dialog.editId, {
        title: dialog.form.title,
        content: dialog.form.content,
        status: dialog.form.statusBoolean ? 1 : 0
      })
      ElMessage.success('公告已更新')
    } else {
      await createAnnouncement({
        title: dialog.form.title,
        content: dialog.form.content
      })
      ElMessage.success('公告已发布')
    }
    dialog.visible = false
    await fetchList()
  } finally {
    dialog.submitting = false
  }
}

async function handleToggleStatus(row) {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await updateAnnouncement(row.id, {
      title: row.title,
      content: row.content || '',
      status: newStatus
    })
    ElMessage.success(newStatus === 1 ? '已设为展示' : '已设为隐藏')
    fetchList()
  } catch (e) { /* handled */ }
}

async function handleDelete(id) {
  try {
    await deleteAnnouncement(id)
    ElMessage.success('公告已删除')
    fetchList()
  } catch (e) { /* handled */ }
}

function formatTime(t) {
  return t ? dayjs(t).format('YYYY-MM-DD') : ''
}

onMounted(() => fetchList())
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-header h3 {
  margin: 0;
}
</style>
