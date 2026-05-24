import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { PlusCircle, MessageSquare, Filter } from 'lucide-react'
import { complaintApi } from '../../api/services'

function statusBadge(status) {
  const map = {
    SUBMITTED: 'badge-blue',
    ELIGIBILITY_CONFIRMED: 'badge-cyan',
    ASSIGNED: 'badge-purple',
    UNDER_REVIEW: 'badge-amber',
    EVIDENCE_REQUESTED: 'badge-amber',
    VERIFIED: 'badge-green',
    REJECTED: 'badge-red',
    ACTION_TAKEN: 'badge-green',
    CLOSED: 'badge-gray',
    ESCALATED: 'badge-red',
  }

  return map[status] || 'badge-gray'
}

const CATEGORIES = {
  CLASS_NOT_CONDUCTED: 'Class Not Conducted',
  WRONG_TEACHING: 'Wrong Teaching',
  SYLLABUS_NOT_COVERED: 'Syllabus Not Covered',
  MISCONDUCT: 'Misconduct',
  ATTENDANCE_MANIPULATION: 'Attendance Manipulation',
  OTHER: 'Other',
}

export default function StudentComplaints() {
  const navigate = useNavigate()
  const [complaints, setComplaints] = useState([])
  const [loading, setLoading] = useState(true)
  const [filter, setFilter] = useState('')

  useEffect(() => {
    complaintApi.getMyComplaints()
      .then((response) => setComplaints(response.data.data || []))
      .catch(console.error)
      .finally(() => setLoading(false))
  }, [])

  const filtered = complaints.filter((complaint) =>
    !filter ||
    complaint.status?.toLowerCase().includes(filter.toLowerCase()) ||
    complaint.category?.toLowerCase().includes(filter.toLowerCase()) ||
    complaint.teacherName?.toLowerCase().includes(filter.toLowerCase())
  )

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  return (
    <div>
      <div className="page-header">
        <h1>My Complaints</h1>
        <p>Track every complaint you have submitted and watch the review process unfold.</p>
      </div>
      <div className="page-body">
        <div className="filters-bar">
          <div className="search-box">
            <Filter size={14} />
            <input
              className="form-input"
              placeholder="Filter by status, category, or teacher..."
              value={filter}
              onChange={(event) => setFilter(event.target.value)}
            />
          </div>
          <Link to="/student/complaints/new" className="btn btn-primary">
            <PlusCircle size={15} /> File New Complaint
          </Link>
        </div>

        {filtered.length === 0 ? (
          <div className="card">
            <div className="empty-state">
              <MessageSquare size={40} />
              <p>No complaints found</p>
              <Link to="/student/complaints/new" className="btn btn-primary btn-sm">File Your First Complaint</Link>
            </div>
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>#</th>
                  <th>Category</th>
                  <th>Teacher</th>
                  <th>Subject</th>
                  <th>Date</th>
                  <th>Status</th>
                  <th>Anonymous</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((complaint, index) => (
                  <tr key={complaint.id} onClick={() => navigate(`/student/complaints/${complaint.id}`)}>
                    <td className="text-muted text-sm">{index + 1}</td>
                    <td style={{ fontWeight: 600 }}>{CATEGORIES[complaint.category] || complaint.category}</td>
                    <td>{complaint.teacherName}</td>
                    <td className="text-secondary">{complaint.subjectName}</td>
                    <td className="text-secondary text-sm">{complaint.incidentDate}</td>
                    <td><span className={`badge ${statusBadge(complaint.status)}`}>{complaint.status?.replace(/_/g, ' ')}</span></td>
                    <td>{complaint.anonymousFlag ? <span className="badge badge-green">Yes</span> : <span className="badge badge-gray">No</span>}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  )
}
