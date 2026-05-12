import request from '../request'

export interface AdminOrderItem {
  orderType?: 'attraction' | 'hotel'
  id: number
  orderNo: string
  userId: number
  username?: string
  attractionId?: number
  attractionName?: string
  attractionLocation?: string
  attractionImage?: string
  hotelId?: number
  hotelName?: string
  roomTypeName?: string
  checkInDate?: string
  checkOutDate?: string
  nights?: number
  quantity: number
  totalPrice: number
  status: string
  paymentStatus?: string
  refundStatus?: string
  refundApplyTime?: string
  createTime?: string
  updateTime?: string
}

export interface AdminOrderListResult {
  list: AdminOrderItem[]
  total: number
}

export const getAdminOrderList = (params?: {
  orderType?: string
  orderNo?: string
  status?: string
  refundStatus?: string
  page?: number
  size?: number
}) => {
  return request.get<AdminOrderListResult>('/admin/orders', { params })
}

export const updateAdminOrder = (id: number, data: {
  status?: string
  paymentStatus?: string
  quantity?: number
  totalPrice?: number
}, orderType?: 'attraction' | 'hotel') => {
  const params = orderType ? { orderType } : {}
  return request.put<AdminOrderItem>(`/admin/orders/${id}`, data, { params })
}

/** 管理员直接处理退款（无需用户申请） */
export const refundOrder = (id: number, orderType?: 'attraction' | 'hotel') => {
  return request.put(`/admin/orders/${id}/refund`, null, { params: orderType ? { orderType } : {} })
}

/** 同意用户的退款申请 */
export const refundApprove = (id: number, orderType?: 'attraction' | 'hotel') => {
  return request.put(`/admin/orders/${id}/refund-approve`, null, { params: orderType ? { orderType } : {} })
}

/** 拒绝用户的退款申请 */
export const refundReject = (id: number, orderType?: 'attraction' | 'hotel') => {
  return request.put(`/admin/orders/${id}/refund-reject`, null, { params: orderType ? { orderType } : {} })
}
