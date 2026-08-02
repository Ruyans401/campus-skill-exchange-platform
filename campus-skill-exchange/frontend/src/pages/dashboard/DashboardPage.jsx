import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { BookOpen, Inbox, CalendarClock, Trophy } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { requestApi } from '../../api/requestApi';
import { sessionApi } from '../../api/sessionApi';
import { leaderboardApi } from '../../api/leaderboardApi';

export default function DashboardPage() {
  const { user } = useAuth();
  const [stats, setStats] = useState({ incoming: 0, sessions: 0, points: 0 });

  useEffect(() => {
    Promise.all([
      requestApi.incoming({ status: 'PENDING', size: 1 }),
      sessionApi.list({ size: 1 }),
      leaderboardApi.mine(),
    ])
      .then(([incoming, sessions, leaderboard]) => {
        setStats({
          incoming: incoming.data.data.totalElements,
          sessions: sessions.data.data.totalElements,
          points: leaderboard.data.data.points || 0,
        });
      })
      .catch(() => {});
  }, []);

  const cards = [
    { label: 'Pending Requests', value: stats.incoming, icon: Inbox, to: '/requests', color: 'text-amber-600 bg-amber-50' },
    { label: 'Total Sessions', value: stats.sessions, icon: CalendarClock, to: '/sessions', color: 'text-indigo-600 bg-indigo-50' },
    { label: 'Points Earned', value: stats.points, icon: Trophy, to: '/leaderboard', color: 'text-primary-600 bg-primary-50' },
  ];

  return (
    <div>
      <h1 className="text-xl font-semibold text-gray-800">Welcome back, {user?.fullName?.split(' ')[0]} 👋</h1>
      <p className="mt-1 text-sm text-gray-500">Here's what's happening with your skill exchanges.</p>

      <div className="mt-6 grid grid-cols-1 gap-4 sm:grid-cols-3">
        {cards.map(({ label, value, icon: Icon, to, color }) => (
          <Link key={label} to={to} className="card flex items-center gap-4 hover:shadow-md transition-shadow">
            <div className={`rounded-lg p-3 ${color}`}>
              <Icon size={22} />
            </div>
            <div>
              <p className="text-2xl font-bold text-gray-800">{value}</p>
              <p className="text-sm text-gray-500">{label}</p>
            </div>
          </Link>
        ))}
      </div>

      <div className="mt-8 card">
        <div className="flex items-center gap-3 mb-3">
          <BookOpen className="text-primary-600" size={20} />
          <h2 className="font-semibold text-gray-800">Looking to learn something new?</h2>
        </div>
        <p className="text-sm text-gray-500 mb-4">
          Browse the skill catalog to find a peer who can teach you, or list a skill you can teach others.
        </p>
        <Link to="/skills" className="btn-primary">
          Browse Skills
        </Link>
      </div>
    </div>
  );
}
