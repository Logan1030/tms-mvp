import request from './request'

export const orderAPI = {
  // 获取订单列表
  list: (params) => {
    return request({
      url: '/orders',
      method: 'get',
      params
    })
  },
  
  // 获取订单详情
  detail: (id) => {
    return request({
      url: `/orders/${id}`,
      method: 'get'
    })
  },
  
  // 创建订单
  create: (data) => {
    return request({
      url: '/orders',
      method: 'post',
      data
    })
  },
  
  // 更新订单
  update: (id, data) => {
    return request({
      url: `/orders/${id}`,
      method: 'put',
      data
    })
  },
  
  // 审核订单
  audit: (id, data) => {
    return request({
      url: `/orders/${id}/audit`,
      method: 'post',
      data
    })
  },
  
  // 分配运力
  assign: (id, data) => {
    return request({
      url: `/orders/${id}/assign`,
      method: 'post',
      data
    })
  }
}
