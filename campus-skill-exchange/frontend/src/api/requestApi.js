import client from './client';

export const requestApi = {
  create: (payload) => client.post('/requests', payload),
  getById: (id) => client.get(`/requests/${id}`),
  updateStatus: (id, status) => client.patch(`/requests/${id}/status`, { status }),
  listAll: (params) => client.get('/requests', { params }),
  incoming: (params) => client.get('/requests/incoming', { params }),
  outgoing: (params) => client.get('/requests/outgoing', { params }),
};
