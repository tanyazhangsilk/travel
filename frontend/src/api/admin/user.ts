import request from '../request'

export interface AdminUserItem {
  id: number
  username: string
  email?: string
  phone?: string
  avatar?: string
  role: string
  status?: string
  createTime: string
  updateTime?: string
}

export interface AdminUserListResult {
  list: AdminUserItem[]
  total: number
}

export const getAdminUserList = (params?: { keyword?: string; page?: number; size?: number }) => {
  return request.get<AdminUserListResult>('/admin/users', { params })
}

export const addAdminUser = (data: { username: string; password: string; email?: string; phone?: string; role?: string }) => {
  return request.post<AdminUserItem>('/admin/users', data)
}

export const updateAdminUser = (id: number, data: { email?: string; phone?: string; role?: string; status?: string }) => {
  return request.put<AdminUserItem>(`/admin/users/${id}`, data)
}

export const resetUserPassword = (id: number, newPassword: string) => {
  return request.put(`/admin/users/${id}/password`, { newPassword })
}

export const deleteAdminUser = (id: number) => {
  return request.delete(`/admin/users/${id}`)
}
