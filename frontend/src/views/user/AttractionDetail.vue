<template>
  <div class="detail-container">
      <el-button class="back-btn" @click="$router.push('/attractions')">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <el-empty v-if="!loading && !attraction" description="景点不存在" />
      <div v-else-if="attraction" class="detail-content">
        <!-- 景点图片和基本信息 -->
        <div class="detail-header">
          <div class="image-gallery">
            <el-image
              :src="getImageUrl(attractionImages[currentImageIndex] || attraction.image)"
              fit="cover"
              class="main-image"
              :preview-src-list="previewImageList"
            />
            <div v-if="attractionImages.length > 1" class="thumbnail-strip">
              <div
                v-for="(img, idx) in attractionImages"
                :key="idx"
                class="thumbnail-item"
                :class="{ active: currentImageIndex === idx }"
                @click="currentImageIndex = idx"
              >
                <img :src="getImageUrl(img)" :alt="attraction.name" />
              </div>
            </div>
          </div>
          <div class="basic-info">
            <h1>{{ attraction.name }}</h1>
            <p class="location">
              <el-icon><Location /></el-icon>
              {{ attraction.location }}
            </p>
            <div class="stats">
              <span>已售 {{ attraction.sales || 0 }}</span>
              <el-rate v-model="attraction.rating" disabled show-score text-color="#ff9900" />
            </div>
            <div class="actions">
              <el-button type="primary" size="large" @click="handleFavorite">
                <el-icon><Star /></el-icon>
                {{ isFavorited ? '已收藏' : '收藏' }}
              </el-button>
            </div>
          </div>
        </div>

        <!-- 景点详情 -->
        <el-tabs v-model="activeTab" class="detail-tabs">
          <el-tab-pane label="景点介绍" name="intro">
            <div class="intro-content" v-html="attraction.description"></div>
          </el-tab-pane>
          <el-tab-pane label="用户评论" name="comments">
            <div class="comments-section">
            <div class="comment-form">
              <div class="comment-input-wrapper">
                <el-input
                  v-model="commentText"
                  type="textarea"
                  :rows="4"
                  placeholder="写下您的评论..."
                />
                <el-upload
                  class="comment-upload-trigger"
                  action="/api/comments/upload"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :on-success="handleUploadSuccess"
                >
                  <el-icon class="comment-upload-icon"><Picture /></el-icon>
                </el-upload>
              </div>
              <div v-if="commentImages.length" class="comment-images-preview">
                <el-image
                  v-for="(img, idx) in commentImages"
                  :key="idx"
                  :src="img"
                  fit="contain"
                  :preview-src-list="commentImages"
                  class="comment-image-item"
                />
              </div>
              <el-button type="primary" style="margin-top: 10px" @click="handleSubmitComment">
                发表评论
              </el-button>
            </div>
      <div class="comments-list">
        <div
          v-for="comment in topLevelComments"
          :key="comment.id"
          class="comment-item"
        >
                  <el-avatar :src="comment.userAvatar">{{ comment.username?.charAt(0) }}</el-avatar>
                  <div class="comment-content">
                    <div class="comment-header">
                      <span class="username">{{ comment.username }}</span>
              <span class="time">{{ formatDateTime(comment.createTime) }}</span>
                    </div>
                    <p class="comment-text">{{ comment.content }}</p>
            <div v-if="comment.images" class="comment-images">
              <el-image
                v-for="(img, idx) in parseImages(comment.images)"
                :key="idx"
                :src="img"
                fit="contain"
                :preview-src-list="parseImages(comment.images)"
                class="comment-image-item"
              />
            </div>
            <div class="comment-actions">
              <el-button text size="small" @click="handleReply(comment)">回复</el-button>
              <el-button
                v-if="userStore.isLoggedIn && userStore.user && userStore.user.id !== comment.userId"
                text
                size="small"
                @click="handleReport(comment.id, 'attraction')"
              >
                举报
              </el-button>
              <el-button
                v-if="userStore.user && userStore.user.id === comment.userId"
                text
                size="small"
                type="danger"
                @click="handleDeleteComment(comment.id)"
              >
                删除
              </el-button>
            </div>

            <!-- 子回复 -->
            <div
              v-for="reply in repliesByParentId[comment.id] || []"
              :key="reply.id"
              class="comment-item reply-item"
            >
              <el-avatar :src="reply.userAvatar">{{ reply.username?.charAt(0) }}</el-avatar>
              <div class="comment-content">
                <div class="comment-header">
                  <span class="username">{{ reply.username }}</span>
                  <span class="time">{{ formatDateTime(reply.createTime) }}</span>
                </div>
                <p class="comment-text">{{ reply.content }}</p>
                <div v-if="reply.images" class="comment-images">
                  <el-image
                    v-for="(img, idx) in parseImages(reply.images)"
                    :key="idx"
                    :src="img"
                    fit="contain"
                    :preview-src-list="parseImages(reply.images)"
                    class="comment-image-item"
                  />
                </div>
                <div class="comment-actions">
                  <el-button text size="small" @click="handleReply(reply)">回复</el-button>
                  <el-button
                    v-if="userStore.isLoggedIn && userStore.user && userStore.user.id !== reply.userId"
                    text
                    size="small"
                    @click="handleReport(reply.id, 'attraction')"
                  >
                    举报
                  </el-button>
                  <el-button
                    v-if="userStore.user && userStore.user.id === reply.userId"
                    text
                    size="small"
                    type="danger"
                    @click="handleDeleteComment(reply.id)"
                  >
                    删除
                  </el-button>
                </div>
              </div>
            </div>
                  </div>
                </div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="门票列表" name="tickets">
            <div class="tickets-section">
              <div v-loading="ticketsLoading" class="tickets-list">
                <div
                  v-for="ticket in tickets"
                  :key="ticket.id"
                  class="ticket-card"
                >
                  <div class="ticket-info">
                    <h4>{{ ticket.name }}</h4>
                    <p v-if="ticket.description" class="ticket-desc">{{ ticket.description }}</p>
                    <div class="ticket-price">
                      <span class="price">{{ formatPrice(ticket.price) }}</span>
                      <span class="original-price" v-if="ticket.originalPrice && ticket.originalPrice > ticket.price">¥{{ ticket.originalPrice }}</span>
                    </div>
                  </div>
                  <el-button type="primary" @click="openBookingDialog(ticket)">
                    预订
                  </el-button>
                </div>
                <el-empty v-if="!ticketsLoading && tickets.length === 0" description="暂无门票信息" />
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="景区评分" name="rating">
            <div class="rating-section">
              <div class="rating-overview">
                <div class="score-main">
                  <span class="score-num">{{ (ratingInfo?.avgScore ?? attraction?.rating ?? 4.5).toFixed(1) }}</span>
                  <span class="score-label">综合评分</span>
                  <span class="rating-count" v-if="ratingInfo?.count">（{{ ratingInfo.count }}人评分）</span>
                </div>
                <div class="score-stars">
                  <el-rate :model-value="ratingInfo?.avgScore ?? attraction?.rating ?? 4.5" disabled show-score text-color="#ff9900" :precision="0.1" />
                  <p class="rating-desc">基于用户评价综合计算</p>
                </div>
              </div>
              <div class="my-rating-area">
                <h4>我的评分</h4>
                <template v-if="userStore.token">
                  <el-rate v-model="myRatingScore" :precision="0.5" show-score text-color="#ff9900" />
                  <el-button type="primary" size="small" :loading="ratingSubmitting" @click="handleSubmitRating" style="margin-left: 16px">
                    提交评分
                  </el-button>
                </template>
                <p v-else class="login-hint">登录后可参与评分</p>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 举报对话框 -->
    <el-dialog v-model="showReportDialog" title="举报评论" width="440px" @close="resetReportForm">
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

    <!-- 预订对话框 -->
    <el-dialog v-model="showBookingDialog" title="预订门票" width="500px">
      <div v-if="selectedTicket" class="booking-ticket-info">
        <p><strong>门票类型：</strong>{{ selectedTicket.name }}</p>
        <p><strong>单价：</strong>{{ formatPrice(selectedTicket.price) }}</p>
      </div>
      <el-form :model="bookingForm" label-width="100px">
        <el-form-item label="门票数量">
          <el-input-number v-model="bookingForm.quantity" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="总价">
          <span class="total-price">{{ selectedTicket ? formatPrice((selectedTicket.price || 0) * bookingForm.quantity) : '-' }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBookingDialog = false">取消</el-button>
        <el-button type="primary" @click="handleBooking">确认预订</el-button>
      </template>
    </el-dialog>
</template>

<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Location, Star, Picture, ArrowLeft } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCommentsByAttraction, addComment, deleteComment, type CommentItem } from '@/api/comment'
import { submitReport } from '@/api/report'
import { addFavorite, removeFavorite, getMyFavorites } from '@/api/favorite'
import { getAttractionDetail, getAttractionTickets, getAttractionRating, submitAttractionRating, type TicketItem, type RatingInfo } from '@/api/attraction'
import { createOrder } from '@/api/order'
import { getAttractionById } from '@/data/attractions'
import { useUserStore } from '@/store/user'
import { formatDateTime } from '@/utils/format'

