<template>
  <el-card>
    <template #header>
      <span>论坛管理</span>
    </template>

    <div class="toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索标题或内容"
        style="width: 220px"
        clearable
        @input="onSearch"
      />
      <el-select v-model="status" placeholder="状态" clearable style="width: 100px" @change="loadList">
        <el-option label="全部" value="" />
        <el-option label="正常" value="normal" />
        <el-option label="已删除" value="deleted" />
      </el-select>
    </div>

    <el-table :data="posts" style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="发布者" width="100" />
      <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
      <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
      <el-table-column prop="replyCount" label="回复数" width="80" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 'normal' ? 'success' : 'info'">
            {{ row.status === 'normal' ? '正常' : '已删除' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="发布时间" width="170" :formatter="(_r, _c, cell) => formatDateTime(cell)" />
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" text size="small" @click="viewPost(row)">查看</el-button>
          <el-button type="info" text size="small" @click="openManageReplies(row)">管理回复</el-button>
          <el-button
            v-if="row.status === 'normal'"
            type="danger"
            text
            size="small"
            @click="handleDelete(row)"
          >
            删除
          </el-button>
          <el-button
            v-if="row.status === 'deleted'"
            type="success"
            text
            size="small"
            @click="handleRestore(row)"
          >
            恢复
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 管理回复弹窗 -->
    <el-dialog
      v-model="manageDialogVisible"
      title="管理回复"
      width="700px"
      destroy-on-close
      @close="managePostId = null"
    >
      <div v-loading="manageLoading" class="manage-dialog-body">
        <template v-if="managePost">
          <div class="manage-post">
            <h4>{{ managePost.title }}</h4>
            <p class="post-meta">
              {{ managePost.username }} · {{ managePost.createTime ? formatDateTime(managePost.createTime) : '' }}
            </p>
            <p class="post-content">{{ managePost.content }}</p>
            <div class="manage-post-actions">
              <el-button
                v-if="managePost.status === 'normal'"
                type="danger"
                size="small"
                @click="handleDeleteInDialog"
              >
                删除帖子
              </el-button>
              <el-button
                v-if="managePost.status === 'deleted'"
                type="success"
                size="small"
                @click="handleRestoreInDialog"
              >
                恢复帖子
              </el-button>
            </div>
          </div>
          <el-divider />
          <div class="reply-list-header">
            <h5>
              回复列表（共 {{ replies.length }} 条
              <template v-if="replySearchKeyword">
                ，匹配 {{ filteredReplies.length }} 条
              </template>
              ）
            </h5>
            <el-input
              v-model="replySearchKeyword"
              placeholder="搜索评论内容或用户名"
              clearable
              style="width: 220px"
              class="reply-search-input"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
          <div v-if="replies.length === 0" class="empty-replies">暂无回复</div>
          <div v-else-if="filteredReplies.length === 0" class="empty-replies">
            {{ replySearchKeyword ? '未找到匹配的评论' : '暂无回复' }}
          </div>
          <div v-else class="reply-list">
            <div v-for="r in filteredReplies" :key="r.id" class="reply-item">
              <div class="reply-header">
                <span class="reply-user">{{ r.username || '未知用户' }}</span>
                <span class="reply-time">{{ r.createTime ? formatDateTime(r.createTime) : '' }}</span>
                <el-button type="danger" text size="small" @click="handleDeleteReply(r)">删除</el-button>
              </div>
              <div class="reply-content">{{ r.content }}</div>
            </div>
          </div>
        </template>
      </div>
    </el-dialog>

    <div class="pagination">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadList"
        @current-change="loadList"
      />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { formatDateTime } from '@/utils/format'
import {
  getAdminForumPosts,
  deleteAdminForumPost,
  restoreAdminForumPost,
  getAdminForumPostDetail,
  getAdminForumReplies,
  deleteAdminForumReply,
  type AdminForumPostItem,
  type AdminForumReplyItem
} from '@/api/admin/forum'

const loading = ref(false)
const posts = ref<AdminForumPostItem[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const status = ref('')

let searchTimer: ReturnType<typeof setTimeout> | null = null
function onSearch() {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    page.value = 1
    loadList()
  }, 300)
}

async function loadList() {
  loading.value = true
  try {
    const params: Record<string, string | number | undefined> = {
      page: page.value,
      size: pageSize.value
    }
    if (keyword.value.trim()) params.keyword = keyword.value.trim()
    if (status.value) params.status = status.value
    const res = await getAdminForumPosts(params)
    const data = (res as any).data
    posts.value = data?.list ?? []
    total.value = data?.total ?? 0
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function viewPost(row: AdminForumPostItem) {
  if (row.status === 'normal') {
    window.open(`/forum/${row.id}`, '_blank')
  } else {
    ElMessage.warning('已删除的帖子无法查看')
  }
}

async function handleDelete(row: AdminForumPostItem) {
  try {
    await ElMessageBox.confirm(
      `确定要删除帖子「${row.title}」吗？删除后用户端将不再显示。`,
      '删除帖子',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await deleteAdminForumPost(row.id)
    ElMessage.success('已删除')
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function handleRestore(row: AdminForumPostItem) {
  try {
    await ElMessageBox.confirm(
      `确定要恢复帖子「${row.title}」吗？`,
      '恢复帖子',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'info' }
    )
    await restoreAdminForumPost(row.id)
    ElMessage.success('已恢复')
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('恢复失败')
  }
}

// 管理回复弹窗
const manageDialogVisible = ref(false)
const manageLoading = ref(false)
const managePostId = ref<number | null>(null)
const managePost = ref<AdminForumPostItem | null>(null)
const replies = ref<AdminForumReplyItem[]>([])
const replySearchKeyword = ref('')

const filteredReplies = computed(() => {
  const kw = replySearchKeyword.value.trim().toLowerCase()
  if (!kw) return replies.value
  return replies.value.filter((r) => {
    const content = (r.content ?? '').toLowerCase()
    const username = (r.username ?? '').toLowerCase()
    return content.includes(kw) || username.includes(kw)
  })
})

async function openManageReplies(row: AdminForumPostItem) {
  managePostId.value = row.id
  manageDialogVisible.value = true
  manageLoading.value = true
  managePost.value = null
  replies.value = []
  replySearchKeyword.value = ''
  try {
    const [postRes, repliesRes] = await Promise.all([
      getAdminForumPostDetail(row.id),
      getAdminForumReplies(row.id)
    ])
    const postData = (postRes as any).data
    const repliesData = (repliesRes as any).data
    managePost.value = postData ?? null
    replies.value = Array.isArray(repliesData) ? repliesData : []
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    manageLoading.value = false
  }
}

async function handleDeleteInDialog() {
  if (!managePost.value) return
  try {
    await ElMessageBox.confirm(
      `确定要删除帖子「${managePost.value.title}」吗？`,
      '删除帖子',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await deleteAdminForumPost(managePost.value.id)
    ElMessage.success('已删除')
    manageDialogVisible.value = false
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function handleRestoreInDialog() {
  if (!managePost.value) return
  try {
    await ElMessageBox.confirm(
      `确定要恢复帖子「${managePost.value.title}」吗？`,
      '恢复帖子',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'info' }
    )
    await restoreAdminForumPost(managePost.value.id)
    ElMessage.success('已恢复')
    managePost.value = { ...managePost.value, status: 'normal' }
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('恢复失败')
  }
}

async function handleDeleteReply(r: AdminForumReplyItem) {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条回复吗？删除后不可恢复。',
      '删除回复',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await deleteAdminForumReply(r.id)
    ElMessage.success('已删除')
    replies.value = replies.value.filter((x) => x.id !== r.id)
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadList()
})
</script>

<style scoped lang="scss">
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

.manage-dialog-body {
  min-height: 120px;
}

.manage-post h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
}

.post-meta {
  color: #909399;
  font-size: 12px;
  margin: 0 0 8px 0;
}

.post-content {
  margin: 0 0 12px 0;
  white-space: pre-wrap;
  word-break: break-word;
}

.manage-post-actions {
  margin-top: 8px;
}

.reply-list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.reply-list-header h5 {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
}

.empty-replies {
  color: #909399;
  padding: 16px 0;
}

.reply-list {
  max-height: 320px;
  overflow-y: auto;
}

.reply-item {
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.reply-item:last-child {
  border-bottom: none;
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 6px;
}

.reply-user {
  font-weight: 500;
}

.reply-time {
  color: #909399;
  font-size: 12px;
  flex: 1;
}

.reply-content {
  font-size: 14px;
  color: #606266;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
