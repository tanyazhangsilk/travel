import request from '../request'

export interface AdminHotelItem {
  id: number
  name: string
  address?: string
  location?: string
  status?: string
  roomCount?: number
  createTime?: string
}

export interface AdminHotelListResult {
  list: AdminHotelItem[]
  total: number
}

export const getAdminHotelList = (params?: { pageNum?: number; pageSize?: number; keyword?: string }) => {
  return request.get<AdminHotelListResult>('/admin/hotels', { params })
}

export const createHotel = (data: { name: string; description?: string; address?: string; location?: string; images?: string; status?: string }) => {
  return request.post('/admin/hotels', data)
}

export const updateHotel = (id: number, data: Parameters<typeof createHotel>[0]) => {
  return request.put(`/admin/hotels/${id}`, data)
}

export const deleteHotel = (id: number) => {
  return request.delete(`/admin/hotels/${id}`)
}

export const addRoomType = (hotelId: number, data: { name: string; description?: string; price?: number; stock?: number; images?: string }) => {
  return request.post(`/admin/hotels/${hotelId}/rooms`, data)
}

export const updateRoomType = (roomId: number, data: { name?: string; description?: string; price?: number; stock?: number; images?: string }) => {
  return request.put(`/admin/hotels/rooms/${roomId}`, data)
}

export const deleteRoomType = (roomId: number) => {
  return request.delete(`/admin/hotels/rooms/${roomId}`)
}
