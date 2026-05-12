<template>
  <div class="hotel-orders-container">
    <div class="page-header">
      <h1>我的酒店订单</h1>
    </div>

    <el-tabs v-model="activeTab" @tab-click="loadOrders">
      <el-tab-pane label="全部" name="all" />
      <el-tab-pane label="待支付" name="pending" />
      <el-tab-pane label="已支付" name="paid" />
      <el-tab-pane label="已完成" name="completed" />
      <el-tab-pane label="已取消" name="cancelled" />
    </el-tabs>

    <div v-loading="loading" class="orders-list">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-no">订单号：{{ order.orderNo }}</span>
          <el-tag :type="statusTagType(order.status)">{{ statusText(order.status) }}</el-tag>
        </div>
        <div class="order-body">
          <div class="hotel-info">
            <h3>{{ order.hotelName }}</h3>
            <p>{{ order.roomTypeName }} × {{ order.quantity }}间</p>
            <p class="date-range">
              {{ order.checkInDate }} 至 {{ order.checkOutDate }}（{{ order.nights }}晚）
            </p>
          </div>
          <div class="price-info">
            <span class="total">¥{{ order.totalPrice }}</span>
          </div>
        </div>
        <div class="order-actions">
          <el-button
            v-if="order.status === 'pending'"
            type="primary"
            size="small"
            @click="handlePay(order.id)"
          >
            立即支付
          </el-button>
          <el-button
            v-if="order.status === 'pending'"
            size="small"
            @click="handleCancel(order.id)"
          >
            取消订单
          </el-button>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyHotelOrders, payHotelOrder, cancelHotelOrder, type HotelOrderItem } from '@/api/hotelOrder'

const loading = ref(false)
const activeTab = ref('all')
const orders = ref<HotelOrderItem[]>([])

function statusText(s: string) {
  const map: Record<string, string> = {
    pending: '待支付',
    paid: '已支付',
    completed: '已完成',
    cancelled: '已取消'
  }
  return map[s] || s
}

function statusTagType(s: string) {
  const map: Record<string, string> = {
    pending: 'warning',
    paid: 'success',
    completed: 'info',
    cancelled: 'info'
  }
  return map[s] || ''
}

async function loadOrders() {
  loading.value = true
  try {
    const res = await getMyHotelOrders(activeTab.value)
    const data = (res as any).data
    orders.value = Array.isArray(data) ? data : []
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function handlePay(id: number) {
  try {
    await payHotelOrder(id)
    ElMessage.success('支付成功')
    loadOrders()
  } catch (e: any) {
    ElMessage.error(e.message || '支付失败')
  }
}

async function handleCancel(id: number) {
  try {
    await ElMessageBox.confirm('确定取消该订单？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelHotelOrder(id)
    ElMessage.success('已取消')
    loadOrders()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('取消失败')
  }
}

onMounted(() => loadOrders())
</script>

<style scoped lang="scss">
.hotel-orders-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  margin-bottom: 24px;

  h1 {
    font-size: 24px;
    color: #303133;
  }
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid #ebeef5;

    .order-no {
      font-size: 14px;
      color: #909399;
    }
  }

  .order-body {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 16px;

    .hotel-info {
      h3 {
        font-size: 18px;
        margin-bottom: 8px;
      }

      p {
        font-size: 14px;
        color: #606266;
        margin: 4px 0;
      }

      .date-range {
        color: #909399;
      }
    }

    .price-info .total {
      font-size: 20px;
      color: #f56c6c;
      font-weight: bold;
    }
  }

  .order-actions {
    display: flex;
    gap: 8px;
  }
}
</style>