const route = useRoute()
const attractionId = computed(() => route.params.id as string)
const userStore = useUserStore()

const attraction = ref<any>(null)
const loading = ref(true)
const currentImageIndex = ref(0)
const isFavorited = ref(false)
const activeTab = ref('intro')
const commentText = ref('')
const comments = ref<CommentItem[]>([])
const commentImages = ref<string[]>([])
const replyToCommentId = ref<number | null>(null)
const loadingComments = ref(false)
const submittingComment = ref(false)
const showBookingDialog = ref(false)
const showReportDialog = ref(false)
const reportSourceId = ref<number | null>(null)
const reportSourceType = ref<'attraction' | 'forum'>('attraction')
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
const selectedTicket = ref<TicketItem | null>(null)
const tickets = ref<TicketItem[]>([])
const ticketsLoading = ref(false)
const ratingInfo = ref<RatingInfo | null>(null)
const myRatingScore = ref(0)
const ratingSubmitting = ref(false)
const bookingForm = ref({
  quantity: 1
})

function formatPrice(p: number) {
  return p == null || p === 0 ? '免费' : `¥${p}`
}

const loadTickets = async () => {
  const id = attractionId.value
  if (!id) return
  ticketsLoading.value = true
  try {
    const res = await getAttractionTickets(id)
    tickets.value = (res as any).data || []
  } catch {
    tickets.value = []
  } finally {
    ticketsLoading.value = false
  }
}

