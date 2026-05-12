import request from '../request'

export interface AdminCommentItem {
  id: number
  userId: number
  sourceType: 'attraction' | 'forum'  // 景点评论 | 论坛回复
  sourceName: string                   // 景点名 或 帖子标题
  content: string
  images?: string
  parentId?: number
  createTime: string
  username: string
}

export interface AdminCommentListResult {
  list: AdminCommentItem[]
  total: number
}

export const getAdminCommentList = (params?: {
  username?: string
  attractionId?: number
  sourceType?: 'all' | 'attraction' | 'forum'
  page?: number
  size?: number
}) => {
  return request.get<AdminCommentListResult>('/admin/comments', { params })
}

export const deleteAdminComment = (id: number, sourceType: 'attraction' | 'forum' = 'attraction') => {
  return request.delete(`/admin/comments/${id}`, { params: { sourceType } })
}
