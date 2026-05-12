import request from '../request'

export interface AdminForumPostItem {
  id: number
  userId: number
  username?: string
  userAvatar?: string
  title: string
  content?: string
  images?: string
  status: string
  replyCount?: number
  createTime?: string
}

export interface AdminForumPostListResult {
  list: AdminForumPostItem[]
  total: number
}

export const getAdminForumPosts = (params?: {
  keyword?: string
  status?: string
  page?: number
  size?: number
}) => {
  return request.get<AdminForumPostListResult>('/admin/forum/posts', { params })
}

export const deleteAdminForumPost = (id: number) => {
  return request.delete(`/admin/forum/posts/${id}`)
}

export const restoreAdminForumPost = (id: number) => {
  return request.put(`/admin/forum/posts/${id}/restore`)
}

export interface AdminForumReplyItem {
  id: number
  postId: number
  userId?: number
  username?: string
  userAvatar?: string
  content?: string
  images?: string
  parentId?: number
  createTime?: string
}

export const getAdminForumPostDetail = (id: number) => {
  return request.get<AdminForumPostItem>(`/admin/forum/posts/${id}`)
}

export const getAdminForumReplies = (postId: number) => {
  return request.get<AdminForumReplyItem[]>(`/admin/forum/posts/${postId}/replies`)
}

export const deleteAdminForumReply = (id: number) => {
  return request.delete(`/admin/forum/replies/${id}`)
}