const loadRating = async () => {
  const id = attractionId.value
  if (!id) return
  try {
    const res = await getAttractionRating(id)
    const data = (res as any).data || null
    ratingInfo.value = data
    if (data?.myScore != null) {
      myRatingScore.value = data.myScore
    } else {
      myRatingScore.value = 0
    }
    if (attraction.value && data?.avgScore != null) {
      attraction.value = { ...attraction.value, rating: data.avgScore }
    }
  } catch {
    ratingInfo.value = null
    myRatingScore.value = 0
  }
}

const handleSubmitRating = async () => {
  if (myRatingScore.value <= 0) {
    ElMessage.warning('请选择评分星级')
    return
  }
  const id = attractionId.value
  if (!id) return
  ratingSubmitting.value = true
  try {
    const res = await submitAttractionRating(id, myRatingScore.value)
    ratingInfo.value = (res as any).data || null
    attraction.value = attraction.value ? { ...attraction.value, rating: ratingInfo.value?.avgScore ?? attraction.value.rating } : null
    ElMessage.success('评分成功')
  } catch (e: any) {
    ElMessage.error(e.message || '评分失败')
  } finally {
    ratingSubmitting.value = false
  }
}

const openBookingDialog = (ticket: TicketItem) => {
  selectedTicket.value = ticket
  bookingForm.value.quantity = 1
  showBookingDialog.value = true
}

