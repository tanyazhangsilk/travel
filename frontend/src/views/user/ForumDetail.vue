<template>
  <div class="forum-detail">
      <el-button text class="back-btn" @click="$router.push('/forum')">
        <el-icon><ArrowLeft /></el-icon>
        返回论坛
      </el-button>

      <div v-loading="loading" class="detail-wrap">
        <el-empty v-if="!loading && !post" description="帖子不存在" />
        <template v-else-if="post">
          <!-- 帖子主体 -->
          <div class="post-main">
            <div class="post-header">
              <el-avatar :src="post.userAvatar">{{ post.username?.charAt(0) }}</el-avatar>
              <div class="post-meta">
                <span class="username">{{ post.username }}</span>
                <span class="time">{{ formatDateTime(post.createTime) }}</span>
              </div>
            </div>
            <h1 class="post-title">{{ post.title }}</h1>
            <div class="post-content">{{ post.content }}</div>
            <div v-if="parseImages(post.images).length" class="post-images">
              <el-image
                v-for="(img, idx) in parseImages(post.images)"
                :key="idx"
                :src="getImageUrl(img)"
                fit="contain"
                class="post-img"
                :preview-src-list="parseImages(post.images).map(getImageUrl)"
              />
            </div>
          </div>

          <!-- 评论区 -->
          <div id="reply-section" class="replies-section">
            <h3 class="section-title">
              全部回复 ({{ replies.length }})
            </h3>

            <!-- 回复框（需登录） -->
            <div v-if="userStore.isLoggedIn" class="reply-form">
              <el-input
                v-model="replyContent"
                type="textarea"
                :rows="4"
                :placeholder="replyToUser ? `回复 @${replyToUser}：` : '写下你的回复...'"
              />
              <div class="reply-form-images">
                <div v-for="(url, idx) in replyImages" :key="idx" class="img-wrap">
                  <el-image :src="getImageUrl(url)" fit="cover" class="thumb" />
                  <el-button type="danger" size="small" circle class="img-remove" @click="removeReplyImage(idx)" />
                </div>
                <el-upload :show-file-list="false" :http-request="handleUploadReplyImage" accept="image/*" class="upload-btn">
                  <el-icon><Picture /></el-icon>
                  添加图片
                </el-upload>
              </div>
              <div class="reply-form-actions">
                <el-button v-if="replyToUser" text size="small" @click="cancelReplyTo">取消回复</el-button>
                <el-button type="primary" :loading="replyLoading" @click="submitReply">发表回复</el-button>
              </div>
            </div>
            <div v-else class="reply-login-tip">
              <el-button type="primary" @click="$router.push({ path: '/login', query: { redirect: route.fullPath } })">
                登录后参与回复
              </el-button>
            </div>

            <!-- 回复列表（嵌套，参考景点评论） -->
            <div class="replies-list">
              <div
                v-for="reply in topLevelReplies"
                :key="reply.id"
                class="reply-item"
              >
                <el-avatar :src="reply.userAvatar" :size="40">{{ reply.username?.charAt(0) }}</el-avatar>
                <div class="reply-body">
                  <div class="reply-header">
                    <span class="username">{{ reply.username }}</span>
                    <span class="time">{{ formatDateTime(reply.createTime) }}</span>
                  </div>
                  <p class="reply-text">{{ reply.content }}</p>
                  <div v-if="parseImages(reply.images).length" class="reply-images">
                    <el-image
                      v-for="(img, idx) in parseImages(reply.images)"
                      :key="idx"
                      :src="getImageUrl(img)"
                      fit="contain"
                      class="reply-img"
                      :preview-src-list="parseImages(reply.images).map(getImageUrl)"
                    />
                  </div>
                  <div class="reply-actions">
                    <el-button text size="small" @click="setReplyTo(reply)">回复</el-button>
                    <el-button
                      v-if="userStore.isLoggedIn && userStore.user && userStore.user.id !== reply.userId"
                      text
                      size="small"
                      @click="handleReport(reply.id, 'forum')"
                    >
                      举报
                    </el-button>
                    <el-button
                      v-if="userStore.user && userStore.user.id === reply.userId"
                      text
                      size="small"
                      type="danger"
                      @click="handleDeleteReply(reply.id)"
                    >
                      删除
                    </el-button>
                  </div>
                  <!-- 子回复 -->
                  <div
                    v-for="child in repliesByParentId[reply.id] || []"
                    :key="child.id"
                    class="reply-item reply-child"
                  >
                    <el-avatar :src="child.userAvatar" :size="36">{{ child.username?.charAt(0) }}</el-avatar>
                    <div class="reply-body">
                      <div class="reply-header">
                        <span class="username">{{ child.username }}</span>
                        <span class="time">{{ formatDateTime(child.createTime) }}</span>
                      </div>
                      <p class="reply-text">{{ child.content }}</p>
                      <div v-if="parseImages(child.images).length" class="reply-images">
                        <el-image
                          v-for="(img, idx) in parseImages(child.images)"
                          :key="idx"
                          :src="getImageUrl(img)"
                          fit="contain"
                          class="reply-img"
                          :preview-src-list="parseImages(child.images).map(getImageUrl)"
                        />
                      </div>
                      <div class="reply-actions">
                        <el-button text size="small" @click="setReplyTo(child)">回复</el-button>
                        <el-button
                          v-if="userStore.isLoggedIn && userStore.user && userStore.user.id !== child.userId"
                          text
                          size="small"
                          @click="handleReport(child.id, 'forum')"
                        >
                          举报
                        </el-button>
                        <el-button
                          v-if="userStore.user && userStore.user.id === child.userId"
                          text
                          size="small"
                          type="danger"
                          @click="handleDeleteReply(child.id)"
                        >
                          删除
                        </el-button>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <el-empty v-if="replies.length === 0 && !repliesLoading" description="暂无回复，快来抢沙发～" />
            </div>
          </div>
        </template>
      </div>

    <!-- 举报对话框 -->
    <el-dialog v-model="showReportDialog" title="举报回复" width="440px" @close="resetReportForm">
      <el-form>
        <el-form-item label="选择举报原因">
          <el-checkbox-group v-model="reportSelectedReasons" class="report-reasons">
            <el-checkbox v-for="item in reportReasonOptions" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="补充说明（选填）">
          <el-input v-model="reportReason" type="textarea" :rows="2" placeholder="可补充详细说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReportDialog = false">取消</el-button>
        <el-button type="warning" :loading="reportSubmitting" @click="submitReportAction">提交举报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Picture } from '@element-plus/icons-vue'
