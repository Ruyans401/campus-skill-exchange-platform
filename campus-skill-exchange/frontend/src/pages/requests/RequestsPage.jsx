import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { requestApi } from '../../api/requestApi';
import Spinner from '../../components/common/Spinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import StatusBadge from '../../components/common/StatusBadge';

export default function RequestsPage() {
  const [tab, setTab] = useState('incoming');
  const [requests, setRequests] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    const fn = tab === 'incoming' ? requestApi.incoming : requestApi.outgoing;
    fn({ page, size: 10 })
      .then(({ data }) => {
        setRequests(data.data.content);
        setTotalPages(data.data.totalPages);
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tab, page]);

  const act = async (id, status) => {
    try {
      await requestApi.updateStatus(id, status);
      toast.success(`Request ${status.toLowerCase()}`);
      load();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Action failed');
    }
  };

  return (
    <div>
      <h1 className="text-xl font-semibold text-gray-800">Requests</h1>

      <div className="mt-4 flex gap-2 border-b border-gray-200">
        {['incoming', 'outgoing'].map((t) => (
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
            {t === 'incoming' ? 'Incoming' : 'Outgoing'}
          </button>
        ))}
      </div>

      {loading ? (
        <div className="flex justify-center py-16">
          <Spinner />
        </div>
      ) : requests.length === 0 ? (
        <EmptyState title="No requests yet" />
      ) : (
        <ul className="mt-4 space-y-3">
          {requests.map((r) => (
            <li key={r.id} className="card flex items-center justify-between flex-wrap gap-3">
              <div>
                <p className="font-medium text-gray-800">
                  {r.skillName} — {tab === 'incoming' ? r.requesterName : r.teacherName}
                </p>
                {r.message && <p className="text-sm text-gray-500 mt-1">{r.message}</p>}
              </div>
              <div className="flex items-center gap-3">
                <StatusBadge status={r.status} />
                {tab === 'incoming' && r.status === 'PENDING' && (
                  <>
                    <button className="btn-primary text-xs" onClick={() => act(r.id, 'ACCEPTED')}>
                      Accept
                    </button>
                    <button className="btn-secondary text-xs" onClick={() => act(r.id, 'REJECTED')}>
                      Reject
                    </button>
                  </>
                )}
                {tab === 'outgoing' && r.status === 'PENDING' && (
                  <button className="btn-secondary text-xs" onClick={() => act(r.id, 'CANCELLED')}>
                    Cancel
                  </button>
                )}
              </div>
            </li>
          ))}
        </ul>
      )}

      <Pagination page={page} totalPages={totalPages} onChange={setPage} />
    </div>
  );
}
