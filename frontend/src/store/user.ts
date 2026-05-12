import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User } from '@/types/user'
import { login, register, getUserInfo, updateUserInfo, updatePassword } from '@/api/user'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const user = ref<User | null>(null)

  const isLoggedIn = computed(() => !!token.value)

  // 登录
  const loginAction = async (username: string, password: string) => {
    try {
      const res = await login(username, password)
      token.value = res.data.token
      user.value = res.data.user
      localStorage.setItem('token', res.data.token)
      ElMessage.success('登录成功')
      return true
    } catch {
      // 错误提示已由 request 拦截器统一展示，此处不再重复
      return false
    }
  }

  // 注册
  const registerAction = async (data: any) => {
    try {
      await register(data)
      ElMessage.success('注册成功，请登录')
      return true
    } catch {
      // 错误提示已由 request 拦截器统一展示，此处不再重复
      return false
    }
  }

  // 获取用户信息
  const getUserInfoAction = async () => {
    try {
      const res = await getUserInfo()
      user.value = res.data
      return res.data
    } catch (error) {
      logout()
      return null
    }
  }

  // 更新用户信息（可静默）
  const updateUserInfoAction = async (data: any, options?: { silent?: boolean }) => {
    try {
      const res = await updateUserInfo(data)
      user.value = res.data
      if (!options?.silent) {
        ElMessage.success('更新成功')
      }
      return res.data
    } catch (error: any) {
      if (!options?.silent) {
        ElMessage.error(error.message || '更新失败')
      }
      return null
    }
  }

  // 修改密码
  const updatePasswordAction = async (oldPassword: string, newPassword: string) => {
    try {
      await updatePassword(oldPassword, newPassword)
      ElMessage.success('密码修改成功')
      return true
    } catch (error: any) {
      ElMessage.error(error.message || '密码修改失败')
      return false
    }
  }

  // 退出登录
  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
  }

  // 初始化用户信息
  if (token.value) {
    getUserInfoAction()
  }

  return {
    token,
    user,
    isLoggedIn,
    loginAction,
    registerAction,
    getUserInfoAction,
    updateUserInfoAction,
    updatePasswordAction,
    logout
  }
})
