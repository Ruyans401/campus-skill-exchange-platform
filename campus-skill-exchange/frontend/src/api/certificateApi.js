import client from './client';

export const certificateApi = {
  generate: (sessionId) => client.post(`/certificates/session/${sessionId}`),
  list: (params) => client.get('/certificates', { params }),
  download: (id) => client.get(`/certificates/${id}/download`, { responseType: 'blob' }),
};
