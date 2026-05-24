import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { ArrowLeft, Clock, CheckCircle, XCircle, Shield } from 'lucide-react'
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

function TimelineIcon({ status }) {
  if (['VERIFIED', 'ACTION_TAKEN', 'CLOSED'].includes(status)) return <CheckCircle size={14} />
  if (['REJECTED'].includes(status)) return <XCircle size={14} />
  return <Clock size={14} />
}

function timelineDotColor(status) {
  if (['VERIFIED', 'ACTION_TAKEN', 'CLOSED'].includes(status)) return 'var(--success)'
  if (['REJECTED'].includes(status)) return 'var(--danger)'
  if (['UNDER_REVIEW', 'EVIDENCE_REQUESTED'].includes(status)) return 'var(--warning)'
  return 'var(--accent)'
}

const CATEGORIES = {
  CLASS_NOT_CONDUCTED: 'Class Not Conducted',
  WRONG_TEACHING: 'Wrong Teaching',
  SYLLABUS_NOT_COVERED: 'Syllabus Not Covered',
  MISCONDUCT: 'Misconduct',
  ATTENDANCE_MANIPULATION: 'Attendance Manipulation',
  OTHER: 'Other',
}

export default function ComplaintDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [complaint, setComplaint] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    complaintApi.getMyComplaint(id)
      .then((response) => setComplaint(response.data.data))
      .catch(() => navigate('/student/complaints'))
      .finally(() => setLoading(false))
  }, [id])

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  if (!complaint) return null

  const history = complaint.statusHistory || []

  return (
    <div>
      <div className="page-header">
        <button onClick={() => navigate('/student/complaints')} className="btn btn-ghost btn-sm" style={{ marginBottom: 12 }}>
          <ArrowLeft size={15} /> Back to Complaints
        </button>
        <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
          <h1>Complaint Details</h1>
          <span className={`badge ${statusBadge(complaint.status)}`}>{complaint.status?.replace(/_/g, ' ')}</span>
          {complaint.anonymousFlag && <span className="badge badge-green"><Shield size={10} style={{ marginRight: 4 }} />Anonymous</span>}
        </div>
        <p>Filed on {complaint.incidentDate} - ID: {complaint.id?.slice(0, 8)}...</p>
      </div>

      <div className="page-body">
        <div className="grid-2" style={{ gap: 24, alignItems: 'start' }}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
            <div className="card">
              <h3 style={{ marginBottom: 16, fontSize: 15 }}>Complaint Information</h3>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                {[
                  ['Category', CATEGORIES[complaint.category] || complaint.category],
                  ['Teacher', complaint.teacherName],
                  ['Subject', complaint.subjectName],
                  ['Date of Incident', complaint.incidentDate],
                  ['Time', complaint.incidentTime || '-'],
                  ['Classroom', complaint.classroomDisplayName || '-'],
                ].map(([label, value]) => (
                  <div key={label} style={{ display: 'flex', gap: 12 }}>
                    <span className="text-sm text-muted" style={{ minWidth: 130, flexShrink: 0 }}>{label}</span>
                    <span className="text-sm" style={{ fontWeight: 500 }}>{value}</span>
                  </div>
                ))}
              </div>
            </div>

            <div className="card">
              <h3 style={{ marginBottom: 12, fontSize: 15 }}>Description</h3>
              <p className="text-sm text-secondary" style={{ lineHeight: 1.7 }}>{complaint.complaintText}</p>
            </div>

            {complaint.actionsTaken?.length > 0 && (
              <div className="card" style={{ borderColor: 'rgba(34,197,94,0.3)' }}>
                <h3 style={{ marginBottom: 16, fontSize: 15, color: 'var(--success)' }}>
                  <CheckCircle size={15} style={{ display: 'inline', marginRight: 8 }} />Action Taken
                </h3>
                {complaint.actionsTaken.map((action) => (
                  <div
                    key={action.id}
                    style={{
                      padding: '12px 14px',
                      borderRadius: 'var(--radius-sm)',
                      background: 'rgba(34,197,94,0.08)',
                      border: '1px solid rgba(34,197,94,0.2)',
                    }}
                  >
                    <div style={{ fontWeight: 600, marginBottom: 4 }}>{action.actionType?.replace(/_/g, ' ')}</div>
                    <div className="text-sm text-secondary">{action.description}</div>
                    <div className="text-xs text-muted" style={{ marginTop: 6 }}>
                      By {action.approvedByName} - {new Date(action.actionDate).toLocaleString()}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="card">
            <h3 style={{ marginBottom: 20, fontSize: 15 }}>Status Timeline</h3>
            {history.length === 0 ? (
              <div className="empty-state" style={{ padding: '20px 0' }}>
                <Clock size={28} />
                <p>No status updates yet</p>
              </div>
            ) : (
              <div className="timeline">
                {[...history].reverse().map((item, index) => (
                  <div key={item.id || index} className="timeline-item">
                    <div className="timeline-dot" style={{ background: timelineDotColor(item.status), color: '#fff', fontSize: 12 }}>
                      <TimelineIcon status={item.status} />
                    </div>
                    <div className="timeline-body">
                      <div className="timeline-title">{item.status?.replace(/_/g, ' ')}</div>
                      {item.remarks && <div className="timeline-text">{item.remarks}</div>}
                      <div className="timeline-meta">{new Date(item.createdAt).toLocaleString()}</div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}
