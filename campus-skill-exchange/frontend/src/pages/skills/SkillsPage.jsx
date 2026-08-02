import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { skillApi } from '../../api/skillApi';
import Spinner from '../../components/common/Spinner';
import Pagination from '../../components/common/Pagination';
import EmptyState from '../../components/common/EmptyState';
import MatchesModal from './MatchesModal';

export default function SkillsPage() {
  const [skills, setSkills] = useState([]);
  const [categories, setCategories] = useState([]);
  const [category, setCategory] = useState('');
  const [keyword, setKeyword] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [selectedSkill, setSelectedSkill] = useState(null);

  useEffect(() => {
    skillApi.categories().then(({ data }) => setCategories(data.data)).catch(() => {});
  }, []);

  useEffect(() => {
    setLoading(true);
    const request = keyword
      ? skillApi.search(keyword, { page, size: 12 })
      : skillApi.list({ category: category || undefined, page, size: 12 });

    request
      .then(({ data }) => {
        setSkills(data.data.content);
        setTotalPages(data.data.totalPages);
      })
      .finally(() => setLoading(false));
  }, [category, keyword, page]);

  const handleAddSkill = async (skillId, type) => {
    try {
      await skillApi.addMySkill({ skillId, type });
      toast.success(`Added to your ${type === 'TEACH' ? 'teaching' : 'learning'} list`);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Could not add skill');
    }
  };

  return (
    <div>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-xl font-semibold text-gray-800">Browse Skills</h1>
        <div className="flex gap-2">
          <input
            className="input-field w-52"
            placeholder="Search skills..."
            value={keyword}
            onChange={(e) => {
              setPage(0);
              setKeyword(e.target.value);
            }}
          />
          <select
            className="input-field w-40"
            value={category}
            onChange={(e) => {
              setPage(0);
              setCategory(e.target.value);
            }}
          >
            <option value="">All categories</option>
            {categories.map((c) => (
              <option key={c} value={c}>
                {c}
              </option>
            ))}
          </select>
        </div>
      </div>

      {loading ? (
        <div className="flex justify-center py-16">
          <Spinner />
        </div>
      ) : skills.length === 0 ? (
        <EmptyState title="No skills found" description="Try a different search or category." />
      ) : (
        <div className="mt-6 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {skills.map((skill) => (
            <div key={skill.id} className="card flex flex-col">
              <span className="badge bg-primary-50 text-primary-700 w-fit">{skill.category}</span>
              <h3 className="mt-2 font-semibold text-gray-800">{skill.name}</h3>
              <p className="mt-1 text-sm text-gray-500 line-clamp-2 flex-1">{skill.description}</p>
              <div className="mt-4 flex flex-wrap gap-2">
                <button className="btn-secondary text-xs" onClick={() => handleAddSkill(skill.id, 'TEACH')}>
                  I can teach this
                </button>
                <button className="btn-secondary text-xs" onClick={() => handleAddSkill(skill.id, 'LEARN')}>
                  I want to learn
                </button>
                <button className="btn-primary text-xs" onClick={() => setSelectedSkill(skill)}>
                  Find teachers
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      <Pagination page={page} totalPages={totalPages} onChange={setPage} />

      {selectedSkill && <MatchesModal skill={selectedSkill} onClose={() => setSelectedSkill(null)} />}
    </div>
  );
}
