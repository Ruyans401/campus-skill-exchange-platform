import React, { useEffect, useState } from 'react';
import { formatDistanceToNow } from 'date-fns';
import { notificationApi } from '../../api/notificationApi';
import Spinner from '../../components/common/Spinner';
import EmptyState from '../../components/common/EmptyState';

export default function NotificationsPage() {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    notificationApi
      .list({ size: 30 })
      .then(({ data }) => setNotifications(data.data.content))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const markAllRead = async () => {
    await notificationApi.markAllRead();
    load();
  };

  return (
    <div>
      <div className="flex items-center justify-between">
        <h1 className="text-xl font-semibold text-gray-800">Notifications</h1>
        <button className="btn-secondary text-sm" onClick={markAllRead}>
          Mark all as read
        </button>
      </div>

      {loading ? (
        <div className="flex justify-center py-16">
          <Spinner />
        </div>
      ) : notifications.length === 0 ? (
        <EmptyState title="You're all caught up" />
      ) : (
        <ul className="mt-4 space-y-2">
          {notifications.map((n) => (
            <li key={n.id} className={`card ${!n.read ? 'border-primary-300 bg-primary-50/40' : ''}`}>
              <p className="font-medium text-gray-800">{n.title}</p>
              <p className="text-sm text-gray-600 mt-0.5">{n.message}</p>
              <p className="text-xs text-gray-400 mt-1">
                {formatDistanceToNow(new Date(n.createdAt), { addSuffix: true })}
              </p>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
