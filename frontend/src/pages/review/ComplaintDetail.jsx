import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import toast from 'react-hot-toast'
import {
  ArrowLeft,
  Camera,
  ClipboardCheck,
  Gavel,
  Clock,
  CheckCircle,
  XCircle,
  Shield,
  Eye,
  Send,
} from 'lucide-react'
import { complaintApi, evidenceApi, reviewApi, actionApi, cameraApi } from '../../api/services'

const STATUS_OPTIONS = [
  'SUBMITTED',
  'ELIGIBILITY_CONFIRMED',
  'ASSIGNED',
  'UNDER_REVIEW',
  'EVIDENCE_REQUESTED',
  'EVIDENCE_AVAILABLE',
  'VERIFIED',
  'REJECTED',
  'ACTION_RECOMMENDED',
  'ACTION_APPROVED',
  'ACTION_TAKEN',
  'CLOSED',
  'ESCALATED',
]

const ACTION_TYPES = [
  'WARNING',
  'SUSPENSION',
  'SALARY_DEDUCTION',
  'TRANSFER',
  'TERMINATION',
  'COUNSELING',
  'WRITTEN_APOLOGY',
  'OTHER',
]

const DECISIONS = ['VERIFIED', 'REJECTED', 'INCONCLUSIVE']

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

function Section({ title, icon, children }) {
  return (
    <div className="card" style={{ marginBottom: 16 }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 16 }}>
        <div style={{ color: 'var(--accent)' }}>{icon}</div>
        <h3 style={{ fontSize: 15, fontWeight: 700 }}>{title}</h3>
      </div>
      {children}
    </div>
  )
}

