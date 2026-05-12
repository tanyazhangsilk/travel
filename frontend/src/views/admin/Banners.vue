<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>轮播图管理</span>
        <div class="header-actions">
          <el-button type="success" @click="handleInitFromSales" :loading="initLoading">
            从销量前5初始化
          </el-button>
          <el-button type="primary" @click="openAddDialog">
            <el-icon><Plus /></el-icon>
            添加轮播图
          </el-button>
        </div>
      </div>
    </template>

    <el-table :data="banners" style="width: 100%" v-loading="loading">
      <el-table-column label="序号" width="70" align="center">
        <template #default="{ $index }">{{ $index + 1 }}</template>
      </el-table-column>
      <el-table-column label="图片" width="150">
        <template #default="{ row }">
          <el-image :src="getImageUrl(row.imageUrl || row.image)" style="width: 120px; height: 80px" fit="cover" />
        </template>
      </el-table-column>
      <el-table-column prop="attractionName" label="关联景点" min-width="120" />
      <el-table-column prop="attractionLocation" label="位置" min-width="120" show-overflow-tooltip />
      <el-table-column prop="sales" label="门票销量" width="100" align="center">
        <template #default="{ row }">{{ row.sales ?? 0 }}</template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" align="center" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" text size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button type="danger" text size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && banners.length === 0" description="暂无轮播图，可点击「从销量前5初始化」或「添加轮播图」" />

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑轮播图' : '添加轮播图'"
      width="520px"
      @close="resetForm"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="选择景点" required>
          <el-select
            v-model="form.attractionId"
            placeholder="请选择景点"
            filterable
            style="width: 100%"
            @change="onAttractionChange"
          >
            <el-option
              v-for="a in attractions"
              :key="a.id"
              :label="`${a.name} (${a.location || '-'})`"
              :value="a.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="轮播图片" required>
          <div class="image-upload-area">
            <div v-if="form.imageUrl" class="image-preview">
              <el-image :src="getImageUrl(form.imageUrl)" fit="cover" class="preview-img" />
              <el-button type="danger" size="small" class="btn-remove" @click="form.imageUrl = ''">移除</el-button>
            </div>
            <el-upload
              v-else
              :show-file-list="false"
              :http-request="handleUploadImage"
              accept="image/*"
              class="upload-trigger"
            >
              <el-icon><Plus /></el-icon>
              <span>上传图片</span>
            </el-upload>
          </div>
          <div class="image-tip">可上传自定义图片，或选择景点后使用其首图</div>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" style="width: 120px" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAdminBannerList,
  createAdminBanner,
  updateAdminBanner,
  deleteAdminBanner,
  initBannersFromSales,
  type AdminBannerItem
} from '@/api/admin/banner'
import { getAttractionList } from '@/api/attraction'
import { uploadAttractionImage } from '@/api/admin/attraction'

const loading = ref(false)
const initLoading = ref(false)
const saveLoading = ref(false)
const banners = ref<AdminBannerItem[]>([])
const attractions = ref<{ id: number; name: string; location?: string; image?: string; images?: string }[]>([])
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)

const form = ref({
  attractionId: null as number | null,
  imageUrl: '',
  sortOrder: 0
})

function getImageUrl(path: string) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return path
}

function extractFirstImage(images: string | undefined): string {
  if (!images?.trim()) return ''
  try {
    const arr = JSON.parse(images) as string[]
    return Array.isArray(arr) && arr.length > 0 ? arr[0] : ''
  } catch {
    return ''
  }
}

async function loadBanners() {
  loading.value = true
  try {
    const res = await getAdminBannerList()
    const data = (res as any).data
    banners.value = Array.isArray(data) ? data : []
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function loadAttractions() {
  try {
    const res = await getAttractionList()
    const data = (res as any).data
    attractions.value = Array.isArray(data) ? data : []
  } catch {
    attractions.value = []
  }
}

function openAddDialog() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEditDialog(row: AdminBannerItem) {
  editingId.value = row.id
  form.value = {
    attractionId: row.attractionId,
    imageUrl: row.imageUrl || row.image || '',
    sortOrder: row.sortOrder ?? 0
  }
  dialogVisible.value = true
}

function resetForm() {
  form.value = {
    attractionId: null,
    imageUrl: '',
    sortOrder: banners.value.length
  }
}

function onAttractionChange(attractionId: number) {
  if (!form.value.imageUrl && attractionId) {
    const a = attractions.value.find((x) => x.id === attractionId)
    if (a?.image) form.value.imageUrl = a.image
    else if (a?.images) form.value.imageUrl = extractFirstImage(a.images)
  }
}

async function handleUploadImage({ file }: { file: File }) {
  try {
    const res = await uploadAttractionImage(file)
    const url = (res as any).data
    if (url) form.value.imageUrl = url
  } catch (e: any) {
    ElMessage.error(e.message || '上传失败')
  }
}

async function submitForm() {
  if (!form.value.attractionId) {
    ElMessage.warning('请选择景点')
    return
  }
  if (!form.value.imageUrl?.trim()) {
    ElMessage.warning('请上传图片或选择带图的景点')
    return
  }
  saveLoading.value = true
  try {
    if (editingId.value) {
      await updateAdminBanner(editingId.value, {
        attractionId: form.value.attractionId,
        imageUrl: form.value.imageUrl,
        sortOrder: form.value.sortOrder
      })
      ElMessage.success('更新成功')
    } else {
      await createAdminBanner({
        attractionId: form.value.attractionId,
        imageUrl: form.value.imageUrl,
        sortOrder: form.value.sortOrder
      })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadBanners()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saveLoading.value = false
  }
}

async function handleDelete(row: AdminBannerItem) {
  try {
    await ElMessageBox.confirm(
      `确定要删除「${row.attractionName || '该'}」的轮播图吗？`,
      '删除确认',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await deleteAdminBanner(row.id)
    ElMessage.success('已删除')
    loadBanners()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function handleInitFromSales() {
  try {
    await ElMessageBox.confirm(
      '将从销量前5的景点初始化轮播图，现有轮播图将被清空。是否继续？',
      '初始化确认',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'info' }
    )
    initLoading.value = true
    await initBannersFromSales()
    ElMessage.success('初始化成功')
    loadBanners()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('初始化失败')
  } finally {
    initLoading.value = false
  }
}

onMounted(() => {
  loadBanners()
  loadAttractions()
})
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .header-actions {
    display: flex;
    gap: 12px;
  }
}

.image-upload-area {
  .image-preview {
    position: relative;
    width: 200px;
    height: 120px;
    border-radius: 8px;
    overflow: hidden;
    border: 1px solid #eee;

    .preview-img {
      width: 100%;
      height: 100%;
    }

    .btn-remove {
      position: absolute;
      top: 8px;
      right: 8px;
    }
  }

  .upload-trigger {
    width: 200px;
    height: 120px;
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

  .image-tip {
    font-size: 12px;
    color: #909399;
    margin-top: 8px;
  }
}
</style>
