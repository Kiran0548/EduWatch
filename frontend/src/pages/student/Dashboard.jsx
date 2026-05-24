import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
  BookOpen,
  MessageSquare,
  CheckCircle,
  Clock,
  AlertTriangle,
  PlusCircle,
  TrendingUp,
  Globe2,
  ArrowRight,
  Eye,
} from 'lucide-react'
import { useAuth } from '../../context/AuthContext'
import { studentApi, attendanceApi, complaintApi } from '../../api/services'

function AttendanceBadge({ pct }) {
  const cls = pct >= 75 ? 'fill-green' : pct >= 60 ? 'fill-amber' : 'fill-red'

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 4 }}>
        <span className="text-xs text-secondary">{pct}%</span>
        {pct < 75 && <span className="badge badge-red" style={{ fontSize: 10 }}>Below 75%</span>}
        {pct >= 75 && <span className="badge badge-green" style={{ fontSize: 10 }}>Eligible</span>}
      </div>
      <div className="attendance-bar">
        <div className={`attendance-fill ${cls}`} style={{ width: `${Math.min(pct, 100)}%` }} />
      </div>
    </div>
  )
}

function statusBadge(status) {
  const map = {
    SUBMITTED: 'badge-blue',
    UNDER_REVIEW: 'badge-amber',
    EVIDENCE_REQUESTED: 'badge-amber',
    VERIFIED: 'badge-green',
    REJECTED: 'badge-red',
    ACTION_TAKEN: 'badge-green',
    CLOSED: 'badge-gray',
  }

  return map[status] || 'badge-gray'
}

