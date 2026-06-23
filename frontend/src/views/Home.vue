<template>
  <div class="home-page">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="总物品" :value="stats.totalItems" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="已认领" :value="stats.claimedCount" />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="待认领" :value="stats.pendingCount" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 公告时间线 -->
    <el-card v-if="announcements.length > 0" class="announce-card">
      <template #header>
        <div class="card-header">
          <span>📢 公告</span>
        </div>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="a in announcements"
          :key="a.id"
          :timestamp="formatTime(a.createTime)"
          placement="top"
        >
          <el-link type="primary" @click="showAnnounceDetail(a)">{{ a.title }}</el-link>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="announceDialog.visible" :title="announceDialog.title" width="520px">
      <div style="white-space:pre-wrap;color:#606266;line-height:1.8">{{ announceDialog.content }}</div>
    </el-dialog>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="物品名称" clearable />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.category" placeholder="全部" clearable style="width:140px">
            <el-option v-for="c in categoryStore.categories" :key="c.id" :label="c.categoryName" :value="c.categoryName" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="searchForm.type">
            <el-radio-button :value="undefined">全部</el-radio-button>
            <el-radio-button :value="0">失物</el-radio-button>
            <el-radio-button :value="1">拾物</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="searchForm.status">
            <el-radio-button :value="0">待认领</el-radio-button>
            <el-radio-button :value="1">已认领</el-radio-button>
            <el-radio-button :value="2">已过期</el-radio-button>
            <el-radio-button :value="undefined">全部</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 物品卡片网格 -->
    <div v-loading="loading" class="item-grid">
      <el-empty v-if="!loading && items.length === 0" description="暂无物品信息" />
      <el-row v-else :gutter="16">
        <el-col v-for="item in items" :key="item.id" :xs="24" :sm="12" :md="8" :lg="6" style="margin-bottom:16px">
          <el-card shadow="hover" class="item-card" @click="goDetail(item.id)">
            <div class="card-img-box">
              <img v-if="item.imageUrl" :src="item.imageUrl" class="card-img" />
              <el-icon v-else class="card-img-empty"><Picture /></el-icon>
            </div>
            <div class="card-body">
              <h4 class="card-title">{{ item.title }}</h4>
              <div class="card-meta">
                <el-tag :type="item.type === 0 ? 'danger' : 'success'" size="small">
                  {{ item.type === 0 ? '失物' : '拾物' }}
                </el-tag>
                <el-tag size="small">{{ item.category }}</el-tag>
              </div>
              <div class="card-info">
                <span v-if="item.lostPlace">{{ item.lostPlace }}</span>
                <span class="card-time">{{ formatTime(item.createTime) }}</span>
              </div>
              <div class="card-footer">
                <el-tag :type="statusType(item.status)" size="small">{{ statusText(item.status) }}</el-tag>
                <span class="publisher">发布者: {{ item.publisherName }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <Pagination :current-page="page" :page-size="size" :total="total" @change="onPageChange" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getItemList, getHomeStats } from '@/api/item'
import { getAnnouncements } from '@/api/announcement'
import { useCategoryStore } from '@/stores/category'
import Pagination from '@/components/Pagination.vue'
import dayjs from 'dayjs'

const router = useRouter()
const categoryStore = useCategoryStore()

const loading = ref(false)
const items = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)

const stats = reactive({ totalItems: 0, claimedCount: 0, pendingCount: 0 })
const announcements = ref([])

const searchForm = reactive({
  keyword: '',
  category: '',
  type: undefined,
  status: 0
})

async function fetchStats() {
  try {
    const res = await getHomeStats()
    if (res.data) {
      stats.totalItems = res.data.totalItems || 0
      stats.claimedCount = res.data.claimedCount || 0
      stats.pendingCount = res.data.pendingCount || 0
    }
  } catch (e) { /* ignore */ }
}

async function fetchAnnouncements() {
  try {
    const res = await getAnnouncements({ status: 1, page: 1, size: 5 })
    announcements.value = res.data.records || []
  } catch (e) { /* ignore */ }
}

async function fetchItems() {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size: size.value,
      status: searchForm.status,
      category: searchForm.category || undefined,
      keyword: searchForm.keyword || undefined,
      type: searchForm.type
    }
    const res = await getItemList(params)
    items.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  fetchItems()
}

function handleReset() {
  searchForm.keyword = ''
  searchForm.category = ''
  searchForm.type = undefined
  searchForm.status = 0
  page.value = 1
  fetchItems()
}

function onPageChange({ page: p, size: s }) {
  page.value = p
  size.value = s
  fetchItems()
}

const announceDialog = reactive({ visible: false, title: '', content: '' })

function showAnnounceDetail(a) {
  announceDialog.visible = true
  announceDialog.title = a.title
  announceDialog.content = a.content || '暂无内容'
}

function goDetail(id) {
  router.push(`/item/${id}`)
}

function goAnnounce(id) {
  router.push(`/announcement/${id}`)
}

function formatTime(t) {
  return t ? dayjs(t).format('YYYY-MM-DD') : ''
}

function statusType(status) {
  return status === 0 ? 'primary' : status === 1 ? 'success' : 'info'
}

function statusText(status) {
  return status === 0 ? '待认领' : status === 1 ? '已认领' : '已过期'
}

onMounted(async () => {
  await categoryStore.fetchCategories()
  await Promise.all([fetchStats(), fetchItems(), fetchAnnouncements()])
})
</script>

<style scoped>
.stats-row { margin-bottom: 16px; }
.stat-card { text-align: center; }

.search-card { margin-bottom: 16px; }

.announce-card { margin-bottom: 16px; }

.item-grid { min-height: 200px; }

.item-card { cursor: pointer; }
.item-card:hover { box-shadow: 0 4px 16px rgba(0,0,0,0.1); }

.card-img-box {
  width: 100%;
  height: 160px;
  background: #f5f7fa;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  margin-bottom: 12px;
}
.card-img { width: 100%; height: 100%; object-fit: cover; }
.card-img-empty { font-size: 48px; color: #c0c4cc; }

.card-body h4 { margin: 0 0 8px; font-size: 15px; }
.card-meta { display: flex; gap: 6px; margin-bottom: 8px; }
.card-info { font-size: 12px; color: #909399; margin-bottom: 8px; display: flex; justify-content: space-between; }
.card-footer { display: flex; justify-content: space-between; align-items: center; }
.publisher { font-size: 12px; color: #909399; }
</style>
