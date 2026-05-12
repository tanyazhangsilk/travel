import request from '../request'

export interface AdminAttractionItem {
  id: number
  name: string
  description?: string
  location?: string
  category?: string
  price: number
  images?: string
  image?: string
  sales?: number
  status: string
  createTime?: string
  updateTime?: string
}

export interface AdminAttractionListResult {
  list: AdminAttractionItem[]
  total: number
}

export const getAdminAttractionList = (params?: {
  keyword?: string
  category?: string
  status?: string
  page?: number
  size?: number
}) => {
  return request.get<AdminAttractionListResult>('/admin/attractions', { params })
}

export const createAttraction = (data: {
  name: string
  description?: string
  location?: string
  category?: string
  price?: number
  images?: string
  status?: string
}) => {
  return request.post<AdminAttractionItem>('/admin/attractions', data)
}

export const updateAttraction = (id: number, data: {
  name?: string
  description?: string
  location?: string
  category?: string
  price?: number
  images?: string
  status?: string
}) => {
  return request.put<AdminAttractionItem>(`/admin/attractions/${id}`, data)
}

export const deleteAttraction = (id: number) => {
  return request.delete(`/admin/attractions/${id}`)
}

export const uploadAttractionImage = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<string>('/admin/attractions/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
