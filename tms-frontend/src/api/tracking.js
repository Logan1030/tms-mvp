import request from './request'

export const trackingAPI = {
  add: (data) => request.post('/api/tracking', data),
  listByOrder: (orderId) => request.get(`/api/tracking/order/${orderId}`)
}
