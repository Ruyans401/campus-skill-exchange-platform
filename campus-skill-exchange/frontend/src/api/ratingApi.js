import client from './client';

export const ratingApi = {
  create: (payload) => client.post('/ratings', payload),
  listForUser: (userId, params) => client.get(`/ratings/user/${userId}`, { params }),
};
