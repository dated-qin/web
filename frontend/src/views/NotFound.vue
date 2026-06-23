<template>
  <div class="not-found-page">
    <el-empty description="页面未找到">
      <template #image>
        <div class="error-code">404</div>
      </template>
      <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
    </el-empty>
  </div>
</template>

<script setup>
</script>

<style scoped>
.not-found-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
}

.error-code {
  font-size: 72px;
  color: #c0c4cc;
  font-weight: 700;
  letter-spacing: 4px;
  margin-bottom: 8px;
}
</style>
