import { useState, useEffect } from 'react'
import { Link } from 'react-router-dom'
import { applicationApi, resumeApi } from '../../services/api'
import { useAuth } from '../../context/AuthContext'
import { FileText, Briefcase, CheckCircle, Clock, XCircle, Star } from 'lucide-react'
import toast from 'react-hot-toast'

const statusIcon = {
  PENDING: <Clock size={14} className="text-yellow-500" />,
  REVIEWED: <CheckCircle size={14} className="text-blue-500" />,
  SHORTLISTED: <Star size={14} className="text-green-500" />,
  REJECTED: <XCircle size={14} className="text-red-500" />,
  HIRED: <CheckCircle size={14} className="text-emerald-600" />,
}

const statusColor = {
  PENDING: 'bg-yellow-100 text-yellow-700',
  REVIEWED: 'bg-blue-100 text-blue-700',
  SHORTLISTED: 'bg-green-100 text-green-700',
  REJECTED: 'bg-red-100 text-red-700',
  HIRED: 'bg-emerald-100 text-emerald-700',
}

export default function CandidateDashboard() {
  const { user } = useAuth()
  const [applications, setApplications] = useState([])
  const [resume, setResume] = useState(null)
  const [uploading, setUploading] = useState(false)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      applicationApi.getMyApplications({ page: 0, size: 10 }),
      resumeApi.getMyResume().catch(() => null)
    ]).then(([appRes, resumeRes]) => {
      setApplications(appRes.data.content || [])
      if (resumeRes) setResume(resumeRes.data)
    }).finally(() => setLoading(false))
  }, [])

  const handleResumeUpload = async (e) => {
    const file = e.target.files[0]
    if (!file) return
    setUploading(true)
    try {
      const { data } = await resumeApi.upload(file)
      setResume(data)
      toast.success('Resume uploaded & AI analyzed!')
    } catch {
      toast.error('Upload failed. PDF only.')
    } finally {
      setUploading(false)
    }
  }

  if (loading) return <div className="flex justify-center items-center h-64 text-gray-400">Loading...</div>

  return (
    <div className="max-w-5xl mx-auto p-6 space-y-6">
      <h2 className="text-2xl font-bold text-gray-800">Welcome, {user?.fullName} 👋</h2>

      {/* Resume Card */}
      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-lg font-semibold text-gray-700 flex items-center gap-2">
            <FileText size={20} className="text-indigo-500" /> My Resume
          </h3>
          <label className="cursor-pointer bg-indigo-600 text-white text-sm px-4 py-2 rounded-lg hover:bg-indigo-700 transition">
            {uploading ? 'Uploading...' : resume ? 'Re-upload PDF' : 'Upload PDF'}
            <input type="file" accept=".pdf" className="hidden" onChange={handleResumeUpload} disabled={uploading} />
          </label>
        </div>

        {resume ? (
          <div className="space-y-3">
            <p className="text-sm text-gray-500">📄 {resume.fileName}</p>
            {resume.aiSummary && (
              <div className="bg-indigo-50 rounded-xl p-4">
                <p className="text-xs font-semibold text-indigo-600 mb-1">🤖 AI Summary</p>
                <p className="text-sm text-gray-700 whitespace-pre-line">{resume.aiSummary}</p>
              </div>
            )}
            {resume.extractedSkills && (
              <div>
                <p className="text-xs font-semibold text-gray-500 mb-1">Extracted Skills</p>
                <p className="text-sm text-gray-600">{resume.extractedSkills}</p>
              </div>
            )}
          </div>
        ) : (
          <p className="text-sm text-gray-400">No resume uploaded yet. Upload a PDF to get AI analysis.</p>
        )}
      </div>

      {/* Applications */}
      <div className="bg-white rounded-2xl shadow-sm border border-gray-100 p-6">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-lg font-semibold text-gray-700 flex items-center gap-2">
            <Briefcase size={20} className="text-indigo-500" /> My Applications ({applications.length})
          </h3>
          <Link to="/jobs" className="text-sm text-indigo-600 hover:underline">Browse Jobs →</Link>
        </div>

        {applications.length === 0 ? (
          <p className="text-sm text-gray-400">No applications yet. <Link to="/jobs" className="text-indigo-600 hover:underline">Find jobs</Link></p>
        ) : (
          <div className="space-y-3">
            {applications.map(app => (
              <div key={app.id} className="border border-gray-100 rounded-xl p-4 hover:bg-gray-50 transition">
                <div className="flex items-start justify-between">
                  <div>
                    <p className="font-medium text-gray-800">{app.jobTitle}</p>
                    <p className="text-sm text-gray-500">{app.company}</p>
                    <p className="text-xs text-gray-400 mt-1">Applied {new Date(app.appliedAt).toLocaleDateString()}</p>
                  </div>
                  <span className={`flex items-center gap-1 text-xs px-2 py-1 rounded-full font-medium ${statusColor[app.status]}`}>
                    {statusIcon[app.status]} {app.status}
                  </span>
                </div>

                {app.aiFeedback && (
                  <div className="mt-3 bg-green-50 rounded-lg p-3 space-y-1">
                    <p className="text-xs font-semibold text-green-700">
                      🤖 AI Match Score: <span className="text-lg">{app.aiFeedback.matchScore}%</span>
                    </p>
                    <p className="text-xs text-gray-600">✅ Matched: {app.aiFeedback.skillsMatched}</p>
                    {app.aiFeedback.skillsMissing && (
                      <p className="text-xs text-gray-600">❌ Missing: {app.aiFeedback.skillsMissing}</p>
                    )}
                    <p className="text-xs text-gray-600 italic">{app.aiFeedback.summary}</p>
                  </div>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
