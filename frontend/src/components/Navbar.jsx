import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { LogOut, Briefcase, User } from 'lucide-react'

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  const dashboardLink = user?.role === 'CANDIDATE' ? '/candidate/dashboard' : '/recruiter/dashboard'

  return (
    <nav className="bg-white border-b border-gray-200 px-6 py-4 flex items-center justify-between shadow-sm">
      <Link to={dashboardLink} className="text-xl font-bold text-indigo-600 flex items-center gap-2">
        <Briefcase size={22} />
        RecruitAI
      </Link>

      <div className="flex items-center gap-4">
        {user ? (
          <>
            <span className="text-sm text-gray-600 flex items-center gap-1">
              <User size={16} />
              {user.fullName}
              <span className="ml-1 text-xs bg-indigo-100 text-indigo-700 px-2 py-0.5 rounded-full">
                {user.role}
              </span>
            </span>
            <button onClick={handleLogout}
              className="flex items-center gap-1 text-sm text-red-500 hover:text-red-700 transition">
              <LogOut size={16} /> Logout
            </button>
          </>
        ) : (
          <>
            <Link to="/login" className="text-sm text-indigo-600 hover:underline">Login</Link>
            <Link to="/register" className="text-sm bg-indigo-600 text-white px-4 py-1.5 rounded-lg hover:bg-indigo-700">
              Register
            </Link>
          </>
        )}
      </div>
    </nav>
  )
}
