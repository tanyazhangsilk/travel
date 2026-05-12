<template>
  <div class="hotel-detail-container">
    <el-empty v-if="!loading && !hotel" description="酒店不存在" />
    <div v-else-if="hotel" class="detail-content">
      <div class="detail-header">
        <div class="image-gallery">
          <el-image :src="getImageUrl(hotel.image)" fit="cover" class="main-image" />
        </div>
        <div class="basic-info">
          <h1>{{ hotel.name }}</h1>
          <p class="location">
            <el-icon><Location /></el-icon>
            {{ hotel.address || hotel.location || '-' }}
          </p>
          <div v-if="hotel.description" class="desc">{{ hotel.description }}</div>
        </div>
      </div>

      <div class="room-types-section">
        <h2>选择房型</h2>
        <div class="room-list">
          <div
            v-for="room in hotel.roomTypes"
            :key="room.id"
            class="room-card"
          >
            <div class="room-image">
              <el-image :src="getImageUrl(room.image)" fit="cover" />
            </div>
            <div class="room-info">
              <h3>{{ room.name }}</h3>
              <p v-if="room.description" class="room-desc">{{ room.description }}</p>
              <div class="room-price">
                <span class="price">¥{{ room.price }}</span>
                <span class="unit">/晚</span>
              </div>
              <el-button type="primary" @click="openBookDialog(room)">
                立即预订
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 预订弹窗 -->
    <el-dialog v-model="showBookDialog" title="预订房间" width="500px">
      <el-form :model="bookForm" label-width="100px">
        <el-form-item label="房型">
          <span>{{ selectedRoom?.name }} - ¥{{ selectedRoom?.price }}/晚</span>
        </el-form-item>
        <el-form-item label="入住日期" required>
          <el-date-picker
            v-model="bookForm.checkInDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择入住日期"
            :disabled-date="disablePastDate"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="退房日期" required>
          <el-date-picker
            v-model="bookForm.checkOutDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择退房日期"
            :disabled-date="disableBeforeCheckIn"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="房间数量">
          <el-input-number v-model="bookForm.quantity" :min="1" :max="5" />
        </el-form-item>
        <el-form-item v-if="totalNights > 0" label="预计总价">
          <span class="total-price">¥{{ estimatedTotal }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBookDialog = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitBook">
          确认预订
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location } from '@element-plus/icons-vue'
import { getHotelDetail, type HotelDetailItem, type RoomTypeItem } from '@/api/hotel'
import { createHotelOrder } from '@/api/hotelOrder'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const hotel = ref<HotelDetailItem | null>(null)
const showBookDialog = ref(false)
const selectedRoom = ref<RoomTypeItem | null>(null)
const submitting = ref(false)

const bookForm = ref({
  checkInDate: '',
  checkOutDate: '',
  quantity: 1
})

function getImageUrl(url: string | undefined) {
  if (!url) return 'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800'
  if (url.startsWith('http')) return url
  return url.startsWith('/') ? `${import.meta.env.VITE_API_BASE || '/api'}${url}` : url
}

const totalNights = computed(() => {
  const in_ = bookForm.value.checkInDate
  const out_ = bookForm.value.checkOutDate
  if (!in_ || !out_) return 0
  const d1 = new Date(in_)
  const d2 = new Date(out_)
  return Math.max(0, Math.ceil((d2.getTime() - d1.getTime()) / (24 * 60 * 60 * 1000)))
})

const estimatedTotal = computed(() => {
  const room = selectedRoom.value
  if (!room) return 0
  return (room.price * totalNights.value * (bookForm.value.quantity || 1)).toFixed(2)
})

function disablePastDate(date: Date) {
  return date < new Date(new Date().setHours(0, 0, 0, 0))
}

function disableBeforeCheckIn(date: Date) {
  const in_ = bookForm.value.checkInDate
  if (!in_) return true
  return date <= new Date(in_)
}

function openBookDialog(room: RoomTypeItem) {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push({ name: 'Login', query: { redirect: route.fullPath } })
    return
  }
  selectedRoom.value = room
  bookForm.value = { checkInDate: '', checkOutDate: '', quantity: 1 }
  showBookDialog.value = true
}

async function submitBook() {
  const hotelId = hotel.value?.id
  const roomId = selectedRoom.value?.id
  if (!hotelId || !roomId) return
  if (!bookForm.value.checkInDate || !bookForm.value.checkOutDate) {
    ElMessage.warning('请选择入住和退房日期')
    return
  }
  if (totalNights.value < 1) {
    ElMessage.warning('退房日期须晚于入住日期')
    return
  }
  submitting.value = true
  try {
    await createHotelOrder({
      hotelId,
      roomTypeId: roomId,
      checkInDate: bookForm.value.checkInDate,
      checkOutDate: bookForm.value.checkOutDate,
      quantity: bookForm.value.quantity
    })
    ElMessage.success('预订成功')
    showBookDialog.value = false
  } catch (e: any) {
    ElMessage.error(e.message || '预订失败')
  } finally {
    submitting.value = false
  }
}

async function loadDetail() {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const res = await getHotelDetail(id)
    hotel.value = (res as any).data
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => loadDetail())
</script>

<style scoped lang="scss">
.hotel-detail-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.detail-header {
  display: flex;
  gap: 24px;
  margin-bottom: 32px;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

  .image-gallery {
    width: 400px;
    flex-shrink: 0;

    .main-image {
      width: 100%;
      height: 280px;
    }
  }

  .basic-info {
    flex: 1;
    padding: 24px;

    h1 {
      font-size: 28px;
      margin-bottom: 12px;
    }

    .location {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #606266;
      margin-bottom: 16px;
    }

    .desc {
      color: #909399;
      line-height: 1.6;
    }
  }
}

.room-types-section {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

  h2 {
    font-size: 20px;
    margin-bottom: 20px;
  }
}

.room-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.room-card {
  display: flex;
  gap: 20px;
  padding: 16px;
  border: 1px solid #ebeef5;
  border-radius: 8px;

  .room-image {
    width: 160px;
    height: 120px;
    flex-shrink: 0;
    border-radius: 8px;
    overflow: hidden;

    .el-image {
      width: 100%;
      height: 100%;
    }
  }

  .room-info {
    flex: 1;

    h3 {
      font-size: 18px;
      margin-bottom: 8px;
    }

    .room-desc {
      color: #909399;
      font-size: 14px;
      margin-bottom: 8px;
    }

    .room-price {
      margin-bottom: 12px;

      .price {
        font-size: 22px;
        color: #f56c6c;
        font-weight: bold;
      }

      .unit {
        font-size: 14px;
        color: #909399;
      }
    }
  }
}

.total-price {
  font-size: 20px;
  color: #f56c6c;
  font-weight: bold;
}

@media (max-width: 768px) {
  .detail-header {
    flex-direction: column;

    .image-gallery {
      width: 100%;
    }
  }
}
</style>
