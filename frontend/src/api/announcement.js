import { get, post, put, del } from '@/utils/request'

export function getAnnouncements(params) {
  return get('/announcement', params)
}

export function getAnnouncementDetail(id) {
  return get(`/announcement/${id}`)
}

export function createAnnouncement(data) {
  return post('/announcement', data)
}

export function updateAnnouncement(id, data) {
  return put(`/announcement/${id}`, data)
}

export function deleteAnnouncement(id) {
  return del(`/announcement/${id}`)
}
