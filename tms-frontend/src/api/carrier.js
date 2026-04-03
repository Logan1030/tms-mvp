import request from './request'

export const carrierAPI = {
  list: (params) => request.get('/api/carriers', { params }),
  get: (id) => request.get(`/api/carriers/${id}`),
  create: (data) => request.post('/api/carriers', data),
  update: (id, data) => request.put(`/api/carriers/${id}`, data),
  delete: (id) => request.delete(`/api/carriers/${id}`)
}
