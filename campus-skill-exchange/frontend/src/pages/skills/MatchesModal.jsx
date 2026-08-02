import React, { useEffect, useState } from 'react';
import { X } from 'lucide-react';
import toast from 'react-hot-toast';
import { skillApi } from '../../api/skillApi';
import { requestApi } from '../../api/requestApi';
import Spinner from '../../components/common/Spinner';
import EmptyState from '../../components/common/EmptyState';

export default function MatchesModal({ skill, onClose }) {
  const [matches, setMatches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [sendingTo, setSendingTo] = useState(null);
  const [message, setMessage] = useState('');

  useEffect(() => {
    skillApi
      .matches(skill.id, { size: 20 })
      .then(({ data }) => setMatches(data.data.content))
      .finally(() => setLoading(false));
  }, [skill.id]);

  const handleSend = async (teacherId) => {
    try {
      await requestApi.create({ teacherId, skillId: skill.id, message });
      toast.success('Request sent!');
      setSendingTo(null);
      setMessage('');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not send request');
    }
  };

  return (
    <div className="fixed inset-0 z-20 flex items-center justify-center bg-black/40 px-4">
      <div className="w-full max-w-md rounded-xl bg-white p-5 shadow-lg max-h-[80vh] overflow-y-auto">
        <div className="flex items-center justify-between mb-4">
          <h2 className="font-semibold text-gray-800">Teachers for "{skill.name}"</h2>
          <button onClick={onClose} className="text-gray-400 hover:text-gray-600">
            <X size={18} />
          </button>
        </div>

        {loading ? (
          <div className="flex justify-center py-8">
            <Spinner />
          </div>
        ) : matches.length === 0 ? (
          <EmptyState title="No teachers found yet" description="Check back later or list this skill yourself." />
        ) : (
          <ul className="space-y-3">
            {matches.map((m) => (
              <li key={m.id} className="rounded-lg border border-gray-200 p-3">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="font-medium text-gray-800">{m.userFullName}</p>
                    <p className="text-xs text-gray-500">{m.proficiencyLevel || 'Level not specified'}</p>
                  </div>
                  {sendingTo === m.userId ? null : (
                    <button className="btn-secondary text-xs" onClick={() => setSendingTo(m.userId)}>
                      Request
                    </button>
                  )}
                </div>
                {sendingTo === m.userId && (
                  <div className="mt-3 space-y-2">
                    <textarea
                      className="input-field text-sm"
                      rows={2}
                      placeholder="Add a short message (optional)"
                      value={message}
                      onChange={(e) => setMessage(e.target.value)}
                    />
                    <div className="flex gap-2">
                      <button className="btn-primary text-xs" onClick={() => handleSend(m.userId)}>
                        Send Request
                      </button>
                      <button className="btn-secondary text-xs" onClick={() => setSendingTo(null)}>
                        Cancel
                      </button>
                    </div>
                  </div>
                )}
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
