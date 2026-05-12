<template>
  <div class="hotels-container">
    <div class="page-header">
      <h1>酒店预订</h1>
      <p>精选优质酒店，畅享舒适旅程</p>
    </div>

    <!-- 搜索与定位 -->
    <div class="filter-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索酒店名称或地址"
        clearable
        style="width: 280px"
        @input="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-select v-model="sortBy" placeholder="排序" style="width: 180px" @change="applySort">
        <el-option label="全部" value="default" />
        <el-option label="距离从近到远" value="distance_asc" />
        <el-option label="距离从远到近" value="distance_desc" />
      </el-select>
      <div class="place-search">
        <el-input
          v-model="placeSearchKeyword"
          :placeholder="userPosition ? '' : '输入城市或地点定位'"
          :class="{ 'is-located': userPosition }"
          clearable
          style="width: 240px"
          @keyup.enter="handlePlaceSearch"
        >
          <template #prefix>
            <el-button
              :loading="locating"
              :type="userPosition ? 'success' : 'default'"
              link
              class="locate-btn"
              @click="handleLocate"
            >
              <el-icon><Location /></el-icon>
              定位
            </el-button>
          </template>
          <template #append>
            <el-button :loading="placeSearching" @click="handlePlaceSearch">搜索</el-button>
          </template>
        </el-input>
      </div>
      <span v-if="locateError" class="locate-error">{{ locateError }}</span>
    </div>

    <div v-loading="loading" class="hotels-grid">
      <div
        v-for="hotel in hotels"
        :key="hotel.id"
        class="hotel-card"
        @click="$router.push(`/hotel/${hotel.id}`)"
      >
        <div class="card-image">
          <img :src="getImageUrl(hotel.image)" :alt="hotel.name" />
        </div>
        <div class="card-content">
          <h3>{{ hotel.name }}</h3>
          <p class="location">
            <el-icon><Location /></el-icon>
            {{ hotel.location || hotel.address || '-' }}
          </p>
          <el-button type="primary" class="btn-book">选择房型</el-button>
        </div>
      </div>
    </div>

    <el-empty v-if="!loading && hotels.length === 0" description="暂无酒店，敬请期待" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Location, Search } from '@element-plus/icons-vue'
import { getHotelList, type HotelItem } from '@/api/hotel'

const loading = ref(false)
const hotels = ref<HotelItem[]>([])
const searchKeyword = ref('')
const sortBy = ref('')
const userPosition = ref<{ lat: number; lng: number } | null>(null)
const placeSearchKeyword = ref('')
const locating = ref(false)
const placeSearching = ref(false)
const locateError = ref('')

const nominatimHeaders = {
  'Accept-Language': 'zh-CN,zh',
  'User-Agent': 'TravelWebsite/1.0 (hotel-distance-feature)'
}

function calcDistance(lat1: number, lng1: number, lat2: number, lng2: number): number {
  const R = 6371
  const dLat = ((lat2 - lat1) * Math.PI) / 180
  const dLng = ((lng2 - lng1) * Math.PI) / 180
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos((lat1 * Math.PI) / 180) * Math.cos((lat2 * Math.PI) / 180) * Math.sin(dLng / 2) ** 2
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
  return R * c
}

async function forwardGeocode(query: string): Promise<{ lat: number; lng: number; label: string } | null> {
  try {
    const res = await fetch(
      `https://nominatim.openstreetmap.org/search?q=${encodeURIComponent(query)}&format=json&limit=1`,
      { headers: nominatimHeaders }
    )
    const data = await res.json()
    const item = Array.isArray(data) ? data[0] : null
    if (!item) return null
    return {
      lat: parseFloat(item.lat),
      lng: parseFloat(item.lon),
      label: item.display_name || query
    }
  } catch {
    return null
  }
}

function getImageUrl(url: string | undefined) {
  if (!url) return 'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=400'
  if (url.startsWith('http')) return url
  return url.startsWith('/') ? `${import.meta.env.VITE_API_BASE || '/api'}${url}` : url
}

