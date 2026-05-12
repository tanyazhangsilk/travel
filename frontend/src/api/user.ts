import request from './request'

export interface LoginResponse {
  token: string
  user: any
}

export const login = (username: string, password: string) => {
  return request.post<LoginResponse>('/auth/login', { username, password })
}

export const register = (data: any) => {
  return request.post('/auth/register', data)
}

export const getUserInfo = () => {
  return request.get('/user/info')
}

export const updateUserInfo = (data: any) => {
  return request.put('/user/info', data)
}

export const updatePassword = (oldPassword: string, newPassword: string) => {
  return request.put('/user/password', { oldPassword, newPassword })
}

export const uploadAvatar = (file: File) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/user/avatar', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
