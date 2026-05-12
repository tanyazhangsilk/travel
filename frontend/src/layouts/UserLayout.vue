<template>
  <div class="user-layout">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/home')">
          <el-icon :size="30"><LocationFilled /></el-icon>
          <span class="logo-text">汤圆旅行</span>
        </div>
        
        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          class="nav-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/attractions">景点</el-menu-item>
          <el-menu-item index="/hotels">酒店</el-menu-item>
          <el-menu-item index="/announcements">公告</el-menu-item>
          <el-menu-item index="/service-center">服务中心</el-menu-item>
          <el-menu-item index="/forum">论坛</el-menu-item>
        </el-menu>

        <div class="user-actions">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown trigger="hover" @command="handleUserCommand">
              <span class="user-avatar-wrapper">
                <el-avatar :size="36" :src="navAvatarUrl">
                  {{ userStore.user?.username?.charAt(0) }}
                </el-avatar>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item command="favorites">我的收藏</el-dropdown-item>
                  <el-dropdown-item command="suggestions">意见反馈</el-dropdown-item>
                  <el-dropdown-item
                    v-if="userStore.user?.role === 'admin'"
                    command="admin"
                    divided
                  >
                    管理后台
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <div v-else class="login-buttons">
            <el-button type="primary" @click="$router.push('/login')">登录</el-button>
            <el-button @click="$router.push('/register')">注册</el-button>
          </div>
        </div>
      </div>
    </el-header>

    <!-- 主要内容区域 -->
    <el-main class="main-content">
      <router-view />
    </el-main>

    <!-- 底部 -->
    <el-footer class="footer">
      <div class="footer-content">
        <p>&copy; 2026 旅游网站. All rights reserved.</p>
      </div>
    </el-footer>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessageBox } from 'element-plus'
import {
  LocationFilled,
  User,
  Document,
  Star,
  ChatDotRound,
  Setting,
  SwitchButton
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/attraction')) return '/attractions'
  if (path.startsWith('/hotel')) return '/hotels'
  return path
})

const navAvatarUrl = computed(() => {
  const avatar = userStore.user?.avatar
  if (!avatar) return ''
  // 后端返回绝对地址时直接使用，否则使用相对路径，由前端或网关代理到后端
  if (avatar.startsWith('http')) return avatar
  return avatar
})

const handleMenuSelect = (index: string) => {
  router.push(index)
}

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    userStore.logout()
    router.push('/home')
  } catch {
    // 用户取消
  }
}

const handleUserCommand = async (command: string) => {
  if (command === 'logout') {
    await handleLogout()
    return
  }
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'orders') {
    router.push('/orders')
  } else if (command === 'favorites') {
    router.push('/favorites')
  } else if (command === 'suggestions') {
    router.push('/suggestions')
  } else if (command === 'admin') {
    router.push('/admin')
  }
}
</script>

<style scoped lang="scss">
.user-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fa;
}

.header {
  background: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 0;
  height: 70px !important;
  position: sticky;
  top: 0;
  z-index: 1000;

  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;

    .logo {
      display: flex;
      align-items: center;
      gap: 10px;
      cursor: pointer;
      color: var(--el-color-primary);

      .logo-text {
        font-size: 24px;
        font-weight: bold;
      }
    }

    .nav-menu {
      flex: 1;
      border-bottom: none;
      margin-left: 40px;
    }

    .user-actions {
      margin-left: 20px;

      .user-avatar-wrapper {
        display: inline-flex;
        align-items: center;
        justify-content: center;
        width: 40px;
        height: 40px;
        border-radius: 50%;
        cursor: pointer;
        transition: background-color 0.2s, transform 0.2s;

        &:hover {
          background-color: rgba(0, 0, 0, 0.04);
          transform: translateY(-1px);
        }
      }

      .username {
        margin-left: 8px;
      }

      .login-buttons {
        display: flex;
        gap: 10px;
      }
    }
  }
}

.main-content {
  flex: 1;
  padding: 0;
  background: transparent;
}

.footer {
  background: #303133;
  color: #fff;
  text-align: center;
  padding: 20px 0;
  height: auto !important;

  .footer-content {
    max-width: 1200px;
    margin: 0 auto;
  }
}
</style>
