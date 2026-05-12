<template>
  <el-card>
    <template #header>
      <span>供应商管理</span>
    </template>

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索供应商名称/联系人" style="width: 220px" clearable @keyup.enter="loadList" />
      <el-select v-model="auditStatus" placeholder="审核状态" clearable style="width: 120px" @change="loadList">
        <el-option label="待审核" value="pending" />
        <el-option label="已通过" value="approved" />
        <el-option label="已拒绝" value="rejected" />
      </el-select>
      <el-button type="primary" @click="loadList">查询</el-button>
    </div>

    <el-table :data="list" style="width: 100%" v-loading="loading">
      <el-table-column label="序号" width="70" align="center">
        <template #default="{ $index }">{{ (pageNum - 1) * pageSize + $index + 1 }}</template>
      </el-table-column>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="申请用户" width="100" />
      <el-table-column prop="supplierType" label="类型" width="90">
        <template #default="{ row }">{{ row.supplierType === 'hotel' ? '酒店' : '景区' }}</template>
      </el-table-column>
      <el-table-column prop="supplierName" label="供应商名称" min-width="120" />
      <el-table-column prop="contactPerson" label="联系人" width="100" />
      <el-table-column prop="contactPhone" label="联系电话" width="120" />
      <el-table-column prop="workLocation" label="工作地点" min-width="120" show-overflow-tooltip />
      <el-table-column prop="auditStatus" label="审核状态" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.auditStatus === 'pending'" type="warning">待审核</el-tag>
          <el-tag v-else-if="row.auditStatus === 'approved'" type="success">已通过</el-tag>
          <el-tag v-else type="danger">已拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="supplierStatus" label="状态" width="90">
        <template #default="{ row }">{{ row.supplierStatus === 'active' ? '已启用' : '未启用' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="170">
        <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <template v-if="row.auditStatus === 'pending'">
            <el-button type="success" text size="small" @click="handleAudit(row.id, 'approved')">通过</el-button>
            <el-button type="danger" text size="small" @click="handleAudit(row.id, 'rejected')">拒绝</el-button>
          </template>
          <span v-else>-</span>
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
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminSupplierList, auditSupplier, type AdminSupplierItem } from '@/api/admin/supplier'

const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const keyword = ref('')
const auditStatus = ref('')
const list = ref<AdminSupplierItem[]>([])

function formatDateTime(s: string | undefined) {
  if (!s) return '-'
  return new Date(s).toLocaleString('zh-CN')
}

async function loadList() {
  loading.value = true
  try {
    const res = await getAdminSupplierList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined,
      auditStatus: auditStatus.value || undefined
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

async function handleAudit(id: number, status: string) {
  const action = status === 'approved' ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(`确定${action}该申请？`, '提示', { type: 'warning' })
    await auditSupplier(id, { auditStatus: status })
    ElMessage.success('操作成功')
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

onMounted(() => loadList())
</script>

<style scoped lang="scss">
.toolbar {
  margin-bottom: 16px;
  display: flex;
  gap: 12px;
}
.pagination {
  margin-top: 16px;
}
</style>
