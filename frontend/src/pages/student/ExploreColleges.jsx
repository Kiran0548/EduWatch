import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  Building2, Users, BookOpen, MapPin, ChevronRight, ArrowLeft,
  MessageSquare, Search, Globe2, GraduationCap, AlertCircle, Eye,
} from 'lucide-react'
import toast from 'react-hot-toast'
import { catalogApi, institutionApi, complaintApi, studentApi } from '../../api/services'
import { useAuth } from '../../context/AuthContext'

const DAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat']

function statusBadge(status) {
  const map = {
    SUBMITTED: 'badge-blue', UNDER_REVIEW: 'badge-amber',
    EVIDENCE_REQUESTED: 'badge-amber', VERIFIED: 'badge-green',
    REJECTED: 'badge-red', ACTION_TAKEN: 'badge-green', CLOSED: 'badge-gray',
  }
  return map[status] || 'badge-gray'
}

// ─── Breadcrumb ───────────────────────────────────────────────────────────────
function Breadcrumb({ items, onNavigate }) {
  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: 6, flexWrap: 'wrap', marginBottom: 24 }}>
      {items.map((item, i) => (
        <span key={i} style={{ display: 'flex', alignItems: 'center', gap: 6 }}>
          {i > 0 && <ChevronRight size={13} style={{ color: 'var(--text-muted)' }} />}
          <button
            onClick={() => onNavigate(i)}
            style={{
              background: 'none', border: 'none', padding: 0, cursor: i < items.length - 1 ? 'pointer' : 'default',
              color: i === items.length - 1 ? 'var(--text-primary)' : 'var(--accent)',
              fontSize: 13, fontWeight: i === items.length - 1 ? 700 : 500,
            }}
          >
            {item}
          </button>
        </span>
      ))}
    </div>
  )
}

// ─── Clickable card ───────────────────────────────────────────────────────────
function SelectCard({ onClick, selected, children, badge }) {
  return (
    <div
      onClick={onClick}
      style={{
        padding: '14px 16px',
        borderRadius: 'var(--radius-sm)',
        border: `1px solid ${selected ? 'var(--accent)' : 'var(--border)'}`,
        background: selected ? 'var(--accent-glow)' : 'var(--bg-input)',
        cursor: 'pointer',
        transition: 'border-color 0.15s, background 0.15s',
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        gap: 12,
      }}
      onMouseEnter={e => { if (!selected) e.currentTarget.style.borderColor = 'rgba(79,142,247,0.4)' }}
      onMouseLeave={e => { if (!selected) e.currentTarget.style.borderColor = 'var(--border)' }}
    >
      <div style={{ flex: 1 }}>{children}</div>
      {badge}
    </div>
  )
}

