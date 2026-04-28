import request from '@/utils/request'

export function submitAssessment(data) {
  return request({
    url: '/assessment/submit',
    method: 'post',
    data
  })
}

export function getResult(recordId) {
  return request({
    url: `/assessment/result/${recordId}`,
    method: 'get'
  })
}

export function getHistory(pageNum, pageSize) {
  return request({
    url: '/assessment/history',
    method: 'get',
    params: {
      pageNum,
      pageSize
    }
  })
}

export function getAllHistory() {
  return request({
    url: '/assessment/history/all',
    method: 'get'
  })
}

export function getTrend(scaleId) {
  return request({
    url: '/assessment/trend',
    method: 'get',
    params: { scaleId }
  })
}
