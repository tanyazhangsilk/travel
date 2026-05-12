<template>
  <div class="service-center-container">
    <div class="page-header">
      <h1>服务中心</h1>
      <p>申请成为供应商，携手共赢</p>
    </div>

    <div class="content-wrap">
      <el-card class="apply-card">
        <template #header>
          <span>供应商申请</span>
        </template>
        <div class="step-area">
          <el-steps :active="formStep" finish-status="success" align-center>
            <el-step title="选择类型" />
            <el-step title="填写信息" />
          </el-steps>
        </div>

        <!-- 步骤1：选择供应商类型 -->
        <div v-show="formStep === 0" class="step-content">
          <p class="step-desc">请选择您要申请的供应商类型：</p>
          <div class="type-cards">
            <div
              class="type-card"
              :class="{ active: form.supplierType === 'hotel' }"
              @click="form.supplierType = 'hotel'"
            >
              <el-icon :size="48"><House /></el-icon>
              <span>酒店供应商</span>
            </div>
            <div
              class="type-card"
              :class="{ active: form.supplierType === 'attraction' }"
              @click="form.supplierType = 'attraction'"
            >
              <el-icon :size="48"><Location /></el-icon>
              <span>景区供应商</span>
            </div>
          </div>
          <el-button type="primary" :disabled="!form.supplierType" @click="formStep = 1">
            下一步
          </el-button>
        </div>

        <!-- 步骤2：填写表单 -->
        <div v-show="formStep === 1" class="step-content">
          <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
            <el-form-item label="供应商类型">
              <el-tag>{{ form.supplierType === 'hotel' ? '酒店供应商' : '景区供应商' }}</el-tag>
              <el-button text type="primary" size="small" @click="formStep = 0">修改</el-button>
            </el-form-item>
            <el-form-item label="供应商名称" prop="supplierName">
              <el-input v-model="form.supplierName" placeholder="请填写企业/机构名称" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="用于接收审核通知" type="email" />
            </el-form-item>
            <el-form-item label="工作地点" prop="workLocation">
              <el-input v-model="form.workLocation" placeholder="请填写经营地址或办公地点" />
            </el-form-item>
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="form.contactPerson" placeholder="请填写负责人姓名" />
            </el-form-item>
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="form.contactPhone" placeholder="请填写联系电话" />
            </el-form-item>
            <el-form-item>
              <el-button @click="formStep = 0">上一步</el-button>
              <el-button type="primary" :loading="submitting" @click="submitApply">
                提交申请
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-card>

      <!-- 我的申请列表 -->
      <el-card v-if="userStore.isLoggedIn" class="my-applications">
        <template #header>
          <span>我的申请</span>
          <el-button text type="primary" size="small" @click="loadMyApplications">刷新</el-button>
        </template>
        <el-table :data="myApplications" v-loading="loadingApps">
          <el-table-column prop="supplierType" label="类型" width="100">
            <template #default="{ row }">
              {{ row.supplierType === 'hotel' ? '酒店' : '景区' }}
            </template>
          </el-table-column>
          <el-table-column prop="supplierName" label="供应商名称" />
          <el-table-column prop="contactPerson" label="联系人" width="100" />
          <el-table-column prop="contactPhone" label="联系电话" width="120" />
          <el-table-column prop="auditStatus" label="审核状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.auditStatus === 'pending'" type="warning">待审核</el-tag>
              <el-tag v-else-if="row.auditStatus === 'approved'" type="success">已通过</el-tag>
              <el-tag v-else type="danger">已拒绝</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="supplierStatus" label="供应商状态" width="100">
            <template #default="{ row }">
              {{ row.supplierStatus === 'active' ? '已启用' : '未启用' }}
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { House, Location } from '@element-plus/icons-vue'
import { applySupplier, getMySuppliers, type SupplierItem, type SupplierApplyDTO } from '@/api/supplier'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const formStep = ref(0)
const formRef = ref<FormInstance>()
const submitting = ref(false)
const loadingApps = ref(false)
const myApplications = ref<SupplierItem[]>([])

const form = reactive<SupplierApplyDTO>({
  supplierType: '',
  supplierName: '',
  email: '',
  workLocation: '',
  contactPerson: '',
  contactPhone: ''
})

const rules: FormRules = {
  supplierName: [{ required: true, message: '请填写供应商名称', trigger: 'blur' }],
  email: [{ required: true, message: '请填写邮箱', trigger: 'blur' }],
  workLocation: [{ required: true, message: '请填写工作地点', trigger: 'blur' }],
  contactPerson: [{ required: true, message: '请填写联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, message: '请填写联系电话', trigger: 'blur' }]
}

async function submitApply() {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }
  await formRef.value?.validate()
  submitting.value = true
  try {
    await applySupplier(form)
    ElMessage.success('申请已提交，请等待审核')
    formStep.value = 0
    Object.assign(form, {
      supplierType: '',
      supplierName: '',
      email: '',
      workLocation: '',
      contactPerson: '',
      contactPhone: ''
    })
    loadMyApplications()
  } catch (e: any) {
    if (e?.message) ElMessage.error(e.message)
  } finally {
    submitting.value = false
  }
}

async function loadMyApplications() {
  if (!userStore.isLoggedIn) return
  loadingApps.value = true
  try {
    const res = await getMySuppliers()
    const data = (res as any).data
    myApplications.value = Array.isArray(data) ? data : []
  } catch {
    myApplications.value = []
  } finally {
    loadingApps.value = false
  }
}

onMounted(() => loadMyApplications())
</script>

<style scoped lang="scss">
.service-center-container {
  max-width: 800px;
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
    font-size: 16px;
    color: #909399;
  }
}

.content-wrap {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.apply-card {
  .step-area {
    margin-bottom: 32px;
  }

  .step-content {
    .step-desc {
      margin-bottom: 20px;
      color: #606266;
    }
  }

  .type-cards {
    display: flex;
    gap: 24px;
    margin-bottom: 24px;

    .type-card {
      flex: 1;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 32px;
      border: 2px solid #ebeef5;
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover,
      &.active {
        border-color: var(--el-color-primary);
        background: rgba(64, 158, 255, 0.05);
      }

      span {
        margin-top: 12px;
        font-size: 16px;
      }
    }
  }
}

.my-applications .el-card__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
