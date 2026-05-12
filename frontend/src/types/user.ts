export interface User {
  id: number
  username: string
  email: string
  phone?: string
  avatar?: string
  role: 'user' | 'admin'
  createTime: string
}

export interface LoginForm {
  username: string
  password: string
}

export interface RegisterForm {
  username: string
  password: string
  email: string
  phone?: string
}
