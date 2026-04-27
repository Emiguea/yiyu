import request from '@/utils/request'

export function getScaleList() {
  return request({
    url: '/scales/list',
    method: 'get'
  })
}

export function getScaleDetail(id) {
  return request({
    url: `/scales/detail/${id}`,
    method: 'get'
  })
}

export function getQuestions(scaleId) {
  return request({
    url: `/scales/${scaleId}/questions`,
    method: 'get'
  })
}
