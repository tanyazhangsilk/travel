<template>
  <div class="forum-container">
      <div class="page-header">
        <h1>论坛交流</h1>
        <p>分享您的旅行经历，与其他旅行者交流</p>
        <el-button
          v-if="userStore.isLoggedIn"
          type="primary"
          size="large"
          @click="openPostDialog"
        >
          <el-icon><Plus /></el-icon>
          发表帖子
        </el-button>
        <el-button v-else type="primary" size="large" @click="$router.push('/login')">
          登录后发帖
        </el-button>
      </div>

      <div v-loading="loading" class="posts-wrap">
        <div v-if="posts.length === 0 && !loading" class="empty-state">
          <el-empty description="暂无帖子，点击上方「发表帖子」发第一篇吧～" />
        </div>
        <div v-else class="posts-list">
          <div v-for="post in posts" :key="post.id" class="post-card" @click="viewPost(post.id)">
            <div class="post-header">
              <el-avatar :src="post.userAvatar">{{ post.username?.charAt(0) }}</el-avatar>
              <div class="post-info">
                <span class="username">{{ post.username }}</span>
                <span class="time">{{ formatDateTime(post.createTime) }}</span>
              </div>
            </div>
            <h3 class="post-title">{{ post.title }}</h3>
            <p class="post-content">{{ post.content }}</p>
            <div v-if="parseImages(post.images).length" class="post-images">
              <el-image
                v-for="(img, index) in parseImages(post.images)"
                :key="index"
                :src="getImageUrl(img)"
                fit="cover"
                class="post-image"
                :preview-src-list="parseImages(post.images).map(getImageUrl)"
              />
            </div>
            <div class="post-footer">
              <el-button text disabled>
                <el-icon><ChatDotRound /></el-icon>
                {{ post.replyCount ?? 0 }} 评论
              </el-button>
              <el-button text type="primary" size="small" @click.stop="viewPost(post.id)">
                参与评论
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="total > 0" class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadPosts"
        />
      </div>

      <!-- 发表帖子对话框 -->
      <el-dialog v-model="showPostDialog" title="发表帖子" width="700px" @close="resetPostForm">
        <el-form :model="postForm" label-width="80px">
          <el-form-item label="标题" required>
            <el-input v-model="postForm.title" placeholder="请输入标题" maxlength="200" show-word-limit />
          </el-form-item>
          <el-form-item label="内容">
            <el-input v-model="postForm.content" type="textarea" :rows="6" placeholder="分享您的旅行经历..." />
          </el-form-item>
          <el-form-item label="图片">
            <div class="image-list">
              <div v-for="(url, idx) in postImageList" :key="idx" class="image-item">
                <el-image :src="getImageUrl(url)" fit="cover" class="thumb" />
                <el-button type="danger" size="small" circle class="btn-remove" @click="removePostImage(idx)" />
              </div>
              <el-upload
                :show-file-list="false"
                :http-request="handleUploadPostImage"
                accept="image/*"
                class="upload-trigger"
              >
                <el-icon><Plus /></el-icon>
                <span>上传图片</span>
              </el-upload>
            </div>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showPostDialog = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitPost" :loading="submitLoading">发布</el-button>
        </template>
      </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, ChatDotRound } from '@element-plus/icons-vue'
import { formatDateTime } from '@/utils/format'
import { useUserStore } from '@/store/user'
import {
  getForumPostList,
  createForumPost,
  uploadForumImage,
  type ForumPostItem
} from '@/api/forum'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const posts = ref<ForumPostItem[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const showPostDialog = ref(false)
const submitLoading = ref(false)

const postForm = ref({
  title: '',
  content: '',
  images: '[]'
})

const postImageList = computed(() => {
  try {
    const arr = JSON.parse(postForm.value.images || '[]')
    return Array.isArray(arr) ? arr : []
  } catch {
    return []
  }
})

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

async function loadPosts() {
  loading.value = true
  try {
    const res = await getForumPostList({ page: currentPage.value, size: pageSize.value })
    const data = (res as any).data
    posts.value = data?.list ?? []
    total.value = data?.total ?? 0
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function openPostDialog() {
  if (!userStore.isLoggedIn) {
    router.push('/login')
    return
  }
  resetPostForm()
  showPostDialog.value = true
}

function resetPostForm() {
  postForm.value = { title: '', content: '', images: '[]' }
}

function removePostImage(index: number) {
  const arr = [...postImageList.value]
  arr.splice(index, 1)
  postForm.value.images = JSON.stringify(arr)
}

async function handleUploadPostImage({ file }: { file: File }) {
  try {
    const res = await uploadForumImage(file)
    const url = (res as any).data
    if (url) {
      const arr = [...postImageList.value, url]
      postForm.value.images = JSON.stringify(arr)
    }
  } catch (e: any) {
    ElMessage.error(e.message || '上传失败')
  }
}

async function handleSubmitPost() {
  if (!postForm.value.title?.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  submitLoading.value = true
  try {
    await createForumPost({
      title: postForm.value.title.trim(),
      content: postForm.value.content?.trim() || '',
      images: postForm.value.images || '[]'
    })
    ElMessage.success('发布成功')
    showPostDialog.value = false
    loadPosts()
  } catch (e: any) {
    ElMessage.error(e.message || '发布失败')
  } finally {
    submitLoading.value = false
  }
}

function viewPost(id: number) {
  router.push({ path: '/forum/' + id, hash: '#reply-section' })
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped lang="scss">
.forum-container {
  max-width: 1000px;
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
    color: #909399;
    font-size: 16px;
    margin-bottom: 20px;
  }
}

.posts-wrap {
  min-height: 200px;
}

.empty-state {
  padding: 60px 0;
}

.posts-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.post-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  cursor: pointer;

  &:hover {
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  }

  .post-header {
    display: flex;
    align-items: center;
    gap: 15px;
    margin-bottom: 15px;

    .post-info {
      display: flex;
      flex-direction: column;

      .username {
        font-weight: bold;
        color: #303133;
      }

      .time {
        font-size: 12px;
        color: #909399;
      }
    }
  }

  .post-title {
    font-size: 20px;
    color: #303133;
    margin-bottom: 10px;

    &:hover {
      color: var(--el-color-primary);
    }
  }

  .post-content {
    color: #606266;
    line-height: 1.6;
    margin-bottom: 15px;
    display: -webkit-box;
    -webkit-line-clamp: 3;
    -webkit-box-orient: vertical;
    overflow: hidden;
  }

  .post-images {
    display: flex;
    gap: 10px;
    margin-bottom: 15px;
    flex-wrap: wrap;

    .post-image {
      width: 120px;
      height: 120px;
      border-radius: 8px;
    }
  }

  .post-footer {
    padding-top: 15px;
    border-top: 1px solid #ebeef5;
  }
}

.pagination {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}

.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.image-item {
  position: relative;
  width: 100px;
  height: 100px;
  .thumb {
    width: 100%;
    height: 100%;
    border-radius: 8px;
    border: 1px solid #eee;
  }
  .btn-remove {
    position: absolute;
    top: -8px;
    right: -8px;
  }
}

.upload-trigger {
  width: 100px;
  height: 100px;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #909399;
  &:hover {
    border-color: var(--el-color-primary);
    color: var(--el-color-primary);
  }
}
</style>
