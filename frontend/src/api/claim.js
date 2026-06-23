import { get, post, put } from '@/utils/request'

export function createClaim(data) {
  return post('/claim', data)
}

export function getMyClaims(params) {
  return get('/claim/my', params)
}

export function getAdminClaims(params) {
  return get('/claim/admin', params)
}

export function auditClaim(id, data) {
  return put(`/claim/${id}/audit`, data)
}
