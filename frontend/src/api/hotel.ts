import request from './request'

export interface HotelItem {
  id: number
  name: string
  address?: string
  location?: string
  image?: string
  latitude?: number
  longitude?: number
}

export interface RoomTypeItem {
  id: number
  name: string
  description?: string
  price: number
  stock?: number
  image?: string
}

export interface HotelDetailItem {
  id: number
  name: string
  description?: string
  address?: string
  location?: string
  image?: string
  images?: string[]
  status?: string
  roomTypes: RoomTypeItem[]
}

export const getHotelList = (params?: { keyword?: string }) => {
  return request.get<HotelItem[]>('/hotels/list', { params })
}

export const getHotelDetail = (id: number | string) => {
  return request.get<HotelDetailItem>(`/hotels/detail/${id}`)
}
