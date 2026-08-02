import client from './client';

export const skillApi = {
  create: (payload) => client.post('/skills', payload),
  list: (params) => client.get('/skills', { params }),
  search: (keyword, params) => client.get('/skills/search', { params: { keyword, ...params } }),
  categories: () => client.get('/skills/categories'),
  addMySkill: (payload) => client.post('/skills/me', payload),
  removeMySkill: (userSkillId) => client.delete(`/skills/me/${userSkillId}`),
  myList: () => client.get('/skills/me'),
  userList: (userId) => client.get(`/skills/user/${userId}`),
  matches: (skillId, params) => client.get(`/skills/${skillId}/matches`, { params }),
};
