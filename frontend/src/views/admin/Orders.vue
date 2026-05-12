<template>
  <el-card>
    <template #header>
      <span>订单管理</span>
    </template>

    <div class="toolbar">
      <el-select v-model="orderType" placeholder="订单类型" style="width: 130px" @change="loadList">
        <el-option label="全部" value="all" />
        <el-option label="景区门票" value="attraction" />
        <el-option label="酒店订单" value="hotel" />
      </el-select>
      <el-input
        v-model="orderNo"
        placeholder="订单号"
        style="width: 200px"
        clearable
        @input="onSearch"
      />
      <el-select v-model="status" placeholder="订单状态" clearable style="width: 120px" @change="loadList">
        <el-option label="待支付" value="pending" />
        <el-option label="已支付" value="paid" />
        <el-option label="已完成" value="completed" />
        <el-option label="已取消" value="cancelled" />
      </el-select>
      <el-select v-model="refundStatus" placeholder="退款状态" clearable style="width: 110px" @change="loadList">
        <el-option label="全部" value="" />
        <el-option label="申请中" value="applying" />
        <el-option label="已退款" value="refunded" />
        <el-option label="已拒绝" value="rejected" />
      </el-select>
    </div>

    <el-table :data="orders" style="width: 100%" v-loading="loading">
      <el-table-column prop="orderNo" label="订单号" min-width="180" show-overflow-tooltip />
      <el-table-column prop="username" label="用户" width="100" />
      <el-table-column label="类型" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.orderType === 'hotel'" type="success" size="small">酒店</el-tag>
          <el-tag v-else type="info" size="small">景区门票</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="项目" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">
          {{ row.orderType === 'hotel' ? (row.hotelName || '-') + ' ' + (row.roomTypeName || '') : (row.attractionName || '-') }}
        </template>
      </el-table-column>
      <el-table-column prop="quantity" label="数量" width="70" />
      <el-table-column prop="totalPrice" label="总价" width="100">
        <template #default="{ row }">¥{{ row.totalPrice ?? 0 }}</template>
      </el-table-column>
      <el-table-column prop="status" label="订单状态" width="90">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="paymentStatus" label="支付状态" width="90">
        <template #default="{ row }">{{ getPaymentStatusText(row.paymentStatus) }}</template>
      </el-table-column>
      <el-table-column prop="refundStatus" label="退款状态" width="95">
        <template #default="{ row }">
          <span v-if="row.orderType === 'hotel' && !row.refundStatus">-</span>
          <el-tag v-else-if="!row.refundStatus" type="info">-</el-tag>
          <el-tag v-else-if="row.refundStatus === 'applying'" type="warning">申请中</el-tag>
          <el-tag v-else-if="row.refundStatus === 'refunded'" type="success">已退款</el-tag>
          <el-tag v-else-if="row.refundStatus === 'rejected'" type="danger">已拒绝</el-tag>
          <el-tag v-else type="info">{{ row.refundStatus }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" :formatter="(_r, _c, cell) => formatDateTime(cell)" />
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" text size="small" @click="openEditDialog(row)">修改订单</el-button>
          <template v-if="row.refundStatus === 'applying'">
            <el-button type="success" text size="small" @click="handleRefundApprove(row)">同意退款</el-button>
            <el-button type="danger" text size="small" @click="handleRefundReject(row)">拒绝退款</el-button>
          </template>
          <el-button
            v-else-if="row.status === 'paid'"
            type="warning"
            text
            size="small"
            @click="handleRefund(row)"
          >
            直接退款
          </el-button>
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

    <!-- 修改订单对话框 -->
    <el-dialog v-model="editVisible" title="修改订单" width="480px" @close="resetEditForm">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="订单号">
          <span>{{ editForm.orderNo }}</span>
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="editForm.status" style="width: 100%">
            <el-option label="待支付" value="pending" />
            <el-option label="已支付" value="paid" />
            <el-option label="已完成" value="completed" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>
        <el-form-item label="支付状态">
          <el-select v-model="editForm.paymentStatus" style="width: 100%">
            <el-option label="未支付" value="unpaid" />
            <el-option label="已支付" value="paid" />
            <el-option label="已退款" value="refunded" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="editForm.quantity" :min="1" :max="99" style="width: 100%" />
        </el-form-item>
        <el-form-item label="总价">
          <el-input-number v-model="editForm.totalPrice" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '@/utils/format'
import {
  getAdminOrderList,
  updateAdminOrder,
  refundOrder,
  refundApprove,
  refundReject,
  type AdminOrderItem
} from '@/api/admin/order'

const loading = ref(false)
const orders = ref<AdminOrderItem[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const orderType = ref('all')
const orderNo = ref('')
const status = ref('')
const refundStatus = ref('')
const editVisible = ref(false)
const saveLoading = ref(false)

const editForm = ref({
  id: 0,
  orderNo: '',
  status: 'pending',
  paymentStatus: 'unpaid',
  quantity: 1,
  totalPrice: 0
})

const getStatusType = (s: string) => {
  const map: Record<string, string> = {
    pending: 'warning',
    paid: 'success',
    completed: 'info',
    cancelled: 'danger'
  }
  return map[s] || 'info'
}

const getStatusText = (s: string) => {
  const map: Record<string, string> = {
    pending: '待支付',
    paid: '已支付',
    completed: '已完成',
    cancelled: '已取消'
  }
  return map[s] || s || '-'
}

const getPaymentStatusText = (s: string) => {
  const map: Record<string, string> = {
    unpaid: '未支付',
    paid: '已支付',
    refunded: '已退款'
  }
  return map[s] || s || '-'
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
    const params: Record<string, string | number | undefined> = {
      page: page.value,
      size: pageSize.value,
      orderType: orderType.value
    }
    if (orderNo.value.trim()) params.orderNo = orderNo.value.trim()
    if (status.value) params.status = status.value
    if (refundStatus.value) params.refundStatus = refundStatus.value
    const res = await getAdminOrderList(params)
    const data = (res as any).data
    orders.value = data?.list ?? []
    total.value = data?.total ?? 0
  } catch (e: any) {
    ElMessage.error(e.message || '加载订单失败')
  } finally {
    loading.value = false
  }
}

const currentEditOrderType = ref<'attraction' | 'hotel'>('attraction')

function openEditDialog(row: AdminOrderItem) {
  currentEditOrderType.value = (row.orderType as 'attraction' | 'hotel') || 'attraction'
  editForm.value = {
    id: row.id,
    orderNo: row.orderNo ?? '',
    status: row.status ?? 'pending',
    paymentStatus: row.paymentStatus ?? 'unpaid',
    quantity: row.quantity ?? 1,
    totalPrice: row.totalPrice ?? 0
  }
  editVisible.value = true
}

function resetEditForm() {
  editForm.value = {
    id: 0,
    orderNo: '',
    status: 'pending',
    paymentStatus: 'unpaid',
    quantity: 1,
    totalPrice: 0
  }
}

async function submitEdit() {
  saveLoading.value = true
  try {
    await updateAdminOrder(editForm.value.id, {
      status: editForm.value.status,
      paymentStatus: editForm.value.paymentStatus,
      quantity: editForm.value.quantity,
      totalPrice: editForm.value.totalPrice
    }, currentEditOrderType.value)
    ElMessage.success('修改成功')
    editVisible.value = false
    loadList()
  } catch (e: any) {
    ElMessage.error(e.message || '修改失败')
  } finally {
    saveLoading.value = false
  }
}

async function handleRefund(row: AdminOrderItem) {
  try {
    await ElMessageBox.confirm(
      `确定要为订单 ${row.orderNo} 直接退款吗？退款后订单将变为已取消、支付状态为已退款。`,
      '直接退款',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await refundOrder(row.id, row.orderType)
    ElMessage.success('退款已处理')
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

async function handleRefundApprove(row: AdminOrderItem) {
  try {
    await ElMessageBox.confirm(
      `确定同意订单 ${row.orderNo} 的退款申请吗？`,
      '同意退款',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await refundApprove(row.id, row.orderType)
    ElMessage.success('已同意退款')
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

async function handleRefundReject(row: AdminOrderItem) {
  try {
    await ElMessageBox.confirm(
      `确定拒绝订单 ${row.orderNo} 的退款申请吗？`,
      '拒绝退款',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await refundReject(row.id, row.orderType)
    ElMessage.success('已拒绝退款申请')
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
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
