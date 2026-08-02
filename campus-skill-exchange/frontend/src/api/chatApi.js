import client from './client';

export const chatApi = {
  send: (payload) => client.post('/chat/send', payload),
  conversation: (otherUserId, params) => client.get(`/chat/conversation/${otherUserId}`, { params }),
  partners: () => client.get('/chat/partners'),
  unreadCount: () => client.get('/chat/unread-count'),
};
