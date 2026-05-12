<template>
  <el-card>
    <template #header>
      <span>评论管理</span>
    </template>

    <div class="toolbar">
      <el-select v-model="sourceType" placeholder="来源" style="width: 130px" @change="loadList">
        <el-option label="全部" value="all" />
        <el-option label="景点评论" value="attraction" />
        <el-option label="论坛回复" value="forum" />
      </el-select>
      <el-input
        v-model="username"
        placeholder="按用户名搜索"
        style="width: 180px"
        clearable
        @input="onSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-input
        v-if="sourceType === 'attraction' || sourceType === 'all'"
        v-model="attractionId"
        placeholder="景点ID"
        style="width: 110px"
        clearable
        @input="onSearch"
      />
      <el-button type="primary" @click="loadList">搜索</el-button>
    </div>

    <el-table :data="comments" style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="用户" width="120" />
      <el-table-column prop="sourceType" label="来源" width="100">
        <template #default="{ row }">
          <el-tag :type="row.sourceType === 'attraction' ? 'success' : 'primary'" size="small">
            {{ row.sourceType === 'attraction' ? '景点评论' : '论坛回复' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sourceName" label="关联" min-width="140" show-overflow-tooltip />
      <el-table-column prop="content" label="评论内容" min-width="200" show-overflow-tooltip />
      <el-table-column prop="parentId" label="回复" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.parentId" type="info" size="small">回复</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="评论时间" width="170" :formatter="(_r, _c, cell) => formatDateTime(cell)" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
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
        layout="total, sizes, prev, pager, next"
        @size-change="loadList"
        @current-change="loadList"
      />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { formatDateTime } from '@/utils/format'
import { getAdminCommentList, deleteAdminComment, type AdminCommentItem } from '@/api/admin/comment'

const loading = ref(false)
const comments = ref<AdminCommentItem[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const username = ref('')
const attractionId = ref('')
const sourceType = ref<'all' | 'attraction' | 'forum'>('all')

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
      size: pageSize.value,
      sourceType: sourceType.value
    }
    if (username.value.trim()) params.username = username.value.trim()
    if (sourceType.value !== 'forum' && attractionId.value.trim()) {
      const aid = Number(attractionId.value)
      if (!isNaN(aid) && aid > 0) params.attractionId = aid
    }
    const res = await getAdminCommentList(params)
    const data = (res as any).data
    comments.value = data?.list ?? []
    total.value = data?.total ?? 0
  } catch (e: any) {
    ElMessage.error(e.message || '加载评论失败')
  } finally {
    loading.value = false
  }
}

async function handleDelete(row: AdminCommentItem) {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户「${row.username}」的这条评论吗？`,
      '删除评论',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await deleteAdminComment(row.id, row.sourceType)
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
</style>
