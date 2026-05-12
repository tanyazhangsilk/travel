<template>
  <div class="dashboard-container">
    <!-- 数据源切换 -->
    <el-card class="source-toggle-card">
      <div class="source-toggle">
        <span class="label">数据来源：</span>
        <el-radio-group v-model="useSimulated" @change="loadData">
          <el-radio-button :value="false">真实数据</el-radio-button>
          <el-radio-button :value="true">模拟数据</el-radio-button>
        </el-radio-group>
      </div>
    </el-card>

    <!-- 数据概览卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="stat in stats" :key="stat.title">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: stat.color }">
              <el-icon :size="30"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-title">{{ stat.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>
            <span>景点门票销量统计</span>
          </template>
          <v-chart :option="salesChartOption" style="height: 300px" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card>
          <template #header>
            <div class="chart-header">
              <span>订单趋势分析</span>
              <el-tooltip content="技术栈：ECharts 折线图 + MySQL DATE_FORMAT 按月聚合 + Spring Boot REST API" placement="top">
                <el-icon class="info-icon"><QuestionFilled /></el-icon>
              </el-tooltip>
            </div>
          </template>
          <v-chart :option="orderChartOption" style="height: 300px" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 热门景点排行（销量前5） -->
    <el-card class="ranking-card">
      <template #header>
        <span>热门景点排行（销量前5）</span>
      </template>
      <el-table :data="topAttractions" style="width: 100%" v-loading="loading">
        <el-table-column type="index" label="排名" width="80">
          <template #default="{ $index }">{{ $index + 1 }}</template>
        </el-table-column>
        <el-table-column prop="name" label="景点名称" />
        <el-table-column prop="sales" label="门票销量" width="120" align="center" />
        <el-table-column prop="revenue" label="预估收入" width="150" align="right">
          <template #default="{ row }">¥{{ formatNumber(row.revenue) }}</template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, LineChart } from 'echarts/charts'
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
} from 'echarts/components'
import VChart from 'vue-echarts'
import { LocationFilled, Document, User, Money, QuestionFilled } from '@element-plus/icons-vue'
import { getDashboardData } from '@/api/admin/dashboard'

use([
  CanvasRenderer,
  BarChart,
  LineChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent
])

const loading = ref(false)
const useSimulated = ref(false)
const dashboardData = ref<{
  attractionCount?: number
  orderCount?: number
  userCount?: number
  totalRevenue?: number
  topAttractions?: { name: string; sales: number; revenue: number }[]
  salesChart?: { xData: string[]; yData: number[] }
  orderTrend?: { xData: string[]; yData: number[] }
} | null>(null)

const stats = computed(() => {
  const d = dashboardData.value
  return [
    {
      title: '总景点数',
      value: d?.attractionCount != null ? String(d.attractionCount) : '-',
      icon: 'LocationFilled',
      color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
    },
    {
      title: '总订单数',
      value: d?.orderCount != null ? d.orderCount.toLocaleString() : '-',
      icon: 'Document',
      color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
    },
    {
      title: '总用户数',
      value: d?.userCount != null ? d.userCount.toLocaleString() : '-',
      icon: 'User',
      color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
    },
    {
      title: '总收入',
      value: d?.totalRevenue != null ? '¥' + formatNumber(d.totalRevenue) : '-',
      icon: 'Money',
      color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
    }
  ]
})

const topAttractions = computed(() => dashboardData.value?.topAttractions ?? [])

const salesChartOption = computed(() => {
  const chart = dashboardData.value?.salesChart
  return {
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: chart?.xData ?? []
    },
    yAxis: { type: 'value' },
    series: [
      {
        data: chart?.yData ?? [],
        type: 'bar',
        itemStyle: { color: '#409eff' }
      }
    ]
  }
})

const orderChartOption = computed(() => {
  const chart = dashboardData.value?.orderTrend
  return {
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: chart?.xData ?? []
    },
    yAxis: { type: 'value' },
    series: [
      {
        data: chart?.yData ?? [],
        type: 'line',
        smooth: true,
        itemStyle: { color: '#67c23a' }
      }
    ]
  }
})

function formatNumber(n: number | string | undefined): string {
  if (n == null) return '0'
  const num = typeof n === 'string' ? parseFloat(n) : n
  return num.toLocaleString('zh-CN', { maximumFractionDigits: 0 })
}

async function loadData() {
  loading.value = true
  try {
    const res = await getDashboardData(useSimulated.value)
    const data = (res as any).data
    dashboardData.value = data
  } catch (e: any) {
    dashboardData.value = null
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.dashboard-container {
  .source-toggle-card {
    margin-bottom: 20px;

    .source-toggle {
      display: flex;
      align-items: center;
      gap: 16px;

      .label {
        font-size: 14px;
        color: #606266;
      }
    }
  }

  .stats-row {
    margin-bottom: 20px;

    .stat-card {
      .stat-content {
        display: flex;
        align-items: center;
        gap: 20px;

        .stat-icon {
          width: 60px;
          height: 60px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          justify-content: center;
          color: #fff;
        }

        .stat-info {
          flex: 1;

          .stat-value {
            font-size: 28px;
            font-weight: bold;
            color: #303133;
            margin-bottom: 5px;
          }

          .stat-title {
            font-size: 14px;
            color: #909399;
          }
        }
      }
    }
  }

  .charts-row {
    margin-bottom: 20px;
  }

  .ranking-card {
    margin-top: 20px;
  }

  .chart-header {
    display: flex;
    align-items: center;
    gap: 8px;

    .info-icon {
      color: #909399;
      cursor: help;
      font-size: 16px;
    }
  }
}
</style>
