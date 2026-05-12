import request from '../request'

export interface AdminSupplierItem {
  id: number
  userId: number
  username?: string
  supplierType: string
  supplierName: string
  email: string
  workLocation: string
  contactPerson: string
  contactPhone: string
  auditStatus: string
  supplierStatus: string
  createTime?: string
}

export interface AdminSupplierListResult {
  list: AdminSupplierItem[]
  total: number
}

export const getAdminSupplierList = (params?: { pageNum?: number; pageSize?: number; keyword?: string; auditStatus?: string }) => {
  return request.get<AdminSupplierListResult>('/admin/suppliers', { params })
}

export const auditSupplier = (id: number, data: { auditStatus: string }) => {
  return request.put(`/admin/suppliers/${id}/audit`, data)
}
