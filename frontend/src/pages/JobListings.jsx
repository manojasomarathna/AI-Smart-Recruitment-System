import { useState, useEffect } from 'react'
import { jobApi, applicationApi } from '../services/api'
import { useAuth } from '../context/AuthContext'
import { useNavigate } from 'react-router-dom'
import { MapPin, Briefcase, DollarSign, Search } from 'lucide-react'
import toast from 'react-hot-toast'

export default function JobListings() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [jobs, setJobs] = useState([])
  const [search, setSearch] = useState('')
  const [loading, setLoading] = useState(true)
  const [applying, setApplying] = useState(null)

  useEffect(() => {
    jobApi.getAll({ page: 0, size: 20, keyword: search })
      .then(({ data }) => setJobs(data.content || []))
      .finally(() => setLoading(false))
  }, [search])

  const handleApply = async (jobId) => {
    if (!user) { navigate('/login'); return }
    if (user.role !== 'CANDIDATE') { toast.error('Only candidates can apply'); return }
    setApplying(jobId)
    try {
      await applicationApi.apply(jobId, {})
      toast.success('Applied successfully! AI is analyzing your CV...')
    } catch (err) {
      toast.error(err.response?.data?.message || 'Already applied or error occurred')
    } finally {
      setApplying(null)
    }
  }

  return (
    <div className="max-w-5xl mx-auto p-6 space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-2xl font-bold text-gray-800">Browse Jobs</h2>
        <div className="relative">
          <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
          <input
            value={search}
            onChange={e => setSearch(e.target.value)}
            placeholder="Search jobs..."
            className="pl-9 pr-4 py-2 border border-gray-300 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500"
          />
        </div>
      </div>

      {loading ? (
        <div className="flex justify-center items-center h-64 text-gray-400">Loading jobs...</div>
      ) : jobs.length === 0 ? (
        <div className="text-center py-16 text-gray-400">No jobs found.</div>
      ) : (
        <div className="grid gap-4">
          {jobs.map(job => (
            <div key={job.id} className="bg-white rounded-2xl border border-gray-100 shadow-sm p-6 hover:shadow-md transition">
              <div className="flex items-start justify-between">
                <div className="space-y-1">
                  <h3 className="text-lg font-semibold text-gray-800">{job.title}</h3>
                  <p className="text-indigo-600 font-medium">{job.company}</p>
                  <div className="flex items-center gap-4 text-sm text-gray-500 mt-2">
                    <span className="flex items-center gap-1"><MapPin size={14} />{job.location}</span>
                    <span className="flex items-center gap-1"><Briefcase size={14} />{job.type?.replace('_', ' ')}</span>
                    {job.salaryRange && <span className="flex items-center gap-1"><DollarSign size={14} />{job.salaryRange}</span>}
                  </div>
                </div>
                <button
                  onClick={() => handleApply(job.id)}
                  disabled={applying === job.id}
                  className="bg-indigo-600 text-white px-5 py-2 rounded-lg text-sm font-medium hover:bg-indigo-700 disabled:opacity-50 transition whitespace-nowrap"
                >
                  {applying === job.id ? 'Applying...' : 'Apply Now'}
                </button>
              </div>

              <p className="text-sm text-gray-600 mt-3 line-clamp-2">{job.description}</p>

              {job.requirements && (
                <div className="mt-3">
                  <p className="text-xs font-semibold text-gray-500 mb-1">Requirements</p>
                  <p className="text-xs text-gray-500 line-clamp-2">{job.requirements}</p>
                </div>
              )}

              <p className="text-xs text-gray-400 mt-3">
                Posted {new Date(job.postedAt).toLocaleDateString()}
              </p>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
