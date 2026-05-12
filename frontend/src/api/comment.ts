import request from './request'

export interface CommentItem {
  id: number
  userId: number
  attractionId: number
  content: string
  images?: string
  parentId?: number
  createTime: string
  username: string
  userAvatar?: string
}

export const getCommentsByAttraction = (attractionId: number | string) => {
  return request.get<CommentItem[]>(`/comments/attraction/${attractionId}`)
}

export const addComment = (
  attractionId: number | string,
  content: string,
  parentId?: number,
  images?: string[]
) => {
  return request.post<CommentItem>(`/comments/attraction/${attractionId}`, {
    content,
    parentId,
    images: images && images.length ? JSON.stringify(images) : undefined
  })
}

export const deleteComment = (id: number) => {
  return request.delete(`/comments/${id}`)
}

