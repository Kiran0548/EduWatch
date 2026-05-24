import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Shield, Eye, EyeOff, AlertCircle, FileSearch, Building2, ArrowRight, BadgeCheck, LockKeyhole, School2, GraduationCap } from 'lucide-react'
import toast from 'react-hot-toast'
import { useAuth } from '../context/AuthContext'

export default function Login() {
  const { login, logout, user } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPass, setShowPass] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (user) redirectByRole(user)
  }, [user])

  function redirectByRole(account) {
    if (account.mustChangePassword) {
      navigate('/change-password')
      return
    }
    const role = account.role
    if (role === 'STUDENT') navigate('/student/dashboard')
    else if (role === 'TEACHER') navigate('/teacher/dashboard')
    else if (['STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR'].includes(role)) navigate('/review/dashboard')
    else if (['SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN'].includes(role)) navigate('/admin/dashboard')
    else {
      toast.error(`Portal for ${role} is not yet available.`)
      logout()
    }
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setLoading(true)
    const result = await login(email, password)
    setLoading(false)

    if (result.success) {
      toast.success(result.mustChangePassword ? 'Temporary password accepted. Please set a new private password.' : 'Welcome back.')
      redirectByRole({ role: result.role, mustChangePassword: result.mustChangePassword })
    } else {
      setError(result.error)
    }
  }

  const demoUsers = [
    { label: 'College Admin', email: 'collegeadmin@efs.local' },
    { label: 'Super Admin', email: 'admin@efs.local' },
    { label: 'Reviewer', email: 'reviewer@efs.local' },
    { label: 'Teacher', email: 'teacher@efs.local' },
    { label: 'Student', email: 'student@efs.local' },
  ]

  return (
    <div className="login-page">
      <div className="login-topbar">
        <div className="login-topbar-brand">
          <div className="brand-mark login-topbar-mark">
            <GraduationCap size={20} />
          </div>
          <div>
            <div className="login-topbar-kicker">Education Feedback System</div>
            <div className="login-topbar-title">EduWatch</div>
          </div>
        </div>
      </div>

      <div className="login-stage">
        <section className="login-intro" style={{ paddingTop: 80 }}>
          <h1>One secure portal for complaints, attendance, academics, and campus oversight.</h1>
          <p>
            Manage verified student access, protected complaints, semester teaching changes,
            attendance uploads, and camera oversight from one calm institutional workspace.
          </p>

          <div className="login-metrics">
            <div className="login-metric metric-blue">
              <span>Verified access</span>
              <strong>College-issued accounts</strong>
            </div>
            <div className="login-metric metric-amber">
              <span>Complaint rule</span>
              <strong>75% attendance gate</strong>
            </div>
            <div className="login-metric metric-teal">
              <span>Privacy guard</span>
              <strong>First-login password reset</strong>
            </div>
          </div>

          <div className="login-story-grid">
            <div className="login-story-card card-blue">
              <Shield size={18} />
              <div>
                <strong>Protected student submissions</strong>
                <span>Students file through verified accounts while the workflow stays structured and reviewable.</span>
              </div>
            </div>
            <div className="login-story-card card-slate">
              <FileSearch size={18} />
              <div>
                <strong>Evidence-ready reviews</strong>
                <span>Review teams can connect complaints, schedules, attendance, and camera records without friction.</span>
              </div>
            </div>
            <div className="login-story-card card-amber">
              <School2 size={18} />
              <div>
                <strong>College-owned operations</strong>
                <span>Each college can manage teachers, students, academics, and monitoring from its own portal.</span>
              </div>
            </div>
            <div className="login-story-card card-teal">
              <BadgeCheck size={18} />
              <div>
                <strong>Semester-safe identity</strong>
                <span>Appaar-linked student records and forced password change reduce misuse of temporary credentials.</span>
              </div>
            </div>
          </div>
        </section>

        <section className="login-panel">
          <div className="login-panel-head">
            <div>
              <div className="sidebar-kicker" style={{ color: 'var(--text-muted)', marginBottom: 8 }}>Secure Access</div>
              <h2>Sign in</h2>
              <p className="subtitle">Use your college or role-based account to enter the portal.</p>
            </div>
            <div className="login-chip">
              <LockKeyhole size={15} />
              <span>Private session</span>
            </div>
          </div>

          {error && (
            <div className="alert alert-error">
              <AlertCircle size={16} style={{ flexShrink: 0, marginTop: 1 }} />
              <span>{error}</span>
            </div>
          )}

          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label className="form-label">Email address</label>
              <input
                type="email"
                className="form-input"
                placeholder="name@institution.edu"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                required
                autoFocus
              />
            </div>

            <div className="form-group">
              <label className="form-label">Password</label>
              <div style={{ position: 'relative' }}>
                <input
                  type={showPass ? 'text' : 'password'}
                  className="form-input"
                  placeholder="Enter your password"
                  value={password}
                  onChange={(event) => setPassword(event.target.value)}
                  required
                  style={{ paddingRight: 46 }}
                />
                <button
                  type="button"
                  onClick={() => setShowPass((value) => !value)}
                  style={{
                    position: 'absolute',
                    right: 12,
                    top: '50%',
                    transform: 'translateY(-50%)',
                    background: 'none',
                    border: 'none',
                    color: 'var(--text-muted)',
                    display: 'flex',
                  }}
                >
                  {showPass ? <EyeOff size={16} /> : <Eye size={16} />}
                </button>
              </div>
            </div>

            <button type="submit" className="btn btn-primary w-full btn-lg login-submit" disabled={loading} style={{ marginTop: 8 }}>
              {loading ? <><span className="spinner" style={{ width: 16, height: 16 }} /> Signing in...</> : <>Enter portal <ArrowRight size={16} /></>}
            </button>
          </form>

          <div className="login-support">
            <div className="login-support-card">
              <Building2 size={18} />
              <div>
                <strong>Admin and college staff</strong>
                <span>Use your official portal account to manage teachers, academics, students, and cameras.</span>
              </div>
            </div>

            <div className="login-support-card">
              <BadgeCheck size={18} />
              <div>
                <strong>Student first login</strong>
                <span>Temporary passwords are accepted once and then immediately replaced by a private student password.</span>
              </div>
            </div>
          </div>

          <div style={{ marginTop: 26 }}>
            <p className="text-xs text-muted" style={{ marginBottom: 12, lineHeight: 1.6 }}>
              Demo accounts. Staff password: <strong>Admin@123</strong>. Student logins may be forced to change a temporary password on first sign-in.
            </p>
            <div className="demo-grid">
              {demoUsers.map((demoUser) => (
                <button
                  key={demoUser.email}
                  className="btn btn-ghost btn-sm"
                  onClick={() => {
                    setEmail(demoUser.email)
                    setPassword('Admin@123')
                  }}
                >
                  {demoUser.label}
                </button>
              ))}
            </div>
          </div>

          <p className="text-xs text-secondary" style={{ marginTop: 22, lineHeight: 1.6 }}>
            <Shield size={11} style={{ display: 'inline', marginRight: 4 }} />
            Complaints are handled securely and routed by role after login.
          </p>
        </section>
      </div>
    </div>
  )
}
