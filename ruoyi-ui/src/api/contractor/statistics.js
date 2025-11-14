import request from '@/utils/request'

export function trainingRateStatistics(query) {
  return request({
    url: '/statistics/trainingRate',
    method: 'get',
    params: query
  })
}


export function toolInventoryRateStatistics(query) {
  return request({
    url: '/statistics/toolInventoryRate',
    method: 'get',
    params: query
  })
}
