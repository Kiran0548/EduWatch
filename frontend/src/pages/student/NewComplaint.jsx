import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { attendanceApi, catalogApi, complaintApi, institutionApi, studentApi } from '../../api/services'
import { ArrowLeft, ArrowRight, CheckCircle, MapPin, Search, Send } from 'lucide-react'
import toast from 'react-hot-toast'

const CATEGORIES = [
  { value: 'CLASS_NOT_CONDUCTED', label: 'Class Not Conducted' },
  { value: 'WRONG_TEACHING', label: 'Wrong Teaching Content' },
  { value: 'SYLLABUS_NOT_COVERED', label: 'Syllabus Not Covered' },
  { value: 'MISCONDUCT', label: 'Teacher Misconduct' },
  { value: 'ATTENDANCE_MANIPULATION', label: 'Attendance Manipulation' },
  { value: 'OTHER', label: 'Other' },
]

const DAYS = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday']
const STEPS = ['Choose College', 'Choose Teacher', 'Choose Class', 'Write Complaint', 'Review']

export default function NewComplaint() {
  const navigate = useNavigate()
  const [step, setStep] = useState(0)
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)

  const [student, setStudent] = useState(null)
  const [enrollments, setEnrollments] = useState([])
  const [states, setStates] = useState([])
  const [districts, setDistricts] = useState([])
  const [colleges, setColleges] = useState([])
  const [teachers, setTeachers] = useState([])
  const [assignments, setAssignments] = useState([])
  const [teacherComplaints, setTeacherComplaints] = useState([])
  const [eligibility, setEligibility] = useState(null)
  const [collegeFallbackMessage, setCollegeFallbackMessage] = useState('')
  const [collegeSearch, setCollegeSearch] = useState('')

  const [selection, setSelection] = useState({
    stateId: '',
    districtId: '',
    collegeId: '',
    teacherId: '',
    assignmentId: '',
  })

  const [form, setForm] = useState({
    category: '',
    complaintText: '',
    incidentDate: '',
    incidentTime: '',
    anonymousFlag: true,
  })
  const [errors, setErrors] = useState({})

  const selectedCollege = colleges.find((item) => item.id === selection.collegeId)
  const selectedTeacher = teachers.find((item) => item.id === selection.teacherId)
  const selectedAssignment = assignments.find((item) => item.classScheduleId === selection.assignmentId)
  const matchingEnrollment = enrollments.find((item) => item.subjectId === selectedAssignment?.subjectId)
  const canFileAgainstSelectedCollege = student && selectedCollege && student.collegeId === selectedCollege.id
  const sameSection = selectedAssignment && student
    ? selectedAssignment.section?.toLowerCase() === student.section?.toLowerCase()
    : false
  const filteredColleges = colleges.filter((college) =>
    college.name?.toLowerCase().includes(collegeSearch.toLowerCase()) ||
    college.universityName?.toLowerCase().includes(collegeSearch.toLowerCase()) ||
    college.districtName?.toLowerCase().includes(collegeSearch.toLowerCase())
  )

  const assignmentSummary = useMemo(() => {
    if (!selectedAssignment) return ''
    return `${DAYS[selectedAssignment.scheduledDay]} • ${selectedAssignment.startTime} - ${selectedAssignment.endTime}`
  }, [selectedAssignment])

  useEffect(() => {
    Promise.all([
      studentApi.getMe(),
      studentApi.getEnrollments(),
      institutionApi.getStates(),
    ])
      .then(([studentRes, enrollmentRes, stateRes]) => {
        setStudent(studentRes.data.data)
        setEnrollments(enrollmentRes.data.data || [])
        setStates(stateRes.data.data || [])
      })
      .catch(() => toast.error('Failed to load student data'))
      .finally(() => setLoading(false))
  }, [])

  useEffect(() => {
    if (!selection.stateId) {
      setDistricts([])
      setColleges([])
      return
    }
    // Only reset districts on state change; colleges are managed by the next effect
    institutionApi.getDistricts(selection.stateId)
      .then((res) => setDistricts(res.data.data || []))
      .catch(() => toast.error('Failed to load districts'))
  }, [selection.stateId])

  useEffect(() => {
    // Guard: never fire with empty/blank params
    if (!selection.stateId) {
      setColleges([])
      setCollegeFallbackMessage('')
      return
    }
    const params = { stateId: selection.stateId }
    if (selection.districtId) params.districtId = selection.districtId

    catalogApi.getColleges(params)
      .then(async (res) => {
        const nextColleges = res.data.data || []
        if (selection.districtId && nextColleges.length === 0) {
          const fallbackResponse = await catalogApi.getColleges({ stateId: selection.stateId })
          setColleges(fallbackResponse.data.data || [])
          setCollegeFallbackMessage('No colleges were mapped to the selected district yet, so showing all colleges in the selected state.')
          return
        }

        setColleges(nextColleges)
        setCollegeFallbackMessage('')
      })
      .catch(() => toast.error('Failed to load colleges'))
  }, [selection.stateId, selection.districtId])

  useEffect(() => {
    if (!selection.collegeId) {
      setTeachers([])
      return
    }

    catalogApi.getCollegeTeachers(selection.collegeId)
      .then((res) => setTeachers(res.data.data || []))
      .catch(() => toast.error('Failed to load teachers'))
  }, [selection.collegeId])

  useEffect(() => {
    if (!selection.teacherId) {
      setAssignments([])
      setTeacherComplaints([])
      return
    }

    Promise.all([
      catalogApi.getTeacherAssignments(selection.teacherId),
      complaintApi.getPublicComplaints({ teacherId: selection.teacherId, limit: 6 }),
    ])
      .then(([assignmentsRes, complaintsRes]) => {
        setAssignments(assignmentsRes.data.data || [])
        setTeacherComplaints(complaintsRes.data.data || [])
      })
      .catch(() => toast.error('Failed to load teacher details'))
  }, [selection.teacherId])

  useEffect(() => {
    if (!student || !selectedAssignment || !matchingEnrollment || !canFileAgainstSelectedCollege || !sameSection) {
      setEligibility(null)
      return
    }

    attendanceApi.getEligibility(student.id, selectedAssignment.teacherId, selectedAssignment.subjectId)
      .then((res) => setEligibility(res.data.data))
      .catch(() => setEligibility(null))
  }, [student, selectedAssignment, matchingEnrollment, canFileAgainstSelectedCollege, sameSection])

  function resetDownstream(field, value) {
    const next = { ...selection, [field]: value }
    if (field === 'stateId') {
      next.districtId = ''
      next.collegeId = ''
      next.teacherId = ''
      next.assignmentId = ''
      setCollegeSearch('')
    }
    if (field === 'districtId') {
      next.collegeId = ''
      next.teacherId = ''
      next.assignmentId = ''
      setCollegeSearch('')
    }
    if (field === 'collegeId') {
      next.teacherId = ''
      next.assignmentId = ''
    }
    if (field === 'teacherId') {
      next.assignmentId = ''
    }
    setSelection(next)
  }

  function validateStep() {
    if (step === 0 && !selection.collegeId) {
      toast.error('Please select a college')
      return false
    }
    if (step === 1 && !selection.teacherId) {
      toast.error('Please select a teacher')
      return false
    }
    if (step === 2) {
      if (!selection.assignmentId) {
        toast.error('Please select a class assignment')
        return false
      }
      if (!canFileAgainstSelectedCollege) {
        toast.error('You can browse this teacher, but you can only complain against teachers from your own college')
        return false
      }
      if (!matchingEnrollment) {
        toast.error('You are not enrolled in this subject')
        return false
      }
      if (!sameSection) {
        toast.error('This class is not assigned to your section')
        return false
      }
      if (eligibility && !eligibility.eligible) {
        toast.error('Your attendance is below the complaint eligibility threshold')
        return false
      }
    }
    if (step === 3) {
      const nextErrors = {}
      if (!form.category) nextErrors.category = 'Please select a category'
      if (!form.incidentDate) nextErrors.incidentDate = 'Please select the incident date'
      if (!form.complaintText || form.complaintText.trim().length < 20) {
        nextErrors.complaintText = 'Please write at least 20 characters'
      }
      setErrors(nextErrors)
      return Object.keys(nextErrors).length === 0
    }
    return true
  }

  function nextStep() {
    if (validateStep()) setStep((value) => value + 1)
  }

  function prevStep() {
    setStep((value) => value - 1)
  }

  async function submitComplaint() {
    if (!selectedAssignment) return
    setSubmitting(true)
    try {
      await complaintApi.submit({
        teacherId: selectedAssignment.teacherId,
        subjectId: selectedAssignment.subjectId,
        classScheduleId: selectedAssignment.classScheduleId,
        category: form.category,
        complaintText: form.complaintText,
        incidentDate: form.incidentDate,
        incidentTime: form.incidentTime || null,
        anonymousFlag: form.anonymousFlag,
      })
      toast.success('Complaint submitted successfully')
      navigate('/student/complaints')
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to submit complaint')
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  return (
    <div>
      <div className="page-header">
        <h1>Explore Teachers and File Complaint</h1>
        <p>Browse any college, inspect teachers and subjects, and file only against the classes linked to your own enrollment.</p>
      </div>

      <div className="page-body">
        <div className="wizard-steps" style={{ marginBottom: 32 }}>
          {STEPS.map((title, index) => (
            <div key={title} className="wizard-step">
              <div className={`step-circle ${index < step ? 'done' : index === step ? 'active' : ''}`}>
                {index < step ? '✓' : index + 1}
              </div>
              <span className={`step-label ${index < step ? 'done' : index === step ? 'active' : ''}`}>{title}</span>
            </div>
          ))}
        </div>

        <div className="grid-2" style={{ gap: 24, alignItems: 'start' }}>
          <div className="card">
            {step === 0 && (
              <div>
                <h3 style={{ marginBottom: 16 }}>Select State, District, and College</h3>
                <div className="grid-2">
                  <div className="form-group">
                    <label className="form-label">State</label>
                    <select className="form-select" value={selection.stateId} onChange={(event) => resetDownstream('stateId', event.target.value)}>
                      <option value="">All States</option>
                      {states.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label">District</label>
                    <select className="form-select" value={selection.districtId} onChange={(event) => resetDownstream('districtId', event.target.value)}>
                      <option value="">All Districts</option>
                      {districts.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
                    </select>
                  </div>
                </div>

                <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                  {collegeFallbackMessage && (
                    <div className="alert alert-info">
                      <div>{collegeFallbackMessage}</div>
                    </div>
                  )}
                  {selection.stateId && (
                    <div className="form-group" style={{ marginBottom: 0 }}>
                      <label className="form-label">Search College</label>
                      <div style={{ position: 'relative' }}>
                        <Search
                          size={16}
                          style={{
                            position: 'absolute',
                            left: 12,
                            top: '50%',
                            transform: 'translateY(-50%)',
                            color: 'var(--text-muted)',
                          }}
                        />
                        <input
                          className="form-input"
                          style={{ paddingLeft: 38 }}
                          placeholder="Search by college, university, or district"
                          value={collegeSearch}
                          onChange={(event) => setCollegeSearch(event.target.value)}
                        />
                      </div>
                    </div>
                  )}
                  {!selection.stateId ? (
                    <div className="empty-state" style={{ padding: '30px 0' }}>
                      <MapPin size={28} />
                      <p>Please select a State to see colleges</p>
                    </div>
                  ) : colleges.length === 0 ? (
                    <div className="empty-state" style={{ padding: '30px 0' }}>
                      <Search size={28} />
                      <p>No colleges found for the selected location</p>
                    </div>
                  ) : filteredColleges.length === 0 ? (
                    <div className="empty-state" style={{ padding: '30px 0' }}>
                      <Search size={28} />
                      <p>No colleges match your search</p>
                    </div>
                  ) : filteredColleges.map((college) => (
                    <div
                      key={college.id}
                      onClick={() => resetDownstream('collegeId', college.id)}
                      style={{
                        padding: '14px 16px',
                        borderRadius: 'var(--radius-sm)',
                        border: `1px solid ${selection.collegeId === college.id ? 'var(--accent)' : 'var(--border)'}`,
                        background: selection.collegeId === college.id ? 'var(--accent-glow)' : 'var(--bg-input)',
                        cursor: 'pointer',
                      }}
                    >
                      <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12 }}>
                        <div>
                          <div style={{ fontWeight: 600 }}>{college.name}</div>
                          <div className="text-xs text-muted">{college.districtName} • {college.stateName}</div>
                        </div>
                        {student?.collegeId === college.id && <span className="badge badge-green">Your College</span>}
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {step === 1 && (
              <div>
                <h3 style={{ marginBottom: 8 }}>Teachers in {selectedCollege?.name}</h3>
                <p className="text-sm text-secondary" style={{ marginBottom: 16 }}>
                  You can view every teacher here. Complaint filing is restricted to teachers from your own college.
                </p>
                {teachers.length === 0 ? (
                  <div className="empty-state" style={{ padding: '24px 0' }}>
                    <Search size={28} />
                    <p>No teachers found for this college</p>
                  </div>
                ) : (
                  <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                    {teachers.map((teacher) => (
                      <div
                        key={teacher.id}
                        onClick={() => resetDownstream('teacherId', teacher.id)}
                        style={{
                          padding: '14px 16px',
                          borderRadius: 'var(--radius-sm)',
                          border: `1px solid ${selection.teacherId === teacher.id ? 'var(--accent)' : 'var(--border)'}`,
                          background: selection.teacherId === teacher.id ? 'var(--accent-glow)' : 'var(--bg-input)',
                          cursor: 'pointer',
                        }}
                      >
                        <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12 }}>
                          <div>
                            <div style={{ fontWeight: 600 }}>{teacher.fullName}</div>
                            <div className="text-xs text-muted">{teacher.departmentName} • {teacher.designation || 'Faculty'}</div>
                          </div>
                          <span className="badge badge-blue">{teacher.assignmentCount} classes</span>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            )}

            {step === 2 && (
              <div>
                <h3 style={{ marginBottom: 8 }}>Class and Subject Assignments</h3>
                <p className="text-sm text-secondary" style={{ marginBottom: 16 }}>
                  Click the exact class where you want to raise the complaint.
                </p>
                {assignments.length === 0 ? (
                  <div className="empty-state" style={{ padding: '24px 0' }}>
                    <MapPin size={28} />
                    <p>No class assignments found for this teacher</p>
                  </div>
                ) : (
                  <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                    {assignments.map((assignment) => {
                      const isSelected = selection.assignmentId === assignment.classScheduleId
                      return (
                        <div
                          key={assignment.classScheduleId}
                          onClick={() => resetDownstream('assignmentId', assignment.classScheduleId)}
                          style={{
                            padding: '14px 16px',
                            borderRadius: 'var(--radius-sm)',
                            border: `1px solid ${isSelected ? 'var(--accent)' : 'var(--border)'}`,
                            background: isSelected ? 'var(--accent-glow)' : 'var(--bg-input)',
                            cursor: 'pointer',
                          }}
                        >
                          <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12 }}>
                            <div>
                              <div style={{ fontWeight: 600 }}>{assignment.subjectName}</div>
                              <div className="text-xs text-muted">{assignment.departmentName} • Section {assignment.section} • Semester {assignment.semester}</div>
                              <div className="text-xs text-muted">{DAYS[assignment.scheduledDay]} • {assignment.startTime} - {assignment.endTime}</div>
                            </div>
                            <span className="badge badge-purple">{assignment.classroomDisplayName}</span>
                          </div>
                        </div>
                      )
                    })}
                  </div>
                )}

                {selectedAssignment && (
                  <div style={{ marginTop: 20, display: 'flex', flexDirection: 'column', gap: 10 }}>
                    <div className={`alert ${canFileAgainstSelectedCollege ? 'alert-success' : 'alert-warning'}`}>
                      <div>
                        <strong>{canFileAgainstSelectedCollege ? 'Same college confirmed.' : 'Browse-only selection.'}</strong><br />
                        <span className="text-sm">
                          {canFileAgainstSelectedCollege
                            ? 'This teacher belongs to your own college.'
                            : 'You can view this teacher and the complaints, but you cannot file against this class.'}
                        </span>
                      </div>
                    </div>

                    {canFileAgainstSelectedCollege && (
                      <>
                        <div className={`alert ${matchingEnrollment ? 'alert-success' : 'alert-warning'}`}>
                          <div>
                            <strong>{matchingEnrollment ? 'Subject enrollment matched.' : 'Subject mismatch.'}</strong><br />
                            <span className="text-sm">
                              {matchingEnrollment
                                ? 'You are enrolled in this subject.'
                                : 'You are not enrolled in this subject, so complaint filing is blocked.'}
                            </span>
                          </div>
                        </div>
                        <div className={`alert ${sameSection ? 'alert-success' : 'alert-warning'}`}>
                          <div>
                            <strong>{sameSection ? 'Section matched.' : 'Section mismatch.'}</strong><br />
                            <span className="text-sm">
                              {sameSection
                                ? `This class is assigned to your section ${student?.section}.`
                                : 'This class is not assigned to your section.'}
                            </span>
                          </div>
                        </div>
                        {eligibility && (
                          <div className={`alert ${eligibility.eligible ? 'alert-success' : 'alert-warning'}`}>
                            <div>
                              <strong>{eligibility.eligible ? 'Attendance eligible.' : 'Attendance below threshold.'}</strong><br />
                              <span className="text-sm">
                                {eligibility.attendancePercentage}% attendance • {eligibility.attendedClasses}/{eligibility.totalClasses} classes attended
                              </span>
                            </div>
                          </div>
                        )}
                      </>
                    )}
                  </div>
                )}
              </div>
            )}

            {step === 3 && (
              <div>
                <h3 style={{ marginBottom: 16 }}>Write Complaint</h3>
                <div className="form-group">
                  <label className="form-label">Category *</label>
                  <select className="form-select" value={form.category} onChange={(event) => setForm({ ...form, category: event.target.value })}>
                    <option value="">Select category</option>
                    {CATEGORIES.map((category) => <option key={category.value} value={category.value}>{category.label}</option>)}
                  </select>
                  {errors.category && <div className="form-error">{errors.category}</div>}
                </div>
                <div className="grid-2">
                  <div className="form-group">
                    <label className="form-label">Incident Date *</label>
                    <input
                      type="date"
                      className="form-input"
                      value={form.incidentDate}
                      max={new Date().toISOString().split('T')[0]}
                      onChange={(event) => setForm({ ...form, incidentDate: event.target.value })}
                    />
                    {errors.incidentDate && <div className="form-error">{errors.incidentDate}</div>}
                  </div>
                  <div className="form-group">
                    <label className="form-label">Incident Time</label>
                    <input
                      type="time"
                      className="form-input"
                      value={form.incidentTime}
                      onChange={(event) => setForm({ ...form, incidentTime: event.target.value })}
                    />
                  </div>
                </div>
                <div className="form-group">
                  <label className="form-label">Complaint Description *</label>
                  <textarea
                    className="form-textarea"
                    rows={6}
                    value={form.complaintText}
                    onChange={(event) => setForm({ ...form, complaintText: event.target.value })}
                    placeholder="Describe clearly what happened in this class..."
                  />
                  {errors.complaintText && <div className="form-error">{errors.complaintText}</div>}
                </div>
                <div className="form-group" style={{ flexDirection: 'row', alignItems: 'center', gap: 12 }}>
                  <input
                    type="checkbox"
                    checked={form.anonymousFlag}
                    onChange={(event) => setForm({ ...form, anonymousFlag: event.target.checked })}
                    style={{ width: 16, height: 16, accentColor: 'var(--accent)' }}
                  />
                  <label className="text-sm">Keep my identity anonymous in the complaint flow</label>
                </div>
              </div>
            )}

            {step === 4 && (
              <div>
                <h3 style={{ marginBottom: 16 }}>Review Before Submit</h3>
                <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                  {[
                    ['College', selectedCollege?.name],
                    ['Teacher', selectedTeacher?.fullName],
                    ['Subject', selectedAssignment?.subjectName],
                    ['Department', selectedAssignment?.departmentName],
                    ['Class', assignmentSummary],
                    ['Section', selectedAssignment?.section],
                    ['Category', CATEGORIES.find((item) => item.value === form.category)?.label],
                    ['Anonymous', form.anonymousFlag ? 'Yes' : 'No'],
                  ].map(([label, value]) => (
                    <div key={label} style={{ display: 'flex', gap: 12, padding: '10px 14px', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                      <span className="text-sm text-muted" style={{ minWidth: 100 }}>{label}</span>
                      <span className="text-sm" style={{ fontWeight: 600 }}>{value || '—'}</span>
                    </div>
                  ))}
                </div>
                <div className="card-sm" style={{ marginTop: 16, background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                  <div className="text-xs text-muted" style={{ marginBottom: 6 }}>Complaint Text</div>
                  <p className="text-sm text-secondary">{form.complaintText}</p>
                </div>
              </div>
            )}

            <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: 24, paddingTop: 20, borderTop: '1px solid var(--border)' }}>
              <button className="btn btn-ghost" onClick={step === 0 ? () => navigate('/student/dashboard') : prevStep}>
                <ArrowLeft size={15} /> {step === 0 ? 'Back' : 'Previous'}
              </button>
              {step < STEPS.length - 1 ? (
                <button className="btn btn-primary" onClick={nextStep}>
                  Next <ArrowRight size={15} />
                </button>
              ) : (
                <button className="btn btn-primary" onClick={submitComplaint} disabled={submitting}>
                  {submitting ? <><span className="spinner" style={{ width: 14, height: 14 }} /> Submitting...</> : <><Send size={14} /> Submit Complaint</>}
                </button>
              )}
            </div>
          </div>

          <div className="card">
            <h3 style={{ marginBottom: 16 }}>Teacher Complaint Visibility</h3>
            {!selectedTeacher ? (
              <div className="empty-state" style={{ padding: '24px 0' }}>
                <Search size={28} />
                <p>Select a teacher to view the latest public complaints</p>
              </div>
            ) : teacherComplaints.length === 0 ? (
              <div className="empty-state" style={{ padding: '24px 0' }}>
                <CheckCircle size={28} />
                <p>No public complaints found for this teacher yet</p>
              </div>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                {teacherComplaints.map((complaint) => (
                  <div
                    key={complaint.id}
                    onClick={() => navigate(`/student/feed/${complaint.id}`)}
                    style={{
                      padding: '12px 14px',
                      borderRadius: 'var(--radius-sm)',
                      border: '1px solid var(--border)',
                      background: 'var(--bg-input)',
                      cursor: 'pointer',
                    }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}>
                      <div>
                        <div style={{ fontSize: 13, fontWeight: 600 }}>{complaint.subjectName}</div>
                        <div className="text-xs text-muted">{complaint.category?.replace(/_/g, ' ')} • {complaint.incidentDate}</div>
                      </div>
                      <span className="badge badge-blue">{complaint.status?.replace(/_/g, ' ')}</span>
                    </div>
                    <div className="text-sm text-secondary" style={{ marginTop: 8 }}>
                      {complaint.complaintText?.length > 88 ? `${complaint.complaintText.slice(0, 88)}...` : complaint.complaintText}
                    </div>
                  </div>
                ))}
              </div>
            )}

            {selectedAssignment && (
              <div className="mt-24">
                <h3 style={{ marginBottom: 12 }}>Selected Class</h3>
                <div className="card-sm" style={{ background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                  <div style={{ fontWeight: 600 }}>{selectedAssignment.subjectName}</div>
                  <div className="text-xs text-muted">{selectedAssignment.departmentName} • Section {selectedAssignment.section}</div>
                  <div className="text-xs text-muted">{assignmentSummary}</div>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}