// ─── Main Component ────────────────────────────────────────────────────────────
export default function ExploreColleges() {
  const { user } = useAuth()
  const navigate = useNavigate()

  const [student, setStudent] = useState(null)
  const [states, setStates] = useState([])
  const [districts, setDistricts] = useState([])
  const [colleges, setColleges] = useState([])
  const [teachers, setTeachers] = useState([])
  const [assignments, setAssignments] = useState([])
  const [teacherComplaints, setTeacherComplaints] = useState([])

  const [selectedState, setSelectedState] = useState(null)
  const [selectedDistrict, setSelectedDistrict] = useState(null)
  const [selectedCollege, setSelectedCollege] = useState(null)
  const [selectedTeacher, setSelectedTeacher] = useState(null)

  const [loadingDistricts, setLoadingDistricts] = useState(false)
  const [loadingColleges, setLoadingColleges] = useState(false)
  const [loadingTeachers, setLoadingTeachers] = useState(false)
  const [loadingTeacher, setLoadingTeacher] = useState(false)
  const [loadingInit, setLoadingInit] = useState(true)
  const [collegeFallbackMessage, setCollegeFallbackMessage] = useState('')

  const [stateSearch, setStateSearch] = useState('')
  const [districtSearch, setDistrictSearch] = useState('')
  const [collegeSearch, setCollegeSearch] = useState('')
  const [teacherSearch, setTeacherSearch] = useState('')

  // Determine if the student can file a complaint against the selected college
  const canFile = student && selectedCollege && student.collegeId === selectedCollege.id

  // ── Init: load student profile + all states ───────────────────────────────
  useEffect(() => {
    Promise.all([studentApi.getMe(), institutionApi.getStates()])
      .then(([studentRes, statesRes]) => {
        setStudent(studentRes.data.data)
        setStates(statesRes.data.data || [])
      })
      .catch(() => toast.error('Failed to load initial data'))
      .finally(() => setLoadingInit(false))
  }, [])

  // ── Load districts when state selected ───────────────────────────────────
  useEffect(() => {
    if (!selectedState) { setDistricts([]); setColleges([]); return }
    setLoadingDistricts(true)
    institutionApi.getDistricts(selectedState.id)
      .then(res => setDistricts(res.data.data || []))
      .catch(() => toast.error('Failed to load districts'))
      .finally(() => setLoadingDistricts(false))
  }, [selectedState])

  // ── Load colleges when state or district changes ──────────────────────────
  useEffect(() => {
    if (!selectedState) { setColleges([]); setCollegeFallbackMessage(''); return }
    setLoadingColleges(true)
    const params = { stateId: selectedState.id }
    if (selectedDistrict) params.districtId = selectedDistrict.id
    catalogApi.getColleges(params)
      .then(async (res) => {
        const nextColleges = res.data.data || []
        if (selectedDistrict && nextColleges.length === 0) {
          const fallbackResponse = await catalogApi.getColleges({ stateId: selectedState.id })
          setColleges(fallbackResponse.data.data || [])
          setCollegeFallbackMessage('No colleges were mapped to the selected district yet, so showing all colleges in the selected state.')
          return
        }

        setColleges(nextColleges)
        setCollegeFallbackMessage('')
      })
      .catch(() => toast.error('Failed to load colleges'))
      .finally(() => setLoadingColleges(false))
  }, [selectedState, selectedDistrict])

  // ── Load teachers when college selected ───────────────────────────────────
  useEffect(() => {
    if (!selectedCollege) { setTeachers([]); return }
    setLoadingTeachers(true)
    catalogApi.getCollegeTeachers(selectedCollege.id)
      .then(res => setTeachers(res.data.data || []))
      .catch(() => toast.error('Failed to load teachers'))
      .finally(() => setLoadingTeachers(false))
  }, [selectedCollege])

  // ── Load assignments + complaints when teacher selected ───────────────────
  useEffect(() => {
    if (!selectedTeacher) { setAssignments([]); setTeacherComplaints([]); return }
    setLoadingTeacher(true)
    Promise.all([
      catalogApi.getTeacherAssignments(selectedTeacher.id),
      complaintApi.getPublicComplaints({ teacherId: selectedTeacher.id, limit: 10 }),
    ])
      .then(([aRes, cRes]) => {
        setAssignments(aRes.data.data || [])
        setTeacherComplaints(cRes.data.data || [])
      })
      .catch(() => toast.error('Failed to load teacher details'))
      .finally(() => setLoadingTeacher(false))
  }, [selectedTeacher])

  // ── Breadcrumb navigation ──────────────────────────────────────────────────
  function buildBreadcrumb() {
    const items = ['All States']
    if (selectedState) items.push(selectedState.name)
    if (selectedDistrict) items.push(selectedDistrict.name)
    if (selectedCollege) items.push(selectedCollege.name)
    if (selectedTeacher) items.push(selectedTeacher.fullName)
    return items
  }

  function handleBreadcrumb(index) {
    if (index === 0) { setSelectedState(null); setSelectedDistrict(null); setSelectedCollege(null); setSelectedTeacher(null) }
    if (index === 1) { setSelectedDistrict(null); setSelectedCollege(null); setSelectedTeacher(null) }
    if (index === 2) { setSelectedCollege(null); setSelectedTeacher(null) }
    if (index === 3) { setSelectedTeacher(null) }
  }

  if (loadingInit) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  // ─── Determine which panel to show ───────────────────────────────────────
  const view = selectedTeacher ? 'teacher' : selectedCollege ? 'teachers' : selectedState ? 'colleges' : 'states'

  // ─── Filtered lists ────────────────────────────────────────────────────────
  const filteredStates = states.filter(s => s.name.toLowerCase().includes(stateSearch.toLowerCase()))
  const filteredDistricts = districts.filter(d => d.name.toLowerCase().includes(districtSearch.toLowerCase()))
  const filteredColleges = colleges.filter(c => c.name.toLowerCase().includes(collegeSearch.toLowerCase()))
  const filteredTeachers = teachers.filter(t => t.fullName.toLowerCase().includes(teacherSearch.toLowerCase()))

  // Group assignments by subject/department
  const subjectGroups = assignments.reduce((acc, a) => {
    const key = a.subjectId
    if (!acc[key]) acc[key] = { subjectName: a.subjectName, subjectCode: a.subjectCode, departmentName: a.departmentName, semester: a.semester, schedules: [] }
    acc[key].schedules.push(a)
    return acc
  }, {})

  return (
    <div>
      <div className="page-header">
        <h1><Globe2 size={22} style={{ display: 'inline', marginRight: 10, verticalAlign: 'middle' }} />Explore Colleges & Teachers</h1>
        <p>Browse any college across India — view teachers, subjects, and public complaints</p>
      </div>

      <div className="page-body">
        <Breadcrumb items={buildBreadcrumb()} onNavigate={handleBreadcrumb} />

        {/* ── STATES VIEW ── */}
        {view === 'states' && (
          <div className="card">
            <div className="section-header">
              <h2><MapPin size={16} style={{ display: 'inline', marginRight: 8 }} />Select a State</h2>
            </div>
            <div className="search-box" style={{ marginBottom: 16, maxWidth: '100%' }}>
              <Search size={14} />
              <input className="form-input" placeholder="Search states…" value={stateSearch} onChange={e => setStateSearch(e.target.value)} />
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))', gap: 10 }}>
              {filteredStates.map(state => (
                <SelectCard key={state.id} onClick={() => { setSelectedState(state); setSelectedDistrict(null); setSelectedCollege(null); setSelectedTeacher(null) }} selected={selectedState?.id === state.id}>
                  <div style={{ fontWeight: 600, fontSize: 14 }}>{state.name}</div>
                  {state.code && <div className="text-xs text-muted">{state.code}</div>}
                </SelectCard>
              ))}
            </div>
          </div>
        )}

        {/* ── COLLEGES VIEW (after state selected) ── */}
        {view === 'colleges' && (
          <div style={{ display: 'grid', gridTemplateColumns: '260px 1fr', gap: 20, alignItems: 'start' }}>
            {/* Left: district filter */}
            <div className="card">
              <h3 style={{ marginBottom: 12, fontSize: 14 }}>
                <MapPin size={14} style={{ display: 'inline', marginRight: 6 }} />Districts in {selectedState?.name}
              </h3>
              <SelectCard
                selected={!selectedDistrict}
                onClick={() => setSelectedDistrict(null)}
              >
                <div style={{ fontSize: 13, fontWeight: 600 }}>All Districts</div>
              </SelectCard>
              <div style={{ marginTop: 8 }}>
                <input className="form-input" style={{ marginBottom: 8 }} placeholder="Filter districts…" value={districtSearch} onChange={e => setDistrictSearch(e.target.value)} />
              </div>
              {loadingDistricts ? (
                <div style={{ textAlign: 'center', padding: 20 }}><span className="spinner" /></div>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
                  {filteredDistricts.map(d => (
                    <SelectCard key={d.id} selected={selectedDistrict?.id === d.id} onClick={() => { setSelectedDistrict(d); setSelectedCollege(null); setSelectedTeacher(null) }}>
                      <div style={{ fontSize: 13, fontWeight: 500 }}>{d.name}</div>
                    </SelectCard>
                  ))}
                </div>
              )}
            </div>

            {/* Right: colleges */}
            <div className="card">
              <div className="section-header">
                <h2>
                  <Building2 size={16} style={{ display: 'inline', marginRight: 8 }} />
                  Colleges {selectedDistrict ? `in ${selectedDistrict.name}` : `across ${selectedState?.name}`}
                </h2>
                <span className="badge badge-blue">{colleges.length} colleges</span>
              </div>
              {collegeFallbackMessage && (
                <div className="alert alert-info" style={{ marginBottom: 16 }}>
                  <div>{collegeFallbackMessage}</div>
                </div>
              )}
              <div className="search-box" style={{ marginBottom: 16, maxWidth: '100%' }}>
                <Search size={14} />
                <input className="form-input" placeholder="Search colleges…" value={collegeSearch} onChange={e => setCollegeSearch(e.target.value)} />
              </div>
              {loadingColleges ? (
                <div className="page-loader" style={{ minHeight: 200 }}><span className="spinner" style={{ width: 28, height: 28 }} /></div>
              ) : filteredColleges.length === 0 ? (
                <div className="empty-state" style={{ padding: '40px 0' }}>
                  <Building2 size={32} />
                  <p>No colleges found for this location</p>
                </div>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                  {filteredColleges.map(college => (
                    <SelectCard
                      key={college.id}
                      selected={selectedCollege?.id === college.id}
                      onClick={() => { setSelectedCollege(college); setSelectedTeacher(null) }}
                      badge={
                        <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-end', gap: 4, flexShrink: 0 }}>
                          {student?.collegeId === college.id && <span className="badge badge-green">Your College</span>}
                          <span className="badge badge-blue">{college.teacherCount} teachers</span>
                        </div>
                      }
                    >
                      <div style={{ fontWeight: 600, fontSize: 14 }}>{college.name}</div>
                      <div className="text-xs text-muted" style={{ marginTop: 2 }}>{college.universityName}</div>
                      <div className="text-xs text-muted">{college.districtName} • {college.stateName}</div>
                    </SelectCard>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}

        {/* ── TEACHERS VIEW ── */}
        {view === 'teachers' && (
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20, alignItems: 'start' }}>
            <div className="card">
              <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 16 }}>
                <button className="btn btn-ghost btn-sm" onClick={() => { setSelectedCollege(null); setSelectedTeacher(null) }}>
                  <ArrowLeft size={14} /> Back
                </button>
                <div>
                  <div style={{ fontWeight: 700, fontSize: 15 }}>{selectedCollege?.name}</div>
                  <div className="text-xs text-muted">{selectedCollege?.districtName} • {selectedCollege?.stateName}</div>
                </div>
                {canFile ? (
                  <span className="badge badge-green" style={{ marginLeft: 'auto' }}>Your College</span>
                ) : (
                  <span className="badge badge-gray" style={{ marginLeft: 'auto' }}>Browse Only</span>
                )}
              </div>

              {!canFile && (
                <div className="alert alert-info" style={{ marginBottom: 16 }}>
                  <AlertCircle size={14} style={{ flexShrink: 0 }} />
                  <span>You can view all teachers and complaints, but you can only file complaints against teachers from <strong>your enrolled college</strong>.</span>
                </div>
              )}

              <div className="section-header">
                <h2><Users size={16} style={{ display: 'inline', marginRight: 8 }} />Teachers ({teachers.length})</h2>
              </div>
              <div className="search-box" style={{ marginBottom: 12, maxWidth: '100%' }}>
                <Search size={14} />
                <input className="form-input" placeholder="Search teachers…" value={teacherSearch} onChange={e => setTeacherSearch(e.target.value)} />
              </div>
              {loadingTeachers ? (
                <div className="page-loader" style={{ minHeight: 200 }}><span className="spinner" style={{ width: 28, height: 28 }} /></div>
              ) : filteredTeachers.length === 0 ? (
                <div className="empty-state" style={{ padding: '32px 0' }}>
                  <Users size={32} />
                  <p>No teachers found in this college</p>
                </div>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                  {filteredTeachers.map(teacher => (
                    <SelectCard
                      key={teacher.id}
                      selected={selectedTeacher?.id === teacher.id}
                      onClick={() => setSelectedTeacher(teacher)}
                      badge={<span className="badge badge-purple">{teacher.assignmentCount} classes</span>}
                    >
                      <div style={{ fontWeight: 600, fontSize: 14 }}>{teacher.fullName}</div>
                      <div className="text-xs text-muted">{teacher.departmentName} • {teacher.designation || 'Faculty'}</div>
                    </SelectCard>
                  ))}
                </div>
              )}
            </div>

            {/* Right: hint panel */}
            <div className="card" style={{ background: 'linear-gradient(135deg, var(--bg-card), var(--bg-card-hover))', border: '1px dashed var(--border)' }}>
              <div className="empty-state" style={{ padding: '60px 20px' }}>
                <GraduationCap size={40} style={{ opacity: 0.3 }} />
                <p style={{ fontSize: 15, fontWeight: 600, color: 'var(--text-secondary)' }}>Select a teacher</p>
                <p style={{ fontSize: 13, textAlign: 'center', color: 'var(--text-muted)' }}>
                  Click any teacher on the left to view their subjects, class schedule, and public complaints
                </p>
              </div>
            </div>
          </div>
        )}

        {/* ── TEACHER DETAIL VIEW ── */}
        {view === 'teacher' && (
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20, alignItems: 'start' }}>

            {/* Left: subjects + schedules */}
            <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
              <div className="card">
                <div style={{ display: 'flex', alignItems: 'flex-start', gap: 12, marginBottom: 20 }}>
                  <button className="btn btn-ghost btn-sm" onClick={() => setSelectedTeacher(null)}>
                    <ArrowLeft size={14} /> Back
                  </button>
                  <div style={{ flex: 1 }}>
                    <div style={{ fontWeight: 700, fontSize: 17 }}>{selectedTeacher?.fullName}</div>
                    <div className="text-sm text-secondary">{selectedTeacher?.departmentName} • {selectedTeacher?.designation || 'Faculty'}</div>
                    <div className="text-xs text-muted">{selectedCollege?.name}</div>
                  </div>
                  {canFile ? (
                    <button
                      className="btn btn-primary btn-sm"
                      onClick={() => navigate(`/student/complaints/new`)}
                    >
                      File Complaint
                    </button>
                  ) : (
                    <span className="badge badge-gray">Browse Only</span>
                  )}
                </div>

                <div className="section-header">
                  <h2><BookOpen size={15} style={{ display: 'inline', marginRight: 8 }} />Subjects & Class Schedule</h2>
                </div>

                {loadingTeacher ? (
                  <div className="page-loader" style={{ minHeight: 160 }}><span className="spinner" style={{ width: 28, height: 28 }} /></div>
                ) : Object.keys(subjectGroups).length === 0 ? (
                  <div className="empty-state" style={{ padding: '32px 0' }}>
                    <BookOpen size={28} />
                    <p>No class assignments found for this teacher</p>
                  </div>
                ) : (
                  <div style={{ display: 'flex', flexDirection: 'column', gap: 16 }}>
                    {Object.values(subjectGroups).map((group, i) => (
                      <div
                        key={i}
                        style={{
                          border: '1px solid var(--border)',
                          borderRadius: 'var(--radius-sm)',
                          overflow: 'hidden',
                        }}
                      >
                        {/* Subject header */}
                        <div style={{
                          padding: '12px 14px',
                          background: 'var(--bg-secondary)',
                          borderBottom: '1px solid var(--border)',
                          display: 'flex',
                          justifyContent: 'space-between',
                          alignItems: 'center',
                          gap: 8,
                        }}>
                          <div>
                            <div style={{ fontWeight: 700, fontSize: 14 }}>{group.subjectName}</div>
                            <div className="text-xs text-muted">{group.departmentName} • Semester {group.semester}</div>
                          </div>
                          <div style={{ display: 'flex', gap: 6, flexShrink: 0 }}>
                            {group.subjectCode && <span className="badge badge-blue">{group.subjectCode}</span>}
                            <span className="badge badge-purple">{group.schedules.length} class{group.schedules.length !== 1 ? 'es' : ''}</span>
                          </div>
                        </div>
                        {/* Schedule rows */}
                        {group.schedules.map((s, j) => (
                          <div
                            key={j}
                            style={{
                              padding: '10px 14px',
                              display: 'flex',
                              justifyContent: 'space-between',
                              alignItems: 'center',
                              gap: 8,
                              borderBottom: j < group.schedules.length - 1 ? '1px solid var(--border-light)' : 'none',
                            }}
                          >
                            <div className="text-sm">
                              <strong>{DAYS[s.scheduledDay]}</strong>
                              <span className="text-muted"> {s.startTime} – {s.endTime}</span>
                            </div>
                            <div style={{ display: 'flex', gap: 6 }}>
                              <span className="badge badge-gray">Sec {s.section}</span>
                              <span className="badge badge-cyan">{s.classroomDisplayName}</span>
                            </div>
                          </div>
                        ))}
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {/* File Complaint CTA */}
              {canFile && (
                <div
                  style={{
                    padding: '16px 20px',
                    borderRadius: 'var(--radius)',
                    background: 'linear-gradient(135deg, rgba(79,142,247,0.12), rgba(124,58,237,0.12))',
                    border: '1px solid rgba(79,142,247,0.25)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    gap: 16,
                  }}
                >
                  <div>
                    <div style={{ fontWeight: 700, fontSize: 14 }}>File a Complaint</div>
                    <div className="text-xs text-muted">You are enrolled in this college — you can file a complaint against this teacher</div>
                  </div>
                  <button className="btn btn-primary btn-sm" onClick={() => navigate('/student/complaints/new')}>
                    File Now
                  </button>
                </div>
              )}
            </div>

            {/* Right: public complaints */}
            <div className="card">
              <div className="section-header">
                <h2><MessageSquare size={15} style={{ display: 'inline', marginRight: 8 }} />Public Complaints</h2>
                <span className="badge badge-amber">{teacherComplaints.length} found</span>
              </div>

              {loadingTeacher ? (
                <div className="page-loader" style={{ minHeight: 160 }}><span className="spinner" style={{ width: 28, height: 28 }} /></div>
              ) : teacherComplaints.length === 0 ? (
                <div className="empty-state" style={{ padding: '40px 0' }}>
                  <MessageSquare size={32} />
                  <p>No public complaints yet for this teacher</p>
                </div>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                  {teacherComplaints.map(complaint => (
                    <div
                      key={complaint.id}
                      onClick={() => navigate(`/student/feed/${complaint.id}`)}
                      style={{
                        padding: '12px 14px',
                        borderRadius: 'var(--radius-sm)',
                        border: '1px solid var(--border)',
                        background: 'var(--bg-input)',
                        cursor: 'pointer',
                        transition: 'border-color 0.15s',
                      }}
                      onMouseEnter={e => e.currentTarget.style.borderColor = 'var(--accent)'}
                      onMouseLeave={e => e.currentTarget.style.borderColor = 'var(--border)'}
                    >
                      <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8, alignItems: 'flex-start' }}>
                        <div>
                          <div style={{ fontSize: 13, fontWeight: 600 }}>{complaint.category?.replace(/_/g, ' ')}</div>
                          <div className="text-xs text-muted">{complaint.subjectName} • {complaint.incidentDate}</div>
                        </div>
                        <span className={`badge ${statusBadge(complaint.status)}`}>{complaint.status?.replace(/_/g, ' ')}</span>
                      </div>
                      <div className="text-sm text-secondary" style={{ marginTop: 8 }}>
                        {complaint.complaintText?.length > 90 ? `${complaint.complaintText.slice(0, 90)}…` : complaint.complaintText}
                      </div>
                      <div style={{ marginTop: 8, display: 'flex', alignItems: 'center', gap: 6, color: 'var(--text-muted)', fontSize: 11 }}>
                        <Eye size={11} /> View full complaint
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
