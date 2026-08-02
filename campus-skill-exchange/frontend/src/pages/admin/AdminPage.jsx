import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { userApi } from '../../api/userApi';
import { adminApi } from '../../api/adminApi';
import Spinner from '../../components/common/Spinner';
import Pagination from '../../components/common/Pagination';

export default function AdminPage() {
  const [tab, setTab] = useState('users');
  const [users, setUsers] = useState([]);
  const [logs, setLogs] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    const request = tab === 'users' ? userApi.listAll({ page, size: 10 }) : adminApi.auditLogs({ page, size: 15 });
    request
      .then(({ data }) => {
        if (tab === 'users') setUsers(data.data.content);
        else setLogs(data.data.content);
        setTotalPages(data.data.totalPages);
      })
      .finally(() => setLoading(false));
  };

  useEffect(load, [tab, page]);

  const toggleActive = async (id, active) => {
    try {
      await userApi.setActive(id, !active);
      toast.success('User status updated');
      load();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Action failed');
    }
  };

  return (
    <div>
      <h1 className="text-xl font-semibold text-gray-800">Admin</h1>

      <div className="mt-4 flex gap-2 border-b border-gray-200">
        {['users', 'audit-logs'].map((t) => (
          <button
            key={t}
            onClick={() => {
              setTab(t);
              setPage(0);
            }}
            className={`px-4 py-2 text-sm font-medium border-b-2 -mb-px ${
              tab === t ? 'border-primary-600 text-primary-700' : 'border-transparent text-gray-500'
            }`}
          >
            {t === 'users' ? 'Users' : 'Audit Logs'}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="flex justify-center py-16">
          <Spinner />
        </div>
      ) : tab === 'users' ? (
        <table className="mt-4 w-full text-sm">
          <thead>
            <tr className="text-left text-gray-500 border-b border-gray-200">
              <th className="py-2">Name</th>
              <th>Email</th>
              <th>Role</th>
              <th>Status</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id} className="border-b border-gray-100">
                <td className="py-2">{u.fullName}</td>
                <td>{u.email}</td>
                <td>{u.role}</td>
                <td>{u.active ? 'Active' : 'Suspended'}</td>
                <td>
                  <button className="btn-secondary text-xs" onClick={() => toggleActive(u.id, u.active)}>
                    {u.active ? 'Suspend' : 'Activate'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      ) : (
        <ul className="mt-4 space-y-2">
          {logs.map((log) => (
            <li key={log.id} className="card">
              <p className="text-sm text-gray-800">
                <span className="font-medium">{log.userFullName || 'System'}</span> — {log.action}
              </p>
              {log.details && <p className="text-xs text-gray-500 mt-1">{log.details}</p>}
            </li>
          ))}
        </ul>
      )}

      <Pagination page={page} totalPages={totalPages} onChange={setPage} />
    </div>
  );
}