const handleFavorite = async () => {
  if (!attraction.value) return
  try {
    if (!isFavorited.value) {
      await addFavorite(attraction.value.id)
      isFavorited.value = true
      ElMessage.success('收藏成功')
    } else {
      await removeFavorite(attraction.value.id)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  }
}

const loadComments = async () => {
  try {
    loadingComments.value = true
    const res = await getCommentsByAttraction(attractionId.value)
    comments.value = res.data || []
  } catch (error: any) {
    ElMessage.error(error.message || '加载评论失败')
  } finally {
    loadingComments.value = false
  }
}

const handleSubmitComment = async () => {
  if (!commentText.value.trim() && commentImages.value.length === 0) {
    ElMessage.warning('请输入评论内容或上传图片')
    return
  }
  try {
    submittingComment.value = true
    await addComment(
      attractionId.value,
      commentText.value.trim(),
      replyToCommentId.value || undefined,
      commentImages.value
    )
    commentText.value = ''
    replyToCommentId.value = null
    commentImages.value = []
    await loadComments()
    ElMessage.success('评论成功')
  } catch (error: any) {
    ElMessage.error(error.message || '评论失败')
  } finally {
    submittingComment.value = false
  }
}

const handleReply = (comment: CommentItem) => {
  // 始终把回复挂在顶级评论下，避免多级回复丢失显示
  const topLevelId = (comment.parentId as number | undefined) || comment.id
  replyToCommentId.value = topLevelId
  commentText.value = `@${comment.username} `
  activeTab.value = 'comments'
}

const handleBooking = async () => {
  if (!attraction.value || !selectedTicket.value) return
  try {
    await createOrder(attraction.value.id, bookingForm.value.quantity, selectedTicket.value.id)
    showBookingDialog.value = false
    selectedTicket.value = null
    bookingForm.value.quantity = 1
    ElMessage.success('订单创建成功，请到「我的订单」完成支付')
  } catch (error: any) {
    ElMessage.error(error.message || '下单失败')
  }
}

function parseAttractionImages(data: any): string[] {
  if (!data) return []
  const raw = data.images
  if (Array.isArray(raw)) return raw.filter(Boolean)
  if (typeof raw === 'string' && raw.trim()) {
    try {
      const arr = JSON.parse(raw)
      return Array.isArray(arr) ? arr.filter(Boolean) : []
    } catch {
      return []
    }
  }
  if (data.image) return [data.image]
  return []
}

function mapToAttraction(data: any) {
  if (!data) return null
  const imagesList = parseAttractionImages(data)
  const firstImg = imagesList[0] || data.image
  return {
    id: data.id,
    name: data.name,
    location: data.location,
    price: data.price ?? 0,
    originalPrice: data.originalPrice,
    image: firstImg,
    images: imagesList.length ? imagesList : (data.image ? [data.image] : []),
    sales: data.sales ?? 0,
    rating: data.rating ?? 4.5,
    description: data.description || ''
  }
}

const loadAttraction = async () => {
  const id = attractionId.value
  loading.value = true
  try {
    const res = await getAttractionDetail(id)
    const data = (res as any).data
    attraction.value = mapToAttraction(data)
    currentImageIndex.value = 0
  } catch {
    const fallback = getAttractionById(id)
    attraction.value = fallback ? mapToAttraction({ ...fallback, price: fallback.price }) : null
    currentImageIndex.value = 0
  } finally {
    loading.value = false
  }
}

// 初始化收藏状态（根据当前用户收藏列表）
const initFavoriteStatus = async () => {
  // 未登录则不请求收藏状态
  if (!userStore.token) {
    isFavorited.value = false
    return
  }
  try {
    const res = await getMyFavorites()
    const list = res.data || []
    const currentId = Number(attractionId.value)
    isFavorited.value = list.some((item) => item.attractionId === currentId)
  } catch {
    // 静默失败，不影响页面其他功能
  }
}

watch(attractionId, () => {
  loadAttraction()
  loadComments()
  loadTickets()
  loadRating()
  initFavoriteStatus()
}, { immediate: false })

watch(activeTab, (tab) => {
  if (tab === 'rating') loadRating()
})

onMounted(async () => {
  await loadAttraction()
  await loadComments()
  await loadTickets()
  await loadRating()
  await initFavoriteStatus()
})

const topLevelComments = computed(() =>
  comments.value.filter((c) => !c.parentId)
)

const repliesByParentId = computed<Record<number, CommentItem[]>>(() => {
  const map: Record<number, CommentItem[]> = {}
  comments.value.forEach((c) => {
    if (c.parentId) {
      const pid = c.parentId as number
      if (!map[pid]) map[pid] = []
      map[pid].push(c)
    }
  })
  // 按时间正序显示回复（新的在下面）
  Object.keys(map).forEach((key) => {
    map[Number(key)].sort((a, b) => {
      const ta = a.createTime ? new Date(a.createTime).getTime() : 0
      const tb = b.createTime ? new Date(b.createTime).getTime() : 0
      return ta - tb
    })
  })
  return map
})

const uploadHeaders = computed(() => {
  return userStore.token ? { Authorization: `Bearer ${userStore.token}` } : {}
})

const handleUploadSuccess = (response: any) => {
  if (response && response.data) {
    commentImages.value.push(response.data)
  }
}

const parseImages = (images?: string) => {
  if (!images) return []
  try {
    const arr = JSON.parse(images)
    return Array.isArray(arr) ? arr : []
  } catch {
    return []
  }
}

function getImageUrl(url: string | undefined) {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return url.startsWith('/') ? `${import.meta.env.VITE_API_BASE || '/api'}${url}` : url
}

const attractionImages = computed(() => attraction.value?.images || (attraction.value?.image ? [attraction.value.image] : []))
const previewImageList = computed(() => attractionImages.value.map((u) => getImageUrl(u)))

const resetReportForm = () => {
  reportReason.value = ''
  reportSelectedReasons.value = []
}

const handleReport = (sourceId: number, sourceType: 'attraction' | 'forum') => {
  reportSourceId.value = sourceId
  reportSourceType.value = sourceType
  resetReportForm()
  showReportDialog.value = true
}

const submitReportAction = async () => {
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

const handleDeleteComment = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteComment(id)
    await loadComments()
    ElMessage.success('删除成功')
  } catch {
    // 用户取消或删除失败已在拦截器提示
  }
}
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

.detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;

  .back-btn {
    margin-bottom: 20px;
  }
}

.detail-header {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 20px;
  display: flex;
  gap: 30px;

  .image-gallery {
    flex: 1;

    .main-image {
      width: 100%;
      height: 400px;
      border-radius: 8px;
      display: block;
      cursor: pointer;
    }

    .thumbnail-strip {
      display: flex;
      gap: 10px;
      margin-top: 12px;
      flex-wrap: wrap;

      .thumbnail-item {
        width: 80px;
        height: 60px;
        border-radius: 6px;
        overflow: hidden;
        cursor: pointer;
        border: 2px solid transparent;
        transition: border-color 0.2s, opacity 0.2s;

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }

        &:hover {
          opacity: 0.9;
        }

        &.active {
          border-color: var(--el-color-primary);
        }
      }
    }
  }

  .basic-info {
    flex: 1;

    h1 {
      font-size: 28px;
      color: #303133;
      margin-bottom: 15px;
    }

    .location {
      display: flex;
      align-items: center;
      gap: 5px;
      color: #909399;
      margin-bottom: 20px;
    }

    .stats {
      display: flex;
      align-items: center;
      gap: 20px;
      margin-bottom: 30px;
      color: #909399;
    }

    .actions {
      display: flex;
      gap: 15px;
    }
  }
}

