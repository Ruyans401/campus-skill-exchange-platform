import client from './client';

export const leaderboardApi = {
  top: (params) => client.get('/leaderboard', { params }),
  mine: () => client.get('/leaderboard/me'),
};
