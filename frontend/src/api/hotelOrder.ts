import request from './request'

export interface HotelOrderItem {
  id: number
  orderNo: string
  hotelId: number
  hotelName: string
  roomTypeId: number
  roomTypeName: string
  checkInDate: string
  checkOutDate: string
  nights: number
  quantity: number
  totalPrice: number
  status: string
  paymentStatus: string
  refundStatus?: string
  refundApplyTime?: string
  createTime: string
}

export const createHotelOrder = (data: {
  hotelId: number
  roomTypeId: number
  checkInDate: string
  checkOutDate: string
  quantity?: number
}) => {
  return request.post<HotelOrderItem>('/hotel-orders', data)
}

export const getMyHotelOrders = (status?: string) => {
  return request.get<HotelOrderItem[]>('/hotel-orders', { params: { status: status || 'all' } })
}

export const payHotelOrder = (id: number) => {
  return request.put(`/hotel-orders/${id}/pay`)
}

export const cancelHotelOrder = (id: number) => {
  return request.put(`/hotel-orders/${id}/cancel`)
}

/** 用户申请退款（仅已支付订单） */
export const applyHotelOrderRefund = (id: number) => {
  return request.put(`/hotel-orders/${id}/refund/apply`)
}
