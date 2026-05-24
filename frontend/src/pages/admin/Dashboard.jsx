import { useAuth } from '../../context/AuthContext'
import { useState, useEffect } from 'react'
import { complaintApi, teacherApi, institutionApi, cameraApi } from '../../api/services'
import { Building2, Users, Camera, ClipboardList, TrendingUp } from 'lucide-react'
import { Link } from 'react-router-dom'

export default function AdminDashboard() {
  const { user } = useAuth()
  const [stats, setStats] = useState({ complaints:0, teachers:0, colleges:0, cameras:0 })
  const [loading, setLoading] = useState(true)
  const isCollegeAdmin = user?.role === 'COLLEGE_ADMIN'

  useEffect(() => {
    Promise.all([
      complaintApi.getAll({ size: 1 }).catch(() => ({ data: { data: { totalElements: 0 } } })),
      teacherApi.getAll().catch(() => ({ data: { data: [] } })),
      institutionApi.getColleges().catch(() => ({ data: { data: [] } })),
      cameraApi.getCameras().catch(() => ({ data: { data: [] } })),
    ]).then(([c, t, col, cam]) => {
      const complaData = c.data.data
      const totalComplaints = Array.isArray(complaData) ? complaData.length : (complaData?.totalElements || 0)
      setStats({
        complaints: totalComplaints,
        teachers: (t.data.data || []).length,
        colleges: isCollegeAdmin ? (user?.collegeId ? 1 : 0) : (col.data.data || []).length,
        cameras: (cam.data.data || []).length,
      })
    }).finally(() => setLoading(false))
  }, [isCollegeAdmin, user?.collegeId])

  if (loading) return <div className="page-loader"><div className="spinner" style={{width:36,height:36}}/></div>

  return (
    <div>
      <div className="page-header">
        <h1>{isCollegeAdmin ? 'College Dashboard' : 'Admin Dashboard'}</h1>
        <p>{isCollegeAdmin ? `${user?.collegeName || 'Your college'} operations, staff, academics, and complaint monitoring in one place.` : 'Platform-wide oversight for institutions, users, academic operations, and monitoring.'}</p>
      </div>
      <div className="page-body">
        <div className="card" style={{ marginBottom: 24, padding: 0, overflow: 'hidden' }}>
          <div style={{
            padding: 24,
            background: 'linear-gradient(135deg, rgba(125, 106, 176, 0.12), rgba(88, 120, 143, 0.08))',
            borderBottom: '1px solid var(--border)',
          }}>
            <div className="sidebar-kicker" style={{ color: 'var(--accent-dark)', marginBottom: 10 }}>Operations Snapshot</div>
            <h2 style={{ fontFamily: 'var(--font-display)', fontSize: '1.8rem', color: 'var(--navy)', marginBottom: 8 }}>
              {isCollegeAdmin ? 'Manage the semester without jumping between tools.' : 'Control the full accountability network from one workspace.'}
            </h2>
            <p className="text-secondary" style={{ maxWidth: 760 }}>
              {isCollegeAdmin
                ? 'Create verified student accounts, upload attendance, assign teachers to subjects, and monitor cameras from a single structured portal.'
                : 'Track institutions, review operational counts, and move into the exact administrative area that needs action.'}
            </p>
          </div>
          <div style={{ padding: 20, display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: 14 }}>
            {[
              ...(!isCollegeAdmin ? [{ label:'Institutions', desc:'Configure colleges, universities, and departments.', to:'/admin/institutions' }] : []),
              { label:isCollegeAdmin ? 'Teachers' : 'Users & Teachers', desc:isCollegeAdmin ? 'Manage teaching staff inside your college.' : 'Create staff accounts and assign platform roles.', to:'/admin/users' },
              { label:'Academics', desc:'Student accounts, attendance uploads, subjects, and marksheets.', to:'/admin/academics' },
              { label:'Cameras', desc:'Review classroom camera mappings and monitor coverage.', to:'/admin/cameras' },
            ].map((item) => (
              <Link
                key={item.label}
                to={item.to}
                style={{
                  display: 'block',
                  padding: 16,
                  borderRadius: '16px',
                  border: '1px solid var(--border)',
                  background: 'rgba(255,255,255,0.55)',
                }}
              >
                <div style={{ fontWeight: 800, color: 'var(--navy)', marginBottom: 6 }}>{item.label}</div>
                <div className="text-sm text-secondary">{item.desc}</div>
              </Link>
            ))}
          </div>
        </div>

        <div className="stats-grid">
          <div className="stat-card">
            <div className="stat-icon blue"><ClipboardList size={20}/></div>
            <div className="stat-body"><div className="stat-value">{stats.complaints}</div><div className="stat-label">Total Complaints</div></div>
          </div>
          <div className="stat-card">
            <div className="stat-icon purple"><Users size={20}/></div>
            <div className="stat-body"><div className="stat-value">{stats.teachers}</div><div className="stat-label">Teachers</div></div>
          </div>
          <div className="stat-card">
            <div className="stat-icon amber"><Building2 size={20}/></div>
            <div className="stat-body"><div className="stat-value">{stats.colleges}</div><div className="stat-label">{isCollegeAdmin ? 'Your College' : 'Colleges'}</div></div>
          </div>
          <div className="stat-card">
            <div className="stat-icon cyan"><Camera size={20}/></div>
            <div className="stat-body"><div className="stat-value">{stats.cameras}</div><div className="stat-label">Cameras Online</div></div>
          </div>
        </div>

        <div className="card">
          <h2 style={{fontSize:16, marginBottom:16, color:'var(--navy)'}}>
            <TrendingUp size={16} style={{display:'inline',marginRight:8}}/>{isCollegeAdmin ? 'Operational Reading' : 'System Reading'}
          </h2>
          <div className="grid-3">
            <div style={{ padding: 18, borderRadius: '16px', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
              <div className="text-xs text-muted" style={{ marginBottom: 8 }}>Complaints</div>
              <div style={{ fontWeight: 800, fontSize: 24, color: 'var(--navy)' }}>{stats.complaints}</div>
              <div className="text-sm text-secondary" style={{ marginTop: 6 }}>Track case volume and move quickly into the queue when review pressure rises.</div>
            </div>
            <div style={{ padding: 18, borderRadius: '16px', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
              <div className="text-xs text-muted" style={{ marginBottom: 8 }}>Academic Capacity</div>
              <div style={{ fontWeight: 800, fontSize: 24, color: 'var(--navy)' }}>{stats.teachers}</div>
              <div className="text-sm text-secondary" style={{ marginTop: 6 }}>Keep teacher assignments and semester ownership aligned before attendance and complaints are affected.</div>
            </div>
            <div style={{ padding: 18, borderRadius: '16px', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
              <div className="text-xs text-muted" style={{ marginBottom: 8 }}>Monitoring Coverage</div>
              <div style={{ fontWeight: 800, fontSize: 24, color: 'var(--navy)' }}>{stats.cameras}</div>
              <div className="text-sm text-secondary" style={{ marginTop: 6 }}>Review whether classroom coverage is keeping pace with the number of active academic spaces.</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
