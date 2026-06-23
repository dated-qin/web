import { get, post, del } from '@/utils/request'

export function getCategories() {
  return get('/category')
}

export function createCategory(data) {
  return post('/category', data)
}

export function deleteCategory(id) {
  return del(`/category/${id}`)
}
