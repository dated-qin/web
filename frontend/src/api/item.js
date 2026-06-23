import { get, post, put, del } from '@/utils/request'

export function createItem(data) {
  return post('/item', data)
}

export function getItemList(params) {
  return get('/item', params)
}

export function getMyItems(params) {
  return get('/item/my', params)
}

export function getItemDetail(id) {
  return get(`/item/${id}`)
}

export function updateItem(id, data) {
  return put(`/item/${id}`, data)
}

export function deleteItem(id) {
  return del(`/item/${id}`)
}

import request from '@/utils/request'

export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/image', formData)
}

export function getHomeStats() {
  return get('/home/stats')
}