function applySort() {
  const list = [...hotels.value]
  if (!sortBy.value || sortBy.value === 'default') return
  if ((sortBy.value === 'distance_asc' || sortBy.value === 'distance_desc') && userPosition.value) {
    list.sort((a, b) => {
      const distA = a.latitude != null && a.longitude != null
        ? calcDistance(userPosition!.value!.lat, userPosition!.value!.lng, a.latitude, a.longitude)
        : Infinity
      const distB = b.latitude != null && b.longitude != null
        ? calcDistance(userPosition!.value!.lat, userPosition!.value!.lng, b.latitude, b.longitude)
        : Infinity
      return sortBy.value === 'distance_asc' ? distA - distB : distB - distA
    })
    hotels.value = list
  } else if (sortBy.value === 'distance_asc' || sortBy.value === 'distance_desc') {
    ElMessage.warning('请先点击「定位」或搜索地点获取参考位置后，再使用距离排序')
  }
}

async function loadHotels() {
  loading.value = true
  try {
    const res = await getHotelList({
      keyword: searchKeyword.value?.trim() || undefined
    })
    const data = (res as any).data
    hotels.value = Array.isArray(data) ? data : []
    applySort()
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
    hotels.value = []
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  loadHotels()
}

function handleLocate() {
  locateError.value = ''
  if (!navigator.geolocation) {
    locateError.value = '您的浏览器不支持定位功能'
    ElMessage.error(locateError.value)
    return
  }
  locating.value = true
  navigator.geolocation.getCurrentPosition(
    async (pos) => {
      userPosition.value = { lat: pos.coords.latitude, lng: pos.coords.longitude }
      locating.value = false
      placeSearchKeyword.value = '当前位置'
      loadHotels()
      ElMessage.success('定位成功')
    },
    (err) => {
      locating.value = false
      locateError.value =
        err.code === 1
          ? '定位被拒绝，请在浏览器中允许位置权限'
          : err.code === 2
            ? '无法获取位置，请检查定位服务与网络'
            : err.code === 3
              ? '定位超时'
              : err.message || '定位失败'
      ElMessage.error(locateError.value)
    },
    { enableHighAccuracy: false, timeout: 15000, maximumAge: 60000 }
  )
}

async function handlePlaceSearch() {
  const q = placeSearchKeyword.value?.trim()
  if (!q) {
    ElMessage.warning('请输入要搜索的地点')
    return
  }
  placeSearching.value = true
  locateError.value = ''
  try {
    const result = await forwardGeocode(q)
    if (result) {
      userPosition.value = { lat: result.lat, lng: result.lng }
      placeSearchKeyword.value = result.label.length > 20 ? result.label.slice(0, 20) + '…' : result.label
      loadHotels()
      ElMessage.success(`已定位到：${result.label}`)
    } else {
      ElMessage.error('未找到该地点，请换一个关键词重试')
    }
  } catch (e: any) {
    ElMessage.error(e.message || '地点搜索失败')
  } finally {
    placeSearching.value = false
  }
}

watch(placeSearchKeyword, (val) => {
  if (!val && userPosition.value) {
    userPosition.value = null
  }
})

onMounted(() => loadHotels())
</script>

<style scoped lang="scss">
.hotels-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  flex-wrap: wrap;

  .place-search {
    .locate-btn {
      padding: 0 8px;
      margin: 0 -8px 0 0;
    }
    :deep(.el-input-group__prepend) {
      padding: 0 4px 0 8px;
    }
    :deep(.el-input-group__append) {
      padding: 0;
      .el-button {
        margin: 0;
        border-radius: 0 4px 4px 0;
      }
    }
    :deep(.el-input.is-located input) {
      color: #909399;
      font-style: italic;
    }
  }

  .locate-error {
    color: var(--el-color-danger);
    font-size: 13px;
  }
}

.page-header {
  text-align: center;
  margin-bottom: 40px;

  h1 {
    font-size: 32px;
    color: #303133;
    margin-bottom: 10px;
  }

  p {
    font-size: 16px;
    color: #909399;
  }
}

.hotels-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.hotel-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  }

  .card-image {
    width: 100%;
    height: 200px;
    overflow: hidden;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .card-content {
    padding: 16px;

    h3 {
      font-size: 18px;
      margin-bottom: 8px;
      color: #303133;
    }

    .location {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 14px;
      color: #909399;
      margin-bottom: 12px;
    }

    .btn-book {
      width: 100%;
    }
  }
}
</style>
