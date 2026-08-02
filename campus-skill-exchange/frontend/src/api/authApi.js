import client from './client';

export const authApi = {
  register: (payload) => client.post('/auth/register', payload),
  login: (payload) => client.post('/auth/login', payload),
  refresh: (refreshToken) => client.post('/auth/refresh', { refreshToken }),
  logout: () => client.post('/auth/logout'),
  changePassword: (payload) => client.post('/auth/change-password', payload),
};
