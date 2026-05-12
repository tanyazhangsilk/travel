<template>
  <div class="orders-container">
      <div class="page-header">
        <h1>我的订单</h1>
      </div>

      <!-- 订单筛选 -->
      <div class="filter-tabs">
        <el-tabs v-model="activeStatus" @tab-click="loadOrders">
          <el-tab-pane label="全部" name="all" />
          <el-tab-pane label="待支付" name="pending" />
          <el-tab-pane label="已支付" name="paid" />
          <el-tab-pane label="已完成" name="completed" />
          <el-tab-pane label="已取消" name="cancelled" />
          <el-tab-pane label="已退款" name="refunded" />
        </el-tabs>
      </div>

      <!-- 订单列表 -->
      <div v-if="loading" class="loading-wrap">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>加载中...</span>
      </div>
      <div v-else-if="orders.length === 0" class="empty-state">
        <el-empty description="暂无订单">
          <el-button type="primary" @click="$router.push('/attractions')">去逛逛</el-button>
        </el-empty>
      </div>

      <div v-else class="orders-list">
        <div v-for="item in orders" :key="item.type + '-' + item.id" class="order-card">
          <div class="order-header">
            <div class="order-info">
              <span class="order-no">订单号：{{ item.orderNo }}</span>
              <el-tag v-if="item.type === 'attraction'" type="info" size="small">景区门票</el-tag>
              <el-tag v-else type="success" size="small">酒店</el-tag>
              <span class="order-time">{{ formatDateTime(item.createTime) }}</span>
            </div>
            <div class="header-tags">
              <el-tag :type="getStatusType(item.status)">
                {{ getStatusText(item.status) }}
              </el-tag>
              <el-tag v-if="item.refundStatus === 'applying'" type="warning">退款申请中</el-tag>
              <el-tag v-if="item.paymentStatus === 'refunded' || item.refundStatus === 'refunded'" type="info">已退款</el-tag>
              <el-tag v-if="item.refundStatus === 'rejected'" type="danger">退款已拒绝</el-tag>
            </div>
          </div>
          <div class="order-content">
            <!-- 景区门票订单 -->
            <template v-if="item.type === 'attraction'">
              <div class="attraction-info">
                <img :src="item.attractionImage || ''" :alt="item.attractionName" @error="(e: any) => (e.target.style.display = 'none')" />
                <div class="info-text">
                  <h3>{{ item.attractionName }}</h3>
                  <p>{{ item.attractionLocation }}</p>
                  <p v-if="item.ticketName">门票：{{ item.ticketName }} × {{ item.quantity }}张</p>
                  <p v-else>数量：{{ item.quantity }}张</p>
                </div>
              </div>
            </template>
            <!-- 酒店订单 -->
            <template v-else>
              <div class="attraction-info">
                <div class="info-text hotel-info">
                  <h3>{{ item.hotelName }}</h3>
                  <p>{{ item.roomTypeName }} × {{ item.quantity }}间</p>
                  <p class="date-range">{{ item.checkInDate }} 至 {{ item.checkOutDate }}（{{ item.nights }}晚）</p>
                </div>
              </div>
            </template>
            <div class="order-price">
              <span class="total">总计：¥{{ item.totalPrice }}</span>
            </div>
          </div>
          <div class="order-footer">
            <template v-if="item.type === 'attraction'">
              <el-button v-if="item.status === 'pending'" @click="handleCancelAttraction(item.id)">取消订单</el-button>
              <el-button v-if="item.status === 'pending'" type="primary" @click="handlePayAttraction(item.id)">立即支付</el-button>
              <el-button
                v-if="item.status === 'paid' && item.refundStatus !== 'applying' && item.refundStatus !== 'refunded' && item.paymentStatus !== 'refunded'"
                type="warning"
                @click="handleApplyRefund(item)"
              >申请退款</el-button>
              <el-button v-if="item.status === 'paid' && item.refundStatus !== 'applying'" type="success" @click="handleComplete(item.id)">确认完成</el-button>
              <el-button type="primary" text @click="viewOrderDetail(item)">查看详情</el-button>
            </template>
            <template v-else>
              <el-button v-if="item.status === 'pending'" @click="handleCancelHotel(item.id)">取消订单</el-button>
              <el-button v-if="item.status === 'pending'" type="primary" @click="handlePayHotel(item.id)">立即支付</el-button>
              <el-button
                v-if="item.status === 'paid' && item.refundStatus !== 'applying' && item.refundStatus !== 'refunded' && item.paymentStatus !== 'refunded'"
                type="warning"
                @click="handleApplyHotelRefund(item.id)"
              >申请退款</el-button>
              <el-button type="primary" text @click="viewOrderDetail(item)">查看详情</el-button>
            </template>
          </div>
        </div>
      </div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { getMyOrders, cancelOrder, payOrder, completeOrder, applyRefund, type OrderItem } from '@/api/order'
import { getMyHotelOrders, payHotelOrder, cancelHotelOrder, applyHotelOrderRefund, type HotelOrderItem } from '@/api/hotelOrder'
import { formatDateTime } from '@/utils/format'

type UnifiedOrder = (OrderItem & { type: 'attraction' }) | (HotelOrderItem & { type: 'hotel' })

const router = useRouter()
const activeStatus = ref('all')
const orders = ref<UnifiedOrder[]>([])
const loading = ref(false)

const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    pending: 'warning',
    paid: 'success',
    completed: 'info',
    cancelled: 'danger'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    pending: '待支付',
    paid: '已支付',
    completed: '已完成',
    cancelled: '已取消'
  }
  return map[status] || status
}

