<template>
  <div class="attractions-container">
      <div class="page-header">
        <h1>景点列表</h1>
        <p>探索世界各地的美丽景点</p>
      </div>

      <!-- 筛选栏 -->
      <div class="filter-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索景点名称"
          clearable
          style="width: 300px"
          @input="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="selectedCategory" placeholder="分类" style="width: 200px">
          <el-option label="全部景点" value="all" />
          <el-option label="自然风光" value="nature" />
          <el-option label="历史文化" value="history" />
          <el-option label="主题乐园" value="theme" />
          <el-option label="海滨度假" value="beach" />
        </el-select>
        <el-select v-model="sortBy" placeholder="排序" style="width: 200px">
          <el-option label="全部" value="default" />
          <el-option label="价格从低到高" value="price_asc" />
          <el-option label="价格从高到低" value="price_desc" />
          <el-option label="销量最高" value="sales_desc" />
          <el-option label="距离从近到远" value="distance_asc" />
          <el-option label="距离从远到近" value="distance_desc" />
        </el-select>
        <div class="place-search">
          <el-input
            v-model="placeSearchKeyword"
            :placeholder="userPosition ? '' : '输入城市或地点名称定位'"
            :class="{ 'is-located': userPosition }"
            clearable
            style="width: 260px"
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

      <!-- 景点列表 -->
      <div v-loading="loading" class="attractions-list">
        <div
          v-for="attraction in attractions"
          :key="attraction.id"
          class="attraction-item"
          @click="$router.push(`/attraction/${attraction.id}`)"
        >
          <div class="item-image">
            <img :src="getImageUrl(attraction.image)" :alt="attraction.name" />
          </div>
          <div class="item-content">
            <h3>{{ attraction.name }}</h3>
            <p class="location">
              <el-icon><Location /></el-icon>
              {{ attraction.location }}
            </p>
            <p class="description">{{ attraction.description || '-' }}</p>
            <div class="item-footer">
              <span class="sales">已售 {{ attraction.sales || 0 }}</span>
              <el-button type="primary">查看详情</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[12, 24, 36, 48]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { Search, Location } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getAttractionList, type AttractionItem } from '@/api/attraction'

const searchKeyword = ref('')
const selectedCategory = ref('')
const sortBy = ref('')
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const attractions = ref<AttractionItem[]>([])
const loading = ref(false)
const userPosition = ref<{ lat: number; lng: number } | null>(null)
const positionLabel = ref('')
const locating = ref(false)
const locateError = ref('')
const placeSearchKeyword = ref('')
const placeSearching = ref(false)

function getImageUrl(url: string | undefined) {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return url.startsWith('/') ? `${import.meta.env.VITE_API_BASE || '/api'}${url}` : url
}

const nominatimHeaders = {
  'Accept-Language': 'zh-CN,zh',
  'User-Agent': 'TravelWebsite/1.0 (attraction-distance-feature)'
}

const ADDRESS_KEYS = ['province', 'state', 'city', 'town', 'village', 'county', 'district', 'municipality', 'region']

function formatAddressFromDetails(addr: Record<string, string>): string {
  const parts: string[] = []
  for (const key of ADDRESS_KEYS) {
    const v = addr[key]
    if (v && !parts.includes(v)) parts.push(v)
  }
  if (addr.country && !parts.includes(addr.country)) parts.push(addr.country)
  return parts.length > 0 ? parts.join('') : ''
}

function truncateAddress(full: string, maxLen = 12): string {
  if (!full) return ''
  if (full.length <= maxLen) return full
  const matches = full.match(/[^\s,，]+[省市区县村乡镇]/g)
  const lastPart = matches ? matches[matches.length - 1] : full.split(/[,，]/)[0]?.trim() || full.slice(-8)
  return '…' + lastPart
}

async function reverseGeocodeFromNominatim(lat: number, lng: number): Promise<string> {
  const url = `https://nominatim.openstreetmap.org/reverse?lat=${lat}&lon=${lng}&format=json&addressdetails=1`
  const res = await fetch(url, { headers: nominatimHeaders })
  const data = await res.json()
  if (data?.address && typeof data.address === 'object') {
    const formatted = formatAddressFromDetails(data.address)
    if (formatted) return formatted
  }
  if (data?.display_name) return data.display_name
  return ''
}

async function reverseGeocodeFromBigDataCloud(lat: number, lng: number): Promise<string> {
  const url = `https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=${lat}&longitude=${lng}&localityLanguage=zh`
  const res = await fetch(url)
  const data = await res.json()
  if (!data) return ''
  const parts: string[] = []
  if (data.principalSubdivision) parts.push(data.principalSubdivision)
  if (data.city) parts.push(data.city)
  else if (data.locality) parts.push(data.locality)
  if (parts.length > 0) return parts.join('')
  if (data.countryName) return data.countryName
  return ''
}

async function reverseGeocodeFromMapsCo(lat: number, lng: number): Promise<string> {
  const url = `https://geocode.maps.co/reverse?lat=${lat}&lon=${lng}&accept-language=zh`
  const res = await fetch(url, { headers: { 'User-Agent': nominatimHeaders['User-Agent'] } })
  const data = await res.json()
  if (data?.address) {
    const addr = data.address
    const parts: string[] = []
    if (addr.state) parts.push(addr.state)
    if (addr.city || addr.town || addr.village) parts.push(addr.city || addr.town || addr.village)
    if (parts.length > 0) return parts.join('')
  }
  if (data?.display_name) return data.display_name
  return ''
}

