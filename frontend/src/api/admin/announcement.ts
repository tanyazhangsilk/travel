import request from '../request'

export interface AdminAnnouncementItem {
  id: number
  title: string
  content?: string
  status?: string
  createTime?: string
}

export interface AdminAnnouncementListResult {
  list: AdminAnnouncementItem[]
  total: number
}

export const getAdminAnnouncementList = (params?: { pageNum?: number; pageSize?: number; keyword?: string }) => {
  return request.get<AdminAnnouncementListResult>('/admin/announcements', { params })
}

export const createAnnouncement = (data: { title: string; content?: string; status?: string }) => {
  return request.post('/admin/announcements', data)
}

export const updateAnnouncement = (id: number, data: { title?: string; content?: string; status?: string }) => {
  return request.put(`/admin/announcements/${id}`, data)
}

export const deleteAnnouncement = (id: number) => {
  return request.delete(`/admin/announcements/${id}`)
}
