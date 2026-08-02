import React, { useEffect, useState } from 'react';
import { Bar } from 'react-chartjs-2';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Tooltip,
  Legend,
} from 'chart.js';
import { Trophy } from 'lucide-react';
import { leaderboardApi } from '../../api/leaderboardApi';
import Spinner from '../../components/common/Spinner';

ChartJS.register(CategoryScale, LinearScale, BarElement, Tooltip, Legend);

export default function LeaderboardPage() {
  const [entries, setEntries] = useState([]);
  const [mine, setMine] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([leaderboardApi.top({ size: 10 }), leaderboardApi.mine()])
      .then(([top, me]) => {
        setEntries(top.data.data.content);
        setMine(me.data.data);
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="flex justify-center py-16">
        <Spinner />
      </div>
    );
  }

  const chartData = {
    labels: entries.map((e) => e.userFullName),
    datasets: [
      {
        label: 'Points',
        data: entries.map((e) => e.points),
        backgroundColor: '#3563f5',
        borderRadius: 6,
      },
    ],
  };

  return (
    <div>
      <h1 className="text-xl font-semibold text-gray-800 flex items-center gap-2">
        <Trophy className="text-amber-500" size={22} /> Leaderboard
      </h1>

      {mine && (
        <div className="card mt-4 flex items-center justify-between">
          <div>
            <p className="text-sm text-gray-500">Your standing</p>
            <p className="text-lg font-semibold text-gray-800">
              #{mine.rankPosition || '—'} · {mine.points} points
            </p>
          </div>
          <p className="text-sm text-gray-500">
            {mine.sessionsCompleted} sessions · {mine.averageRating ? mine.averageRating.toFixed(1) : '—'}★ avg
          </p>
        </div>
      )}

      <div className="card mt-6">
        <Bar
          data={chartData}
          options={{
            responsive: true,
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true } },
          }}
        />
      </div>

      <ul className="mt-6 space-y-2">
        {entries.map((e, idx) => (
          <li key={e.userId} className="card flex items-center justify-between">
            <div className="flex items-center gap-3">
              <span className="w-6 text-center font-semibold text-gray-500">{idx + 1}</span>
              <span className="font-medium text-gray-800">{e.userFullName}</span>
            </div>
            <span className="text-sm text-gray-500">{e.points} pts</span>
          </li>
        ))}
      </ul>
    </div>
  );
}
