import client from './client';

export const notificationApi = {
  list: (params) => client.get('/notifications', { params }),
  unreadCount: () => client.get('/notifications/unread-count'),
  markAllRead: () => client.patch('/notifications/read-all'),
  markRead: (id) => client.patch(`/notifications/${id}/read`),
};
