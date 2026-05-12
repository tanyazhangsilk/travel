<template>
  <div class="profile-container">
    <div class="profile-header">
      <el-avatar :size="100" :src="avatarPreviewUrl">
        {{ userStore.user?.username?.charAt(0) }}
      </el-avatar>
      <h2>{{ userStore.user?.username }}</h2>
      <p>{{ userStore.user?.email }}</p>
    </div>

    <el-tabs v-model="activeTab" class="profile-tabs">
      <el-tab-pane label="个人信息" name="info">
        <div class="info-card">
          <el-form :model="userForm" label-width="100px">
            <el-form-item label="用户名">
              <el-input v-model="userForm.username" disabled />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userForm.email" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userForm.phone" />
            </el-form-item>
            <el-form-item label="头像">
              <el-upload
                :show-file-list="false"
                :auto-upload="false"
                :on-change="handleAvatarChange"
                :disabled="uploading"
              >
                <el-avatar :src="avatarPreviewUrl" :size="80">
                  {{ userForm.username?.charAt(0) }}
                </el-avatar>
              </el-upload>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateInfo">保存修改</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
      <el-tab-pane label="修改密码" name="password">
        <div class="info-card">
          <el-form
            :model="passwordForm"
            :rules="passwordRules"
            ref="passwordFormRef"
            label-width="100px"
          >
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdatePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useUserStore } from '@/store/user'
import type { FormInstance, FormRules, UploadFile } from 'element-plus'
import { ElMessage } from 'element-plus'
import { uploadAvatar } from '@/api/user'

const userStore = useUserStore()
const activeTab = ref('info')
const passwordFormRef = ref<FormInstance>()
const avatarPreview = ref('')
const uploading = ref(false)
const avatarFile = ref<File | null>(null)

const userForm = reactive({
  username: '',
  email: '',
  phone: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule: any, value: any, callback: any) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 仅在本地预览并记录文件，不立即上传
const handleAvatarChange = (file: UploadFile) => {
  if (!file.raw) return
  avatarFile.value = file.raw as File
  const url = URL.createObjectURL(file.raw)
  avatarPreview.value = url
}

const handleUpdateInfo = async () => {
  try {
    uploading.value = true

    const hasNewAvatar = !!avatarFile.value

    // 如果选择了新头像，先上传头像
    if (hasNewAvatar && avatarFile.value) {
      const res = await uploadAvatar(avatarFile.value)
      const latest = await userStore.getUserInfoAction()
      avatarPreview.value = latest?.avatar || ''
      avatarFile.value = null
      ElMessage.success(res.message || '头像更新成功')
    }

    // 再更新其他个人信息；如果已经弹出头像提示，则静默更新
    await userStore.updateUserInfoAction(userForm, { silent: hasNewAvatar })

    // 如果没有换头像，但修改了其他信息，则给出通用成功提示
    if (!hasNewAvatar) {
      ElMessage.success('更新成功')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '更新失败')
  } finally {
    uploading.value = false
  }
}

const handleUpdatePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    const success = await userStore.updatePasswordAction(
      passwordForm.oldPassword,
      passwordForm.newPassword
    )
    if (success) {
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    }
  })
}

onMounted(() => {
  if (userStore.user) {
    userForm.username = userStore.user.username
    userForm.email = userStore.user.email || ''
    userForm.phone = userStore.user.phone || ''
    avatarPreview.value = userStore.user.avatar || ''
  }
})

const avatarPreviewUrl = computed(() => {
  if (!avatarPreview.value) return ''
  if (avatarPreview.value.startsWith('http')) return avatarPreview.value
  // 使用相对路径，由前端或网关代理到后端
  return avatarPreview.value
})
</script>

<style scoped lang="scss">
.profile-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.profile-header {
  text-align: center;
  background: #fff;
  border-radius: 12px;
  padding: 40px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

  h2 {
    font-size: 24px;
    color: #303133;
    margin: 15px 0 10px;
  }

  p {
    color: #909399;
  }
}

.profile-tabs {
  background: #fff;
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

  .info-card {
    padding: 20px 0;
  }
}
</style>
