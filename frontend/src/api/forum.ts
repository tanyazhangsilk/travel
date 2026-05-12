import request from './request'

export interface ForumPostItem {
  id: number
  userId: number
  username?: string
  userAvatar?: string
  title: string
  content: string
  images?: string
  status?: string
  replyCount?: number
  createTime: string
}

export interface ForumReplyItem {
  id: number
  postId: number
  userId: number
  username?: string
  userAvatar?: string
  content: string
  images?: string
  parentId?: number
  createTime: string
}

export interface ForumPostListResult {
  list: ForumPostItem[]
  total: number
}

export const getForumPostList = (params?: { page?: number; size?: number }) => {
  return request.get<ForumPostListResult>('/forum/posts', { params })
}

export const getForumPostDetail = (id: number | string) => {
  return request.get<ForumPostItem>(`/forum/posts/${id}`)
}

export const createForumPost = (data: { title: string; content?: string; images?: string }) => {
  return request.post<ForumPostItem>('/forum/posts', data)
}

export const uploadForumImage = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post<string>('/forum/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export const getForumReplies = (postId: number | string) => {
  return request.get<ForumReplyItem[]>(`/forum/posts/${postId}/replies`)
}

export const addForumReply = (
  postId: number | string,
  data: { content: string; images?: string; parentId?: number }
) => {
  return request.post<ForumReplyItem>(`/forum/posts/${postId}/replies`, data)
}

export const deleteForumReply = (id: number) => {
  return request.delete(`/forum/replies/${id}`)
}
