<template>
  <div class="favorites-container">
      <div class="page-header">
        <h1>我的收藏</h1>
        <p>查看您收藏的景点，勾选后点击「路线规划」智能规划旅游路线</p>
      </div>

      <div v-if="favorites.length === 0" class="empty-state">
        <el-empty description="还没有收藏任何景点">
          <el-button type="primary" @click="$router.push('/attractions')">去逛逛</el-button>
        </el-empty>
      </div>

      <div v-else v-loading="loading">
        <div class="plan-toolbar">
          <el-button type="primary" :disabled="selectedIds.length < 2" @click="goToRoutePlan">
            <el-icon><Location /></el-icon>
            路线规划{{ selectedIds.length > 0 ? ` (已选${selectedIds.length}个)` : '' }}
          </el-button>
          <el-button v-if="selectedIds.length > 0" text @click="selectedIds = []">清除选择</el-button>
        </div>
        <div class="favorites-grid">
          <div v-for="item in favorites" :key="item.id" class="favorite-card" :class="{ selected: isSelected(item.attractionId) }">
            <div class="card-checkbox" @click.stop="toggleSelect(item.attractionId)">
              <el-checkbox :model-value="isSelected(item.attractionId)" />
            </div>
            <div class="card-image" @click="$router.push(`/attraction/${item.attractionId}`)">
              <img :src="item.attractionImage" :alt="item.attractionName" />
            </div>
            <div class="card-content">
              <h3 @click="$router.push(`/attraction/${item.attractionId}`)">{{ item.attractionName }}</h3>
              <p class="location">{{ item.attractionLocation }}</p>
              <div class="card-footer">
                <span class="price">{{ (item.attractionPrice == null || item.attractionPrice === 0 || item.attractionPrice === '0') ? '免费' : `¥${item.attractionPrice}` }}</span>
                <el-button type="danger" text @click="handleRemoveFavorite(item.attractionId)">
                  取消收藏
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location } from '@element-plus/icons-vue'
import { getMyFavorites, removeFavorite, type FavoriteItem } from '@/api/favorite'

const router = useRouter()
const favorites = ref<FavoriteItem[]>([])
const loading = ref(false)
const selectedIds = ref<number[]>([])

function isSelected(attractionId: number) {
  return selectedIds.value.includes(attractionId)
}

function toggleSelect(attractionId: number) {
  const idx = selectedIds.value.indexOf(attractionId)
  if (idx >= 0) {
    selectedIds.value = selectedIds.value.filter((id) => id !== attractionId)
  } else {
    selectedIds.value = [...selectedIds.value, attractionId]
  }
}

function goToRoutePlan() {
  if (selectedIds.value.length < 2) {
    ElMessage.warning('请至少选择2个景点')
    return
  }
  router.push({
    path: '/plan/route',
    query: { ids: selectedIds.value.join(',') }
  })
}

const loadFavorites = async () => {
  try {
    loading.value = true
    const res = await getMyFavorites()
    favorites.value = res.data || []
  } catch (error: any) {
    ElMessage.error(error.message || '加载收藏失败')
  } finally {
    loading.value = false
  }
}

const handleRemoveFavorite = async (attractionId: number) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏该景点吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await removeFavorite(attractionId)
    await loadFavorites()
    ElMessage.success('已取消收藏')
  } catch {
    // 用户取消或错误已在拦截器提示
  }
}

onMounted(() => {
  loadFavorites()
})
</script>

<style scoped lang="scss">
.favorites-container {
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

.empty-state {
  padding: 100px 0;
}

.plan-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.favorite-card {
  position: relative;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;

  &.selected {
    outline: 2px solid var(--el-color-primary);
  }

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  }

  .card-checkbox {
    position: absolute;
    top: 12px;
    left: 12px;
    z-index: 2;
    background: rgba(255, 255, 255, 0.9);
    border-radius: 4px;
    padding: 4px;
  }

  .card-image {
    width: 100%;
    height: 200px;
    overflow: hidden;
    cursor: pointer;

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
    padding: 20px;

    h3 {
      font-size: 18px;
      color: #303133;
      margin-bottom: 10px;
      cursor: pointer;

      &:hover {
        color: var(--el-color-primary);
      }
    }

    .location {
      color: #909399;
      font-size: 14px;
      margin-bottom: 15px;
    }

    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .price {
        font-size: 20px;
        font-weight: bold;
        color: var(--el-color-primary);
      }
    }
  }
}
</style>
