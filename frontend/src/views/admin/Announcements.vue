<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>公告管理</span>
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>
          发布公告
        </el-button>
      </div>
    </template>

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索标题" style="width: 200px" clearable @keyup.enter="loadList" />
      <el-button type="primary" @click="loadList">查询</el-button>
    </div>

    <el-table :data="list" style="width: 100%" v-loading="loading">
      <el-table-column label="序号" width="70" align="center">
        <template #default="{ $index }">{{ (pageNum - 1) * pageSize + $index + 1 }}</template>
      </el-table-column>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 'active' ? 'success' : 'info'">
            {{ row.status === 'active' ? '已发布' : '已下架' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="发布时间" width="170">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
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
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadList"
        @current-change="loadList"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑公告' : '发布公告'" width="560px" @close="resetForm">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="如：网站服务器即将维护通知" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="公告详细内容" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="active">已发布</el-radio>
            <el-radio value="inactive">已下架</el-radio>
          </el-radio-group>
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAdminAnnouncementList,
  createAnnouncement,
  updateAnnouncement,
  deleteAnnouncement,
  type AdminAnnouncementItem
} from '@/api/admin/announcement'

const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const keyword = ref('')
const list = ref<AdminAnnouncementItem[]>([])
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const saveLoading = ref(false)
const form = reactive({ title: '', content: '', status: 'active' })

function formatDateTime(s: string | undefined) {
  if (!s) return '-'
  return new Date(s).toLocaleString('zh-CN')
}

async function loadList() {
  loading.value = true
  try {
    const res = await getAdminAnnouncementList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined
    })
    const data = (res as any).data
    list.value = data?.list ?? []
    total.value = data?.total ?? 0
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function openAddDialog() {
  editingId.value = null
  Object.assign(form, { title: '', content: '', status: 'active' })
  dialogVisible.value = true
}

function openEditDialog(row: AdminAnnouncementItem) {
  editingId.value = row.id
  Object.assign(form, {
    title: row.title,
    content: row.content || '',
    status: row.status || 'active'
  })
  dialogVisible.value = true
}

function resetForm() {
  editingId.value = null
}

async function submitForm() {
  if (!form.title?.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  saveLoading.value = true
  try {
    if (editingId.value) {
      await updateAnnouncement(editingId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createAnnouncement(form)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    loadList()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saveLoading.value = false
  }
}

async function handleDelete(row: AdminAnnouncementItem) {
  try {
    await ElMessageBox.confirm('确定删除该公告？', '提示', { type: 'warning' })
    await deleteAnnouncement(row.id)
    ElMessage.success('删除成功')
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

onMounted(() => loadList())
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.toolbar {
  margin-bottom: 16px;
  display: flex;
  gap: 12px;
}
.pagination {
  margin-top: 16px;
}
</style>
