import request from './request'

export const exceptionAPI = {
  // 登记异常
  create: (data) => {
    return request({
      url: '/exceptions',
      method: 'post',
      data
    })
  },
  
  // 查询订单异常
  listByOrder: (orderId) => {
    return request({
      url: '/exceptions',
      method: 'get',
      params: { orderId }
    })
  },
  
  // 查询单个异常
  detail: (id) => {
    return request({
      url: `/exceptions/${id}`,
      method: 'get'
    })
  },
  
  // 处理异常
  resolve: (id, data) => {
    return request({
      url: `/exceptions/${id}/resolve`,
      method: 'put',
      data
    })
  }
}
