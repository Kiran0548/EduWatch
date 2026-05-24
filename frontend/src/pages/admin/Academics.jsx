import { useEffect, useMemo, useState } from 'react'
import { BookOpenCheck, Plus, GraduationCap, ClipboardList, RefreshCcw, Save, Upload } from 'lucide-react'
import toast from 'react-hot-toast'
import { attendanceApi, cameraApi, institutionApi, marksheetApi, scheduleApi, studentApi, subjectApi, teacherApi } from '../../api/services'

function Modal({ title, onClose, children }) {
  return (
    <div className="modal-backdrop" onClick={(event) => event.target === event.currentTarget && onClose()}>
      <div className="modal" style={{ maxWidth: 760 }}>
        <div className="modal-header">
          <h2>{title}</h2>
          <button className="modal-close" onClick={onClose}>x</button>
        </div>
        <div>{children}</div>
      </div>
    </div>
  )
}

const DAYS = {
  1: 'Monday',
  2: 'Tuesday',
  3: 'Wednesday',
  4: 'Thursday',
  5: 'Friday',
  6: 'Saturday',
  7: 'Sunday',
}

export default function AdminAcademics() {
  const [colleges, setColleges] = useState([])
  const [departments, setDepartments] = useState([])
  const [teachers, setTeachers] = useState([])
  const [students, setStudents] = useState([])
  const [subjects, setSubjects] = useState([])
  const [classrooms, setClassrooms] = useState([])
  const [schedules, setSchedules] = useState([])
  const [marksheets, setMarksheets] = useState([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [modal, setModal] = useState(null)
  const [selectedCollegeId, setSelectedCollegeId] = useState('')
  const [selectedStudentId, setSelectedStudentId] = useState('')
  const [editingSchedule, setEditingSchedule] = useState(null)
  const [editingMarksheet, setEditingMarksheet] = useState(null)
  const [studentBulkFile, setStudentBulkFile] = useState(null)
  const [studentBulkUpload, setStudentBulkUpload] = useState(null)
  const [attendanceFile, setAttendanceFile] = useState(null)
  const [attendanceUpload, setAttendanceUpload] = useState(null)

  const [studentForm, setStudentForm] = useState({
    fullName: '',
    email: '',
    password: 'Student@123',
    collegeId: '',
    departmentId: '',
    rollNumber: '',
    appaarId: '',
    semester: 1,
    section: '',
  })
  const [subjectForm, setSubjectForm] = useState({
    departmentId: '',
    name: '',
    code: '',
    semester: 1,
  })
  const [scheduleForm, setScheduleForm] = useState({
    subjectId: '',
    teacherId: '',
    collegeId: '',
    classroomId: '',
    section: '',
    roomNumber: '',
    scheduledDay: 1,
    startTime: '09:00',
    endTime: '10:00',
  })
  const [marksheetForm, setMarksheetForm] = useState({
    studentId: '',
    subjectId: '',
    semester: 1,
    internalMarks: '0',
    externalMarks: '0',
    practicalMarks: '0',
    grade: '',
    remarks: '',
  })

  function resetStudentForm() {
    setStudentForm({
      fullName: '',
      email: '',
      password: 'Student@123',
      collegeId: selectedCollegeId || '',
      departmentId: '',
      rollNumber: '',
      appaarId: '',
      semester: 1,
      section: '',
    })
  }

  function resetSubjectForm() {
    setSubjectForm({
      departmentId: '',
      name: '',
      code: '',
      semester: 1,
    })
  }

  function resetScheduleForm(collegeId = selectedCollegeId || '') {
    setEditingSchedule(null)
    setScheduleForm({
      subjectId: '',
      teacherId: '',
      collegeId,
      classroomId: '',
      section: '',
      roomNumber: '',
      scheduledDay: 1,
      startTime: '09:00',
      endTime: '10:00',
    })
  }

  function resetMarksheetForm() {
    const selectedStudent = students.find((item) => item.id === selectedStudentId)
    setEditingMarksheet(null)
    setMarksheetForm({
      studentId: selectedStudentId || '',
      subjectId: '',
      semester: selectedStudent?.semester || 1,
      internalMarks: '0',
      externalMarks: '0',
      practicalMarks: '0',
      grade: '',
      remarks: '',
    })
  }

  function loadAll() {
    setLoading(true)
    Promise.all([
      institutionApi.getColleges(),
      institutionApi.getDepartments(),
      teacherApi.getAll(),
      studentApi.getAll(),
      subjectApi.getAll(),
      cameraApi.getClassrooms(),
      scheduleApi.getAll(),
      marksheetApi.getAll(),
    ])
      .then(([collegeRes, departmentRes, teacherRes, studentRes, subjectRes, classroomRes, scheduleRes, marksheetRes]) => {
        const nextColleges = collegeRes.data.data || []
        const nextStudents = studentRes.data.data || []
        setColleges(nextColleges)
        setDepartments(departmentRes.data.data || [])
        setTeachers(teacherRes.data.data || [])
        setStudents(nextStudents)
        setSubjects(subjectRes.data.data || [])
        setClassrooms(classroomRes.data.data || [])
        setSchedules(scheduleRes.data.data || [])
        setMarksheets(marksheetRes.data.data || [])

        if (!selectedCollegeId && nextColleges.length > 0) {
          setSelectedCollegeId(nextColleges[0].id)
        }
        if (!selectedStudentId && nextStudents.length > 0) {
          setSelectedStudentId(nextStudents[0].id)
        }
      })
      .catch(() => toast.error('Failed to load academic operations data'))
      .finally(() => setLoading(false))
  }

  useEffect(loadAll, [])

  const filteredDepartments = useMemo(() => (
    selectedCollegeId
      ? departments.filter((department) => department.collegeId === selectedCollegeId)
      : departments
  ), [departments, selectedCollegeId])

  const filteredTeachers = useMemo(() => (
    selectedCollegeId
      ? teachers.filter((teacher) => teacher.collegeId === selectedCollegeId)
      : teachers
  ), [teachers, selectedCollegeId])

  const filteredStudents = useMemo(() => (
    selectedCollegeId
      ? students.filter((student) => student.collegeId === selectedCollegeId)
      : students
  ), [students, selectedCollegeId])

  const filteredSubjects = useMemo(() => {
    if (!selectedCollegeId) return subjects
    const departmentIds = new Set(filteredDepartments.map((department) => department.id))
    return subjects.filter((subject) => departmentIds.has(subject.departmentId))
  }, [subjects, filteredDepartments, selectedCollegeId])

  const filteredClassrooms = useMemo(() => (
    selectedCollegeId
      ? classrooms.filter((classroom) => classroom.collegeId === selectedCollegeId)
      : classrooms
  ), [classrooms, selectedCollegeId])

  const filteredSchedules = useMemo(() => (
    selectedCollegeId
      ? schedules.filter((schedule) => schedule.collegeId === selectedCollegeId)
      : schedules
  ), [schedules, selectedCollegeId])

  const selectedStudent = useMemo(
    () => filteredStudents.find((student) => student.id === selectedStudentId) || students.find((student) => student.id === selectedStudentId),
    [filteredStudents, students, selectedStudentId],
  )

  const subjectDepartments = useMemo(() => Object.fromEntries(departments.map((department) => [department.id, department])), [departments])

  const selectedStudentSubjects = useMemo(() => (
    filteredSubjects.filter((subject) => (
      subject.semester === selectedStudent?.semester
      && subjectDepartments[subject.departmentId]?.id === selectedStudent?.departmentId
    ))
  ), [filteredSubjects, selectedStudent, subjectDepartments])

  const selectedStudentMarksheets = useMemo(() => (
    marksheets.filter((marksheet) => marksheet.studentId === selectedStudentId)
  ), [marksheets, selectedStudentId])

  const marksheetMap = useMemo(() => (
    Object.fromEntries(selectedStudentMarksheets.map((marksheet) => [marksheet.subjectId, marksheet]))
  ), [selectedStudentMarksheets])

  const collegeSubjectsCount = filteredSubjects.length
  const collegeStudentsCount = filteredStudents.length
  const collegeSchedulesCount = filteredSchedules.length

  async function handleSaveStudent() {
    const { fullName, email, password, collegeId, departmentId, rollNumber, appaarId, section } = studentForm
    if (!fullName || !email || !password || !collegeId || !departmentId || !rollNumber || !appaarId || !section) {
      return toast.error('Please fill all required student fields')
    }
    setSaving(true)
    try {
      await studentApi.create({ ...studentForm, semester: Number(studentForm.semester) })
      toast.success('Student created successfully')
      setModal(null)
      resetStudentForm()
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to create student')
    } finally {
      setSaving(false)
    }
  }

  async function handleBulkStudentUpload() {
    if (!studentBulkFile) {
      return toast.error('Please choose a student CSV file')
    }
    if (!selectedCollegeId) {
      return toast.error('Please select a working college first')
    }

    setSaving(true)
    try {
      const response = await studentApi.bulkCreate(studentBulkFile, selectedCollegeId)
      const result = response.data.data
      setStudentBulkUpload(result)
      setStudentBulkFile(null)
      toast.success('Student accounts created from CSV')
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to import student accounts')
    } finally {
      setSaving(false)
    }
  }

  async function handleSaveSubject() {
    const { departmentId, name, code } = subjectForm
    if (!departmentId || !name || !code) {
      return toast.error('Please fill all required subject fields')
    }
    setSaving(true)
    try {
      await subjectApi.create({ ...subjectForm, semester: Number(subjectForm.semester) })
      toast.success('Subject created successfully')
      setModal(null)
      resetSubjectForm()
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to create subject')
    } finally {
      setSaving(false)
    }
  }

  async function handleSaveSchedule() {
    const { subjectId, teacherId, collegeId, classroomId, section, startTime, endTime } = scheduleForm
    if (!subjectId || !teacherId || !collegeId || !classroomId || !section || !startTime || !endTime) {
      return toast.error('Please fill all required schedule fields')
    }
    setSaving(true)
    try {
      const payload = {
        ...scheduleForm,
        scheduledDay: Number(scheduleForm.scheduledDay),
      }
      if (editingSchedule) {
        await scheduleApi.update(editingSchedule.id, payload)
        toast.success('Teacher assignment updated successfully')
      } else {
        await scheduleApi.create(payload)
        toast.success('Teacher assigned to subject successfully')
      }
      setModal(null)
      resetScheduleForm()
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to save teacher assignment')
    } finally {
      setSaving(false)
    }
  }

  async function handleSaveMarksheet() {
    const { studentId, subjectId } = marksheetForm
    if (!studentId || !subjectId) {
      return toast.error('Please select both student and subject')
    }
    setSaving(true)
    try {
      await marksheetApi.save({
        ...marksheetForm,
        semester: Number(marksheetForm.semester),
        internalMarks: Number(marksheetForm.internalMarks),
        externalMarks: Number(marksheetForm.externalMarks),
        practicalMarks: Number(marksheetForm.practicalMarks),
      })
      toast.success('Marksheet updated successfully')
      setModal(null)
      resetMarksheetForm()
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to save marksheet')
    } finally {
      setSaving(false)
    }
  }

  async function handleUploadAttendance() {
    if (!attendanceFile) {
      return toast.error('Please choose an attendance CSV file')
    }
    setSaving(true)
    try {
      const response = await attendanceApi.uploadCsv(attendanceFile)
      const result = response.data.data
      setAttendanceUpload(result)
      toast.success('Attendance sheet uploaded successfully')
      setAttendanceFile(null)
      loadAll()
    } catch (error) {
      toast.error(error.response?.data?.message || 'Failed to upload attendance sheet')
    } finally {
      setSaving(false)
    }
  }

  function openScheduleEditor(schedule) {
    setEditingSchedule(schedule)
    setScheduleForm({
      subjectId: schedule.subjectId,
      teacherId: schedule.teacherId,
      collegeId: schedule.collegeId,
      classroomId: schedule.classroomId,
      section: schedule.section,
      roomNumber: schedule.roomNumber || '',
      scheduledDay: schedule.scheduledDay,
      startTime: schedule.startTime?.slice(0, 5) || '09:00',
      endTime: schedule.endTime?.slice(0, 5) || '10:00',
    })
    setModal('schedule')
  }

  function openMarksheetEditor(subject) {
    const existing = marksheetMap[subject.id]
    setEditingMarksheet(existing || null)
    setMarksheetForm({
      studentId: selectedStudentId,
      subjectId: subject.id,
      semester: selectedStudent?.semester || subject.semester,
      internalMarks: existing?.internalMarks ?? '0',
      externalMarks: existing?.externalMarks ?? '0',
      practicalMarks: existing?.practicalMarks ?? '0',
      grade: existing?.grade || '',
      remarks: existing?.remarks || '',
    })
    setModal('marksheet')
  }

  useEffect(() => {
    if (!selectedCollegeId && colleges.length > 0) {
      setSelectedCollegeId(colleges[0].id)
    }
  }, [colleges, selectedCollegeId])

  useEffect(() => {
    if (!selectedStudentId && filteredStudents.length > 0) {
      setSelectedStudentId(filteredStudents[0].id)
    } else if (selectedStudentId && filteredStudents.length > 0 && !filteredStudents.some((student) => student.id === selectedStudentId)) {
      setSelectedStudentId(filteredStudents[0].id)
    }
  }, [filteredStudents, selectedStudentId])

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  return (
    <div>
      <div className="page-header">
        <h1>College Academics</h1>
        <p>Manage verified student accounts, attendance, subject assignments, and semester operations from one college workflow.</p>
      </div>

      <div className="page-body">
        <div className="card" style={{ marginBottom: 24 }}>
          <div className="section-header" style={{ marginBottom: 16 }}>
            <h2>Working College</h2>
            <button className="btn btn-ghost btn-sm" onClick={loadAll}>
              <RefreshCcw size={14} /> Refresh
            </button>
          </div>
          <div className="grid-2" style={{ gap: 16 }}>
            <div className="form-group" style={{ marginBottom: 0 }}>
              <label className="form-label">College</label>
              <select className="form-select" value={selectedCollegeId} onChange={(event) => setSelectedCollegeId(event.target.value)}>
                <option value="">Select College</option>
                {colleges.map((college) => (
                  <option key={college.id} value={college.id}>{college.name}</option>
                ))}
              </select>
            </div>
            <div className="alert alert-info" style={{ marginBottom: 0 }}>
              <div>
                Student accounts created here get a temporary password and must change it on first login before using the portal.
              </div>
            </div>
          </div>
        </div>

        <div className="stats-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', marginBottom: 24 }}>
          <div className="stat-card">
            <div className="stat-icon blue"><GraduationCap size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{collegeStudentsCount}</div>
              <div className="stat-label">Students</div>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon purple"><BookOpenCheck size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{collegeSubjectsCount}</div>
              <div className="stat-label">Subjects</div>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon amber"><ClipboardList size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{collegeSchedulesCount}</div>
              <div className="stat-label">Teacher Assignments</div>
            </div>
          </div>
        </div>

        <div className="grid-2" style={{ gap: 24, alignItems: 'start' }}>
          <div className="card">
            <div className="section-header" style={{ marginBottom: 16 }}>
              <h2>Students and Marksheets</h2>
              <button className="btn btn-primary btn-sm" onClick={() => { resetStudentForm(); setModal('student') }}>
                <Plus size={14} /> Add Student
              </button>
            </div>

            <div className="card-sm" style={{ background: 'var(--bg-input)', border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)', marginBottom: 16 }}>
              <div className="section-header" style={{ marginBottom: 12 }}>
                <h3 style={{ margin: 0, fontSize: 18 }}>Bulk Student Account Creation</h3>
                <button className="btn btn-primary btn-sm" onClick={handleBulkStudentUpload} disabled={saving}>
                  <Upload size={14} /> {saving ? 'Importing...' : 'Import CSV'}
                </button>
              </div>
              <div className="text-xs text-muted" style={{ marginBottom: 12 }}>
                Create many student accounts in one click. Each imported student receives a temporary password and must change it at first login.
              </div>
              <input
                type="file"
                accept=".csv"
                className="form-input"
                onChange={(event) => setStudentBulkFile(event.target.files?.[0] || null)}
              />
              <div className="form-hint" style={{ marginTop: 8 }}>
                CSV header: <code>fullName,email,rollNumber,appaarId,semester,section,departmentName,password</code>
              </div>

              <div className="card-sm" style={{ background: 'rgba(255,255,255,0.6)', border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)', marginTop: 14 }}>
                <div className="text-xs text-muted" style={{ marginBottom: 8 }}>Sample CSV</div>
                <pre style={{ margin: 0, whiteSpace: 'pre-wrap', fontSize: 12, color: 'var(--text-secondary)' }}>
{`fullName,email,rollNumber,appaarId,semester,section,departmentName,password
Riya Das,riya.das@college.local,CSE-2026-001,APPAAR-CSE2026001,1,A,Computer Science,Student@123
Arjun Sen,arjun.sen@college.local,CSE-2026-002,APPAAR-CSE2026002,1,A,Computer Science,Student@123`}
                </pre>
              </div>

              {studentBulkUpload && (
                <div style={{ marginTop: 16 }}>
                  <div className="grid-3" style={{ display: 'grid', gridTemplateColumns: 'repeat(3, minmax(0, 1fr))', gap: 12, marginBottom: 14 }}>
                    <div className="card-sm" style={{ background: 'rgba(255,255,255,0.6)', border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)' }}>
                      <div className="text-xs text-muted">Total Rows</div>
                      <div style={{ fontWeight: 800, fontSize: 22 }}>{studentBulkUpload.totalRows}</div>
                    </div>
                    <div className="card-sm" style={{ background: 'rgba(255,255,255,0.6)', border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)' }}>
                      <div className="text-xs text-muted">Successful</div>
                      <div style={{ fontWeight: 800, fontSize: 22, color: 'var(--success)' }}>{studentBulkUpload.successfulRows}</div>
                    </div>
                    <div className="card-sm" style={{ background: 'rgba(255,255,255,0.6)', border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)' }}>
                      <div className="text-xs text-muted">Failed</div>
                      <div style={{ fontWeight: 800, fontSize: 22, color: 'var(--danger)' }}>{studentBulkUpload.failedRows}</div>
                    </div>
                  </div>

                  {studentBulkUpload.results?.length > 0 && (
                    <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                      {studentBulkUpload.results.slice(0, 8).map((row) => (
                        <div
                          key={row.rowNumber}
                          style={{
                            padding: 10,
                            borderRadius: 'var(--radius-sm)',
                            border: '1px solid var(--border)',
                            background: row.success ? 'rgba(47,122,77,0.06)' : 'rgba(177,74,62,0.06)',
                          }}
                        >
                          <div style={{ fontWeight: 700, fontSize: 13 }}>
                            Row {row.rowNumber} {row.success ? 'created' : 'failed'}
                          </div>
                          <div className="text-xs text-secondary" style={{ marginTop: 4 }}>{row.message}</div>
                          {row.email && (
                            <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                              {row.email}{row.rollNumber ? ` | ${row.rollNumber}` : ''}
                            </div>
                          )}
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>

            <div className="form-group">
              <label className="form-label">Student</label>
              <select className="form-select" value={selectedStudentId} onChange={(event) => setSelectedStudentId(event.target.value)}>
                <option value="">Select Student</option>
                {filteredStudents.map((student) => (
                  <option key={student.id} value={student.id}>{student.fullName} ({student.rollNumber})</option>
                ))}
              </select>
            </div>

            {selectedStudent ? (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                <div style={{ padding: 14, border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)' }}>
                  <div style={{ fontWeight: 700 }}>{selectedStudent.fullName}</div>
                  <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                    Roll No: {selectedStudent.rollNumber} | Semester {selectedStudent.semester} | Section {selectedStudent.section}
                  </div>
                  <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                    Appaar ID: {selectedStudent.appaarId || 'Not set'}
                  </div>
                  <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                    {selectedStudent.departmentName}
                  </div>
                </div>

                {selectedStudentSubjects.length === 0 ? (
                  <div className="empty-state" style={{ padding: '16px 0' }}>
                    <ClipboardList size={28} />
                    <p>No semester subjects found for this student in the current department.</p>
                  </div>
                ) : selectedStudentSubjects.map((subject) => {
                  const marksheet = marksheetMap[subject.id]
                  return (
                    <div key={subject.id} style={{ padding: 14, border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)' }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12, alignItems: 'start' }}>
                        <div>
                          <div style={{ fontWeight: 700 }}>{subject.name}</div>
                          <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                            {subject.code} | Semester {subject.semester}
                          </div>
                        </div>
                        <button className="btn btn-primary btn-sm" onClick={() => openMarksheetEditor(subject)}>
                          <Save size={13} /> {marksheet ? 'Update Marksheet' : 'Add Marksheet'}
                        </button>
                      </div>
                      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, minmax(0, 1fr))', gap: 10, marginTop: 12 }}>
                        <div className="badge badge-gray" style={{ justifyContent: 'center' }}>Internal: {marksheet?.internalMarks ?? '-'}</div>
                        <div className="badge badge-gray" style={{ justifyContent: 'center' }}>External: {marksheet?.externalMarks ?? '-'}</div>
                        <div className="badge badge-gray" style={{ justifyContent: 'center' }}>Practical: {marksheet?.practicalMarks ?? '-'}</div>
                        <div className="badge badge-blue" style={{ justifyContent: 'center' }}>Total: {marksheet?.totalMarks ?? '-'}</div>
                      </div>
                      {marksheet?.grade && (
                        <div className="text-xs text-muted" style={{ marginTop: 8 }}>
                          Grade: {marksheet.grade}{marksheet.remarks ? ` | ${marksheet.remarks}` : ''}
                        </div>
                      )}
                    </div>
                  )
                })}
              </div>
            ) : (
              <div className="empty-state" style={{ padding: '20px 0' }}>
                <GraduationCap size={28} />
                <p>Select a student to update semester marksheets.</p>
              </div>
            )}
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 24 }}>
            <div className="card">
              <div className="section-header" style={{ marginBottom: 16 }}>
                <h2>Attendance Sheet Upload</h2>
              </div>
              <div className="alert alert-info" style={{ marginBottom: 16 }}>
                <div>
                  College admins should upload attendance sheets here. Complaint eligibility is already enforced automatically:
                  only students with at least <strong>75% attendance</strong> can raise complaints.
                </div>
              </div>

              <div className="form-group">
                <label className="form-label">Upload CSV</label>
                <input
                  type="file"
                  accept=".csv"
                  className="form-input"
                  onChange={(event) => setAttendanceFile(event.target.files?.[0] || null)}
                />
                <div className="form-hint">
                  CSV header: <code>classScheduleId,studentId,classDate,status</code>
                </div>
              </div>

              <div className="card-sm" style={{ background: 'var(--bg-input)', border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)', marginBottom: 16 }}>
                <div className="text-xs text-muted" style={{ marginBottom: 8 }}>Sample CSV</div>
                <pre style={{ margin: 0, whiteSpace: 'pre-wrap', fontSize: 12, color: 'var(--text-secondary)' }}>
{`classScheduleId,studentId,classDate,status
aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1,77777777-7777-7777-7777-777777777771,2026-05-09,PRESENT
aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1,77777777-7777-7777-7777-777777777771,2026-05-10,ABSENT`}
                </pre>
              </div>

              <button className="btn btn-primary" onClick={handleUploadAttendance} disabled={saving}>
                {saving ? 'Uploading...' : 'Upload Attendance Sheet'}
              </button>

              {attendanceUpload && (
                <div style={{ marginTop: 18 }}>
                  <div className="grid-3" style={{ display: 'grid', gridTemplateColumns: 'repeat(3, minmax(0, 1fr))', gap: 12, marginBottom: 14 }}>
                    <div className="card-sm" style={{ background: 'var(--bg-input)', border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)' }}>
                      <div className="text-xs text-muted">Total Rows</div>
                      <div style={{ fontWeight: 800, fontSize: 22 }}>{attendanceUpload.totalRows}</div>
                    </div>
                    <div className="card-sm" style={{ background: 'var(--bg-input)', border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)' }}>
                      <div className="text-xs text-muted">Successful</div>
                      <div style={{ fontWeight: 800, fontSize: 22, color: 'var(--success)' }}>{attendanceUpload.successfulRows}</div>
                    </div>
                    <div className="card-sm" style={{ background: 'var(--bg-input)', border: '1px solid var(--border)', borderRadius: 'var(--radius-sm)' }}>
                      <div className="text-xs text-muted">Failed</div>
                      <div style={{ fontWeight: 800, fontSize: 22, color: 'var(--danger)' }}>{attendanceUpload.failedRows}</div>
                    </div>
                  </div>

                  {attendanceUpload.results?.length > 0 && (
                    <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
                      {attendanceUpload.results.slice(0, 8).map((row) => (
                        <div
                          key={row.rowNumber}
                          style={{
                            padding: 10,
                            borderRadius: 'var(--radius-sm)',
                            border: '1px solid var(--border)',
                            background: row.success ? 'rgba(47,122,77,0.06)' : 'rgba(177,74,62,0.06)',
                          }}
                        >
                          <div style={{ fontWeight: 700, fontSize: 13 }}>
                            Row {row.rowNumber} {row.success ? 'imported' : 'failed'}
                          </div>
                          <div className="text-xs text-secondary" style={{ marginTop: 4 }}>{row.message}</div>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>

            <div className="card">
              <div className="section-header" style={{ marginBottom: 16 }}>
                <h2>Subjects</h2>
                <button className="btn btn-primary btn-sm" onClick={() => { resetSubjectForm(); setModal('subject') }}>
                  <Plus size={14} /> Add Subject
                </button>
              </div>

              {filteredSubjects.length === 0 ? (
                <div className="empty-state" style={{ padding: '18px 0' }}>
                  <BookOpenCheck size={28} />
                  <p>No subjects found for this college.</p>
                </div>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                  {filteredSubjects.slice(0, 8).map((subject) => (
                    <div key={subject.id} style={{ padding: 12, borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)', background: 'var(--bg-input)' }}>
                      <div style={{ fontWeight: 700 }}>{subject.name}</div>
                      <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                        {subject.code} | Semester {subject.semester} | {subject.departmentName}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className="card">
              <div className="section-header" style={{ marginBottom: 16 }}>
                <h2>Teacher-Subject Assignment</h2>
                <button className="btn btn-primary btn-sm" onClick={() => { resetScheduleForm(); setModal('schedule') }}>
                  <Plus size={14} /> Assign Teacher
                </button>
              </div>

              {filteredSchedules.length === 0 ? (
                <div className="empty-state" style={{ padding: '18px 0' }}>
                  <ClipboardList size={28} />
                  <p>No teacher assignments created yet.</p>
                </div>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                  {filteredSchedules.map((schedule) => (
                    <div key={schedule.id} style={{ padding: 12, borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)', background: 'var(--bg-input)' }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12, alignItems: 'start' }}>
                        <div>
                          <div style={{ fontWeight: 700 }}>{schedule.subjectName}</div>
                          <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                            {schedule.teacherName} | Section {schedule.section}
                          </div>
                          <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                            {DAYS[schedule.scheduledDay]} | {schedule.startTime} - {schedule.endTime} | {schedule.classroomDisplayName}
                          </div>
                        </div>
                        <button className="btn btn-ghost btn-sm" onClick={() => openScheduleEditor(schedule)}>
                          <RefreshCcw size={13} /> Reassign
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      </div>

      {modal === 'student' && (
        <Modal title="Add Student" onClose={() => setModal(null)}>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Full Name *</label>
              <input className="form-input" value={studentForm.fullName} onChange={(event) => setStudentForm((current) => ({ ...current, fullName: event.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">Email *</label>
              <input type="email" className="form-input" value={studentForm.email} onChange={(event) => setStudentForm((current) => ({ ...current, email: event.target.value }))} />
            </div>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">College *</label>
              <select className="form-select" value={studentForm.collegeId} onChange={(event) => setStudentForm((current) => ({ ...current, collegeId: event.target.value, departmentId: '' }))}>
                <option value="">Select College</option>
                {colleges.map((college) => <option key={college.id} value={college.id}>{college.name}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Department *</label>
              <select className="form-select" value={studentForm.departmentId} onChange={(event) => setStudentForm((current) => ({ ...current, departmentId: event.target.value }))}>
                <option value="">Select Department</option>
                {departments.filter((department) => department.collegeId === studentForm.collegeId).map((department) => (
                  <option key={department.id} value={department.id}>{department.name}</option>
                ))}
              </select>
            </div>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Roll Number *</label>
              <input className="form-input" value={studentForm.rollNumber} onChange={(event) => setStudentForm((current) => ({ ...current, rollNumber: event.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">Appaar ID *</label>
              <input className="form-input" value={studentForm.appaarId} onChange={(event) => setStudentForm((current) => ({ ...current, appaarId: event.target.value }))} placeholder="APPAAR-2026-0001" />
            </div>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Section *</label>
              <input className="form-input" value={studentForm.section} onChange={(event) => setStudentForm((current) => ({ ...current, section: event.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">Semester *</label>
              <input type="number" min="1" max="12" className="form-input" value={studentForm.semester} onChange={(event) => setStudentForm((current) => ({ ...current, semester: event.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">Temporary Password *</label>
              <input className="form-input" value={studentForm.password} onChange={(event) => setStudentForm((current) => ({ ...current, password: event.target.value }))} />
            </div>
          </div>
          <div className="alert alert-info">
            <div>
              After first login, the student must change this temporary password before the portal or complaint flow opens.
            </div>
          </div>
          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={handleSaveStudent} disabled={saving}>{saving ? 'Saving...' : 'Create Student'}</button>
          </div>
        </Modal>
      )}

      {modal === 'subject' && (
        <Modal title="Add Subject" onClose={() => setModal(null)}>
          <div className="form-group">
            <label className="form-label">Department *</label>
            <select className="form-select" value={subjectForm.departmentId} onChange={(event) => setSubjectForm((current) => ({ ...current, departmentId: event.target.value }))}>
              <option value="">Select Department</option>
              {filteredDepartments.map((department) => <option key={department.id} value={department.id}>{department.name}</option>)}
            </select>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Subject Name *</label>
              <input className="form-input" value={subjectForm.name} onChange={(event) => setSubjectForm((current) => ({ ...current, name: event.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">Subject Code *</label>
              <input className="form-input" value={subjectForm.code} onChange={(event) => setSubjectForm((current) => ({ ...current, code: event.target.value }))} />
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Semester *</label>
            <input type="number" min="1" max="12" className="form-input" value={subjectForm.semester} onChange={(event) => setSubjectForm((current) => ({ ...current, semester: event.target.value }))} />
          </div>
          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={handleSaveSubject} disabled={saving}>{saving ? 'Saving...' : 'Create Subject'}</button>
          </div>
        </Modal>
      )}

      {modal === 'schedule' && (
        <Modal title={editingSchedule ? 'Reassign Subject Teacher' : 'Assign Teacher to Subject'} onClose={() => setModal(null)}>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">College *</label>
              <select className="form-select" value={scheduleForm.collegeId} onChange={(event) => setScheduleForm((current) => ({ ...current, collegeId: event.target.value, subjectId: '', teacherId: '', classroomId: '' }))}>
                <option value="">Select College</option>
                {colleges.map((college) => <option key={college.id} value={college.id}>{college.name}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Section *</label>
              <input className="form-input" value={scheduleForm.section} onChange={(event) => setScheduleForm((current) => ({ ...current, section: event.target.value }))} />
            </div>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Subject *</label>
              <select className="form-select" value={scheduleForm.subjectId} onChange={(event) => setScheduleForm((current) => ({ ...current, subjectId: event.target.value }))}>
                <option value="">Select Subject</option>
                {subjects.filter((subject) => {
                  const department = subjectDepartments[subject.departmentId]
                  return department?.collegeId === scheduleForm.collegeId
                }).map((subject) => (
                  <option key={subject.id} value={subject.id}>{subject.name} ({subject.code})</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Teacher *</label>
              <select className="form-select" value={scheduleForm.teacherId} onChange={(event) => setScheduleForm((current) => ({ ...current, teacherId: event.target.value }))}>
                <option value="">Select Teacher</option>
                {teachers.filter((teacher) => teacher.collegeId === scheduleForm.collegeId).map((teacher) => (
                  <option key={teacher.id} value={teacher.id}>{teacher.fullName}</option>
                ))}
              </select>
            </div>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Classroom *</label>
              <select className="form-select" value={scheduleForm.classroomId} onChange={(event) => setScheduleForm((current) => ({ ...current, classroomId: event.target.value }))}>
                <option value="">Select Classroom</option>
                {classrooms.filter((classroom) => classroom.collegeId === scheduleForm.collegeId).map((classroom) => (
                  <option key={classroom.id} value={classroom.id}>{classroom.displayName}</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Room Number</label>
              <input className="form-input" value={scheduleForm.roomNumber} onChange={(event) => setScheduleForm((current) => ({ ...current, roomNumber: event.target.value }))} />
            </div>
          </div>
          <div className="grid-3" style={{ display: 'grid', gridTemplateColumns: 'repeat(3, minmax(0, 1fr))', gap: 16 }}>
            <div className="form-group">
              <label className="form-label">Day *</label>
              <select className="form-select" value={scheduleForm.scheduledDay} onChange={(event) => setScheduleForm((current) => ({ ...current, scheduledDay: event.target.value }))}>
                {Object.entries(DAYS).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Start Time *</label>
              <input type="time" className="form-input" value={scheduleForm.startTime} onChange={(event) => setScheduleForm((current) => ({ ...current, startTime: event.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">End Time *</label>
              <input type="time" className="form-input" value={scheduleForm.endTime} onChange={(event) => setScheduleForm((current) => ({ ...current, endTime: event.target.value }))} />
            </div>
          </div>
          <div className="alert alert-info">
            <div>
              Use reassign whenever a semester changes and a subject moves to a different teacher or classroom.
            </div>
          </div>
          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={handleSaveSchedule} disabled={saving}>{saving ? 'Saving...' : editingSchedule ? 'Update Assignment' : 'Create Assignment'}</button>
          </div>
        </Modal>
      )}

      {modal === 'marksheet' && (
        <Modal title={editingMarksheet ? 'Update Student Marksheet' : 'Add Student Marksheet'} onClose={() => setModal(null)}>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Student</label>
              <input className="form-input" value={selectedStudent ? `${selectedStudent.fullName} (${selectedStudent.rollNumber})` : ''} disabled />
            </div>
            <div className="form-group">
              <label className="form-label">Subject</label>
              <input
                className="form-input"
                value={selectedStudentSubjects.find((subject) => subject.id === marksheetForm.subjectId)?.name || ''}
                disabled
              />
            </div>
          </div>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Semester</label>
              <input type="number" className="form-input" value={marksheetForm.semester} disabled />
            </div>
            <div className="form-group">
              <label className="form-label">Grade</label>
              <input className="form-input" value={marksheetForm.grade} onChange={(event) => setMarksheetForm((current) => ({ ...current, grade: event.target.value }))} placeholder="A+" />
            </div>
          </div>
          <div className="grid-3" style={{ display: 'grid', gridTemplateColumns: 'repeat(3, minmax(0, 1fr))', gap: 16 }}>
            <div className="form-group">
              <label className="form-label">Internal Marks</label>
              <input type="number" min="0" step="0.01" className="form-input" value={marksheetForm.internalMarks} onChange={(event) => setMarksheetForm((current) => ({ ...current, internalMarks: event.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">External Marks</label>
              <input type="number" min="0" step="0.01" className="form-input" value={marksheetForm.externalMarks} onChange={(event) => setMarksheetForm((current) => ({ ...current, externalMarks: event.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">Practical Marks</label>
              <input type="number" min="0" step="0.01" className="form-input" value={marksheetForm.practicalMarks} onChange={(event) => setMarksheetForm((current) => ({ ...current, practicalMarks: event.target.value }))} />
            </div>
          </div>
          <div className="form-group">
            <label className="form-label">Remarks</label>
            <textarea className="form-textarea" rows={3} value={marksheetForm.remarks} onChange={(event) => setMarksheetForm((current) => ({ ...current, remarks: event.target.value }))} placeholder="Optional remarks for this subject" />
          </div>
          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={handleSaveMarksheet} disabled={saving}>{saving ? 'Saving...' : 'Save Marksheet'}</button>
          </div>
        </Modal>
      )}
    </div>
  )
}
