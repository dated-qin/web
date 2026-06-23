<template>
  <div class="detail-page" v-loading="loading">
    <el-button link type="primary" @click="$router.back()" style="margin-bottom:16px">
      <el-icon><ArrowLeft /></el-icon> 返回列表
    </el-button>

    <el-card v-if="item">
      <!-- 物品基本信息 -->
      <el-descriptions :column="2" border>
        <el-descriptions-item label="物品名称">{{ item.title }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(item.status)">{{ statusText(item.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="类型">
          <el-tag :type="item.type === 0 ? 'danger' : 'success'">{{ item.type === 0 ? '失物' : '拾物' }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="分类">{{ item.category }}</el-descriptions-item>
        <el-descriptions-item label="丢失/捡拾地点">{{ item.lostPlace || '—' }}</el-descriptions-item>
        <el-descriptions-item label="发布时间">{{ formatTime(item.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="过期时间">{{ formatTime(item.expireTime) }}</el-descriptions-item>
        <el-descriptions-item label="发布者">{{ item.publisherName }}</el-descriptions-item>
        <el-descriptions-item label="联系方式" v-if="canSeePhone">{{ item.publisherPhone || '未填写' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 物品图片 -->
      <div v-if="item.imageUrl" style="margin-top:16px">
        <el-image :src="item.imageUrl" style="max-width:400px;max-height:300px" fit="contain" :preview-src-list="[item.imageUrl]" />
      </div>

      <!-- 详细描述 -->
      <div style="margin-top:16px">
        <h4>详细描述</h4>
        <p style="color:#606266;white-space:pre-wrap">{{ item.description || '暂无描述' }}</p>
      </div>

      <!-- 操作按钮 §6.4 规则 -->
      <div class="action-bar">
        <!-- 普通用户：申请认领 (status=0 且非发布者) -->
        <el-button v-if="item.status===0 && !isOwner" type="primary" @click="showClaimDialog=true">
          申请认领
        </el-button>
        <!-- 发布者：编辑 (status=0) -->
        <el-button v-if="item.status===0 && isOwner" type="warning" @click="editing=true">
          编辑物品
        </el-button>
        <!-- 发布者：删除 (status=0) -->
        <el-popconfirm v-if="item.status===0 && isOwner" title="确定删除该物品？" @confirm="handleDelete">
          <template #reference>
            <el-button type="danger">删除物品</el-button>
          </template>
        </el-popconfirm>
        <!-- 管理员：标记已过期 (status=0) -->
        <el-button v-if="item.status===0 && isAdmin" type="info" @click="handleExpire">
          标记已过期
        </el-button>
      </div>

      <!-- 编辑表单 -->
      <el-form v-if="editing" ref="editFormRef" :model="editForm" :rules="editRules" label-width="100px" style="margin-top:20px;max-width:600px">
        <el-form-item label="物品名称" prop="title">
          <el-input v-model="editForm.title" maxlength="100" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="editForm.category" style="width:100%">
            <el-option v-for="c in categoryStore.categories" :key="c.id" :label="c.categoryName" :value="c.categoryName" />
          </el-select>
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="editForm.lostPlace" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="editForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="图片">
          <ImageUpload v-model="editForm.imageUrl" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="editSubmitting" @click="handleUpdate">保存</el-button>
          <el-button @click="editing=false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 认领申请弹窗 -->
    <el-dialog v-model="showClaimDialog" title="申请认领" width="480px">
      <el-form ref="claimFormRef" :model="claimForm" :rules="claimRules">
        <el-form-item label="证明描述" prop="applyDesc">
          <el-input v-model="claimForm.applyDesc" type="textarea" :rows="4"
                    placeholder="请描述能证明物品属于您的信息（1-500字）" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showClaimDialog=false">取消</el-button>
        <el-button type="primary" :loading="claimSubmitting" @click="handleClaim">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getItemDetail, updateItem, deleteItem } from '@/api/item'
import { post, put } from '@/utils/request'
import { useUserStore } from '@/stores/user'
import { useCategoryStore } from '@/stores/category'
import ImageUpload from '@/components/ImageUpload.vue'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const categoryStore = useCategoryStore()

const loading = ref(true)
const item = ref(null)
const editing = ref(false)
const showClaimDialog = ref(false)
const editSubmitting = ref(false)
const claimSubmitting = ref(false)
const editFormRef = ref(null)
const claimFormRef = ref(null)

const isOwner = computed(() => item.value && item.value.userId === userStore.userId)
const isAdmin = computed(() => userStore.isAdmin())
const canSeePhone = computed(() => isAdmin.value || isOwner.value)

const editForm = reactive({ title: '', category: '', lostPlace: '', description: '', imageUrl: '' })
const claimForm = reactive({ applyDesc: '' })

const editRules = {
  title: [{ required: true, message: '物品名称不能为空', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }]
}
const claimRules = {
  applyDesc: [
    { required: true, message: '请填写证明描述', trigger: 'blur' },
    { min: 1, max: 500, message: '1-500个字符', trigger: 'blur' }
  ]
}

async function fetchDetail() {
  loading.value = true
  try {
    const res = await getItemDetail(route.params.id)
    item.value = res.data
  } finally {
    loading.value = false
  }
}

function startEdit() {
  editForm.title = item.value.title
  editForm.category = item.value.category
  editForm.lostPlace = item.value.lostPlace || ''
  editForm.description = item.value.description || ''
  editForm.imageUrl = item.value.imageUrl || ''
  editing.value = true
}

watch(editing, (val) => { if (val) startEdit() })
async function handleUpdate() {
  const valid = await editFormRef.value?.validate().catch(() => false)
  if (!valid) return

  editSubmitting.value = true
  try {
    await updateItem(item.value.id, {
      title: editForm.title,
      category: editForm.category,
      lostPlace: editForm.lostPlace,
      description: editForm.description,
      imageUrl: editForm.imageUrl
    })
    ElMessage.success('修改成功')
    editing.value = false
    await fetchDetail()
  } finally {
    editSubmitting.value = false
  }
}

async function handleDelete() {
  try {
    await deleteItem(item.value.id)
    ElMessage.success('删除成功')
    router.push('/')
  } catch (e) { /* handled */ }
}

async function handleExpire() {
  try {
    await put(`/item/${item.value.id}/status`, { status: 2 })
    ElMessage.success('已标记为过期')
    await fetchDetail()
  } catch (e) { /* handled */ }
}

async function handleClaim() {
  const valid = await claimFormRef.value?.validate().catch(() => false)
  if (!valid) return

  claimSubmitting.value = true
  try {
    await post('/claim', { itemId: item.value.id, applyDesc: claimForm.applyDesc })
    ElMessage.success('认领申请已提交，请等待审核')
    showClaimDialog.value = false
    claimForm.applyDesc = ''
  } finally {
    claimSubmitting.value = false
  }
}

function formatTime(t) { return t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '' }
function statusType(s) { return s === 0 ? 'primary' : s === 1 ? 'success' : 'info' }
function statusText(s) { return s === 0 ? '待认领' : s === 1 ? '已认领' : '已过期' }

onMounted(async () => {
  await categoryStore.fetchCategories()
  await fetchDetail()
})
</script>

<style scoped>
.action-bar {
  margin-top: 20px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>
