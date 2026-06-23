<template>
  <div class="publish-page">
    <el-card>
      <template #header>
        <h3>发布失物 / 拾物信息</h3>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width:640px">
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio :value="0">失物</el-radio>
            <el-radio :value="1">拾物</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="物品名称" prop="title">
          <el-input v-model="form.title" placeholder="请输入物品名称" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width:100%">
            <el-option v-for="c in categoryStore.categories" :key="c.id" :label="c.categoryName" :value="c.categoryName" />
          </el-select>
        </el-form-item>
        <el-form-item label="丢失/捡拾地点">
          <el-input v-model="form.lostPlace" placeholder="如：图书馆二楼" maxlength="100" />
        </el-form-item>
        <el-form-item label="详细描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请描述物品的特征..." maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="上传图片">
          <ImageUpload v-model="form.imageUrl" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">确认发布</el-button>
          <el-button size="large" @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createItem } from '@/api/item'
import { useCategoryStore } from '@/stores/category'
import ImageUpload from '@/components/ImageUpload.vue'

const router = useRouter()
const categoryStore = useCategoryStore()

const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  type: 0,
  title: '',
  category: '',
  lostPlace: '',
  description: '',
  imageUrl: ''
})

const rules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  title: [
    { required: true, message: '请输入物品名称', trigger: 'blur' },
    { min: 1, max: 100, message: '1-100个字符', trigger: 'blur' }
  ],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }]
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const res = await createItem({
      type: form.type,
      title: form.title,
      category: form.category,
      lostPlace: form.lostPlace,
      description: form.description,
      imageUrl: form.imageUrl
    })
    ElMessage.success('发布成功')
    router.push(`/item/${res.data.id}`)
  } catch (e) {
    // interceptor handles
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  categoryStore.fetchCategories()
})
</script>