export default function StudentDashboard() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [student, setStudent] = useState(null)
  const [attendance, setAttendance] = useState(null)
  const [myComplaints, setMyComplaints] = useState([])
  const [publicComplaints, setPublicComplaints] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    async function load() {
      try {
        const [studentResponse, myComplaintsResponse, publicComplaintsResponse] = await Promise.all([
          studentApi.getMe(),
          complaintApi.getMyComplaints(),
          complaintApi.getPublicComplaints({ limit: 8 }),
        ])

        const studentData = studentResponse.data.data
        setStudent(studentData)
        setMyComplaints(myComplaintsResponse.data.data || [])
        setPublicComplaints(publicComplaintsResponse.data.data || [])

        const attendanceResponse = await attendanceApi.getSummary(studentData.id)
        setAttendance(attendanceResponse.data.data)
      } catch (error) {
        console.error(error)
      } finally {
        setLoading(false)
      }
    }

    load()
  }, [])

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  const activeComplaints = myComplaints.filter((item) => !['CLOSED', 'REJECTED', 'ACTION_TAKEN'].includes(item.status)).length
  const resolvedComplaints = myComplaints.filter((item) => item.status === 'ACTION_TAKEN').length
  const subjectAttendances = attendance?.subjectAttendances || []

  return (
    <div>
      <div className="page-header">
        <h1>Welcome back, {user?.fullName?.split(' ')[0]}</h1>
        <p>{student?.collegeName} - {student?.departmentName} - Semester {student?.semester} - Section {student?.section}</p>
      </div>

      <div className="page-body">
        <div className="stats-grid">
          <div className="stat-card" style={{ cursor: 'pointer' }} onClick={() => navigate('/student/explore')}>
            <div className="stat-icon blue"><Globe2 size={20} /></div>
            <div className="stat-body">
              <div className="stat-value" style={{ fontSize: 20, marginTop: 4 }}>Explore</div>
              <div className="stat-label">Browse Colleges</div>
            </div>
            <ArrowRight size={16} style={{ color: 'var(--text-muted)', alignSelf: 'center' }} />
          </div>
          <div className="stat-card">
            <div className="stat-icon amber"><Clock size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{activeComplaints}</div>
              <div className="stat-label">Active Complaints</div>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon green"><CheckCircle size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{resolvedComplaints}</div>
              <div className="stat-label">Resolved</div>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon purple"><BookOpen size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{subjectAttendances.length}</div>
              <div className="stat-label">Enrolled Subjects</div>
            </div>
          </div>
        </div>

        <div
          className="card"
          style={{
            marginBottom: 24,
            border: '1px solid rgba(79,142,247,0.3)',
            background: 'linear-gradient(135deg, var(--bg-card), rgba(79,142,247,0.04))',
          }}
        >
          <div className="section-header">
            <h2 style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <Globe2 size={17} style={{ color: 'var(--accent)' }} />
              Latest Public Complaints
              {publicComplaints.length > 0 && (
                <span className="badge badge-blue" style={{ fontSize: 11 }}>{publicComplaints.length}</span>
              )}
            </h2>
            <Link to="/student/explore" className="btn btn-primary btn-sm">
              <Globe2 size={14} /> Explore All
            </Link>
          </div>
          <p className="text-sm text-secondary" style={{ marginBottom: 16 }}>
            Anonymous complaints filed by students across colleges - click any to view full details
          </p>
          {publicComplaints.length === 0 ? (
            <div className="empty-state" style={{ padding: '30px 0' }}>
              <MessageSquare size={32} />
              <p>No public complaints yet</p>
              <Link to="/student/explore" className="btn btn-primary btn-sm">Explore Colleges</Link>
            </div>
          ) : (
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(290px, 1fr))', gap: 12 }}>
              {publicComplaints.map((complaint) => (
                <div
                  key={complaint.id}
                  onClick={() => navigate(`/student/feed/${complaint.id}`)}
                  style={{
                    padding: '13px 15px',
                    borderRadius: 'var(--radius-sm)',
                    border: '1px solid var(--border)',
                    background: 'var(--bg-input)',
                    cursor: 'pointer',
                    transition: 'border-color 0.15s, transform 0.15s',
                  }}
                  onMouseEnter={(event) => {
                    event.currentTarget.style.borderColor = 'var(--accent)'
                    event.currentTarget.style.transform = 'translateY(-1px)'
                  }}
                  onMouseLeave={(event) => {
                    event.currentTarget.style.borderColor = 'var(--border)'
                    event.currentTarget.style.transform = 'translateY(0)'
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 8, marginBottom: 6 }}>
                    <div>
                      <div style={{ fontSize: 13, fontWeight: 700 }}>{complaint.category?.replace(/_/g, ' ')}</div>
                      <div className="text-xs text-muted">{complaint.teacherName} - {complaint.collegeName}</div>
                    </div>
                    <span className={`badge ${statusBadge(complaint.status)}`} style={{ flexShrink: 0 }}>
                      {complaint.status?.replace(/_/g, ' ')}
                    </span>
                  </div>
                  <div className="text-sm text-secondary">
                    {complaint.complaintText?.length > 80
                      ? `${complaint.complaintText.slice(0, 80)}...`
                      : complaint.complaintText}
                  </div>
                  <div style={{ marginTop: 8, display: 'flex', alignItems: 'center', gap: 6, color: 'var(--text-muted)', fontSize: 11 }}>
                    <Eye size={11} /> {complaint.incidentDate}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="grid-2" style={{ gap: 24 }}>
          <div className="card">
            <div className="section-header">
              <h2><TrendingUp size={16} style={{ display: 'inline', marginRight: 8 }} />Attendance Overview</h2>
            </div>
            {subjectAttendances.length === 0 ? (
              <div className="empty-state" style={{ padding: '30px 0' }}>
                <BookOpen size={32} />
                <p>No attendance records yet</p>
              </div>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
                {subjectAttendances.map((subject) => (
                  <div key={subject.subjectId}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 6 }}>
                      <div>
                        <div style={{ fontSize: 14, fontWeight: 600 }}>{subject.subjectName}</div>
                        <div className="text-xs text-muted">{subject.teacherName}</div>
                      </div>
                      <div className="text-sm text-secondary">
                        {subject.attendedClasses}/{subject.totalClasses}
                      </div>
                    </div>
                    <AttendanceBadge pct={subject.attendancePercentage} />
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="card">
            <div className="section-header">
              <h2><MessageSquare size={16} style={{ display: 'inline', marginRight: 8 }} />My Recent Complaints</h2>
              <div style={{ display: 'flex', gap: 8 }}>
                <Link to="/student/complaints/new" className="btn btn-primary btn-sm">
                  <PlusCircle size={13} /> New
                </Link>
                <Link to="/student/complaints" className="btn btn-ghost btn-sm">View All</Link>
              </div>
            </div>
            {myComplaints.length === 0 ? (
              <div className="empty-state" style={{ padding: '24px 0' }}>
                <MessageSquare size={28} />
                <p>You have not filed a complaint yet</p>
                <Link to="/student/complaints/new" className="btn btn-primary btn-sm">
                  <PlusCircle size={13} /> File a Complaint
                </Link>
              </div>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                {myComplaints.slice(0, 5).map((complaint) => (
                  <div
                    key={complaint.id}
                    onClick={() => navigate(`/student/complaints/${complaint.id}`)}
                    style={{
                      padding: '11px 13px',
                      borderRadius: 'var(--radius-sm)',
                      border: '1px solid var(--border)',
                      background: 'var(--bg-input)',
                      cursor: 'pointer',
                      transition: 'border-color 0.15s',
                    }}
                    onMouseEnter={(event) => { event.currentTarget.style.borderColor = 'var(--accent)' }}
                    onMouseLeave={(event) => { event.currentTarget.style.borderColor = 'var(--border)' }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}>
                      <div>
                        <div style={{ fontSize: 13, fontWeight: 600 }}>{complaint.subjectName}</div>
                        <div className="text-xs text-muted">{complaint.teacherName} - {complaint.incidentDate}</div>
                      </div>
                      <span className={`badge ${statusBadge(complaint.status)}`}>
                        {complaint.status?.replace(/_/g, ' ')}
                      </span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        {subjectAttendances.some((subject) => subject.attendancePercentage < 75) && (
          <div className="alert alert-warning mt-24">
            <AlertTriangle size={16} style={{ flexShrink: 0, marginTop: 1 }} />
            <div>
              <strong>Attendance Warning:</strong> You have subjects below 75% attendance.
              You cannot file complaints for those subjects until your attendance improves.
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
