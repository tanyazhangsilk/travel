<template>
  <el-card>
    <template #header>
      <span>意见管理</span>
    </template>

    <div class="toolbar">
      <el-select v-model="statusFilter" placeholder="状态" style="width: 120px" @change="loadSuggestions">
        <el-option label="全部" value="" />
        <el-option label="待处理" value="pending" />
        <el-option label="处理中" value="processing" />
        <el-option label="已处理" value="completed" />
      </el-select>
      <el-button type="primary" @click="loadSuggestions">查询</el-button>
    </div>

    <el-table :data="suggestions" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户" />
      <el-table-column prop="attractionName" label="相关景点" />
      <el-table-column prop="content" label="反馈内容" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" :formatter="(_row, _col, cell) => formatDateTime(cell)" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.status !== 'completed'"
            type="primary"
            text
            size="small"
            @click="handleProcess(row)"
          >
            {{ row.status === 'pending' ? '开始处理' : '标记已处理' }}
          </el-button>
          <span v-else class="status-done">已处理</span>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminSuggestions, updateSuggestionStatus, type SuggestionItem } from '@/api/suggestion'
import { formatDateTime } from '@/utils/format'

const suggestions = ref<SuggestionItem[]>([])
const statusFilter = ref('')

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

const loadSuggestions = async () => {
  try {
    const res = await getAdminSuggestions({
      status: statusFilter.value || undefined
    })
    suggestions.value = res.data || []
  } catch (err: any) {
    ElMessage.error(err.message || '加载意见失败')
  }
}

const handleProcess = async (row: SuggestionItem) => {
  const nextStatus = row.status === 'pending' ? 'processing' : 'completed'
  const label = getStatusText(nextStatus)
  try {
    await ElMessageBox.confirm(`确定将该意见状态更新为「${label}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await updateSuggestionStatus(row.id, nextStatus)
    ElMessage.success('状态已更新')
    await loadSuggestions()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('更新失败')
    }
  }
}

onMounted(() => {
  loadSuggestions()
})
</script>

<style scoped lang="scss">
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.status-done {
  color: #67c23a;
  font-size: 13px;
}
</style>
