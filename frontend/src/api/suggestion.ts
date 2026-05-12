import request from './request'

export interface SuggestionItem {
  id: number
  userId: number
  username?: string
  attractionId?: number
  attractionName?: string
  content: string
  images?: string
  status: string
  createTime: string
}

// 用户提交景点意见
export const addSuggestion = (payload: { attractionId?: number | null; content: string; images?: string[] }) => {
  const body: any = { content: payload.content }
  if (payload.attractionId) {
    body.attractionId = payload.attractionId
  }
  if (payload.images && payload.images.length) {
    body.images = JSON.stringify(payload.images)
  }
  return request.post<SuggestionItem>('/suggestions', body)
}

// 当前登录用户的意见列表
export const getMySuggestions = () => {
  return request.get<SuggestionItem[]>('/suggestions/my')
}

// 管理端：意见列表
export const getAdminSuggestions = (params?: { status?: string; attractionId?: number; keyword?: string }) => {
  return request.get<SuggestionItem[]>('/admin/suggestions', { params })
}

// 管理端：更新意见状态
export const updateSuggestionStatus = (id: number, status: string) => {
  return request.put(`/admin/suggestions/${id}`, { status })
}

// 用户删除自己的意见
export const deleteSuggestion = (id: number) => {
  return request.delete(`/suggestions/${id}`)
}