async function reverseGeocode(lat: number, lng: number): Promise<string> {
  const sources = [
    () => reverseGeocodeFromNominatim(lat, lng),
    () => reverseGeocodeFromMapsCo(lat, lng),
    () => reverseGeocodeFromBigDataCloud(lat, lng)
  ]
  for (const fn of sources) {
    try {
      const result = await fn()
      if (result) return truncateAddress(result)
    } catch {}
  }
  return ''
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

async function loadAttractions() {
  loading.value = true
  try {
    const res = await getAttractionList({
      keyword: searchKeyword.value || undefined,
      category: !selectedCategory.value || selectedCategory.value === 'all' ? undefined : selectedCategory.value
    })
    let list: AttractionItem[] = Array.isArray((res as any).data) ? (res as any).data : []
    if (!sortBy.value || sortBy.value === 'default') {
      // 全部：不排序，使用 API 默认顺序（按销量）
    } else if (sortBy.value === 'price_asc') {
      list = [...list].sort((a, b) => (a.price ?? 0) - (b.price ?? 0))
    } else if (sortBy.value === 'price_desc') {
      list = [...list].sort((a, b) => (b.price ?? 0) - (a.price ?? 0))
    } else if (sortBy.value === 'sales_desc') {
      list = [...list].sort((a, b) => (b.sales ?? 0) - (a.sales ?? 0))
    } else if ((sortBy.value === 'distance_asc' || sortBy.value === 'distance_desc') && userPosition.value) {
      list = [...list].sort((a, b) => {
        const distA = a.latitude != null && a.longitude != null
          ? calcDistance(userPosition!.value!.lat, userPosition!.value!.lng, a.latitude, a.longitude)
          : Infinity
        const distB = b.latitude != null && b.longitude != null
          ? calcDistance(userPosition!.value!.lat, userPosition!.value!.lng, b.latitude, b.longitude)
          : Infinity
        return sortBy.value === 'distance_asc' ? distA - distB : distB - distA
      })
    } else if (sortBy.value === 'distance_asc' || sortBy.value === 'distance_desc') {
      ElMessage.warning('请先点击「定位当前位置」获取您的位置后，再使用距离排序')
    }
    total.value = list.length
    const start = (currentPage.value - 1) * pageSize.value
    attractions.value = list.slice(start, start + pageSize.value)
  } catch (e: any) {
    ElMessage.error(e.message || '加载景点失败')
    attractions.value = []
  } finally {
    loading.value = false
  }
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
      const { latitude, longitude } = pos.coords
      userPosition.value = { lat: latitude, lng: longitude }
      locating.value = false
      positionLabel.value = await reverseGeocode(latitude, longitude)
      placeSearchKeyword.value = positionLabel.value || '定位成功'
      currentPage.value = 1
      loadAttractions()
      ElMessage.success('定位成功')
    },
    (err) => {
      locating.value = false
      const code = err.code
      const msg =
        code === 1
          ? '定位被拒绝，请在浏览器中允许位置权限'
          : code === 2
            ? '无法获取位置，请检查：1) 浏览器/系统定位服务已开启 2) 网络连接正常 3) 若使用 VPN 可尝试关闭'
            : code === 3
              ? '定位超时，请稍后重试'
              : err.message || '定位失败'
      locateError.value = msg
      ElMessage.error(msg)
    },
    {
      enableHighAccuracy: false,
      timeout: 15000,
      maximumAge: 60000
    }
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
      positionLabel.value = result.label
      placeSearchKeyword.value = truncateAddress(result.label)
      currentPage.value = 1
      loadAttractions()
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

const handleSearch = () => {
  currentPage.value = 1
  loadAttractions()
}

const handleSizeChange = () => {
  currentPage.value = 1
  loadAttractions()
}

const handlePageChange = () => {
  loadAttractions()
}

watch([searchKeyword, selectedCategory, sortBy], () => {
  currentPage.value = 1
  loadAttractions()
})

watch(placeSearchKeyword, (val) => {
  if (!val && userPosition.value) {
    userPosition.value = null
    positionLabel.value = ''
  }
})

onMounted(() => {
  loadAttractions()
})
</script>

<style scoped lang="scss">
.attractions-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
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
    color: #909399;
    font-size: 16px;
  }
}

.filter-bar {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 30px;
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

.attractions-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.attraction-item {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s;
  display: flex;

  &:hover {
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
    transform: translateY(-2px);
  }

  .item-image {
    width: 300px;
    height: 200px;
    flex-shrink: 0;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .item-content {
    flex: 1;
    padding: 20px;
    display: flex;
    flex-direction: column;
    justify-content: space-between;

    h3 {
      font-size: 20px;
      color: #303133;
      margin-bottom: 10px;
    }

    .location {
      display: flex;
      align-items: center;
      gap: 5px;
      color: #909399;
      font-size: 14px;
      margin-bottom: 10px;
    }

    .description {
      color: #606266;
      font-size: 14px;
      line-height: 1.6;
      margin-bottom: 15px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
    }

      .item-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .sales {
        color: #909399;
        font-size: 14px;
      }
    }
  }
}

.pagination {
  margin-top: 40px;
  display: flex;
  justify-content: center;
}
</style>
