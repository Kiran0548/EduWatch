import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { ArrowLeft, Building2, GraduationCap, MapPin, MessageSquare, Shield } from 'lucide-react'
import { complaintApi } from '../../api/services'

const CATEGORY_LABELS = {
  CLASS_NOT_CONDUCTED: 'Class Not Conducted',
  WRONG_TEACHING: 'Wrong Teaching Content',
  SYLLABUS_NOT_COVERED: 'Syllabus Not Covered',
  MISCONDUCT: 'Teacher Misconduct',
  ATTENDANCE_MANIPULATION: 'Attendance Manipulation',
  OTHER: 'Other',
}

function statusBadge(status) {
  const map = {
    SUBMITTED: 'badge-blue',
    UNDER_REVIEW: 'badge-amber',
    VERIFIED: 'badge-green',
    REJECTED: 'badge-red',
    ACTION_TAKEN: 'badge-green',
    CLOSED: 'badge-gray',
    EVIDENCE_REQUESTED: 'badge-amber',
  }

  return map[status] || 'badge-gray'
}

export default function PublicComplaintDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [complaint, setComplaint] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    complaintApi.getPublicComplaint(id)
      .then((response) => setComplaint(response.data.data))
      .catch(() => navigate('/student/dashboard'))
      .finally(() => setLoading(false))
  }, [id, navigate])

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  if (!complaint) return null

  return (
    <div>
      <div className="page-header">
        <button onClick={() => navigate('/student/dashboard')} className="btn btn-ghost btn-sm" style={{ marginBottom: 12 }}>
          <ArrowLeft size={15} /> Back to Dashboard
        </button>
        <div style={{ display: 'flex', alignItems: 'center', gap: 12, flexWrap: 'wrap' }}>
          <h1>Public Complaint View</h1>
          <span className={`badge ${statusBadge(complaint.status)}`}>{complaint.status?.replace(/_/g, ' ')}</span>
          {complaint.anonymousFlag && (
            <span className="badge badge-green"><Shield size={10} style={{ marginRight: 4 }} />Anonymous Student</span>
          )}
        </div>
        <p>{complaint.incidentDate} - {complaint.teacherName} - {complaint.subjectName}</p>
      </div>

      <div className="page-body">
        <div className="grid-2" style={{ gap: 24, alignItems: 'start' }}>
          <div className="card">
            <h3 style={{ marginBottom: 16, fontSize: 15 }}>Complaint Context</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              {[
                ['Category', CATEGORY_LABELS[complaint.category] || complaint.category],
                ['Teacher', complaint.teacherName],
                ['Department', complaint.departmentName],
                ['Subject', complaint.subjectName],
                ['Section', complaint.section || '-'],
                ['Time', complaint.incidentTime || '-'],
              ].map(([label, value]) => (
                <div key={label} style={{ display: 'flex', gap: 12 }}>
                  <span className="text-sm text-muted" style={{ minWidth: 120 }}>{label}</span>
                  <span className="text-sm" style={{ fontWeight: 600 }}>{value}</span>
                </div>
              ))}
            </div>
          </div>

          <div className="card">
            <h3 style={{ marginBottom: 16, fontSize: 15 }}>Institution</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
              <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
                <Building2 size={15} />
                <span className="text-sm">{complaint.collegeName}</span>
              </div>
              <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
                <MapPin size={15} />
                <span className="text-sm">{complaint.districtName}</span>
              </div>
              <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
                <GraduationCap size={15} />
                <span className="text-sm">{complaint.departmentName}</span>
              </div>
            </div>
          </div>
        </div>

        <div className="card mt-24">
          <h3 style={{ marginBottom: 12, fontSize: 15 }}>
            <MessageSquare size={15} style={{ display: 'inline', marginRight: 8 }} />
            Complaint Description
          </h3>
          <p className="text-sm text-secondary" style={{ lineHeight: 1.8 }}>
            {complaint.complaintText}
          </p>
        </div>
      </div>
    </div>
  )
}
