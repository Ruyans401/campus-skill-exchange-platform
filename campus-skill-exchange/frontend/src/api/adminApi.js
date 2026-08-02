import client from './client';

export const adminApi = {
  auditLogs: (params) => client.get('/admin/audit-logs', { params }),
};