const loadOrders = async () => {
  try {
    loading.value = true
    const statusParam = activeStatus.value === 'refunded' ? 'refunded' : activeStatus.value
    const hotelStatusParam = activeStatus.value === 'refunded' ? 'refunded' : activeStatus.value
    const [attractionRes, hotelRes] = await Promise.all([
      getMyOrders(statusParam),
      getMyHotelOrders(hotelStatusParam)
    ])
    let attractionList: (OrderItem & { type: 'attraction' })[] = ((attractionRes as any).data || []).map(
      (o: OrderItem) => ({ ...o, type: 'attraction' as const })
    )
    let hotelList: (HotelOrderItem & { type: 'hotel' })[] = ((hotelRes as any).data || []).map(
      (o: HotelOrderItem) => ({ ...o, type: 'hotel' as const })
    )

    // 前端二次过滤，确保仅显示符合当前分类的订单
    const filterByStatus = (list: UnifiedOrder[]) => {
      if (activeStatus.value === 'all') return list
      if (activeStatus.value === 'refunded') {
        return list.filter((o) => o.paymentStatus === 'refunded' || (o as OrderItem & { refundStatus?: string }).refundStatus === 'refunded')
      }
      return list.filter((o) => o.status === activeStatus.value)
    }

    if (activeStatus.value === 'refunded') {
      attractionList = filterByStatus(attractionList) as (OrderItem & { type: 'attraction' })[]
      hotelList = filterByStatus(hotelList) as (HotelOrderItem & { type: 'hotel' })[]
    } else {
      attractionList = filterByStatus(attractionList) as (OrderItem & { type: 'attraction' })[]
      hotelList = filterByStatus(hotelList) as (HotelOrderItem & { type: 'hotel' })[]
    }

    let merged: UnifiedOrder[] = [...attractionList, ...hotelList]
    merged.sort((a, b) => {
      const ta = new Date(a.createTime).getTime()
      const tb = new Date(b.createTime).getTime()
      return tb - ta
    })
    orders.value = merged
  } catch (err: any) {
    ElMessage.error(err.message || '加载订单失败')
    orders.value = []
  } finally {
    loading.value = false
  }
}

const handleApplyRefund = async (order: OrderItem & { type: 'attraction' }) => {
  try {
    await ElMessageBox.confirm(
      `确定要为订单 ${order.orderNo} 申请退款吗？提交后需等待管理员审核。`,
      '申请退款',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await applyRefund(order.id)
    ElMessage.success('退款申请已提交，请等待审核')
    await loadOrders()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('申请失败')
  }
}

const handleCancelAttraction = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    await cancelOrder(id)
    ElMessage.success('已取消订单')
    await loadOrders()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('取消失败')
  }
}

const handlePayAttraction = async (id: number) => {
  try {
    await payOrder(id)
    ElMessage.success('支付成功（模拟）')
    await loadOrders()
  } catch (err: any) {
    ElMessage.error(err.message || '支付失败')
  }
}

const handleComplete = async (id: number) => {
  try {
    await completeOrder(id)
    ElMessage.success('已确认完成')
    await loadOrders()
  } catch (err: any) {
    ElMessage.error(err.message || '操作失败')
  }
}

const handleCancelHotel = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定取消该订单？', '提示', { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' })
    await cancelHotelOrder(id)
    ElMessage.success('已取消')
    await loadOrders()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('取消失败')
  }
}

const handlePayHotel = async (id: number) => {
  try {
    await payHotelOrder(id)
    ElMessage.success('支付成功')
    await loadOrders()
  } catch (e: any) {
    ElMessage.error(e.message || '支付失败')
  }
}

const handleApplyHotelRefund = async (id: number) => {
  try {
    await ElMessageBox.confirm(
      '确定要为该酒店订单申请退款吗？提交后需等待管理员审核。',
      '申请退款',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await applyHotelOrderRefund(id)
    ElMessage.success('退款申请已提交，请等待审核')
    await loadOrders()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('申请失败')
  }
}

const viewOrderDetail = (item: UnifiedOrder) => {
  if (item.type === 'attraction') {
    router.push(`/attraction/${item.attractionId}`)
  } else {
    router.push(`/hotel/${item.hotelId}`)
  }
}

watch(activeStatus, loadOrders)

onMounted(() => {
  loadOrders()
})
</script>

<style scoped lang="scss">
.orders-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;

  h1 {
    font-size: 32px;
    color: #303133;
  }
}

.filter-tabs {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
}

.loading-wrap {
  padding: 60px 0;
  text-align: center;
  color: #909399;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.empty-state {
  padding: 100px 0;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

  .order-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 1px solid #ebeef5;

    .header-tags {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      align-items: center;
    }

    .order-info {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      gap: 10px;

      .order-no {
        font-weight: bold;
        color: #303133;
      }

      .order-time {
        color: #909399;
        font-size: 14px;
      }
    }
  }

  .order-content {
    display: flex;
    justify-content: space-between;
    margin-bottom: 20px;

    .attraction-info {
      display: flex;
      gap: 15px;

      img {
        width: 120px;
        height: 120px;
        border-radius: 8px;
        object-fit: cover;
      }

      .info-text {
        &.hotel-info img {
          display: none;
        }

        h3 {
          font-size: 18px;
          color: #303133;
          margin-bottom: 10px;
        }

        p {
          color: #909399;
          font-size: 14px;
          margin-bottom: 5px;
        }

        .date-range {
          color: #909399;
        }
      }
    }

    .order-price {
      display: flex;
      align-items: center;

      .total {
        font-size: 20px;
        font-weight: bold;
        color: var(--el-color-primary);
      }
    }
  }

  .order-footer {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    padding-top: 15px;
    border-top: 1px solid #ebeef5;
  }
}
</style>
