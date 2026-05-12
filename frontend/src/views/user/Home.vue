<template>
  <div class="home-container">
      <!-- 轮播图：门票预订数量排名前5的景点 -->
      <el-carousel v-if="banners.length" :interval="4000" type="card" height="400px" class="banner-carousel">
        <el-carousel-item v-for="(banner, index) in banners" :key="banner.attractionId || index">
          <div class="banner-item" :style="{ backgroundImage: `url(${banner.image})` }">
            <div class="banner-overlay">
              <h2>{{ banner.title || '热门景点' }}</h2>
              <p>{{ banner.description || '' }}</p>
              <el-button type="primary" size="large" @click="$router.push(`/attraction/${banner.attractionId}`)">
                立即查看
              </el-button>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>

      <!-- 热门景点 -->
      <div class="section">
        <div class="section-header">
          <h2 class="section-title">
            <el-icon><StarFilled /></el-icon>
            热门景点
          </h2>
          <el-button type="primary" text @click="$router.push('/attractions')">
            景点列表 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
        <div v-loading="attractionsLoading" class="attractions-grid">
          <div
            v-for="attraction in attractions"
            :key="attraction.id"
            class="attraction-card"
            @click="$router.push(`/attraction/${attraction.id}`)"
          >
            <div class="card-image">
              <img :src="getImageUrl(attraction.image)" :alt="attraction.name" />
            </div>
            <div class="card-content">
              <h3>{{ attraction.name }}</h3>
              <p class="location">
                <el-icon><Location /></el-icon>
                {{ attraction.location || '-' }}
              </p>
              <div class="card-footer">
                <span class="sales">已售 {{ attraction.sales || 0 }}</span>
                <el-rate :model-value="attraction.rating ?? 4.5" disabled show-score text-color="#ff9900" />
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { StarFilled, ArrowRight, Location } from '@element-plus/icons-vue'
import { getBanners, getAttractionList, type BannerItem, type AttractionItem } from '@/api/attraction'

const banners = ref<BannerItem[]>([])
const attractions = ref<AttractionItem[]>([])
const attractionsLoading = ref(false)

function getImageUrl(url: string | undefined) {
  if (!url) return ''
  if (url.startsWith('http')) return url
  return url.startsWith('/') ? `${import.meta.env.VITE_API_BASE || '/api'}${url}` : url
}

async function loadBanners() {
  try {
    const res = await getBanners()
    const data = (res as any).data
    banners.value = Array.isArray(data) ? data : []
  } catch (e: any) {
    ElMessage.error(e.message || '轮播图加载失败')
  }
}

async function loadAttractions() {
  attractionsLoading.value = true
  try {
    const res = await getAttractionList()
    const data = (res as any).data
    attractions.value = Array.isArray(data) ? data : []
  } catch (e: any) {
    ElMessage.error(e.message || '景点加载失败')
  } finally {
    attractionsLoading.value = false
  }
}

onMounted(() => {
  loadBanners()
  loadAttractions()
})
</script>

<style scoped lang="scss">
.home-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.banner-carousel {
  margin-bottom: 40px;
  border-radius: 12px;
  overflow: hidden;

  .banner-item {
    height: 100%;
    background-size: cover;
    background-position: center;
    position: relative;
    border-radius: 12px;

    .banner-overlay {
      position: absolute;
      bottom: 0;
      left: 0;
      right: 0;
      background: linear-gradient(to top, rgba(0, 0, 0, 0.7), transparent);
      padding: 40px;
      color: #fff;
      border-radius: 0 0 12px 12px;

      h2 {
        font-size: 32px;
        margin-bottom: 10px;
      }

      p {
        font-size: 18px;
        margin-bottom: 20px;
        opacity: 0.9;
      }
    }
  }
}

.section {
  margin-bottom: 60px;

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30px;

    .section-title {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 24px;
      color: #303133;
    }
  }
}

.attractions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 20px;
}

.attraction-card {
  background: #fff;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  }

  .card-image {
    position: relative;
    width: 100%;
    height: 160px;
    overflow: hidden;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.3s;
    }

    &:hover img {
      transform: scale(1.1);
    }
  }

  .card-content {
    padding: 14px;

    h3 {
      font-size: 16px;
      margin-bottom: 8px;
      color: #303133;
    }

    .location {
      display: flex;
      align-items: center;
      gap: 5px;
      color: #909399;
      font-size: 13px;
      margin-bottom: 10px;
    }

    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .sales {
        color: #909399;
        font-size: 12px;
      }

      .price {
        font-size: 20px;
        font-weight: bold;
        color: var(--el-color-primary);
      }
    }
  }
}
</style>
