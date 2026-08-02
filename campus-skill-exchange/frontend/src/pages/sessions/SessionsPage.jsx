import React, { useEffect, useState } from 'react';
import { format } from 'date-fns';
import toast from 'react-hot-toast';
import { sessionApi } from '../../api/sessionApi';
import { certificateApi } from '../../api/certificateApi';
import Spinner from '../../components/common/Spinner';
import EmptyState from '../../components/common/EmptyState';
import Pagination from '../../components/common/Pagination';
import StatusBadge from '../../components/common/StatusBadge';

export default function SessionsPage() {
  const [sessions, setSessions] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    sessionApi
      .list({ page, size: 10 })
      .then(({ data }) => {
        setSessions(data.data.content);
        setTotalPages(data.data.totalPages);
      })
      .finally(() => setLoading(false));
  };

  useEffect(load, [page]);

  const complete = async (id) => {
    try {
      await sessionApi.complete(id);
      toast.success('Session marked completed');
      load();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Action failed');
    }
  };

  const cancel = async (id) => {
    try {
      await sessionApi.cancel(id);
      toast.success('Session cancelled');
      load();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Action failed');
    }
  };

  const getCertificate = async (id) => {
    try {
      const { data } = await certificateApi.generate(id);
      toast.success('Certificate generated: ' + data.data.certificateCode);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not generate certificate');
    }
  };

  return (
    <div>
      <h1 className="text-xl font-semibold text-gray-800">Sessions</h1>

      {loading ? (
        <div className="flex justify-center py-16">
          <Spinner />
        </div>
      ) : sessions.length === 0 ? (
        <EmptyState title="No sessions scheduled yet" description="Accept a request to schedule your first session." />
      ) : (
        <ul className="mt-4 space-y-3">
          {sessions.map((s) => (
            <li key={s.id} className="card flex items-center justify-between flex-wrap gap-3">
              <div>
                <p className="font-medium text-gray-800">
                  {s.skillName} with {s.teacherName === s.learnerName ? s.teacherName : `${s.teacherName} & ${s.learnerName}`}
                </p>
                <p className="text-sm text-gray-500 mt-1">
                  {format(new Date(s.scheduledAt), 'PPP p')} · {s.durationMinutes} min
                </p>
                {s.meetingLink && (
                  <a href={s.meetingLink} target="_blank" rel="noreferrer" className="text-sm text-primary-600 hover:underline">
                    Join meeting
                  </a>
                )}
              </div>
              <div className="flex items-center gap-3">
                <StatusBadge status={s.status} />
                {s.status === 'SCHEDULED' && (
                  <>
                    <button className="btn-primary text-xs" onClick={() => complete(s.id)}>
                      Mark Completed
                    </button>
                    <button className="btn-secondary text-xs" onClick={() => cancel(s.id)}>
                      Cancel
                    </button>
                  </>
                )}
                {s.status === 'COMPLETED' && (
                  <button className="btn-secondary text-xs" onClick={() => getCertificate(s.id)}>
                    Get Certificate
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
