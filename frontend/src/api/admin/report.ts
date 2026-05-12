import request from '../request'

export interface AdminReportItem {
  id: number
  reporterId: number
  reporterName: string
  sourceType: string
  sourceId: number
  sourceName: string
  content: string
  targetUserId?: number
  targetUserName?: string
  reason?: string
  status: string
  createTime: string
  processTime?: string
  processNote?: string
}

export const getAdminReportList = (params?: {
  status?: string
  sourceType?: string
  page?: number
  size?: number
}) => {
  return request.get<{ list: AdminReportItem[]; total: number }>('/admin/reports', { params })
}

export const processAdminReport = (id: number, action: 'delete' | 'reject', processNote?: string) => {
  return request.put(`/admin/reports/${id}/process`, null, {
    params: { action, processNote }
  })
}
