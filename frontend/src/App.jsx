import { Navigate, Route, Routes, useLocation } from 'react-router-dom'
import { useAuth } from './AuthContext'
import { PortalLayout, PublicLayout } from './components/Layout'
import { PageLoader } from './components/ui'
import { HomePage, LoginPage, RegisterPage } from './pages/PublicPages'
import { StudentApplications, StudentDashboard, StudentProfile, StudentScholarships } from './pages/StudentPages'
import { AdminApplications, AdminDashboard, AdminScholarships, AdminStudents } from './pages/AdminPages'

function Protected({ role, children }) {
  const { user, loading } = useAuth()
  const location = useLocation()
  if (loading) return <PageLoader label="Session check ho raha hai..." />
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />
  if (user.role !== role) return <Navigate to={user.role === 'ADMIN' ? '/admin/dashboard' : '/student/dashboard'} replace />
  return children
}

function GuestOnly({ children }) {
  const { user, loading } = useAuth()
  if (loading) return <PageLoader label="Loading..." />
  if (user) return <Navigate to={user.role === 'ADMIN' ? '/admin/dashboard' : '/student/dashboard'} replace />
  return children
}

function Portal({ role, children }) {
  return <Protected role={role}><PortalLayout role={role} /></Protected>
}

export default function App() {
  return (
    <Routes>
      <Route element={<PublicLayout />}>
        <Route path="/" element={<HomePage />} />
        <Route path="/login" element={<GuestOnly><LoginPage /></GuestOnly>} />
        <Route path="/register" element={<GuestOnly><RegisterPage /></GuestOnly>} />
      </Route>
      <Route path="/student" element={<Portal role="STUDENT" />}>
        <Route path="dashboard" element={<StudentDashboard />} />
        <Route path="scholarships" element={<StudentScholarships />} />
        <Route path="applications" element={<StudentApplications />} />
        <Route path="profile" element={<StudentProfile />} />
      </Route>
      <Route path="/admin" element={<Portal role="ADMIN" />}>
        <Route path="dashboard" element={<AdminDashboard />} />
        <Route path="applications" element={<AdminApplications />} />
        <Route path="scholarships" element={<AdminScholarships />} />
        <Route path="students" element={<AdminStudents />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
