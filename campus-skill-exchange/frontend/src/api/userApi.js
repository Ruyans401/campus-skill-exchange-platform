import client from './client';

export const userApi = {
  getMe: () => client.get('/users/me'),
  getById: (id) => client.get(`/users/${id}`),
  updateMe: (payload) => client.put('/users/me', payload),
  getMyProfile: () => client.get('/users/me/profile'),
  getProfile: (id) => client.get(`/users/${id}/profile`),
  updateMyProfile: (payload) => client.put('/users/me/profile', payload),
  search: (keyword, params) => client.get('/users/search', { params: { keyword, ...params } }),
  listAll: (params) => client.get('/users', { params }),
  setActive: (id, active) => client.patch(`/users/${id}/status`, null, { params: { active } }),
};
