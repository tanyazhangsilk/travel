<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>用户管理</span>
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>
          添加用户
        </el-button>
      </div>
    </template>

    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索用户名、邮箱或手机号"
        style="width: 300px"
        clearable
        @input="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <el-table :data="users" style="width: 100%" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="role" label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'admin' ? 'danger' : 'primary'">
            {{ row.role === 'admin' ? '管理员' : '用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.status === 'banned'" type="danger">已封号</el-tag>
          <el-tag v-else-if="row.status === 'muted'" type="warning">已禁言</el-tag>
          <el-tag v-else type="success">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="180" :formatter="(_row, _col, cell) => formatDateTime(cell)" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" text size="small" @click="handleEdit(row)">编辑</el-button>
          <el-dropdown trigger="click" @command="(cmd: string) => handleDropdownCommand(row, cmd)">
            <el-button type="primary" text size="small">
              更多 <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="resetPassword">
                  <el-icon><Key /></el-icon>
                  重置密码
                </el-dropdown-item>
                <template v-if="row.role !== 'admin'">
                  <el-dropdown-item v-if="row.status === 'banned'" command="active">
                    <el-icon><CircleCheck /></el-icon>
                    解封
                  </el-dropdown-item>
                  <el-dropdown-item v-else command="banned">
                    <el-icon><Lock /></el-icon>
                    封号
                  </el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 'muted'" command="active">
                    <el-icon><ChatDotRound /></el-icon>
                    解除禁言
                  </el-dropdown-item>
                  <el-dropdown-item v-else-if="row.status !== 'banned'" command="muted">
                    <el-icon><Mute /></el-icon>
                    禁言
                  </el-dropdown-item>
                </template>
                <el-dropdown-item divided command="delete">
                  <el-icon><Delete /></el-icon>
                  <span style="color: var(--el-color-danger)">删除</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadUsers"
        @current-change="loadUsers"
      />
    </div>

    <!-- 添加/编辑用户对话框 -->
    <el-dialog
      v-model="showAddDialog"
      :title="editingUser ? '编辑用户' : '添加用户'"
      width="500px"
      @close="resetUserForm"
    >
      <el-form :model="userForm" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="userForm.username" :disabled="!!editingUser" placeholder="登录用户名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userForm.email" placeholder="选填" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userForm.phone" placeholder="选填" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="userForm.role" style="width: 100%">
            <el-option label="用户" value="user" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        <el-form-item label="密码" v-if="!editingUser">
          <el-input v-model="userForm.password" type="password" placeholder="登录密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 重置密码对话框 -->
    <el-dialog v-model="showResetDialog" title="重置密码" width="400px">
      <el-form :model="resetForm" label-width="100px">
        <el-form-item label="用户">
          <span>{{ resetForm.username }}</span>
        </el-form-item>
        <el-form-item label="新密码" required>
          <el-input v-model="resetForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showResetDialog = false">取消</el-button>
        <el-button type="primary" @click="submitResetPassword" :loading="resetLoading">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, ArrowDown, Key, CircleCheck, Lock, ChatDotRound, Mute, Delete } from '@element-plus/icons-vue'
import {
  getAdminUserList,
  addAdminUser,
  updateAdminUser,
  resetUserPassword,
  deleteAdminUser,
  type AdminUserItem
} from '@/api/admin/user'
import { formatDateTime } from '@/utils/format'

const searchKeyword = ref('')
const loading = ref(false)
const users = ref<AdminUserItem[]>([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const showAddDialog = ref(false)
const showResetDialog = ref(false)
const editingUser = ref<AdminUserItem | null>(null)
const saveLoading = ref(false)
const resetLoading = ref(false)

const userForm = ref({
  username: '',
  email: '',
  phone: '',
  role: 'user',
  password: ''
})

const resetForm = ref({
  userId: 0,
  username: '',
  newPassword: ''
})

let searchTimer: ReturnType<typeof setTimeout> | null = null
const handleSearch = () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    loadUsers()
  }, 300)
}

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await getAdminUserList({
      keyword: searchKeyword.value.trim() || undefined,
      page: currentPage.value,
      size: pageSize.value
    })
    users.value = (res as any).data?.list ?? []
    total.value = (res as any).data?.total ?? 0
  } catch (err: any) {
    ElMessage.error(err.message || '加载用户列表失败')
  } finally {
    loading.value = false
  }
}

