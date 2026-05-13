import axios from 'axios'

const api = axios.create({ baseURL: 'http://localhost:8080/api' })

api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  res => res,
  err => {
    if (err.response?.status === 401) {
      localStorage.clear()
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

export const authApi = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
}

export const jobApi = {
  getAll: (params) => api.get('/jobs/public', { params }),
  getById: (id) => api.get(`/jobs/public/${id}`),
  create: (data) => api.post('/jobs', data),
  update: (id, data) => api.put(`/jobs/${id}`, data),
  delete: (id) => api.delete(`/jobs/${id}`),
  getMyJobs: (params) => api.get('/jobs/my-jobs', { params }),
}

export const applicationApi = {
  apply: (jobId, data) => api.post(`/applications/apply/${jobId}`, data),
  getMyApplications: (params) => api.get('/applications/my-applications', { params }),
  getJobApplications: (jobId, params) => api.get(`/applications/job/${jobId}`, { params }),
  updateStatus: (id, status) => api.patch(`/applications/${id}/status`, null, { params: { status } }),
}

export const resumeApi = {
  upload: (file) => {
    const form = new FormData()
    form.append('file', file)
    return api.post('/resumes/upload', form, { headers: { 'Content-Type': 'multipart/form-data' } })
  },
  getMyResume: () => api.get('/resumes/my-resume'),
}

export const dashboardApi = {
  getRecruiterStats: () => api.get('/dashboard/recruiter'),
  getAdminStats: () => api.get('/dashboard/admin'),
}

export default api
