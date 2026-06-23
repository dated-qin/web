<template>
  <el-container class="layout">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <el-icon class="collapse-btn" @click="collapsed = !collapsed">
          <Fold v-if="!collapsed" /><Expand v-else />
        </el-icon>
        <span class="sys-name">校园失物招领管理系统</span>
      </div>
      <div class="header-right">
        <span class="user-info">
          <el-icon><User /></el-icon>
          {{ userStore.realName || userStore.username }}
        </span>
        <el-button type="primary" link @click="showPasswordDialog = true">修改密码</el-button>
        <el-button type="danger" link @click="handleLogout">退出</el-button>
      </div>
    </el-header>

    <el-container>
      <!-- 侧边栏 -->
      <el-aside :width="collapsed ? '64px' : '220px'" class="aside">
        <el-menu
          :default-active="activeMenu"
          :collapse="collapsed"
          :collapse-transition="false"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>

          <el-menu-item index="/item/publish">
            <el-icon><Plus /></el-icon>
            <span>发布物品</span>
          </el-menu-item>

          <el-menu-item index="/item/my">
            <el-icon><Document /></el-icon>
            <span>我的发布</span>
          </el-menu-item>

          <el-menu-item index="/claim/my">
            <el-icon><Tickets /></el-icon>
            <span>我的认领</span>
          </el-menu-item>

          <!-- 管理员菜单 -->
          <template v-if="userStore.isAdmin()">
            <el-divider style="margin: 8px 0; border-color: #4a5a6a;" />
            <el-menu-item index="/admin/claim">
              <el-icon><Checked /></el-icon>
              <span>认领审核</span>
            </el-menu-item>
            <el-menu-item index="/admin/users">
              <el-icon><UserFilled /></el-icon>
              <span>用户管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/announcement">
              <el-icon><Bell /></el-icon>
              <span>公告管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/category">
              <el-icon><Menu /></el-icon>
              <span>类别管理</span>
            </el-menu-item>
          </template>
        </el-menu>
      </el-aside>

      <!-- 主体内容 -->
      <el-main class="main">
        <slot />
      </el-main>
    </el-container>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="400px">
      <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="80px">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" :loading="pwdLoading" @click="handleChangePassword">确认</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { put } from '@/utils/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const collapsed = ref(false)
const showPasswordDialog = ref(false)
const pwdLoading = ref(false)
const pwdFormRef = ref(null)

const pwdForm = ref({
  oldPassword: '',
  newPassword: ''
})

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ]
}

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/item/') && path !== '/item/my' && path !== '/item/publish') {
    return '/' // item detail pages highlight home
  }
  return path
})

async function handleLogout() {
  userStore.logout()
  router.push('/login')
  ElMessage.success('已退出登录')
}

async function handleChangePassword() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return

  pwdLoading.value = true
  try {
    await put('/user/password', {
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功')
    showPasswordDialog.value = false
    pwdForm.value = { oldPassword: '', newPassword: '' }
  } catch (e) {
    // error handled by interceptor
  } finally {
    pwdLoading.value = false
  }
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #1d2b3f;
  color: #fff;
  padding: 0 20px;
  height: 56px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
}

.sys-name {
  font-size: 17px;
  font-weight: 600;
  letter-spacing: 1px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
}

.aside {
  background: #304156;
  min-height: calc(100vh - 56px);
  overflow-x: hidden;
}

.el-menu {
  border-right: none;
}

.main {
  padding: 20px;
  background: #f2f3f5;
  min-height: calc(100vh - 56px);
}
</style>
