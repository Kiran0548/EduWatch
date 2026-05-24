import { BrowserRouter, Routes, Route, Navigate, useLocation } from 'react-router-dom'
import { Toaster } from 'react-hot-toast'
import { AuthProvider, useAuth } from './context/AuthContext'
import './index.css'

// Pages
import Login from './pages/Login'
import ChangePassword from './pages/ChangePassword'

// Student
import StudentLayout from './layouts/StudentLayout'
import StudentDashboard from './pages/student/Dashboard'
import StudentComplaints from './pages/student/Complaints'
import ComplaintDetail from './pages/student/ComplaintDetail'
import NewComplaint from './pages/student/NewComplaint'
import PublicComplaintDetail from './pages/student/PublicComplaintDetail'
import ExploreColleges from './pages/student/ExploreColleges'

// Teacher
import TeacherLayout from './layouts/TeacherLayout'
import TeacherDashboard from './pages/teacher/Dashboard'
import TeacherSchedule from './pages/teacher/Schedule'

// Review Team
import ReviewLayout from './layouts/ReviewLayout'
import ReviewDashboard from './pages/review/Dashboard'
import ReviewQueue from './pages/review/ComplaintQueue'
import ReviewDetail from './pages/review/ComplaintDetail'
import ReviewReports from './pages/review/Reports'

// Admin
import AdminLayout from './layouts/AdminLayout'
import AdminDashboard from './pages/admin/Dashboard'
import AdminInstitutions from './pages/admin/Institutions'
import AdminUsers from './pages/admin/Users'
import AdminCameras from './pages/admin/Cameras'
import AdminAcademics from './pages/admin/Academics'

function ProtectedRoute({ children, roles }) {
  const { user } = useAuth()
  const location = useLocation()
  if (!user) return <Navigate to="/login" replace />
  if (user.mustChangePassword && location.pathname !== '/change-password') {
    return <Navigate to="/change-password" replace />
  }
  if (roles && !roles.includes(user.role)) return <Navigate to="/login" replace />
  return children
}

function RoleRedirect() {
  const { user } = useAuth()
  if (!user) return <Navigate to="/login" replace />
  if (user.mustChangePassword) return <Navigate to="/change-password" replace />
  if (user.role === 'STUDENT') return <Navigate to="/student/dashboard" replace />
  if (user.role === 'TEACHER') return <Navigate to="/teacher/dashboard" replace />
  if (['STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR'].includes(user.role)) return <Navigate to="/review/dashboard" replace />
  return <Navigate to="/admin/dashboard" replace />
}

const ADMIN_ROLES = ['SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN']
const REVIEW_ROLES = ['STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR']

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Toaster
          position="top-right"
          toastOptions={{
            style: {
              background: '#fffaf2',
              color: '#1d2a3a',
              border: '1px solid rgba(41, 58, 86, 0.12)',
              borderRadius: '16px',
              fontSize: '14px',
              boxShadow: '0 18px 45px rgba(32, 42, 56, 0.12)',
            },
          }}
        />
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/change-password" element={<ProtectedRoute><ChangePassword /></ProtectedRoute>} />
          <Route path="/" element={<RoleRedirect />} />

          {/* Student */}
          <Route path="/student" element={
            <ProtectedRoute roles={['STUDENT']}><StudentLayout /></ProtectedRoute>
          }>
            <Route path="dashboard" element={<StudentDashboard />} />
            <Route path="explore" element={<ExploreColleges />} />
            <Route path="complaints" element={<StudentComplaints />} />
            <Route path="complaints/new" element={<NewComplaint />} />
            <Route path="complaints/:id" element={<ComplaintDetail />} />
            <Route path="feed/:id" element={<PublicComplaintDetail />} />
          </Route>

          {/* Teacher */}
          <Route path="/teacher" element={
            <ProtectedRoute roles={['TEACHER']}><TeacherLayout /></ProtectedRoute>
          }>
            <Route path="dashboard" element={<TeacherDashboard />} />
            <Route path="schedule" element={<TeacherSchedule />} />
          </Route>

          {/* Review Team */}
          <Route path="/review" element={
            <ProtectedRoute roles={REVIEW_ROLES}><ReviewLayout /></ProtectedRoute>
          }>
            <Route path="dashboard" element={<ReviewDashboard />} />
            <Route path="complaints" element={<ReviewQueue />} />
            <Route path="complaints/:id" element={<ReviewDetail />} />
            <Route path="reports" element={<ReviewReports />} />
          </Route>

          {/* Admin */}
          <Route path="/admin" element={
            <ProtectedRoute roles={ADMIN_ROLES}><AdminLayout /></ProtectedRoute>
          }>
            <Route path="dashboard" element={<AdminDashboard />} />
            <Route path="institutions" element={<AdminInstitutions />} />
            <Route path="users" element={<AdminUsers />} />
            <Route path="academics" element={<AdminAcademics />} />
            <Route path="cameras" element={<AdminCameras />} />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}
