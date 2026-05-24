import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Search } from 'lucide-react'
import { complaintApi } from '../../api/services'

const STATUS_OPTIONS = [
  '',
  'SUBMITTED',
  'ELIGIBILITY_CONFIRMED',
  'ASSIGNED',
  'UNDER_REVIEW',
  'EVIDENCE_REQUESTED',
  'VERIFIED',
  'REJECTED',
  'ACTION_TAKEN',
  'CLOSED',
  'ESCALATED',
]

const CATEGORY_OPTIONS = [
  '',
  'CLASS_NOT_CONDUCTED',
  'WRONG_TEACHING',
  'SYLLABUS_NOT_COVERED',
  'MISCONDUCT',
  'ATTENDANCE_MANIPULATION',
  'OTHER',
]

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
    ELIGIBILITY_CONFIRMED: 'badge-cyan',
    EVIDENCE_AVAILABLE: 'badge-cyan',
  }

  return map[status] || 'badge-gray'
}

export default function ComplaintQueue() {
  const navigate = useNavigate()
  const [complaints, setComplaints] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('')
  const [categoryFilter, setCategoryFilter] = useState('')

  useEffect(() => {
    const params = {}
    if (statusFilter) params.status = statusFilter
    if (categoryFilter) params.category = categoryFilter

    complaintApi.getAll(params)
      .then((response) => {
        const data = response.data.data
        setComplaints(Array.isArray(data) ? data : (data?.content || []))
      })
      .catch(console.error)
      .finally(() => setLoading(false))
  }, [statusFilter, categoryFilter])

  const filtered = complaints.filter((complaint) =>
    !search ||
    complaint.teacherName?.toLowerCase().includes(search.toLowerCase()) ||
    complaint.collegeName?.toLowerCase().includes(search.toLowerCase()) ||
    complaint.category?.toLowerCase().includes(search.toLowerCase())
  )

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  return (
    <div>
      <div className="page-header">
        <h1>Complaint Queue</h1>
        <p>All complaints in your assigned state - {complaints.length} total</p>
      </div>
      <div className="page-body">
        <div className="filters-bar">
          <div className="search-box">
            <Search size={14} />
            <input
              className="form-input"
              placeholder="Search teacher, college, category..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
            />
          </div>
          <select
            className="form-select"
            style={{ width: 200 }}
            value={statusFilter}
            onChange={(event) => {
              setStatusFilter(event.target.value)
              setLoading(true)
            }}
          >
            <option value="">All Statuses</option>
            {STATUS_OPTIONS.filter(Boolean).map((status) => (
              <option key={status} value={status}>{status.replace(/_/g, ' ')}</option>
            ))}
          </select>
          <select
            className="form-select"
            style={{ width: 220 }}
            value={categoryFilter}
            onChange={(event) => {
              setCategoryFilter(event.target.value)
              setLoading(true)
            }}
          >
            <option value="">All Categories</option>
            {CATEGORY_OPTIONS.filter(Boolean).map((category) => (
              <option key={category} value={category}>{category.replace(/_/g, ' ')}</option>
            ))}
          </select>
        </div>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>#</th>
                <th>Category</th>
                <th>Teacher</th>
                <th>College</th>
                <th>Incident Date</th>
                <th>Filed On</th>
                <th>Status</th>
                <th>Anon</th>
              </tr>
            </thead>
            <tbody>
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan={8} style={{ textAlign: 'center', padding: 40, color: 'var(--text-muted)' }}>
                    No complaints found
                  </td>
                </tr>
              ) : filtered.map((complaint, index) => (
                <tr key={complaint.id} onClick={() => navigate(`/review/complaints/${complaint.id}`)}>
                  <td className="text-muted text-sm">{index + 1}</td>
                  <td style={{ fontWeight: 600 }}>{complaint.category?.replace(/_/g, ' ')}</td>
                  <td>{complaint.teacherName}</td>
                  <td className="text-secondary text-sm">{complaint.collegeName}</td>
                  <td className="text-secondary text-sm">{complaint.incidentDate}</td>
                  <td className="text-secondary text-sm">{new Date(complaint.createdAt).toLocaleDateString()}</td>
                  <td>
                    <span className={`badge ${statusBadge(complaint.status)}`}>
                      {complaint.status?.replace(/_/g, ' ')}
                    </span>
                  </td>
                  <td>
                    {complaint.anonymousFlag
                      ? <span className="badge badge-green text-xs">Yes</span>
                      : <span className="badge badge-gray text-xs">No</span>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