import { formatDateTime } from '@/utils/format'
import { useUserStore } from '@/store/user'
import {
  getForumPostDetail,
  getForumReplies,
  addForumReply,
  deleteForumReply,
  uploadForumImage,
  type ForumPostItem,
  type ForumReplyItem
} from '@/api/forum'
import { submitReport } from '@/api/report'

const route = useRoute()
const userStore = useUserStore()

const postId = computed(() => Number(route.params.id))
const loading = ref(false)
const post = ref<ForumPostItem | null>(null)
const replies = ref<ForumReplyItem[]>([])
const repliesLoading = ref(false)
const replyContent = ref('')
const replyImages = ref<string[]>([])
const replyLoading = ref(false)
const replyToId = ref<number | null>(null)
const replyToUser = ref<string | null>(null)
const showReportDialog = ref(false)
const reportSourceId = ref<number | null>(null)
const reportSourceType = ref<'attraction' | 'forum'>('forum')
const reportReason = ref('')
const reportSelectedReasons = ref<string[]>([])
const reportSubmitting = ref(false)

const reportReasonOptions = [
  { label: '垃圾广告', value: '垃圾广告' },
  { label: '违法违规', value: '违法违规' },
  { label: '人身攻击', value: '人身攻击' },
  { label: '虚假信息', value: '虚假信息' },
  { label: '不当内容', value: '不当内容' },
  { label: '其他', value: '其他' }
]

