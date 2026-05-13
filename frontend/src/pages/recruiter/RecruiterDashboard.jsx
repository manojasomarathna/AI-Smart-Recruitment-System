import { useState, useEffect } from 'react'
import { jobApi, applicationApi, dashboardApi } from '../../services/api'
import { useAuth } from '../../context/AuthContext'
import { Briefcase, Users, Plus, Eye, ChevronDown, ChevronUp } from 'lucide-react'
import toast from 'react-hot-toast'

const statusOptions = ['PENDING', 'REVIEWED', 'SHORTLISTED', 'REJECTED', 'HIRED']

function JobForm({ onCreated, onCancel }) {
  const [form, setForm] = useState({ title: '', company: '', location: '', type: 'FULL_TIME', description: '', requirements: '', salaryRange: '' })
  const [loading, setLoading] = useState(false)
  const set = f => e => setForm({ ...form, [f]: e.target.value })

  const handleSubmit = async (e) => {
    e.preventDefault()
    setLoading(true)
    try {
      await jobApi.create(form)
      toast.success('Job posted!')
      onCreated()
    } catch {
      toast.error('Failed to post job')
    } finally {
      setLoading(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="bg-white rounded-2xl border border-gray-100 shadow-sm p-6 space-y-4">
      <h3 className="text-lg font-semibold text-gray-700">Post New Job</h3>
      <div className="grid grid-cols-2 gap-4">
        <input required value={form.title} onChange={set('title')} placeholder="Job Title"
          className="border border-gray-300 rounded-lg px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-indigo-500" />
        <input required value={form.company} onChange={set('company')} placeholder="Company Name"
          className="border border-gray-300 rounded-lg px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-indigo-500" />
        <input required value={form.location} onChange={set('location')} placeholder="Location"
          className="border border-gray-300 rounded-lg px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-indigo-500" />
        <select value={form.type} onChange={set('type')}
          className="border border-gray-300 rounded-lg px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-indigo-500">
          <option value="FULL_TIME">Full Time</option>
          <option value="PART_TIME">Part Time</option>
          <option value="CONTRACT">Contract</option>
          <option value="REMOTE">Remote</option>
        </select>
        <input value={form.salaryRange} onChange={set('salaryRange')} placeholder="Salary Range (e.g. €40k-€60k)"
          className="border border-gray-300 rounded-lg px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-indigo-500" />
      </div>
      <textarea required value={form.description} onChange={set('description')} placeholder="Job Description" rows={3}
        className="w-full border border-gray-300 rounded-lg px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-indigo-500" />
      <textarea required value={form.requirements} onChange={set('requirements')} placeholder="Requirements (skills, experience...)" rows={3}
        className="w-full border border-gray-300 rounded-lg px-4 py-2.5 focus:outline-none focus:ring-2 focus:ring-indigo-500" />
      <div className="flex gap-3">
        <button type="submit" disabled={loading}
          className="bg-indigo-600 text-white px-6 py-2 rounded-lg hover:bg-indigo-700 disabled:opacity-50 transition">
          {loading ? 'Posting...' : 'Post Job'}
        </button>
        <button type="button" onClick={onCancel} className="text-gray-500 hover:text-gray-700 px-4 py-2">Cancel</button>
      </div>
    </form>
  )
}

function ApplicationCard({ app, onStatusChange }) {
  const [expanded, setExpanded] = useState(false)
  const [updating, setUpdating] = useState(false)

  const handleStatus = async (status) => {
    setUpdating(true)
    try {
      await applicationApi.updateStatus(app.id, status)
      onStatusChange(app.id, status)
      toast.success(`Status updated to ${status}`)
    } catch {
      toast.error('Failed to update status')
    } finally {
      setUpdating(false)
    }
  }

  return (
    <div className="border border-gray-100 rounded-xl p-4 hover:bg-gray-50 transition">
      <div className="flex items-start justify-between">
        <div>
          <p className="font-medium text-gray-800">{app.candidateName}</p>
          <p className="text-sm text-gray-500">{app.candidateEmail}</p>
          <p className="text-xs text-gray-400 mt-1">Applied {new Date(app.appliedAt).toLocaleDateString()}</p>
        </div>
        <div className="flex items-center gap-2">
          {app.aiFeedback && (
            <span className="text-xs bg-green-100 text-green-700 px-2 py-1 rounded-full font-semibold">
              🤖 {app.aiFeedback.matchScore}% match
            </span>
          )}
          <select value={app.status} onChange={e => handleStatus(e.target.value)} disabled={updating}
            className="text-xs border border-gray-200 rounded-lg px-2 py-1 focus:outline-none focus:ring-1 focus:ring-indigo-400">
            {statusOptions.map(s => <option key={s} value={s}>{s}</option>)}
          </select>
          <button onClick={() => setExpanded(!expanded)} className="text-gray-400 hover:text-gray-600">
            {expanded ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
          </button>
        </div>
      </div>

      {expanded && app.aiFeedback && (
        <div className="mt-3 bg-indigo-50 rounded-lg p-3 space-y-2">
          <p className="text-xs font-semibold text-indigo-700">AI Analysis</p>
          <p className="text-xs text-gray-600">✅ Matched: {app.aiFeedback.skillsMatched}</p>
          {app.aiFeedback.skillsMissing && <p className="text-xs text-gray-600">❌ Missing: {app.aiFeedback.skillsMissing}</p>}
          <p className="text-xs text-gray-600 italic">{app.aiFeedback.summary}</p>
          {app.aiFeedback.interviewQuestions && (
            <div>
              <p className="text-xs font-semibold text-indigo-700 mt-2">Interview Questions</p>
              <p className="text-xs text-gray-600 whitespace-pre-line">{app.aiFeedback.interviewQuestions}</p>
            </div>
          )}
        </div>
      )}
    </div>
  )
}

export default function RecruiterDashboard() {
  const { user } = useAuth()
  const [stats, setStats] = useState(null)
  const [jobs, setJobs] = useState([])
  const [selectedJob, setSelectedJob] = useState(null)
  const [applications, setApplications] = useState([])
  const [showForm, setShowForm] = useState(false)
  const [loading, setLoading] = useState(true)

  const loadJobs = async () => {
    const { data } = await jobApi.getMyJobs({ page: 0, size: 20 })
    setJobs(data.content || [])
  }

  useEffect(() => {
    Promise.all([
      dashboardApi.getRecruiterStats().catch(() => null),
      jobApi.getMyJobs({ page: 0, size: 20 })
    ]).then(([statsRes, jobsRes]) => {
      if (statsRes) setStats(statsRes.data)
      setJobs(jobsRes.data.content || [])
    }).finally(() => setLoading(false))
  }, [])

  const loadApplications = async (jobId) => {
    setSelectedJob(jobId)
    const { data } = await applicationApi.getJobApplications(jobId, { page: 0, size: 50 })
    setApplications(data.content || [])
  }

  const handleStatusChange = (appId, status) => {
    setApplications(prev => prev.map(a => a.id === appId ? { ...a, status } : a))
  }

  if (loading) return <div className="flex justify-center items-center h-64 text-gray-400">Loading...</div>

  return (
    <div className="max-w-6xl mx-auto p-6 space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="text-2xl font-bold text-gray-800">Welcome, {user?.fullName} 👋</h2>
        <button onClick={() => setShowForm(!showForm)}
          className="flex items-center gap-2 bg-indigo-600 text-white px-4 py-2 rounded-lg hover:bg-indigo-700 transition">
          <Plus size={16} /> Post Job
        </button>
      </div>

      {/* Stats */}
      {stats && (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          {[
            { label: 'Total Jobs', value: stats.totalJobs, icon: <Briefcase size={20} className="text-indigo-500" /> },
            { label: 'Total Applications', value: stats.totalApplications, icon: <Users size={20} className="text-green-500" /> },
            { label: 'Shortlisted', value: stats.shortlisted, icon: <Users size={20} className="text-yellow-500" /> },
            { label: 'Hired', value: stats.hired, icon: <Users size={20} className="text-emerald-500" /> },
          ].map(({ label, value, icon }) => (
            <div key={label} className="bg-white rounded-2xl border border-gray-100 shadow-sm p-5 flex items-center gap-4">
              {icon}
              <div>
                <p className="text-2xl font-bold text-gray-800">{value ?? 0}</p>
                <p className="text-xs text-gray-500">{label}</p>
              </div>
            </div>
          ))}
        </div>
      )}

      {showForm && <JobForm onCreated={() => { setShowForm(false); loadJobs() }} onCancel={() => setShowForm(false)} />}

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {/* Jobs List */}
        <div className="bg-white rounded-2xl border border-gray-100 shadow-sm p-6">
          <h3 className="text-lg font-semibold text-gray-700 mb-4 flex items-center gap-2">
            <Briefcase size={18} className="text-indigo-500" /> My Jobs ({jobs.length})
          </h3>
          {jobs.length === 0 ? (
            <p className="text-sm text-gray-400">No jobs posted yet.</p>
          ) : (
            <div className="space-y-2">
              {jobs.map(job => (
                <button key={job.id} onClick={() => loadApplications(job.id)}
                  className={`w-full text-left p-3 rounded-xl border transition ${selectedJob === job.id ? 'border-indigo-400 bg-indigo-50' : 'border-gray-100 hover:bg-gray-50'}`}>
                  <p className="font-medium text-sm text-gray-800">{job.title}</p>
                  <p className="text-xs text-gray-500">{job.location} · {job.type}</p>
                  <p className="text-xs text-indigo-600 mt-1 flex items-center gap-1">
                    <Eye size={12} /> View applicants
                  </p>
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Applications */}
        <div className="md:col-span-2 bg-white rounded-2xl border border-gray-100 shadow-sm p-6">
          <h3 className="text-lg font-semibold text-gray-700 mb-4 flex items-center gap-2">
            <Users size={18} className="text-indigo-500" />
            {selectedJob ? `Applicants (${applications.length})` : 'Select a job to view applicants'}
          </h3>
          {!selectedJob ? (
            <p className="text-sm text-gray-400">Click on a job to see its applicants and AI analysis.</p>
          ) : applications.length === 0 ? (
            <p className="text-sm text-gray-400">No applications yet for this job.</p>
          ) : (
            <div className="space-y-3">
              {applications.map(app => (
                <ApplicationCard key={app.id} app={app} onStatusChange={handleStatusChange} />
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
