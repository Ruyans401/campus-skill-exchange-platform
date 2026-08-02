import React, { useEffect, useRef, useState } from 'react';
import { Send } from 'lucide-react';
import { chatApi } from '../../api/chatApi';
import { userApi } from '../../api/userApi';
import { useAuth } from '../../context/AuthContext';
import { useWebSocket } from '../../hooks/useWebSocket';
import Spinner from '../../components/common/Spinner';
import EmptyState from '../../components/common/EmptyState';

export default function ChatPage() {
  const { user } = useAuth();
  const [partners, setPartners] = useState([]);
  const [partnerNames, setPartnerNames] = useState({});
  const [activePartner, setActivePartner] = useState(null);
  const [messages, setMessages] = useState([]);
  const [draft, setDraft] = useState('');
  const [loading, setLoading] = useState(true);
  const bottomRef = useRef(null);

  const { sendChatMessage } = useWebSocket({
    onMessage: (msg) => {
      if (msg.senderId === activePartner || msg.receiverId === activePartner) {
        setMessages((prev) => [...prev, msg]);
      }
    },
  });

  useEffect(() => {
    chatApi
      .partners()
      .then(async ({ data }) => {
        const ids = data.data;
        setPartners(ids);
        const names = {};
        await Promise.all(
          ids.map(async (id) => {
            try {
              const { data: userData } = await userApi.getById(id);
              names[id] = userData.data.fullName;
            } catch {
              names[id] = `User #${id}`;
            }
          })
        );
        setPartnerNames(names);
        if (ids.length > 0) setActivePartner(ids[0]);
      })
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (!activePartner) return;
    chatApi.conversation(activePartner, { size: 50 }).then(({ data }) => {
      setMessages(data.data.content);
    });
  }, [activePartner]);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleSend = () => {
    if (!draft.trim() || !activePartner) return;
    const payload = { receiverId: activePartner, message: draft };
    sendChatMessage(payload);
    setMessages((prev) => [
      ...prev,
      { senderId: user.id, receiverId: activePartner, message: draft, createdAt: new Date().toISOString() },
    ]);
    setDraft('');
  };

  if (loading) {
    return (
      <div className="flex justify-center py-16">
        <Spinner />
      </div>
    );
  }

  if (partners.length === 0) {
    return (
      <EmptyState
        title="No conversations yet"
        description="Once you exchange a request or message someone, your conversations will show up here."
      />
    );
  }

  return (
    <div className="flex h-[calc(100vh-8rem)] gap-4">
      <div className="w-64 shrink-0 card overflow-y-auto">
        <h2 className="mb-3 text-sm font-semibold text-gray-500 uppercase">Conversations</h2>
        <ul className="space-y-1">
          {partners.map((id) => (
            <li key={id}>
              <button
                onClick={() => setActivePartner(id)}
                className={`w-full rounded-lg px-3 py-2 text-left text-sm ${
                  activePartner === id ? 'bg-primary-50 text-primary-700 font-medium' : 'hover:bg-gray-100 text-gray-700'
                }`}
              >
                {partnerNames[id] || `User #${id}`}
              </button>
            </li>
          ))}
        </ul>
      </div>

      <div className="flex-1 card flex flex-col">
        <div className="flex-1 overflow-y-auto space-y-2 pr-1">
          {messages.map((m, idx) => {
            const mine = m.senderId === user.id;
            return (
              <div key={m.id || idx} className={`flex ${mine ? 'justify-end' : 'justify-start'}`}>
                <div
                  className={`max-w-[70%] rounded-lg px-3 py-2 text-sm ${
                    mine ? 'bg-primary-600 text-white' : 'bg-gray-100 text-gray-800'
                  }`}
                >
                  {m.message}
                </div>
              </div>
            );
          })}
          <div ref={bottomRef} />
        </div>

        <div className="mt-3 flex gap-2">
          <input
            className="input-field"
            placeholder="Type a message..."
            value={draft}
            onChange={(e) => setDraft(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && handleSend()}
          />
          <button className="btn-primary" onClick={handleSend}>
            <Send size={16} />
          </button>
        </div>
      </div>
    </div>
  );
}
