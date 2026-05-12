import request from './request'

export interface OrderItem {
  id: number
  orderNo: string
  userId: number
  attractionId: number
  ticketId?: number
  ticketName?: string
  attractionName: string
  attractionLocation: string
  attractionImage: string
  quantity: number
  totalPrice: number
  status: string
  paymentStatus?: string
  refundStatus?: string // applying-申请中, refunded-已退款, rejected-已拒绝
  refundApplyTime?: string
  createTime: string
  updateTime?: string
}

/** 用户申请退款（仅已支付订单） */
export const applyRefund = (id: number) => {
  return request.put(`/orders/${id}/refund/apply`)
}

export const createOrder = (attractionId: number | string, quantity: number, ticketId?: number) => {
  const body: { attractionId: number; quantity: number; ticketId?: number } = {
    attractionId: Number(attractionId),
    quantity
  }
  if (ticketId != null) body.ticketId = ticketId
  return request.post<OrderItem>('/orders', body)
}

export const getMyOrders = (status?: string) => {
  return request.get<OrderItem[]>('/orders', {
    params: status && status !== 'all' ? { status } : {}
  })
}

export const cancelOrder = (id: number) => {
  return request.put(`/orders/${id}/cancel`)
}

export const payOrder = (id: number) => {
  return request.put(`/orders/${id}/pay`)
}

export const completeOrder = (id: number) => {
  return request.put(`/orders/${id}/complete`)
}