.detail-tabs {
  background: #fff;
  border-radius: 12px;
  padding: 20px;

  .intro-content {
    line-height: 1.8;
    color: #606266;
  }

  .comments-section {
    .comment-form {
      margin-bottom: 30px;

      .comment-input-wrapper {
        position: relative;

        .comment-upload-trigger {
          position: absolute;
          right: 12px;
          bottom: 10px;
        }

        .comment-upload-icon {
          font-size: 18px;
          color: #909399;
          cursor: pointer;
        }
      }
    }

    .comment-images-preview,
    .comment-images {
      margin-top: 8px;
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
    }

    .comment-image-item {
      max-width: 120px;
      border-radius: 4px;
    }

    .comments-list {
      .comment-item {
        display: flex;
        gap: 15px;
        margin-bottom: 20px;
        padding-bottom: 20px;
        border-bottom: 1px solid #ebeef5;

        .comment-content {
          flex: 1;

          .comment-header {
            display: flex;
            justify-content: space-between;
            margin-bottom: 6px;

            .username {
              font-weight: bold;
              color: #303133;
            }

            .time {
              color: #909399;
              font-size: 12px;
            }
          }

          .comment-text {
            color: #606266;
            line-height: 1.6;
            margin-bottom: 6px;
          }

          .comment-actions {
            display: flex;
            gap: 10px;
            font-size: 12px;
            color: #909399;
          }

          .reply-item {
            margin-top: 10px;
            padding-left: 0;
            border-left: none;
          }
        }
      }
    }
  }

  .tickets-section {
    .tickets-list {
      min-height: 120px;
    }

    .ticket-card {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 20px;
      margin-bottom: 16px;
      background: #fafafa;
      border-radius: 8px;
      border: 1px solid #ebeef5;

      .ticket-info {
        flex: 1;

        h4 {
          font-size: 18px;
          color: #303133;
          margin-bottom: 8px;
        }

        .ticket-desc {
          color: #909399;
          font-size: 14px;
          margin-bottom: 10px;
        }

        .ticket-price {
          .price {
            font-size: 22px;
            font-weight: bold;
            color: var(--el-color-primary);
            margin-right: 10px;
          }

          .original-price {
            font-size: 14px;
            color: #909399;
            text-decoration: line-through;
          }
        }
      }
    }
  }

  .rating-section {
    padding: 20px 0;

    .rating-overview {
      display: flex;
      align-items: center;
      gap: 40px;
      padding: 30px;
      background: linear-gradient(135deg, #fff9e6 0%, #fff5e0 100%);
      border-radius: 12px;
      border: 1px solid #ffe4b5;

      .score-main {
        display: flex;
        flex-direction: column;
        align-items: center;
        min-width: 120px;

        .score-num {
          font-size: 48px;
          font-weight: bold;
          color: #e6a23c;
          line-height: 1.2;
        }

      .score-label {
        font-size: 14px;
        color: #909399;
        margin-top: 8px;
      }

      .rating-count {
        font-size: 12px;
        color: #909399;
        margin-top: 4px;
        display: block;
      }
    }

      .score-stars {
        flex: 1;

        .rating-desc {
          margin-top: 12px;
          font-size: 13px;
          color: #909399;
        }
      }
    }
  }

  .my-rating-area {
    margin-top: 30px;
    padding: 24px;
    background: #fafafa;
    border-radius: 8px;
    border: 1px solid #ebeef5;

    h4 {
      font-size: 16px;
      color: #303133;
      margin-bottom: 16px;
    }

    .login-hint {
      color: #909399;
      font-size: 14px;
      margin: 0;
    }
  }
}

.booking-ticket-info {
  margin-bottom: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;

  p {
    margin: 6px 0;
    color: #606266;
  }
}

.total-price {
  font-size: 24px;
  font-weight: bold;
  color: var(--el-color-primary);
}
</style>
