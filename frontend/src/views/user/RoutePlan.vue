<template>
  <div class="route-plan">
    <div class="plan-header">
      <el-button text @click="$router.push('/favorites')">
        <el-icon><ArrowLeft /></el-icon>
        返回收藏
      </el-button>
      <h1>路线规划</h1>
      <p v-if="waypoints.length">已为您优化参观顺序，预计总行程约 {{ totalDistanceKm }} 公里</p>
    </div>

    <div v-loading="loading" class="plan-content">
      <template v-if="error">
        <el-alert type="error" :title="error" show-icon />
      </template>
      <template v-else-if="waypoints.length > 0">
        <div class="plan-layout">
          <div class="route-list">
            <h3>建议参观顺序</h3>
            <div
              v-for="wp in waypoints"
              :key="wp.attractionId"
              class="waypoint-item"
              @click="focusMarker(wp)"
            >
              <span class="order">{{ wp.order }}</span>
              <div class="info">
                <div class="name">{{ wp.name }}</div>
                <div class="location">{{ wp.location }}</div>
              </div>
            </div>
          </div>
          <div ref="mapContainer" class="map-container" />
        </div>
      </template>
      <el-empty v-else-if="!loading && ids.length < 2" description="请从收藏中选择至少2个景点">
        <el-button type="primary" @click="$router.push('/favorites')">去选择</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, onBeforeUnmount, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { optimizeRoute, type Waypoint } from '@/api/plan'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

// 使用完整 URL 的自定义图标，避免 Vite 打包后默认图标路径 404
const defaultIcon = L.icon({
  iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
  iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
  shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  popupAnchor: [1, -34],
  shadowSize: [41, 41]
})

const route = useRoute()
const mapContainer = ref<HTMLElement | null>(null)
const loading = ref(false)
const waypoints = ref<Waypoint[]>([])
const totalDistanceKm = ref(0)
const error = ref('')
let map: L.Map | null = null
let markers: L.Marker[] = []
let polyline: L.Polyline | null = null

const ids = ref<number[]>([])

function parseIds() {
  const q = route.query.ids as string
  if (!q) return []
  return q
    .split(',')
    .map((s) => parseInt(s.trim(), 10))
    .filter((n) => !isNaN(n))
}

async function loadPlan() {
  ids.value = parseIds()
  if (ids.value.length < 2) {
    error.value = '请从收藏中选择至少2个景点进行规划'
    return
  }
  loading.value = true
  error.value = ''
  try {
    const res = await optimizeRoute(ids.value)
    const data = (res as any).data
    waypoints.value = data?.waypoints ?? []
    totalDistanceKm.value = data?.totalDistanceKm ?? 0
    await nextTick()
    await initMap()
  } catch (e: any) {
    error.value = e.message || '规划失败'
  } finally {
    loading.value = false
  }
}

async function initMap() {
  if (!mapContainer.value || waypoints.value.length === 0) return
  if (map) {
    map.remove()
    map = null
    markers = []
    polyline = null
  }
  const points: [number, number][] = waypoints.value
    .filter((w) => w.latitude != null && w.longitude != null)
    .map((w) => [w.latitude as number, w.longitude as number])
  if (points.length === 0) return
  const bounds = L.latLngBounds(points)
  map = L.map(mapContainer.value, { preferCanvas: false }).fitBounds(bounds, { padding: [50, 50], maxZoom: 14 })
  L.tileLayer('https://wprd0{s}.is.autonavi.com/appmaptile?lang=zh_cn&size=1&style=7&x={x}&y={y}&z={z}', {
    subdomains: ['1', '2', '3', '4'],
    attribution: '© 高德地图'
  }).addTo(map)

  waypoints.value.forEach((wp) => {
    if (wp.latitude == null || wp.longitude == null) return
    const marker = L.marker([wp.latitude, wp.longitude], { icon: defaultIcon })
      .addTo(map!)
      .bindPopup(`<b>${wp.order}. ${wp.name}</b><br>${wp.location}`)
    markers.push(marker)
  })

  polyline = L.polyline(points, {
    color: '#409eff',
    weight: 4
  }).addTo(map!)

  setTimeout(() => {
    map?.invalidateSize()
    map?.fitBounds(bounds, { padding: [50, 50], maxZoom: 14 })
  }, 100)
}

function focusMarker(wp: Waypoint) {
  const m = markers[wp.order - 1]
  if (m && map) {
    map.setView([wp.latitude, wp.longitude], 14)
    m.openPopup()
  }
}

onMounted(() => {
  loadPlan()
})

watch(
  () => route.query.ids,
  () => {
    loadPlan()
  }
)

onBeforeUnmount(() => {
  if (map) {
    map.remove()
    map = null
    markers = []
    polyline = null
  }
})
</script>

<style scoped lang="scss">
.route-plan {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.plan-header {
  margin-bottom: 24px;

  h1 {
    font-size: 28px;
    color: #303133;
    margin: 12px 0 8px;
  }

  p {
    color: #909399;
    font-size: 14px;
  }
}

.plan-content {
  min-height: 400px;
}

.plan-layout {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 24px;
  min-height: 500px;
}

.route-list {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  height: fit-content;

  h3 {
    font-size: 16px;
    margin-bottom: 16px;
    color: #303133;
  }
}

.waypoint-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background 0.2s;

  &:last-child {
    border-bottom: none;
  }

  &:hover {
    background: #f5f7fa;
  }

  .order {
    flex-shrink: 0;
    width: 28px;
    height: 28px;
    line-height: 28px;
    text-align: center;
    background: var(--el-color-primary);
    color: #fff;
    border-radius: 50%;
    font-weight: bold;
    font-size: 14px;
  }

  .info {
    flex: 1;
    min-width: 0;

    .name {
      font-weight: 500;
      color: #303133;
    }

    .location {
      font-size: 12px;
      color: #909399;
      margin-top: 4px;
    }
  }
}

.map-container {
  width: 100%;
  min-height: 480px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

@media (max-width: 768px) {
  .plan-layout {
    grid-template-columns: 1fr;
  }

  .route-list {
    order: 2;
  }

  .map-container {
    order: 1;
    min-height: 300px;
  }
}
</style>
