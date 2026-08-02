import React from 'react';

const COLORS = {
  PENDING: 'bg-amber-100 text-amber-800',
  ACCEPTED: 'bg-green-100 text-green-800',
  REJECTED: 'bg-red-100 text-red-800',
  CANCELLED: 'bg-gray-100 text-gray-700',
  COMPLETED: 'bg-blue-100 text-blue-800',
  SCHEDULED: 'bg-indigo-100 text-indigo-800',
  IN_PROGRESS: 'bg-purple-100 text-purple-800',
  NO_SHOW: 'bg-red-100 text-red-800',
};

export default function StatusBadge({ status }) {
  return <span className={`badge ${COLORS[status] || 'bg-gray-100 text-gray-700'}`}>{status}</span>;
}
