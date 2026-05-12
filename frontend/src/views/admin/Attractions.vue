<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>景点管理</span>
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>
          添加景点
        </el-button>
      </div>
    </template>

    <div class="toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索景点名称"
        style="width: 200px"
        clearable
        @input="onSearch"
      />
      <el-select v-model="category" placeholder="分类" clearable style="width: 120px" @change="loadList">
        <el-option label="自然风光" value="nature" />
        <el-option label="历史文化" value="history" />
        <el-option label="主题乐园" value="theme" />
        <el-option label="海滨沙滩" value="beach" />
      </el-select>
      <el-select v-model="status" placeholder="状态" clearable style="width: 100px" @change="loadList">
        <el-option label="上架" value="active" />
        <el-option label="下架" value="inactive" />
      </el-select>
    </div>

    <el-table :data="list" style="width: 100%" v-loading="loading">
      <el-table-column label="序号" width="70" align="center">
        <template #default="{ $index }">
          {{ (page - 1) * pageSize + $index + 1 }}
        </template>
      </el-table-column>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="图片" width="100">
        <template #default="{ row }">
          <el-image
            v-if="row.image"
            :src="getImageUrl(row.image)"
            style="width: 70px; height: 52px; border-radius: 4px"
            fit="cover"
          />
          <span v-else class="no-img">暂无图</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="景点名称" min-width="120" show-overflow-tooltip />
      <el-table-column prop="location" label="位置" min-width="100" show-overflow-tooltip />
      <el-table-column prop="category" label="分类" width="90">
        <template #default="{ row }">{{ categoryLabel(row.category) }}</template>
      </el-table-column>
      <el-table-column prop="price" label="门票价格" width="100">
        <template #default="{ row }">¥{{ row.price ?? 0 }}</template>
      </el-table-column>
      <el-table-column prop="sales" label="销量" width="80" />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 'active' ? 'success' : 'info'">
            {{ row.status === 'active' ? '上架' : '下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" text size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button type="danger" text size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="onSizeChange"
        @current-change="loadList"
      />
    </div>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑景点' : '添加景点'"
      width="640px"
      @close="resetForm"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="景点名称" required>
          <el-input v-model="form.name" placeholder="请输入景点名称" />
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="form.location" placeholder="请输入位置" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category" placeholder="请选择" style="width: 100%">
            <el-option label="自然风光" value="nature" />
            <el-option label="历史文化" value="history" />
            <el-option label="主题乐园" value="theme" />
            <el-option label="海滨沙滩" value="beach" />
          </el-select>
        </el-form-item>
        <el-form-item label="门票价格">
          <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="active">上架</el-radio>
            <el-radio value="inactive">下架</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="景点详情">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="景点介绍、开放时间等" />
        </el-form-item>
        <el-form-item label="景点图片">
          <div class="image-list">
            <div v-for="(url, idx) in formImageList" :key="idx" class="image-item">
              <el-image :src="getImageUrl(url)" fit="cover" class="thumb" />
              <el-button type="danger" size="small" circle class="btn-remove" @click="removeFormImage(idx)" />
            </div>
            <el-upload
              :show-file-list="false"
              :http-request="handleUploadImage"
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
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAdminAttractionList,
  createAttraction,
  updateAttraction,
  deleteAttraction,
  uploadAttractionImage,
  type AdminAttractionItem
} from '@/api/admin/attraction'

const loading = ref(false)
const list = ref<AdminAttractionItem[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const category = ref('')
const status = ref('')
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const saveLoading = ref(false)

const form = ref({
  name: '',
  description: '',
  location: '',
  category: '',
  price: 0,
  status: 'active',
  images: '' // JSON 数组字符串
})

const formImageList = computed(() => {
  if (!form.value.images?.trim()) return [] as string[]
  try {
    const arr = JSON.parse(form.value.images) as string[]
    return Array.isArray(arr) ? arr : []
  } catch {
    return []
  }
})

function getImageUrl(path: string) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return path
}

function categoryLabel(cat: string) {
  const map: Record<string, string> = {
    nature: '自然风光',
    history: '历史文化',
    theme: '主题乐园',
    beach: '海滨沙滩'
  }
  return map[cat] || cat || '-'
}

function onSizeChange() {
  page.value = 1
  loadList()
}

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
    const res = await getAdminAttractionList({
      keyword: keyword.value.trim() || undefined,
      category: category.value || undefined,
      status: status.value || undefined,
      page: page.value,
      size: pageSize.value
    })
    const data = (res as any).data
    list.value = data?.list ?? []
    total.value = data?.total ?? 0
  } catch (e: any) {
    ElMessage.error(e.message || '加载列表失败')
  } finally {
    loading.value = false
  }
}

function openAddDialog() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEditDialog(row: AdminAttractionItem) {
  editingId.value = row.id
  form.value = {
    name: row.name ?? '',
    description: row.description ?? '',
    location: row.location ?? '',
    category: row.category ?? '',
    price: row.price ?? 0,
    status: row.status ?? 'active',
    images: row.images ?? '[]'
  }
  dialogVisible.value = true
}

function resetForm() {
  form.value = {
    name: '',
    description: '',
    location: '',
    category: '',
    price: 0,
    status: 'active',
    images: '[]'
  }
  editingId.value = null
}

function removeFormImage(index: number) {
  const arr = [...formImageList.value]
  arr.splice(index, 1)
  form.value.images = JSON.stringify(arr)
}

async function handleUploadImage({ file }: { file: File }) {
  try {
    const res = await uploadAttractionImage(file)
    const url = (res as any).data
    if (url) {
      const arr = [...formImageList.value, url]
      form.value.images = JSON.stringify(arr)
    }
  } catch (e: any) {
    ElMessage.error(e.message || '上传失败')
  }
}

async function submitForm() {
  if (!form.value.name?.trim()) {
    ElMessage.warning('请输入景点名称')
    return
  }
  saveLoading.value = true
  try {
    const payload = {
      name: form.value.name.trim(),
      description: form.value.description?.trim() || undefined,
      location: form.value.location?.trim() || undefined,
      category: form.value.category || undefined,
      price: form.value.price,
      status: form.value.status,
      images: form.value.images || '[]'
    }
    if (editingId.value) {
      await updateAttraction(editingId.value, payload)
      ElMessage.success('更新成功')
    } else {
      await createAttraction(payload)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadList()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saveLoading.value = false
  }
}

async function handleDelete(row: AdminAttractionItem) {
  try {
    await ElMessageBox.confirm('确定要删除该景点吗？删除后不可恢复。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAttraction(row.id)
    ElMessage.success('删除成功')
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

onMounted(() => {
  loadList()
})
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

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

.no-img {
  color: #999;
  font-size: 12px;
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