const openAddDialog = () => {
  editingUser.value = null
  resetUserForm()
  showAddDialog.value = true
}

const resetUserForm = () => {
  userForm.value = {
    username: '',
    email: '',
    phone: '',
    role: 'user',
    password: ''
  }
  editingUser.value = null
}

const handleEdit = (user: AdminUserItem) => {
  editingUser.value = user
  userForm.value = {
    username: user.username,
    email: user.email ?? '',
    phone: user.phone ?? '',
    role: user.role || 'user',
    password: ''
  }
  showAddDialog.value = true
}

const handleSave = async () => {
  if (editingUser.value) {
    if (!userForm.value.username?.trim()) {
      ElMessage.warning('请填写用户名')
      return
    }
    saveLoading.value = true
    try {
      await updateAdminUser(editingUser.value.id, {
        email: userForm.value.email || undefined,
        phone: userForm.value.phone || undefined,
        role: userForm.value.role
      })
      ElMessage.success('更新成功')
      showAddDialog.value = false
      loadUsers()
    } catch (err: any) {
      ElMessage.error(err.message || '更新失败')
    } finally {
      saveLoading.value = false
    }
  } else {
    if (!userForm.value.username?.trim()) {
      ElMessage.warning('请填写用户名')
      return
    }
    if (!userForm.value.password?.trim()) {
      ElMessage.warning('请填写密码')
      return
    }
    saveLoading.value = true
    try {
      await addAdminUser({
        username: userForm.value.username.trim(),
        password: userForm.value.password,
        email: userForm.value.email?.trim() || undefined,
        phone: userForm.value.phone?.trim() || undefined,
        role: userForm.value.role
      })
      ElMessage.success('添加成功')
      showAddDialog.value = false
      loadUsers()
    } catch (err: any) {
      ElMessage.error(err.message || '添加失败')
    } finally {
      saveLoading.value = false
    }
  }
}

const handleResetPassword = (user: AdminUserItem) => {
  resetForm.value = { userId: user.id, username: user.username, newPassword: '' }
  showResetDialog.value = true
}

const submitResetPassword = async () => {
  if (!resetForm.value.newPassword?.trim()) {
    ElMessage.warning('请输入新密码')
    return
  }
  resetLoading.value = true
  try {
    await resetUserPassword(resetForm.value.userId, resetForm.value.newPassword)
    ElMessage.success('密码已重置')
    showResetDialog.value = false
  } catch (err: any) {
    ElMessage.error(err.message || '重置失败')
  } finally {
    resetLoading.value = false
  }
}

const handleDropdownCommand = (user: AdminUserItem, command: string) => {
  if (command === 'resetPassword') handleResetPassword(user)
  else if (command === 'delete') handleDelete(user)
  else if (['active', 'banned', 'muted'].includes(command)) handleSetStatus(user, command)
}

const handleSetStatus = async (user: AdminUserItem, status: string) => {
  const statusText = status === 'banned' ? '封号' : status === 'muted' ? '禁言' : '解封/解除禁言'
  try {
    await ElMessageBox.confirm(
      `确定要对用户「${user.username}」执行${statusText}吗？`,
      '提示',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )
    await updateAdminUser(user.id, { status })
    ElMessage.success('操作成功')
    loadUsers()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败')
  }
}

const handleDelete = async (user: AdminUserItem) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？删除后不可恢复。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAdminUser(user.id)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
