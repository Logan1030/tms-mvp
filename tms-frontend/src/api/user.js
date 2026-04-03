import request from './request'

export const userAPI = {
  // 登录
  login: (data) => {
    return request({
      url: '/auth/login',
      method: 'post',
      data
    })
  },
  
  // 登出
  logout: () => {
    return request({
      url: '/auth/logout',
      method: 'post'
    })
  },
  
  // 获取用户列表
  list: (params) => {
    return request({
      url: '/users',
      method: 'get',
      params
    })
  },
  
  // 获取用户详情
  detail: (id) => {
    return request({
      url: `/users/${id}`,
      method: 'get'
    })
  },
  
  // 创建用户
  create: (data) => {
    return request({
      url: '/users',
      method: 'post',
      data
    })
  },
  
  // 更新用户
  update: (id, data) => {
    return request({
      url: `/users/${id}`,
      method: 'put',
      data
    })
  },
  
  // 删除用户
  delete: (id) => {
    return request({
      url: `/users/${id}`,
      method: 'delete'
    })
  }
}
