import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { userApi } from '../../api/userApi';
import { skillApi } from '../../api/skillApi';
import Spinner from '../../components/common/Spinner';

export default function ProfilePage() {
  const [profile, setProfile] = useState(null);
  const [skills, setSkills] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const load = () => {
    setLoading(true);
    Promise.all([userApi.getMyProfile(), skillApi.myList()])
      .then(([profileRes, skillsRes]) => {
        setProfile(profileRes.data.data);
        setSkills(skillsRes.data.data);
      })
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      await userApi.updateMyProfile({
        college: profile.college,
        department: profile.department,
        yearOfStudy: profile.yearOfStudy,
        bio: profile.bio,
        linkedinUrl: profile.linkedinUrl,
        githubUrl: profile.githubUrl,
      });
      toast.success('Profile updated');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not update profile');
    } finally {
      setSaving(false);
    }
  };

  const removeSkill = async (id) => {
    try {
      await skillApi.removeMySkill(id);
      setSkills((prev) => prev.filter((s) => s.id !== id));
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not remove skill');
    }
  };

  if (loading || !profile) {
    return (
      <div className="flex justify-center py-16">
        <Spinner />
      </div>
    );
  }

  const teaching = skills.filter((s) => s.type === 'TEACH');
  const learning = skills.filter((s) => s.type === 'LEARN');

  return (
    <div className="max-w-2xl">
      <h1 className="text-xl font-semibold text-gray-800">My Profile</h1>

      <form onSubmit={handleSave} className="card mt-4 space-y-4">
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="label">College</label>
            <input
              className="input-field"
              value={profile.college || ''}
              onChange={(e) => setProfile({ ...profile, college: e.target.value })}
            />
          </div>
          <div>
            <label className="label">Department</label>
            <input
              className="input-field"
              value={profile.department || ''}
              onChange={(e) => setProfile({ ...profile, department: e.target.value })}
            />
          </div>
        </div>
        <div>
          <label className="label">Year of Study</label>
          <input
            type="number"
            min={1}
            max={6}
            className="input-field w-32"
            value={profile.yearOfStudy || ''}
            onChange={(e) => setProfile({ ...profile, yearOfStudy: Number(e.target.value) })}
          />
        </div>
        <div>
          <label className="label">Bio</label>
          <textarea
            className="input-field"
            rows={3}
            value={profile.bio || ''}
            onChange={(e) => setProfile({ ...profile, bio: e.target.value })}
          />
        </div>
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="label">LinkedIn URL</label>
            <input
              className="input-field"
              value={profile.linkedinUrl || ''}
              onChange={(e) => setProfile({ ...profile, linkedinUrl: e.target.value })}
            />
          </div>
          <div>
            <label className="label">GitHub URL</label>
            <input
              className="input-field"
              value={profile.githubUrl || ''}
              onChange={(e) => setProfile({ ...profile, githubUrl: e.target.value })}
            />
          </div>
        </div>
        <button type="submit" disabled={saving} className="btn-primary">
          {saving ? 'Saving...' : 'Save Changes'}
        </button>
      </form>

      <div className="card mt-6">
        <h2 className="font-semibold text-gray-800 mb-3">Skills I can teach</h2>
        {teaching.length === 0 ? (
          <p className="text-sm text-gray-500">Nothing here yet — add one from the Browse Skills page.</p>
        ) : (
          <ul className="flex flex-wrap gap-2">
            {teaching.map((s) => (
              <li key={s.id} className="badge bg-green-100 text-green-800 gap-2">
                {s.skillName}
                <button onClick={() => removeSkill(s.id)} className="ml-1 text-green-700 hover:text-green-900">
                  ×
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>

      <div className="card mt-4">
        <h2 className="font-semibold text-gray-800 mb-3">Skills I want to learn</h2>
        {learning.length === 0 ? (
          <p className="text-sm text-gray-500">Nothing here yet — add one from the Browse Skills page.</p>
        ) : (
          <ul className="flex flex-wrap gap-2">
            {learning.map((s) => (
              <li key={s.id} className="badge bg-indigo-100 text-indigo-800 gap-2">
                {s.skillName}
                <button onClick={() => removeSkill(s.id)} className="ml-1 text-indigo-700 hover:text-indigo-900">
                  ×
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
