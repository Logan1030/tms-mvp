import request from './request'

export const settlementAPI = {
  // 获取结算汇总
  getSummary: () => {
    return request({
      url: '/settlements/summary',
      method: 'get'
    })
  },
  
  // 获取承运商结算
  getCarrierSettlement: (carrierId) => {
    return request({
      url: `/settlements/carrier/${carrierId}`,
      method: 'get'
    })
  }
}
