import request from './request'

export interface FavoriteItem {
  id: number
  attractionId: number
  attractionName: string
  attractionLocation: string
  attractionPrice: number
  attractionImage: string
  createTime: string
}

export const getMyFavorites = () => {
  return request.get<FavoriteItem[]>('/favorites')
}

export const addFavorite = (attractionId: number | string) => {
  return request.post(`/favorites/${attractionId}`)
}

export const removeFavorite = (attractionId: number | string) => {
  return request.delete(`/favorites/${attractionId}`)
}

