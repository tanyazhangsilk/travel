<template>
  <div class="announcements-container">
    <div class="page-header">
      <h1>网站公告</h1>
      <p>及时了解网站动态与重要通知</p>
    </div>

    <div v-loading="loading" class="announcements-list">
      <div
        v-for="item in announcements"
        :key="item.id"
        class="announcement-card"
        @click="viewDetail(item)"
      >
        <div class="card-header">
          <h3>{{ item.title }}</h3>
          <span class="time">{{ formatDate(item.createTime) }}</span>
        </div>
        <p v-if="item.content" class="card-preview">{{ truncate(item.content, 120) }}</p>
        <el-button text type="primary" size="small">查看详情</el-button>
      </div>
    </div>

    <el-empty v-if="!loading && announcements.length === 0" description="暂无公告" />

    <!-- 公告详情弹窗 -->
    <el-dialog v-model="showDetailDialog" :title="currentAnnouncement?.title" width="600px">
      <div v-if="currentAnnouncement" class="detail-content">
        <p class="detail-time">{{ formatDate(currentAnnouncement.createTime) }}</p>
        <div class="detail-body" v-html="formatContent(currentAnnouncement.content)"></div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAnnouncementList, type AnnouncementItem } from '@/api/announcement'

const loading = ref(false)
const announcements = ref<AnnouncementItem[]>([])
const showDetailDialog = ref(false)
const currentAnnouncement = ref<AnnouncementItem | null>(null)

function formatDate(s: string | undefined) {
  if (!s) return '-'
  const d = new Date(s)
  return d.toLocaleString('zh-CN')
}

function truncate(str: string, len: number) {
  if (!str) return ''
  return str.length > len ? str.slice(0, len) + '...' : str
}

function formatContent(content: string | undefined) {
  if (!content) return ''
  return content.replace(/\n/g, '<br>')
}

function viewDetail(item: AnnouncementItem) {
  currentAnnouncement.value = item
  showDetailDialog.value = true
}

async function loadList() {
  loading.value = true
  try {
    const res = await getAnnouncementList()
    const data = (res as any).data
    announcements.value = Array.isArray(data) ? data : []
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => loadList())
</script>

<style scoped lang="scss">
.announcements-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 40px;

  h1 {
    font-size: 32px;
    color: #303133;
    margin-bottom: 10px;
  }

  p {
    font-size: 16px;
    color: #909399;
  }
}

.announcements-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.announcement-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 8px;

    h3 {
      font-size: 18px;
      color: #303133;
      margin: 0;
    }

    .time {
      font-size: 13px;
      color: #909399;
    }
  }

  .card-preview {
    color: #606266;
    font-size: 14px;
    margin: 0 0 12px 0;
    line-height: 1.6;
  }
}

.detail-content {
  .detail-time {
    color: #909399;
    font-size: 14px;
    margin-bottom: 16px;
  }

  .detail-body {
    line-height: 1.8;
    color: #303133;
  }
}
</style>
