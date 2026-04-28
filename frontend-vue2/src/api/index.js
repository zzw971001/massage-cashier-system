import request from './request'

export const dashboardApi = {
  summary: () => request.get('/dashboard/summary')
}

export const serviceApi = {
  page: params => request.get('/services', { params }),
  available: () => request.get('/services/available'),
  create: data => request.post('/services', data),
  update: (id, data) => request.put(`/services/${id}`, data),
  remove: id => request.delete(`/services/${id}`)
}

export const roomApi = {
  page: params => request.get('/rooms', { params }),
  available: () => request.get('/rooms/available'),
  create: data => request.post('/rooms', data),
  update: (id, data) => request.put(`/rooms/${id}`, data),
  markFree: id => request.put(`/rooms/${id}/free`)
}

export const technicianApi = {
  page: params => request.get('/technicians', { params }),
  available: () => request.get('/technicians/available'),
  create: data => request.post('/technicians', data),
  update: (id, data) => request.put(`/technicians/${id}`, data)
}

export const memberApi = {
  page: params => request.get('/members', { params }),
  create: data => request.post('/members', data),
  update: (id, data) => request.put(`/members/${id}`, data),
  recharge: (id, data) => request.post(`/members/${id}/recharge`, data)
}

export const orderApi = {
  page: params => request.get('/orders', { params }),
  detail: id => request.get(`/orders/${id}`),
  create: data => request.post('/orders', data),
  pay: (id, data) => request.post(`/orders/${id}/pay`, data),
  cancel: id => request.post(`/orders/${id}/cancel`)
}
