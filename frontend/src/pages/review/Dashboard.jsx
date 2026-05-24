import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { PieChart, Pie, Cell, Tooltip, ResponsiveContainer, Legend } from 'recharts'
import { ClipboardList, CheckCircle, Clock, AlertTriangle, TrendingUp, ArrowRight } from 'lucide-react'
import { complaintApi } from '../../api/services'

function statusBadge(status) {
  const map = {
    SUBMITTED: 'badge-blue',
    UNDER_REVIEW: 'badge-amber',
    VERIFIED: 'badge-green',
    REJECTED: 'badge-red',
    ACTION_TAKEN: 'badge-green',
    CLOSED: 'badge-gray',
    ASSIGNED: 'badge-purple',
    EVIDENCE_REQUESTED: 'badge-amber',
    ESCALATED: 'badge-red',
  }

  return map[status] || 'badge-gray'
}

const COLORS = ['#4f8ef7', '#f59e0b', '#22c55e', '#ef4444', '#a78bfa', '#06b6d4', '#94a3b8']

export default function ReviewDashboard() {
  const [complaints, setComplaints] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    complaintApi.getAll({ size: 100 })
      .then((response) => setComplaints(response.data.data?.content || response.data.data || []))
      .catch(console.error)
      .finally(() => setLoading(false))
  }, [])

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  const total = complaints.length
  const submitted = complaints.filter((complaint) => complaint.status === 'SUBMITTED').length
  const underReview = complaints.filter((complaint) => ['ASSIGNED', 'UNDER_REVIEW', 'EVIDENCE_REQUESTED'].includes(complaint.status)).length
  const verified = complaints.filter((complaint) => complaint.status === 'VERIFIED').length
  const actionTaken = complaints.filter((complaint) => complaint.status === 'ACTION_TAKEN').length

  const statusGroups = Object.entries(
    complaints.reduce((accumulator, complaint) => {
      accumulator[complaint.status] = (accumulator[complaint.status] || 0) + 1
      return accumulator
    }, {})
  ).map(([name, value]) => ({ name: name.replace(/_/g, ' '), value }))

  const recent = [...complaints]
    .sort((left, right) => new Date(right.createdAt) - new Date(left.createdAt))
    .slice(0, 5)

  return (
    <div>
      <div className="page-header">
        <h1>Review Dashboard</h1>
        <p>State-level complaint monitoring and investigation overview</p>
      </div>
      <div className="page-body">
        <div className="stats-grid">
          <div className="stat-card">
            <div className="stat-icon blue"><ClipboardList size={20} /></div>
            <div className="stat-body"><div className="stat-value">{total}</div><div className="stat-label">Total Complaints</div></div>
          </div>
          <div className="stat-card">
            <div className="stat-icon cyan"><Clock size={20} /></div>
            <div className="stat-body"><div className="stat-value">{submitted}</div><div className="stat-label">Awaiting Review</div></div>
          </div>
          <div className="stat-card">
            <div className="stat-icon amber"><TrendingUp size={20} /></div>
            <div className="stat-body"><div className="stat-value">{underReview}</div><div className="stat-label">Under Review</div></div>
          </div>
          <div className="stat-card">
            <div className="stat-icon green"><CheckCircle size={20} /></div>
            <div className="stat-body"><div className="stat-value">{verified}</div><div className="stat-label">Verified</div></div>
          </div>
          <div className="stat-card">
            <div className="stat-icon purple"><AlertTriangle size={20} /></div>
            <div className="stat-body"><div className="stat-value">{actionTaken}</div><div className="stat-label">Action Taken</div></div>
          </div>
        </div>

        <div className="grid-2" style={{ gap: 24, alignItems: 'start' }}>
          <div className="card">
            <h2 style={{ fontSize: 16, marginBottom: 20 }}>Complaints by Status</h2>
            {statusGroups.length > 0 ? (
              <ResponsiveContainer width="100%" height={260}>
                <PieChart>
                  <Pie data={statusGroups} dataKey="value" nameKey="name" cx="50%" cy="50%" outerRadius={90} label={({ value }) => `${value}`}>
                    {statusGroups.map((_, index) => <Cell key={index} fill={COLORS[index % COLORS.length]} />)}
                  </Pie>
                  <Tooltip contentStyle={{ background: 'var(--bg-card)', border: '1px solid var(--border)', borderRadius: 8, fontSize: 13 }} />
                  <Legend wrapperStyle={{ fontSize: 12 }} />
                </PieChart>
              </ResponsiveContainer>
            ) : (
              <div className="empty-state"><p>No data yet</p></div>
            )}
          </div>

          <div className="card">
            <div className="section-header">
              <h2 style={{ fontSize: 16 }}>Recent Complaints</h2>
              <Link to="/review/complaints" className="btn btn-ghost btn-sm">
                View All <ArrowRight size={13} />
              </Link>
            </div>
            {recent.length === 0 ? (
              <div className="empty-state" style={{ padding: '30px 0' }}><p>No complaints yet</p></div>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                {recent.map((complaint) => (
                  <Link
                    key={complaint.id}
                    to={`/review/complaints/${complaint.id}`}
                    style={{
                      display: 'block',
                      padding: '12px 14px',
                      borderRadius: 'var(--radius-sm)',
                      border: '1px solid var(--border)',
                      background: 'var(--bg-input)',
                      transition: 'all 0.15s',
                    }}
                    onMouseEnter={(event) => {
                      event.currentTarget.style.borderColor = 'var(--accent)'
                      event.currentTarget.style.background = 'var(--bg-card-hover)'
                    }}
                    onMouseLeave={(event) => {
                      event.currentTarget.style.borderColor = 'var(--border)'
                      event.currentTarget.style.background = 'var(--bg-input)'
                    }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 8 }}>
                      <div>
                        <div style={{ fontSize: 13, fontWeight: 600 }}>{complaint.category?.replace(/_/g, ' ')}</div>
                        <div className="text-xs text-muted">{complaint.teacherName} - {complaint.collegeName}</div>
                      </div>
                      <span className={`badge ${statusBadge(complaint.status)}`} style={{ fontSize: 10 }}>
                        {complaint.status?.replace(/_/g, ' ')}
                      </span>
                    </div>
                  </Link>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}
