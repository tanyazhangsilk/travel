import request from './request'

export interface AnnouncementItem {
  id: number
  title: string
  content?: string
  createTime: string
}

export const getAnnouncementList = () => {
  return request.get<AnnouncementItem[]>('/announcements/list')
}

export const getAnnouncementDetail = (id: number | string) => {
  return request.get<AnnouncementItem>(`/announcements/detail/${id}`)
}
