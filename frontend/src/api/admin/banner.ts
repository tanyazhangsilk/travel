import request from '../request'

export interface AdminBannerItem {
  id: number
  attractionId: number
  attractionName?: string
  attractionLocation?: string
  sales?: number
  imageUrl: string
  image?: string
  sortOrder: number
  status: string
}

export const getAdminBannerList = () => {
  return request.get<AdminBannerItem[]>('/admin/banners')
}

export const createAdminBanner = (data: {
  attractionId: number
  imageUrl: string
  sortOrder?: number
}) => {
  return request.post<AdminBannerItem>('/admin/banners', data)
}

export const updateAdminBanner = (id: number, data: {
  attractionId?: number
  imageUrl?: string
  sortOrder?: number
  status?: string
}) => {
  return request.put<AdminBannerItem>(`/admin/banners/${id}`, data)
}

export const deleteAdminBanner = (id: number) => {
  return request.delete(`/admin/banners/${id}`)
}

export const initBannersFromSales = () => {
  return request.post('/admin/banners/init-from-sales')
}
