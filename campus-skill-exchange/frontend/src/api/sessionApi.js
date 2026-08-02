import client from './client';

export const sessionApi = {
  schedule: (payload) => client.post('/sessions', payload),
  getById: (id) => client.get(`/sessions/${id}`),
  update: (id, payload) => client.put(`/sessions/${id}`, payload),
  list: (params) => client.get('/sessions', { params }),
  complete: (id) => client.patch(`/sessions/${id}/complete`),
  cancel: (id) => client.patch(`/sessions/${id}/cancel`),
};
