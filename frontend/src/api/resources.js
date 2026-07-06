import http from './http'

export const resourceApi = {
  list(endpoint, params) {
    return http.get(`/${endpoint}`, { params })
  },
  create(endpoint, data) {
    return http.post(`/${endpoint}`, data)
  },
  update(endpoint, id, data) {
    return http.put(`/${endpoint}/${id}`, data)
  },
  remove(endpoint, id) {
    return http.delete(`/${endpoint}/${id}`)
  }
}
