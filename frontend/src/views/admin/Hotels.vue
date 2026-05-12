<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>酒店管理</span>
        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>
          添加酒店
        </el-button>
      </div>
    </template>

    <div class="toolbar">
      <el-input v-model="keyword" placeholder="搜索酒店名称/位置" style="width: 240px" clearable @keyup.enter="loadList" />
      <el-button type="primary" @click="loadList">查询</el-button>
    </div>

    <el-table :data="list" style="width: 100%" v-loading="loading">
      <el-table-column label="序号" width="70" align="center">
        <template #default="{ $index }">{{ (pageNum - 1) * pageSize + $index + 1 }}</template>
      </el-table-column>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="酒店名称" min-width="140" />
      <el-table-column prop="location" label="位置" min-width="120" show-overflow-tooltip />
      <el-table-column prop="roomCount" label="房型数" width="90" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 'active' ? 'success' : 'info'">
            {{ row.status === 'active' ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" text size="small" @click="openEditDialog(row)">编辑</el-button>
          <el-button type="primary" text size="small" @click="openRoomDialog(row)">房型</el-button>
          <el-button type="danger" text size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="loadList"
        @current-change="loadList"
      />
    </div>

    <!-- 添加/编辑酒店 -->
    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑酒店' : '添加酒店'" width="520px" @close="resetForm">
      <el-form :model="form" label-width="100px">
        <el-form-item label="酒店名称" required>
          <el-input v-model="form.name" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" placeholder="请输入" />
        </el-form-item>
        <el-form-item label="位置/城市">
          <el-input v-model="form.location" placeholder="如：杭州市" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="酒店介绍" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="active">启用</el-radio>
            <el-radio value="inactive">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 房型管理 -->
    <el-dialog v-model="roomDialogVisible" :title="`房型管理 - ${currentHotel?.name}`" width="700px">
      <el-table :data="roomList" v-loading="roomLoading">
        <el-table-column prop="name" label="房型名称" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column prop="price" label="价格/晚" width="100">
          <template #default="{ row }">¥{{ row.price ?? 0 }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button type="primary" text size="small" @click="openEditRoom(row)">编辑</el-button>
            <el-button type="danger" text size="small" @click="deleteRoom(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-button type="primary" style="margin-top: 12px" @click="openAddRoom">添加房型</el-button>

      <!-- 添加/编辑房型 -->
      <el-dialog v-model="roomFormVisible" :title="editingRoomId ? '编辑房型' : '添加房型'" width="400px" append-to-body>
        <el-form :model="roomForm" label-width="90px">
          <el-form-item label="房型名称" required>
            <el-input v-model="roomForm.name" />
          </el-form-item>
          <el-form-item label="描述">
            <el-input v-model="roomForm.description" type="textarea" :rows="2" />
          </el-form-item>
          <el-form-item label="价格">
            <el-input-number v-model="roomForm.price" :min="0" :precision="2" style="width: 100%" />
          </el-form-item>
          <el-form-item label="库存">
            <el-input-number v-model="roomForm.stock" :min="0" style="width: 100%" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="roomFormVisible = false">取消</el-button>
          <el-button type="primary" @click="submitRoomForm" :loading="roomSaveLoading">保存</el-button>
        </template>
      </el-dialog>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAdminHotelList,
  createHotel,
  updateHotel,
  deleteHotel,
  addRoomType,
  updateRoomType,
  deleteRoomType,
  type AdminHotelItem
} from '@/api/admin/hotel'
import request from '@/api/request'

const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const keyword = ref('')
const list = ref<AdminHotelItem[]>([])
const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const saveLoading = ref(false)
const form = reactive({ name: '', address: '', location: '', description: '', status: 'active' })

const roomDialogVisible = ref(false)
const currentHotel = ref<AdminHotelItem | null>(null)
const roomList = ref<any[]>([])
const roomLoading = ref(false)
const roomFormVisible = ref(false)
const editingRoomId = ref<number | null>(null)
const roomSaveLoading = ref(false)
const roomForm = reactive({ name: '', description: '', price: 0, stock: 10 })

async function loadList() {
  loading.value = true
  try {
    const res = await getAdminHotelList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined
    })
    const data = (res as any).data
    list.value = data?.list ?? []
    total.value = data?.total ?? 0
  } catch (e: any) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}

function openAddDialog() {
  editingId.value = null
  Object.assign(form, { name: '', address: '', location: '', description: '', status: 'active' })
  dialogVisible.value = true
}

function openEditDialog(row: AdminHotelItem) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    address: row.address || '',
    location: row.location || '',
    description: '',
    status: row.status || 'active'
  })
  dialogVisible.value = true
}

function resetForm() {
  editingId.value = null
}

async function submitForm() {
  if (!form.name?.trim()) {
    ElMessage.warning('请输入酒店名称')
    return
  }
  saveLoading.value = true
  try {
    if (editingId.value) {
      await updateHotel(editingId.value, form)
      ElMessage.success('更新成功')
    } else {
      await createHotel(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadList()
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saveLoading.value = false
  }
}

async function handleDelete(row: AdminHotelItem) {
  try {
    await ElMessageBox.confirm('确定删除该酒店？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteHotel(row.id)
    ElMessage.success('删除成功')
    loadList()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

async function openRoomDialog(hotel: AdminHotelItem) {
  currentHotel.value = hotel
  roomDialogVisible.value = true
  roomLoading.value = true
  try {
    const res = await request.get(`/admin/hotels/${hotel.id}`)
    const d = (res as any).data
    roomList.value = d?.roomTypes ?? []
  } catch {
    roomList.value = []
  } finally {
    roomLoading.value = false
  }
}

function openAddRoom() {
  editingRoomId.value = null
  Object.assign(roomForm, { name: '', description: '', price: 0, stock: 10 })
  roomFormVisible.value = true
}

function openEditRoom(room: any) {
  editingRoomId.value = room.id
  Object.assign(roomForm, {
    name: room.name,
    description: room.description || '',
    price: room.price ?? 0,
    stock: room.stock ?? 10
  })
  roomFormVisible.value = true
}

async function submitRoomForm() {
  const hotelId = currentHotel.value?.id
  if (!hotelId) return
  if (!roomForm.name?.trim()) {
    ElMessage.warning('请输入房型名称')
    return
  }
  roomSaveLoading.value = true
  try {
    if (editingRoomId.value) {
      await updateRoomType(editingRoomId.value, roomForm)
      ElMessage.success('更新成功')
    } else {
      await addRoomType(hotelId, roomForm)
      ElMessage.success('添加成功')
    }
    roomFormVisible.value = false
    openRoomDialog(currentHotel.value!)
  } catch (e: any) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    roomSaveLoading.value = false
  }
}

async function deleteRoom(roomId: number) {
  try {
    await ElMessageBox.confirm('确定删除该房型？', '提示', { type: 'warning' })
    await deleteRoomType(roomId)
    ElMessage.success('删除成功')
    if (currentHotel.value) openRoomDialog(currentHotel.value)
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败')
  }
}

onMounted(() => loadList())
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.toolbar {
  margin-bottom: 16px;
  display: flex;
  gap: 12px;
}
.pagination {
  margin-top: 16px;
}
</style>
