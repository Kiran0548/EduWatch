import { useEffect, useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { AlertCircle, ArrowLeft, KeyRound, ShieldCheck } from 'lucide-react'
import toast from 'react-hot-toast'
import { useAuth } from '../context/AuthContext'
import { getApiErrorMessage } from '../api/errors'

function redirectByRole(user, navigate) {
  if (user.role === 'STUDENT') navigate('/student/dashboard', { replace: true })
  else if (user.role === 'TEACHER') navigate('/teacher/dashboard', { replace: true })
  else if (['STATE_REVIEW_TEAM', 'REVIEW_SUPERVISOR'].includes(user.role)) navigate('/review/dashboard', { replace: true })
  else navigate('/admin/dashboard', { replace: true })
}

export default function ChangePassword() {
  const { user, changePassword, logout } = useAuth()
  const navigate = useNavigate()
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    if (user && !user.mustChangePassword) {
      redirectByRole(user, navigate)
    }
  }, [user, navigate])

  if (!user) return <Navigate to="/login" replace />

  function handleBackToLogin() {
    logout()
    navigate('/login', { replace: true })
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')

    if (newPassword.length < 8) {
      setError('New password must be at least 8 characters.')
      return
    }
    if (newPassword !== confirmPassword) {
      setError('New password and confirm password must match.')
      return
    }

    setSaving(true)
    try {
      const nextUser = await changePassword(currentPassword, newPassword)
      toast.success('Password changed. Your account is now private.')
      redirectByRole(nextUser, navigate)
    } catch (err) {
      setError(getApiErrorMessage(err, 'Failed to change password'))
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="login-page">
      <div className="login-stage" style={{ maxWidth: 980, gridTemplateColumns: 'minmax(0,1fr) minmax(340px,420px)' }}>
        <section className="login-intro">
          <div className="brand-mark" style={{ marginBottom: 20 }}>
            <KeyRound size={26} />
          </div>
          <h1 style={{ fontSize: 'clamp(2.2rem,4vw,3.4rem)' }}>Set your private password.</h1>
          <p>
            Your college created a verified student account for you. Before you can use complaints or the
            student portal, replace the temporary password with one only you know.
          </p>

          <div className="login-story-grid" style={{ marginTop: 24, gridTemplateColumns: '1fr' }}>
            <div className="login-story-card card-teal">
              <ShieldCheck size={18} />
              <div>
                <strong>First-login protection</strong>
                <span>The temporary password stops being shared once you change it here.</span>
              </div>
            </div>
            <div className="login-story-card card-blue">
              <KeyRound size={18} />
              <div>
                <strong>Only you will know it</strong>
                <span>Passwords are stored as a one-way hash — not even admins can read your new password.</span>
              </div>
            </div>
          </div>
        </section>

        <section className="login-panel">
          <button
            type="button"
            className="btn btn-ghost btn-sm"
            onClick={handleBackToLogin}
            style={{ alignSelf: 'flex-start', marginBottom: 16 }}
          >
            <ArrowLeft size={14} /> Back to Login
          </button>

          <div className="login-panel-head" style={{ marginBottom: 16 }}>
            <div>
              <div className="sidebar-kicker" style={{ color: 'var(--text-muted)', marginBottom: 8 }}>First Login</div>
              <h2>Change Password</h2>
              <p className="subtitle">One final step before the student portal opens.</p>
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
              <label className="form-label">Temporary Password</label>
              <input
                type="password"
                className="form-input"
                value={currentPassword}
                onChange={(event) => setCurrentPassword(event.target.value)}
                required
                autoFocus
              />
            </div>

            <div className="form-group">
              <label className="form-label">New Password</label>
              <input
                type="password"
                className="form-input"
                value={newPassword}
                onChange={(event) => setNewPassword(event.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Confirm New Password</label>
              <input
                type="password"
                className="form-input"
                value={confirmPassword}
                onChange={(event) => setConfirmPassword(event.target.value)}
                required
              />
            </div>

            <button type="submit" className="btn btn-primary w-full btn-lg" disabled={saving} style={{ marginTop: 8 }}>
              {saving ? 'Saving...' : 'Save Password and Continue'}
            </button>
          </form>
        </section>
      </div>
    </div>
  )
}
