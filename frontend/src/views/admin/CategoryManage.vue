<template>
  <div class="category-manage-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>类别管理</h3>
          <el-button type="primary" @click="openCreate">+ 新增类别</el-button>
        </div>
      </template>

      <el-table :data="categories" v-loading="loading" stripe>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="categoryName" label="类别名称" min-width="180" />
        <el-table-column prop="sortOrder" label="排序" width="100" />
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-popconfirm
              title="删除类别不影响已有物品的分类，确定删除？"
              @confirm="handleDelete(row.id)"
            >
              <template #reference>
                <el-button type="danger" link>删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增类别弹窗 -->
    <el-dialog v-model="dialog.visible" title="新增类别" width="420px">
      <el-form ref="formRef" :model="dialog.form" :rules="rules" label-width="80px">
        <el-form-item label="类别名称" prop="categoryName">
          <el-input
            v-model="dialog.form.categoryName"
            maxlength="20"
            placeholder="请输入类别名称"
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="dialog.form.sortOrder" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog.visible = false">取消</el-button>
        <el-button type="primary" :loading="dialog.submitting" @click="handleSubmit">
          确认新增
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCategories, createCategory, deleteCategory } from '@/api/category'
import { useCategoryStore } from '@/stores/category'

const loading = ref(false)
const categories = ref([])
const formRef = ref(null)
const categoryStore = useCategoryStore()

const dialog = reactive({
  visible: false,
  submitting: false,
  form: {
    categoryName: '',
    sortOrder: 0
  }
})

const rules = {
  categoryName: [
    { required: true, message: '类别名称不能为空', trigger: 'blur' },
    { max: 20, message: '不超过20字', trigger: 'blur' }
  ]
}

async function fetchCategories() {
  loading.value = true
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  dialog.form = { categoryName: '', sortOrder: categories.value.length + 1 }
  dialog.visible = true
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  dialog.submitting = true
  try {
    await createCategory({
      categoryName: dialog.form.categoryName,
      sortOrder: dialog.form.sortOrder
    })
    ElMessage.success('类别已新增')
    dialog.visible = false
    // 刷新列表 + 使 category store 失效以便下次重新加载
    categoryStore.loaded = false
    await fetchCategories()
  } finally {
    dialog.submitting = false
  }
}

async function handleDelete(id) {
  try {
    await deleteCategory(id)
    ElMessage.success('类别已删除（已有物品分类不受影响）')
    categoryStore.loaded = false
    await fetchCategories()
  } catch (e) { /* handled */ }
}

onMounted(() => fetchCategories())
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
