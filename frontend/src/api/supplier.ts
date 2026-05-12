import request from './request'

export interface SupplierApplyDTO {
  supplierType: string
  supplierName: string
  email: string
  workLocation: string
  contactPerson: string
  contactPhone: string
}

export interface SupplierItem {
  id: number
  supplierType: string
  supplierName: string
  email: string
  workLocation: string
  contactPerson: string
  contactPhone: string
  auditStatus: string
  supplierStatus: string
  createTime: string
}

export const applySupplier = (data: SupplierApplyDTO) => {
  return request.post('/suppliers/apply', data)
}

export const getMySuppliers = () => {
  return request.get<SupplierItem[]>('/suppliers/my')
}
