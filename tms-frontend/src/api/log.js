import request from './request'

export const logAPI = {
  // 获取操作日志列表
  list: (params) => {
    return request({
      url: '/logs',
      method: 'get',
      params
    })
  }
}
