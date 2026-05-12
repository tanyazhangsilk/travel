import request from './request'

export interface Waypoint {
  order: number
  attractionId: number
  name: string
  location: string
  latitude: number
  longitude: number
}

export interface PlanResult {
  waypoints: Waypoint[]
  totalDistanceKm: number
}

export const optimizeRoute = (attractionIds: number[]) => {
  return request.post<PlanResult>('/user/plan/optimize', { attractionIds })
}