function getImageUrl(path: string) {
  if (!path) return ''
  return path.startsWith('http') ? path : path
}

function parseImages(images?: string): string[] {
  if (!images) return []
  try {
    const arr = JSON.parse(images)
    return Array.isArray(arr) ? arr : []
  } catch {
    return []
  }
}

const topLevelReplies = computed(() =>
  replies.value.filter((r) => !r.parentId)
)

const repliesByParentId = computed<Record<number, ForumReplyItem[]>>(() => {
  const map: Record<number, ForumReplyItem[]> = {}
  replies.value.forEach((r) => {
    if (r.parentId) {
      const pid = r.parentId
      if (!map[pid]) map[pid] = []
      map[pid].push(r)
    }
  })
  Object.keys(map).forEach((key) => {
    map[Number(key)].sort((a, b) => {
      const ta = a.createTime ? new Date(a.createTime).getTime() : 0
      const tb = b.createTime ? new Date(b.createTime).getTime() : 0
      return ta - tb
    })
  })
  return map
})

async function loadPost() {
  loading.value = true
  try {
    const res = await getForumPostDetail(postId.value)
    post.value = (res as any).data ?? null
  } catch {
    post.value = null
  } finally {
    loading.value = false
  }
}

async function loadReplies() {
  repliesLoading.value = true
  try {
    const res = await getForumReplies(postId.value)
    replies.value = (res as any).data ?? []
  } catch {
    replies.value = []
  } finally {
    repliesLoading.value = false
  }
}

function setReplyTo(reply: ForumReplyItem) {
  replyToId.value = reply.id
  replyToUser.value = reply.username || null
  replyContent.value = `@${reply.username} `
}

function cancelReplyTo() {
  replyToId.value = null
  replyToUser.value = null
  replyContent.value = ''
}

function removeReplyImage(index: number) {
  replyImages.value.splice(index, 1)
}

async function handleUploadReplyImage({ file }: { file: File }) {
  try {
    const res = await uploadForumImage(file)
    const url = (res as any).data
    if (url) replyImages.value.push(url)
  } catch (e: any) {
    ElMessage.error(e.message || '上传失败')
  }
}

async function submitReply() {
  const content = replyContent.value?.trim()
  if (!content) {
    ElMessage.warning('请输入回复内容')
    return
  }
  // 与景点评论一致：回复统一挂在顶层楼下，保持两级结构
  const target = replyToId.value ? replies.value.find((r) => r.id === replyToId.value) : null
  const parentId = target ? (target.parentId ?? target.id) : undefined

  replyLoading.value = true
  try {
    await addForumReply(postId.value, {
      content,
      images: replyImages.value.length ? JSON.stringify(replyImages.value) : undefined,
      parentId
    })
    ElMessage.success('回复成功')
    replyContent.value = ''
    replyImages.value = []
    cancelReplyTo()
    loadReplies()
    if (post.value) post.value.replyCount = (post.value.replyCount ?? 0) + 1
  } catch (e: any) {
    ElMessage.error(e.message || '回复失败')
  } finally {
    replyLoading.value = false
  }
}

function resetReportForm() {
  reportReason.value = ''
  reportSelectedReasons.value = []
}

function handleReport(sourceId: number, sourceType: 'attraction' | 'forum') {
  reportSourceId.value = sourceId
  reportSourceType.value = sourceType
  resetReportForm()
  showReportDialog.value = true
}

