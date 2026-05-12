import request from './request'

export const submitReport = (data: { sourceType: 'attraction' | 'forum'; sourceId: number; reason?: string }) => {
  return request.post('/user/report', data)
}
