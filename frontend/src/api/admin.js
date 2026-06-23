import { get, put } from '@/utils/request'

export function getUsers(params) {
  return get('/admin/users', params)
}

export function updateUserStatus(id, status) {
  return put(`/admin/users/${id}/status`, { status })
}