export default function ReviewDetail() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [complaint, setComplaint] = useState(null)
  const [cameras, setCameras] = useState([])
  const [evidenceRequests, setEvidenceRequests] = useState([])
  const [inspectionReport, setInspectionReport] = useState(null)
  const [actions, setActions] = useState([])
  const [loading, setLoading] = useState(true)

  const [statusForm, setStatusForm] = useState({ status: '', remarks: '' })
  const [evidenceForm, setEvidenceForm] = useState({ cameraId: '', startTime: '', endTime: '' })
  const [reportForm, setReportForm] = useState({ decision: '', recommendedAction: '', findingSummary: '', internalNotes: '' })
  const [actionForm, setActionForm] = useState({ actionType: '', description: '' })

  const [submittingStatus, setSubmittingStatus] = useState(false)
  const [submittingEvidence, setSubmittingEvidence] = useState(false)
  const [submittingReport, setSubmittingReport] = useState(false)
  const [submittingAction, setSubmittingAction] = useState(false)

  async function loadAll() {
    try {
      const [complaintResponse, evidenceResponse] = await Promise.all([
        complaintApi.getOne(id),
        evidenceApi.getAll(),
      ])

      const complaintData = complaintResponse.data.data
      setComplaint(complaintData)
      setEvidenceRequests((evidenceResponse.data.data || []).filter((request) => request.complaintId === id))

      try {
        const cameraResponse = await cameraApi.getCameras()
        setCameras(cameraResponse.data.data || [])
      } catch {}

      try {
        const reportsResponse = await reviewApi.getInspectionReports(id)
        const reports = reportsResponse.data.data || []
        if (reports.length > 0) {
          setInspectionReport(reports[reports.length - 1])
        }
      } catch {}

      try {
        const actionsResponse = await actionApi.getByComplaint(id)
        setActions(actionsResponse.data.data || [])
      } catch {}
    } catch {
      navigate('/review/complaints')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadAll()
  }, [id])

  async function updateStatus() {
    if (!statusForm.status) return toast.error('Select a status')

    setSubmittingStatus(true)
    try {
      await complaintApi.updateStatus(id, statusForm)
      toast.success('Status updated')
      setStatusForm({ status: '', remarks: '' })
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to update status')
    } finally {
      setSubmittingStatus(false)
    }
  }

  async function requestEvidence() {
    if (!evidenceForm.cameraId || !evidenceForm.startTime || !evidenceForm.endTime) {
      return toast.error('Fill all evidence request fields')
    }

    setSubmittingEvidence(true)
    try {
      await evidenceApi.create({
        complaintId: id,
        cameraId: evidenceForm.cameraId,
        requestedStartTime: new Date(evidenceForm.startTime).toISOString(),
        requestedEndTime: new Date(evidenceForm.endTime).toISOString(),
      })
      toast.success('Evidence request created')
      setEvidenceForm({ cameraId: '', startTime: '', endTime: '' })
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to create evidence request')
    } finally {
      setSubmittingEvidence(false)
    }
  }

  async function submitReport() {
    if (!reportForm.decision || !reportForm.findingSummary) {
      return toast.error('Decision and finding summary are required')
    }

    setSubmittingReport(true)
    try {
      await reviewApi.createInspectionReport({
        complaintId: id,
        decision: reportForm.decision,
        recommendedAction: reportForm.recommendedAction || null,
        findingSummary: reportForm.findingSummary,
        internalNotes: reportForm.internalNotes || null,
        submittedAt: new Date().toISOString(),
      })
      toast.success('Inspection report submitted')
      setReportForm({ decision: '', recommendedAction: '', findingSummary: '', internalNotes: '' })
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to submit report')
    } finally {
      setSubmittingReport(false)
    }
  }

  async function recordAction() {
    if (!actionForm.actionType) return toast.error('Select an action type')

    setSubmittingAction(true)
    try {
      await actionApi.create({ complaintId: id, ...actionForm, actionDate: new Date().toISOString() })
      toast.success('Action recorded')
      setActionForm({ actionType: '', description: '' })
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to record action')
    } finally {
      setSubmittingAction(false)
    }
  }

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  if (!complaint) return null

  const history = complaint.statusHistory || []

  return (
    <div>
      <div className="page-header">
        <button onClick={() => navigate('/review/complaints')} className="btn btn-ghost btn-sm" style={{ marginBottom: 12 }}>
          <ArrowLeft size={15} /> Back to Queue
        </button>
        <div style={{ display: 'flex', alignItems: 'center', gap: 12, flexWrap: 'wrap' }}>
          <h1>Complaint #{complaint.id?.slice(0, 8)}</h1>
          <span className={`badge ${statusBadge(complaint.status)}`}>{complaint.status?.replace(/_/g, ' ')}</span>
          {complaint.anonymousFlag && <span className="badge badge-green"><Shield size={10} style={{ marginRight: 4 }} />Anonymous</span>}
        </div>
        <p>Filed: {new Date(complaint.createdAt).toLocaleString()} - Category: {complaint.category?.replace(/_/g, ' ')}</p>
      </div>

      <div className="page-body">
        <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: 24, alignItems: 'start' }}>
          <div>
            <Section title="Complaint Information" icon={<ClipboardCheck size={17} />}>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10 }}>
                {[
                  ['Teacher', complaint.teacherName],
                  ['College', complaint.collegeName],
                  ['Department', complaint.departmentName || '-'],
                  ['Subject', complaint.subjectName],
                  ['Incident Date', complaint.incidentDate],
                  ['Incident Time', complaint.incidentTime || '-'],
                  ['Classroom', complaint.classroomDisplayName || '-'],
                  ['Schedule Day', complaint.scheduledDay !== undefined ? ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'][complaint.scheduledDay] : '-'],
                ].map(([label, value]) => (
                  <div
                    key={label}
                    style={{
                      padding: '10px 12px',
                      background: 'var(--bg-input)',
                      borderRadius: 'var(--radius-sm)',
                      border: '1px solid var(--border)',
                    }}
                  >
                    <div className="text-xs text-muted">{label}</div>
                    <div style={{ fontSize: 14, fontWeight: 600, marginTop: 2 }}>{value}</div>
                  </div>
                ))}
              </div>
              <div
                style={{
                  marginTop: 16,
                  padding: '14px 16px',
                  background: 'var(--bg-input)',
                  borderRadius: 'var(--radius-sm)',
                  border: '1px solid var(--border)',
                }}
              >
                <div className="text-xs text-muted" style={{ marginBottom: 6 }}>Student Complaint</div>
                <p style={{ fontSize: 14, color: 'var(--text-secondary)', lineHeight: 1.7 }}>{complaint.complaintText}</p>
              </div>
            </Section>

            <Section title="Update Complaint Status" icon={<Clock size={17} />}>
              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">New Status</label>
                  <select className="form-select" value={statusForm.status} onChange={(event) => setStatusForm((form) => ({ ...form, status: event.target.value }))}>
                    <option value="">Select status...</option>
                    {STATUS_OPTIONS.map((status) => <option key={status} value={status}>{status.replace(/_/g, ' ')}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Remarks</label>
                  <input
                    className="form-input"
                    placeholder="Optional remarks..."
                    value={statusForm.remarks}
                    onChange={(event) => setStatusForm((form) => ({ ...form, remarks: event.target.value }))}
                  />
                </div>
              </div>
              <button className="btn btn-primary btn-sm" onClick={updateStatus} disabled={submittingStatus}>
                {submittingStatus ? <span className="spinner" style={{ width: 13, height: 13 }} /> : <CheckCircle size={14} />}
                Update Status
              </button>
            </Section>

            <Section title="Request Camera Evidence" icon={<Camera size={17} />}>
              {evidenceRequests.length > 0 && (
                <div style={{ marginBottom: 16 }}>
                  <div className="text-sm text-muted" style={{ marginBottom: 8 }}>Existing Evidence Requests</div>
                  {evidenceRequests.map((request) => (
                    <div
                      key={request.id}
                      style={{
                        padding: '10px 12px',
                        borderRadius: 'var(--radius-sm)',
                        border: '1px solid var(--border)',
                        background: 'var(--bg-input)',
                        marginBottom: 8,
                      }}
                    >
                      <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                        <div>
                          <span style={{ fontSize: 13, fontWeight: 600 }}>{request.cameraCode}</span>
                          <span className="text-xs text-muted" style={{ marginLeft: 8 }}>{request.classroomDisplayName}</span>
                        </div>
                        <span className={`badge ${request.approvalStatus === 'APPROVED' ? 'badge-green' : 'badge-amber'}`}>
                          {request.approvalStatus}
                        </span>
                      </div>
                      <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                        {new Date(request.requestedStartTime).toLocaleString()} {' -> '} {new Date(request.requestedEndTime).toLocaleString()}
                      </div>
                      {request.streamReference && (
                        <div
                          style={{
                            marginTop: 8,
                            padding: '8px 10px',
                            background: 'rgba(79,142,247,0.08)',
                            borderRadius: 'var(--radius-sm)',
                            border: '1px solid rgba(79,142,247,0.2)',
                          }}
                        >
                          <div className="text-xs text-muted" style={{ marginBottom: 2 }}>Camera Stream Reference</div>
                          <code style={{ fontSize: 12, color: 'var(--accent)', wordBreak: 'break-all' }}>{request.streamReference}</code>
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              )}
              <div className="form-group">
                <label className="form-label">Select Camera</label>
                <select className="form-select" value={evidenceForm.cameraId} onChange={(event) => setEvidenceForm((form) => ({ ...form, cameraId: event.target.value }))}>
                  <option value="">Choose camera...</option>
                  {cameras.map((camera) => (
                    <option key={camera.id} value={camera.id}>{camera.cameraCode} - {camera.classroomDisplayName}</option>
                  ))}
                </select>
              </div>
              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">Start Time</label>
                  <input type="datetime-local" className="form-input" value={evidenceForm.startTime} onChange={(event) => setEvidenceForm((form) => ({ ...form, startTime: event.target.value }))} />
                </div>
                <div className="form-group">
                  <label className="form-label">End Time</label>
                  <input type="datetime-local" className="form-input" value={evidenceForm.endTime} onChange={(event) => setEvidenceForm((form) => ({ ...form, endTime: event.target.value }))} />
                </div>
              </div>
              <button className="btn btn-primary btn-sm" onClick={requestEvidence} disabled={submittingEvidence}>
                {submittingEvidence ? <span className="spinner" style={{ width: 13, height: 13 }} /> : <Eye size={14} />}
                Request Evidence
              </button>
            </Section>

            <Section title="Inspection Report" icon={<ClipboardCheck size={17} />}>
              {inspectionReport ? (
                <div>
                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 10, marginBottom: 12 }}>
                    <div style={{ padding: '10px 12px', background: 'var(--bg-input)', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)' }}>
                      <div className="text-xs text-muted">Decision</div>
                      <div style={{ fontWeight: 700, marginTop: 2, color: inspectionReport.decision === 'VERIFIED' ? 'var(--success)' : inspectionReport.decision === 'REJECTED' ? 'var(--danger)' : 'var(--warning)' }}>
                        {inspectionReport.decision}
                      </div>
                    </div>
                    <div style={{ padding: '10px 12px', background: 'var(--bg-input)', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)' }}>
                      <div className="text-xs text-muted">Recommended Action</div>
                      <div style={{ fontWeight: 600, marginTop: 2 }}>{inspectionReport.recommendedAction || '-'}</div>
                    </div>
                  </div>
                  <div style={{ padding: '12px 14px', background: 'var(--bg-input)', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)' }}>
                    <div className="text-xs text-muted" style={{ marginBottom: 6 }}>Finding Summary</div>
                    <p className="text-sm text-secondary">{inspectionReport.findingSummary}</p>
                  </div>
                </div>
              ) : (
                <div>
                  <div className="form-group">
                    <label className="form-label">Decision *</label>
                    <select className="form-select" value={reportForm.decision} onChange={(event) => setReportForm((form) => ({ ...form, decision: event.target.value }))}>
                      <option value="">Select decision...</option>
                      {DECISIONS.map((decision) => <option key={decision} value={decision}>{decision}</option>)}
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label">Recommended Action</label>
                    <select className="form-select" value={reportForm.recommendedAction} onChange={(event) => setReportForm((form) => ({ ...form, recommendedAction: event.target.value }))}>
                      <option value="">None / Not applicable</option>
                      {ACTION_TYPES.map((actionType) => <option key={actionType} value={actionType}>{actionType.replace(/_/g, ' ')}</option>)}
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label">Finding Summary *</label>
                    <textarea
                      className="form-textarea"
                      rows={4}
                      placeholder="Write a detailed summary of your findings..."
                      value={reportForm.findingSummary}
                      onChange={(event) => setReportForm((form) => ({ ...form, findingSummary: event.target.value }))}
                    />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Internal Notes</label>
                    <textarea
                      className="form-textarea"
                      rows={2}
                      placeholder="Internal notes (not shown to student)..."
                      value={reportForm.internalNotes}
                      onChange={(event) => setReportForm((form) => ({ ...form, internalNotes: event.target.value }))}
                    />
                  </div>
                  <button className="btn btn-primary btn-sm" onClick={submitReport} disabled={submittingReport}>
                    {submittingReport ? <span className="spinner" style={{ width: 13, height: 13 }} /> : <Send size={14} />}
                    Submit Report
                  </button>
                </div>
              )}
            </Section>

            <Section title="Record Disciplinary Action" icon={<Gavel size={17} />}>
              {actions.length > 0 && (
                <div style={{ marginBottom: 16 }}>
                  {actions.map((action) => (
                    <div
                      key={action.id}
                      style={{
                        padding: '10px 12px',
                        borderRadius: 'var(--radius-sm)',
                        background: 'rgba(34,197,94,0.08)',
                        border: '1px solid rgba(34,197,94,0.2)',
                        marginBottom: 8,
                      }}
                    >
                      <div style={{ fontWeight: 600 }}>{action.actionType?.replace(/_/g, ' ')}</div>
                      <div className="text-sm text-secondary">{action.description}</div>
                      <div className="text-xs text-muted">By {action.approvedByName} - {new Date(action.actionDate).toLocaleString()}</div>
                    </div>
                  ))}
                </div>
              )}
              <div className="grid-2">
                <div className="form-group">
                  <label className="form-label">Action Type</label>
                  <select className="form-select" value={actionForm.actionType} onChange={(event) => setActionForm((form) => ({ ...form, actionType: event.target.value }))}>
                    <option value="">Select action...</option>
                    {ACTION_TYPES.map((actionType) => <option key={actionType} value={actionType}>{actionType.replace(/_/g, ' ')}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">Description</label>
                  <input
                    className="form-input"
                    placeholder="Details of the action..."
                    value={actionForm.description}
                    onChange={(event) => setActionForm((form) => ({ ...form, description: event.target.value }))}
                  />
                </div>
              </div>
              <button className="btn btn-danger btn-sm" onClick={recordAction} disabled={submittingAction}>
                {submittingAction ? <span className="spinner" style={{ width: 13, height: 13 }} /> : <Gavel size={14} />}
                Record Action
              </button>
            </Section>
          </div>

          <div>
            <div className="card" style={{ position: 'sticky', top: 20 }}>
              <h3 style={{ fontSize: 15, marginBottom: 20 }}>Status History</h3>
              {history.length === 0 ? (
                <div className="empty-state" style={{ padding: '20px 0' }}>
                  <Clock size={28} /><p>No updates yet</p>
                </div>
              ) : (
                <div className="timeline">
                  {[...history].reverse().map((item, index) => (
                    <div key={item.id || index} className="timeline-item">
                      <div
                        className="timeline-dot"
                        style={{
                          background: ['VERIFIED', 'ACTION_TAKEN', 'CLOSED'].includes(item.status)
                            ? 'var(--success)'
                            : ['REJECTED'].includes(item.status)
                              ? 'var(--danger)'
                              : ['UNDER_REVIEW', 'EVIDENCE_REQUESTED'].includes(item.status)
                                ? 'var(--warning)'
                                : 'var(--accent)',
                          color: '#fff',
                          fontSize: 10,
                        }}
                      >
                        {['VERIFIED', 'ACTION_TAKEN', 'CLOSED'].includes(item.status)
                          ? <CheckCircle size={12} />
                          : ['REJECTED'].includes(item.status)
                            ? <XCircle size={12} />
                            : <Clock size={12} />}
                      </div>
                      <div className="timeline-body">
                        <div className="timeline-title" style={{ fontSize: 12 }}>{item.status?.replace(/_/g, ' ')}</div>
                        {item.remarks && <div className="timeline-text" style={{ fontSize: 11 }}>{item.remarks}</div>}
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
    </div>
  )
}
