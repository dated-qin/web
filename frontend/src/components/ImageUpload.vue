<template>
  <div class="image-upload">
    <el-upload
      :show-file-list="false"
      :before-upload="beforeUpload"
      :http-request="customUpload"
      accept=".jpg,.jpeg,.png,.gif"
    >
      <img v-if="modelValue" :src="modelValue" class="preview-img" />
      <el-icon v-else class="upload-icon"><Plus /></el-icon>
    </el-upload>
    <p class="upload-hint">支持 jpg/png/gif，≤5MB</p>
  </div>
</template>

<script setup>
import { ElMessage } from 'element-plus'
import { uploadImage } from '@/api/item'

const props = defineProps({
  modelValue: { type: String, default: '' },
  maxSize: { type: Number, default: 5 }
})

const emit = defineEmits(['update:modelValue'])

function beforeUpload(file) {
  const validTypes = ['image/jpeg', 'image/png', 'image/gif']
  if (!validTypes.includes(file.type)) {
    ElMessage.error('仅支持 jpg/png/gif 格式')
    return false
  }
  if (file.size > props.maxSize * 1024 * 1024) {
    ElMessage.error(`图片大小不能超过${props.maxSize}MB`)
    return false
  }
  return true
}

async function customUpload({ file }) {
  try {
    const res = await uploadImage(file)
    emit('update:modelValue', res.data.url)
    ElMessage.success('上传成功')
  } catch (e) {
    ElMessage.error('上传失败')
  }
}
</script>

<style scoped>
.image-upload {
  display: flex;
  align-items: center;
  gap: 12px;
}

:deep(.el-upload) {
  width: 120px;
  height: 120px;
  border: 2px dashed #dcdfe6;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  overflow: hidden;
}

:deep(.el-upload:hover) {
  border-color: #409eff;
}

.preview-img {
  width: 120px;
  height: 120px;
  object-fit: cover;
}

.upload-icon {
  font-size: 28px;
  color: #909399;
}

.upload-hint {
  font-size: 12px;
  color: #909399;
}
</style>
