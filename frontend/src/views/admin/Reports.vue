<template>
  <el-card>
    <template #header>
      <span>举报管理</span>
    </template>

    <div class="toolbar">
      <el-select v-model="status" placeholder="状态" style="width: 120px" @change="loadList">
        <el-option label="全部" value="" />
        <el-option label="待处理" value="pending" />
        <el-option label="已处理" value="processed" />
        <el-option label="已驳回" value="rejected" />
      </el-select>
      <el-select v-model="sourceType" placeholder="来源" style="width: 130px" @change="loadList">
        <el-option label="全部" value="" />
        <el-option label="景点评论" value="attraction" />
        <el-option label="论坛回复" value="forum" />
      </el-select>
      <el-button type="primary" @click="loadList">查询</el-button>
    </div>

    <el-table :data="reports" style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="reporterName" label="举报人" width="100" />
      <el-table-column prop="sourceType" label="来源" width="100">
        <template #default="{ row }">
          <el-tag :type="row.sourceType === 'attraction' ? 'success' : 'primary'" size="small">
            {{ row.sourceType === 'attraction' ? '景点评论' : '论坛回复' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sourceName" label="关联" min-width="120" show-overflow-tooltip />
      <el-table-column prop="targetUserName" label="被举报人" width="100" />
      <el-table-column prop="content" label="评论内容" min-width="180" show-overflow-tooltip />
      <el-table-column prop="reason" label="举报理由" min-width="120" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.status === 'pending'" type="warning" size="small">待处理</el-tag>
          <el-tag v-else-if="row.status === 'processed'" type="success" size="small">已处理</el-tag>
          <el-tag v-else type="info" size="small">已驳回</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="举报时间" width="170" :formatter="(_r, _c, cell) => formatDateTime(cell)" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 'pending'">
            <el-button type="danger" text size="small" @click="handleProcess(row, 'delete')">删除评论</el-button>
            <el-button type="default" text size="small" @click="handleProcess(row, 'reject')">驳回</el-button>
          </template>
          <span v-else>-</span>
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

    <!-- 处理备注对话框 -->
    <el-dialog v-model="showProcessDialog" :title="processAction === 'delete' ? '删除评论' : '驳回举报'" width="400px">
      <el-form>
        <el-form-item label="处理备注（选填）">
          <el-input v-model="processNote" type="textarea" :rows="2" placeholder="可填写处理说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showProcessDialog = false">取消</el-button>
        <el-button
          :type="processAction === 'delete' ? 'danger' : 'default'"
          :loading="processLoading"
          @click="confirmProcess"
        >
          {{ processAction === 'delete' ? '确认删除' : '确认驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/format'
import { getAdminReportList, processAdminReport, type AdminReportItem } from '@/api/admin/report'

const loading = ref(false)
const reports = ref<AdminReportItem[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const status = ref('')
const sourceType = ref('')
const showProcessDialog = ref(false)
const processNote = ref('')
const processLoading = ref(false)
const processingReport = ref<AdminReportItem | null>(null)
const processAction = ref<'delete' | 'reject'>('delete')

async function loadList() {
  loading.value = true
  try {
    const res = await getAdminReportList({
      page: page.value,
      size: pageSize.value,
      status: status.value || undefined,
      sourceType: sourceType.value || undefined
    })
    const data = (res as any).data
    reports.value = data?.list ?? []
    total.value = data?.total ?? 0
  } catch (e: any) {
    ElMessage.error(e.message || '加载举报列表失败')
  } finally {
    loading.value = false
  }
}

function handleProcess(row: AdminReportItem, action: 'delete' | 'reject') {
  processingReport.value = row
  processAction.value = action
  processNote.value = ''
  showProcessDialog.value = true
}

async function confirmProcess() {
  if (!processingReport.value) return
  processLoading.value = true
  try {
    await processAdminReport(
      processingReport.value.id,
      processAction.value,
      processNote.value.trim() || undefined
    )
    ElMessage.success('处理完成')
    showProcessDialog.value = false
    processingReport.value = null
    loadList()
  } catch (e: any) {
    ElMessage.error(e.message || '处理失败')
  } finally {
    processLoading.value = false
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