async function submitReportAction() {
  if (!reportSourceId.value) return
  const selected = reportSelectedReasons.value.join('、')
  const extra = reportReason.value.trim()
  const reason = selected ? (extra ? `${selected}；${extra}` : selected) : extra || undefined
  reportSubmitting.value = true
  try {
    await submitReport({
      sourceType: reportSourceType.value,
      sourceId: reportSourceId.value,
      reason
    })
    ElMessage.success('举报已提交')
    showReportDialog.value = false
    reportSourceId.value = null
    resetReportForm()
  } catch (e: any) {
    ElMessage.error(e.message || '举报失败')
  } finally {
    reportSubmitting.value = false
  }
}

async function handleDeleteReply(id: number) {
  try {
    await ElMessageBox.confirm('确定要删除这条回复吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteForumReply(id)
    ElMessage.success('已删除')
    loadReplies()
    if (post.value) post.value.replyCount = Math.max(0, (post.value.replyCount ?? 1) - 1)
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

watch(postId, () => {
  loadPost()
  loadReplies()
}, { immediate: false })

onMounted(async () => {
  await loadPost()
  await loadReplies()
  // 若 URL 带 #reply-section，滚动到回复区
  if (window.location.hash === '#reply-section') {
    await nextTick()
    document.getElementById('reply-section')?.scrollIntoView({ behavior: 'smooth' })
  }
})
</script>

<style scoped lang="scss">
.report-reasons {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 24px;

  :deep(.el-checkbox) {
    margin-right: 0;
  }
}

.forum-detail {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.back-btn {
  margin-bottom: 20px;
}

.detail-wrap {
  min-height: 300px;
}

.post-main {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

  .post-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 20px;

    .post-meta {
      .username {
        font-weight: bold;
        color: #303133;
        display: block;
      }
      .time {
        font-size: 12px;
        color: #909399;
      }
    }
  }

  .post-title {
    font-size: 24px;
    color: #303133;
    margin-bottom: 16px;
  }

  .post-content {
    color: #606266;
    line-height: 1.8;
    white-space: pre-wrap;
    margin-bottom: 16px;
  }

  .post-images {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;

    .post-img {
      width: 200px;
      height: 200px;
      border-radius: 8px;
    }
  }
}

.replies-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.section-title {
  font-size: 18px;
  margin-bottom: 20px;
  color: #303133;
}

.reply-form {
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #ebeef5;

  .reply-form-images {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    margin-top: 10px;
    align-items: center;

    .img-wrap {
      position: relative;
      width: 80px;
      height: 80px;
      .thumb {
        width: 100%;
        height: 100%;
        border-radius: 8px;
      }
      .img-remove {
        position: absolute;
        top: -6px;
        right: -6px;
      }
    }
    .upload-btn {
      width: 80px;
      height: 80px;
      border: 1px dashed #dcdfe6;
      border-radius: 8px;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      color: #909399;
      &:hover {
        border-color: var(--el-color-primary);
        color: var(--el-color-primary);
      }
    }
  }

  .reply-form-actions {
    margin-top: 12px;
    display: flex;
    justify-content: flex-end;
    gap: 12px;
  }
}

.reply-login-tip {
  margin-bottom: 24px;
}

.replies-list {
  .reply-item {
    display: flex;
    gap: 12px;
    margin-bottom: 20px;

    &.reply-child {
      margin-left: 52px;
      margin-top: 12px;
    }

    .reply-body {
      flex: 1;

      .reply-header {
        margin-bottom: 6px;
        .username {
          font-weight: bold;
          color: #303133;
          margin-right: 10px;
        }
        .time {
          font-size: 12px;
          color: #909399;
        }
      }

      .reply-text {
        color: #606266;
        line-height: 1.6;
        margin-bottom: 8px;
      }

      .reply-images {
        display: flex;
        gap: 8px;
        flex-wrap: wrap;
        margin-bottom: 8px;

        .reply-img {
          width: 100px;
          height: 100px;
          border-radius: 6px;
        }
      }

      .reply-actions {
        .el-button {
          padding: 0 8px;
        }
      }
    }
  }
}
</style>
