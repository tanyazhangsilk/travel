import request from './request'

export interface AttractionItem {
  id: number
  name: string
  description?: string
  location: string
  category?: string
  price: number
  image: string
  images?: string
  sales?: number
  rating?: number
  originalPrice?: number
  latitude?: number
  longitude?: number
}

export const getAttractionList = (params?: { keyword?: string; category?: string }) => {
  return request.get<AttractionItem[]>('/attractions/list', { params })
}

export const getAttractionDetail = (id: number | string) => {
  return request.get<AttractionItem>(`/attractions/detail/${id}`)
}

export interface TicketItem {
  id: number
  attractionId: number
  name: string
  price: number
  originalPrice?: number
  description?: string
}

export const getAttractionTickets = (attractionId: number | string) => {
  return request.get<TicketItem[]>(`/attractions/detail/${attractionId}/tickets`)
}

export interface RatingInfo {
  avgScore: number
  count: number
  myScore?: number
}

export const getAttractionRating = (attractionId: number | string) => {
  return request.get<RatingInfo>(`/attractions/detail/${attractionId}/rating`)
}

export const submitAttractionRating = (attractionId: number | string, score: number) => {
  return request.post<RatingInfo>(`/attractions/detail/${attractionId}/rate`, { score })
}

export interface BannerItem {
  image: string
  title: string
  description: string
  attractionId: number
}

export const getBanners = () => {
  return request.get<BannerItem[]>('/attractions/banners')
}
