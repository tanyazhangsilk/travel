import request from '../request'

export interface TopAttractionItem {
  name: string
  sales: number
  revenue: number
}

export interface DashboardData {
  attractionCount: number
  orderCount: number
  userCount: number
  totalRevenue: number
  topAttractions: TopAttractionItem[]
  salesChart: { xData: string[]; yData: number[] }
  orderTrend: { xData: string[]; yData: number[] }
}

export const getDashboardData = (useSimulated = false) => {
  return request.get<DashboardData>('/admin/dashboard', {
    params: { useSimulated }
  })
}
