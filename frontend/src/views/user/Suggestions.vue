<template>
  <div class="suggestions-container">
      <div class="page-header">
        <h1>意见反馈</h1>
        <p>您的建议是我们改进的动力</p>
      </div>

      <div class="suggestion-form-card">
        <el-form :model="form" label-width="100px">
          <el-form-item label="相关景点">
            <el-select
              v-model="form.attractionId"
              placeholder="选择景点（可选）"
              clearable
              filterable
              remote
              reserve-keyword
              :remote-method="searchAttractions"
              style="width: 100%"
              :loading="loadingAttractions"
            >
              <el-option
                v-for="item in attractions"
                :key="item.id"
                :label="item.name"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="反馈内容">
            <div class="suggestion-input-wrapper">
              <el-input
                v-model="form.content"
                type="textarea"
                :rows="6"
                placeholder="请描述您遇到的问题或建议..."
                style="width: 100%"
              />
              <!-- 文本框右下角的小图标，用于选择图片 -->
              <el-upload
                class="suggestion-upload-trigger"
                action="/api/suggestions/upload"
                :headers="uploadHeaders"
                :show-file-list="false"
                :on-success="handleUploadSuccess"
              >
                <el-icon class="suggestion-upload-icon"><Picture /></el-icon>
              </el-upload>
              <!-- 让缩略图看起来“在文本框里面” -->
              <div v-if="form.images.length" class="suggestion-images-inline">
                <el-image
                  v-for="(img, idx) in form.images"
                  :key="idx"
                  :src="img"
                  fit="contain"
                  :preview-src-list="form.images"
                  class="suggestion-image-thumb"
                />
              </div>
            </div>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">
              提交反馈
            </el-button>
            <el-button @click="form = { attractionId: null, content: '', images: [] }">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 我的反馈历史 -->
      <div class="history-section">
        <h2>我的反馈</h2>
        <div v-if="mySuggestions.length === 0" class="empty-state">
          <el-empty description="暂无反馈记录" />
        </div>
        <div v-else class="suggestions-list">
          <div v-for="suggestion in mySuggestions" :key="suggestion.id" class="suggestion-item">
            <div class="suggestion-header">
              <span class="attraction-name">{{ suggestion.attractionName || '通用建议' }}</span>
              <el-tag :type="getStatusType(suggestion.status)">
                {{ getStatusText(suggestion.status) }}
              </el-tag>
            </div>
            <p class="suggestion-content">{{ suggestion.content }}</p>
            <div v-if="suggestion.images" class="suggestion-images">
              <el-image
                v-for="(img, idx) in parseImages(suggestion.images)"
                :key="idx"
                :src="img"
                fit="contain"
                :preview-src-list="parseImages(suggestion.images)"
                class="suggestion-image-item"
              />
            </div>
            <div class="suggestion-footer">
              <span class="time">{{ formatDateTime(suggestion.createTime) }}</span>
              <el-button
                type="danger"
                text
                size="small"
                @click="handleDelete(suggestion.id)"
              >
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import { getAttractionList, type AttractionItem } from '@/api/attraction'
import { addSuggestion, getMySuggestions, deleteSuggestion, type SuggestionItem } from '@/api/suggestion'
import { useUserStore } from '@/store/user'
import { formatDateTime } from '@/utils/format'

const form = ref<{
  attractionId: number | null
  content: string
  images: string[]
}>({
  attractionId: null,
  content: '',
  images: []
})

const attractions = ref<AttractionItem[]>([])
const loadingAttractions = ref(false)
const submitting = ref(false)
const mySuggestions = ref<SuggestionItem[]>([])

const userStore = useUserStore()
const uploadHeaders = computed(() => {
  return userStore.token ? { Authorization: `Bearer ${userStore.token}` } : {}
})

const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    pending: 'warning',
    processing: 'info',
    completed: 'success'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    pending: '待处理',
    processing: '处理中',
    completed: '已处理'
  }
  return map[status] || status
}

const handleSubmit = async () => {
  if (!form.value.content.trim() && form.value.images.length === 0) {
    ElMessage.warning('请输入反馈内容或上传图片')
    return
  }
  try {
    submitting.value = true
    const res = await addSuggestion({
      attractionId: form.value.attractionId,
      content: form.value.content.trim(),
      images: form.value.images
    })
    ElMessage.success('提交成功')
    form.value = { attractionId: null, content: '', images: [] }
    // 将新记录插入到列表最前面
    if (res.data) {
      mySuggestions.value.unshift(res.data)
    } else {
      await loadMySuggestions()
    }
  } catch (err: any) {
    ElMessage.error(err.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

const searchAttractions = async (query: string) => {
  try {
    loadingAttractions.value = true
    const params = query ? { keyword: query } : undefined
    const res = await getAttractionList(params)
    attractions.value = res.data || []
  } catch {
    // 静默失败，保留默认选项
  } finally {
    loadingAttractions.value = false
  }
}

const loadMySuggestions = async () => {
  try {
    const res = await getMySuggestions()
    mySuggestions.value = res.data || []
  } catch (err: any) {
    ElMessage.error(err.message || '加载反馈记录失败')
  }
}

const handleUploadSuccess = (response: any) => {
  if (response && response.data) {
    form.value.images.push(response.data)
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

const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除这条意见吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteSuggestion(id)
    ElMessage.success('删除成功')
    await loadMySuggestions()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  searchAttractions('')
  loadMySuggestions()
})
</script>

<style scoped lang="scss">
.suggestions-container {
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
    color: #909399;
    font-size: 16px;
  }
}

.suggestion-form-card {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 40px;

  .suggestion-input-wrapper {
    position: relative;
    width: 100%;
  }

  .suggestion-upload-trigger {
    position: absolute;
    right: 12px;
    bottom: 10px;
  }

  .suggestion-upload-icon {
    font-size: 18px;
    color: #909399;
    cursor: pointer;
  }

  /* 文本框内部的图片缩略图区域 */
  .suggestion-images-inline {
    position: absolute;
    left: 12px;
    bottom: 8px;
    display: flex;
    gap: 6px;
  }

  .suggestion-image-thumb {
    width: 40px;
    height: 40px;
    border-radius: 4px;
    overflow: hidden;
  }

  /* 给当前文本框增加底部内边距，为了不被图片挡住文字 */
  :deep(.el-textarea__inner) {
    padding-bottom: 56px;
  }

  .suggestion-images {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
  }

  .suggestion-image-item {
    max-width: 120px;
    border-radius: 4px;
  }
}

.history-section {
  h2 {
    font-size: 24px;
    color: #303133;
    margin-bottom: 20px;
  }

  .empty-state {
    padding: 50px 0;
  }

  .suggestions-list {
    display: flex;
    flex-direction: column;
    gap: 15px;
  }

  .suggestion-item {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

    .suggestion-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 15px;

      .attraction-name {
        font-weight: bold;
        color: #303133;
      }
    }

    .suggestion-content {
      color: #606266;
      line-height: 1.6;
      margin-bottom: 10px;
    }

    .suggestion-images {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-bottom: 10px;
    }

    .suggestion-image-item {
      max-width: 120px;
      border-radius: 4px;
    }

    .suggestion-footer {
      .time {
        color: #909399;
        font-size: 14px;
      }
    }
  }
}
</style>
