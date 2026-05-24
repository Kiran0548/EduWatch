import { useEffect, useMemo, useState } from 'react'
import { GraduationCap, Plus, Trash2, UserCog, Users } from 'lucide-react'
import toast from 'react-hot-toast'
import { teacherApi, institutionApi, studentApi } from '../../api/services'
import { useAuth } from '../../context/AuthContext'
import { getApiErrorMessage } from '../../api/errors'

function Modal({ title, onClose, children }) {
  return (
    <div className="modal-backdrop" onClick={(event) => event.target === event.currentTarget && onClose()}>
      <div className="modal">
        <div className="modal-header">
          <h2>{title}</h2>
          <button className="modal-close" onClick={onClose}>x</button>
        </div>
        <div>{children}</div>
      </div>
    </div>
  )
}

export default function AdminUsers() {
  const { user } = useAuth()
  const [teachers, setTeachers] = useState([])
  const [students, setStudents] = useState([])
  const [colleges, setColleges] = useState([])
  const [departments, setDepartments] = useState([])
  const [loading, setLoading] = useState(true)
  const [modal, setModal] = useState(null)
  const [saving, setSaving] = useState(false)
  const [teacherFilter, setTeacherFilter] = useState('')
  const [studentFilter, setStudentFilter] = useState('')
  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: 'Admin@123',
    employeeCode: '',
    designation: '',
    collegeId: '',
    departmentId: '',
  })
  const [studentForm, setStudentForm] = useState({
    fullName: '',
    email: '',
    password: 'Admin@123',
    collegeId: '',
    departmentId: '',
    rollNumber: '',
    appaarId: '',
    semester: 1,
    section: '',
  })

  function loadAll() {
    setLoading(true)
    Promise.all([
      teacherApi.getAll(),
      studentApi.getAll(),
      institutionApi.getColleges(),
      institutionApi.getDepartments(),
    ])
      .then(([teachersResponse, studentsResponse, collegesResponse, departmentsResponse]) => {
        setTeachers(teachersResponse.data.data || [])
        setStudents(studentsResponse.data.data || [])
        setColleges(collegesResponse.data.data || [])
        setDepartments(departmentsResponse.data.data || [])
      })
      .catch(() => toast.error('Failed to load account data'))
      .finally(() => setLoading(false))
  }

  useEffect(loadAll, [])

  const filteredDepartments = form.collegeId
    ? departments.filter((department) => department.collegeId === form.collegeId)
    : departments

  const filteredStudentDepartments = studentForm.collegeId
    ? departments.filter((department) => department.collegeId === studentForm.collegeId)
    : departments

  const visibleTeachers = useMemo(() => (
    teachers.filter((teacher) =>
      !teacherFilter ||
      teacher.fullName?.toLowerCase().includes(teacherFilter.toLowerCase()) ||
      teacher.email?.toLowerCase().includes(teacherFilter.toLowerCase()) ||
      teacher.collegeName?.toLowerCase().includes(teacherFilter.toLowerCase()) ||
      teacher.departmentName?.toLowerCase().includes(teacherFilter.toLowerCase())
    )
  ), [teachers, teacherFilter])

  const visibleStudents = useMemo(() => (
    students.filter((student) =>
      !studentFilter ||
      student.fullName?.toLowerCase().includes(studentFilter.toLowerCase()) ||
      student.email?.toLowerCase().includes(studentFilter.toLowerCase()) ||
      student.rollNumber?.toLowerCase().includes(studentFilter.toLowerCase()) ||
      student.collegeName?.toLowerCase().includes(studentFilter.toLowerCase()) ||
      student.departmentName?.toLowerCase().includes(studentFilter.toLowerCase())
    )
  ), [students, studentFilter])

  async function saveTeacher() {
    const { fullName, email, password, employeeCode, collegeId, departmentId } = form
    if (!fullName || !email || !password || !employeeCode || !collegeId || !departmentId) {
      return toast.error('Please fill all required teacher fields')
    }

    setSaving(true)
    try {
      await teacherApi.create(form)
      toast.success('Teacher created successfully')
      setModal(null)
      setForm({
        fullName: '',
        email: '',
        password: 'Admin@123',
        employeeCode: '',
        designation: '',
        collegeId: '',
        departmentId: '',
      })
      loadAll()
    } catch (error) {
      toast.error(getApiErrorMessage(error, 'Failed to create teacher'))
    } finally {
      setSaving(false)
    }
  }

  async function saveStudent() {
    const { fullName, email, password, collegeId, departmentId, rollNumber, appaarId, semester, section } = studentForm
    if (!fullName || !email || !password || !collegeId || !departmentId || !rollNumber || !appaarId || !semester || !section) {
      return toast.error('Please fill all required student fields')
    }

    setSaving(true)
    try {
      await studentApi.create({
        ...studentForm,
        semester: Number(studentForm.semester),
      })
      toast.success('Student created successfully')
      setModal(null)
      setStudentForm({
        fullName: '',
        email: '',
        password: 'Admin@123',
        collegeId: '',
        departmentId: '',
        rollNumber: '',
        appaarId: '',
        semester: 1,
        section: '',
      })
      loadAll()
    } catch (error) {
      toast.error(getApiErrorMessage(error, 'Failed to create student'))
    } finally {
      setSaving(false)
    }
  }

  async function deleteStudent(student) {
    if (user?.role !== 'SUPER_ADMIN') return

    const confirmed = window.confirm(`Delete ${student.fullName} (${student.email})? This will also remove their complaints, attendance, and marksheets.`)
    if (!confirmed) return

    setSaving(true)
    try {
      await studentApi.remove(student.id)
      toast.success('Student deleted successfully')
      loadAll()
    } catch (error) {
      toast.error(getApiErrorMessage(error, 'Failed to delete student'))
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  return (
    <div>
      <div className="page-header">
        <h1>Teachers and Accounts</h1>
        <p>Manually create teacher accounts and link each teacher to the correct college and department.</p>
      </div>

      <div className="page-body">
        <div className="stats-grid" style={{ gridTemplateColumns: 'repeat(auto-fit, minmax(240px, 1fr))' }}>
          <div className="stat-card">
            <div className="stat-icon blue"><Users size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{teachers.length}</div>
              <div className="stat-label">Teachers Added</div>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon purple"><UserCog size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{colleges.length}</div>
              <div className="stat-label">Colleges Available</div>
            </div>
          </div>
          {user?.role === 'SUPER_ADMIN' && (
            <div className="stat-card">
              <div className="stat-icon green"><GraduationCap size={20} /></div>
              <div className="stat-body">
                <div className="stat-value">{students.length}</div>
                <div className="stat-label">Students Added</div>
              </div>
            </div>
          )}
          <div className="stat-card" onClick={() => setModal('teacher')} style={{ cursor: 'pointer' }}>
            <div className="stat-icon amber"><Plus size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">New</div>
              <div className="stat-label">Create Teacher</div>
            </div>
          </div>
          {user?.role === 'SUPER_ADMIN' && (
            <div className="stat-card" onClick={() => setModal('student')} style={{ cursor: 'pointer' }}>
              <div className="stat-icon blue"><GraduationCap size={20} /></div>
              <div className="stat-body">
                <div className="stat-value">New</div>
                <div className="stat-label">Create Student</div>
              </div>
            </div>
          )}
        </div>

        <div className="card">
          <div className="section-header">
            <h2>Teacher Directory</h2>
            <button className="btn btn-primary" onClick={() => setModal('teacher')}>
              <Plus size={14} /> Add Teacher
            </button>
          </div>

          <div className="search-box" style={{ marginBottom: 16, maxWidth: 420 }}>
            <input
              className="form-input"
              placeholder="Search by teacher, email, college, or department..."
              value={teacherFilter}
              onChange={(event) => setTeacherFilter(event.target.value)}
            />
          </div>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Email</th>
                  <th>Employee Code</th>
                  <th>Designation</th>
                  <th>College</th>
                  <th>Department</th>
                </tr>
              </thead>
              <tbody>
                {visibleTeachers.length === 0 ? (
                  <tr>
                    <td colSpan={6} style={{ textAlign: 'center', padding: 40, color: 'var(--text-muted)' }}>
                      No teachers found
                    </td>
                  </tr>
                ) : visibleTeachers.map((teacher) => (
                  <tr key={teacher.id}>
                    <td style={{ fontWeight: 600 }}>{teacher.fullName}</td>
                    <td className="text-secondary">{teacher.email}</td>
                    <td><span className="badge badge-gray">{teacher.employeeCode}</span></td>
                    <td className="text-secondary">{teacher.designation || '-'}</td>
                    <td>{teacher.collegeName}</td>
                    <td className="text-secondary">{teacher.departmentName}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        {user?.role === 'SUPER_ADMIN' && (
          <div className="card">
            <div className="section-header">
              <h2>Student Directory</h2>
              <button className="btn btn-primary" onClick={() => setModal('student')}>
                <Plus size={14} /> Add Student
              </button>
            </div>

            <div className="search-box" style={{ marginBottom: 16, maxWidth: 420 }}>
              <input
                className="form-input"
                placeholder="Search by student, email, roll number, college, or department..."
                value={studentFilter}
                onChange={(event) => setStudentFilter(event.target.value)}
              />
            </div>

            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Roll Number</th>
                    <th>Semester</th>
                    <th>Section</th>
                    <th>College</th>
                    <th>Department</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {visibleStudents.length === 0 ? (
                    <tr>
                      <td colSpan={8} style={{ textAlign: 'center', padding: 40, color: 'var(--text-muted)' }}>
                        No students found
                      </td>
                    </tr>
                  ) : visibleStudents.map((student) => (
                    <tr key={student.id}>
                      <td style={{ fontWeight: 600 }}>{student.fullName}</td>
                      <td className="text-secondary">{student.email}</td>
                      <td><span className="badge badge-gray">{student.rollNumber}</span></td>
                      <td className="text-secondary">{student.semester}</td>
                      <td className="text-secondary">{student.section}</td>
                      <td>{student.collegeName}</td>
                      <td className="text-secondary">{student.departmentName}</td>
                      <td>
                        <button className="btn btn-ghost btn-sm" onClick={() => deleteStudent(student)} disabled={saving}>
                          <Trash2 size={14} /> Delete
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>

      {modal === 'teacher' && (
        <Modal title="Add Teacher" onClose={() => setModal(null)}>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Full Name *</label>
              <input className="form-input" value={form.fullName} onChange={(event) => setForm((current) => ({ ...current, fullName: event.target.value }))} placeholder="Dr. Ramesh Kumar" />
            </div>
            <div className="form-group">
              <label className="form-label">Email *</label>
              <input type="email" className="form-input" value={form.email} onChange={(event) => setForm((current) => ({ ...current, email: event.target.value }))} placeholder="teacher@college.edu" />
            </div>
          </div>

          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Employee Code *</label>
              <input className="form-input" value={form.employeeCode} onChange={(event) => setForm((current) => ({ ...current, employeeCode: event.target.value }))} placeholder="EMP-001" />
            </div>
            <div className="form-group">
              <label className="form-label">Designation</label>
              <input className="form-input" value={form.designation} onChange={(event) => setForm((current) => ({ ...current, designation: event.target.value }))} placeholder="Associate Professor" />
            </div>
          </div>

          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">College *</label>
              <select className="form-select" value={form.collegeId} onChange={(event) => setForm((current) => ({ ...current, collegeId: event.target.value, departmentId: '' }))}>
                <option value="">Select College</option>
                {colleges.map((college) => <option key={college.id} value={college.id}>{college.name}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Department *</label>
              <select className="form-select" value={form.departmentId} onChange={(event) => setForm((current) => ({ ...current, departmentId: event.target.value }))}>
                <option value="">Select Department</option>
                {filteredDepartments.map((department) => <option key={department.id} value={department.id}>{department.name}</option>)}
              </select>
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Temporary Password *</label>
            <input className="form-input" value={form.password} onChange={(event) => setForm((current) => ({ ...current, password: event.target.value }))} />
          </div>

          <div className="alert alert-info">
            <div>
              Teachers are created manually here and can later be assigned schedules, classes, and complaints.
            </div>
          </div>

          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={saveTeacher} disabled={saving}>{saving ? 'Saving...' : 'Create Teacher'}</button>
          </div>
        </Modal>
      )}

      {modal === 'student' && (
        <Modal title="Add Student" onClose={() => setModal(null)}>
          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Full Name *</label>
              <input className="form-input" value={studentForm.fullName} onChange={(event) => setStudentForm((current) => ({ ...current, fullName: event.target.value }))} placeholder="Riya Sharma" />
            </div>
            <div className="form-group">
              <label className="form-label">Email *</label>
              <input type="email" className="form-input" value={studentForm.email} onChange={(event) => setStudentForm((current) => ({ ...current, email: event.target.value }))} placeholder="student@college.edu" />
            </div>
          </div>

          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Roll Number *</label>
              <input className="form-input" value={studentForm.rollNumber} onChange={(event) => setStudentForm((current) => ({ ...current, rollNumber: event.target.value }))} placeholder="CSE2026001" />
            </div>
            <div className="form-group">
              <label className="form-label">Appaar ID *</label>
              <input className="form-input" value={studentForm.appaarId} onChange={(event) => setStudentForm((current) => ({ ...current, appaarId: event.target.value }))} placeholder="APPAAR-12345" />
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
                {filteredStudentDepartments.map((department) => <option key={department.id} value={department.id}>{department.name}</option>)}
              </select>
            </div>
          </div>

          <div className="grid-2">
            <div className="form-group">
              <label className="form-label">Semester *</label>
              <input type="number" min="1" max="12" className="form-input" value={studentForm.semester} onChange={(event) => setStudentForm((current) => ({ ...current, semester: event.target.value }))} />
            </div>
            <div className="form-group">
              <label className="form-label">Section *</label>
              <input className="form-input" value={studentForm.section} onChange={(event) => setStudentForm((current) => ({ ...current, section: event.target.value }))} placeholder="A" />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Temporary Password *</label>
            <input className="form-input" value={studentForm.password} onChange={(event) => setStudentForm((current) => ({ ...current, password: event.target.value }))} />
          </div>

          <div className="alert alert-info">
            <div>
              Students created here will be forced to change their password on first login.
            </div>
          </div>

          <div className="modal-footer">
            <button className="btn btn-ghost" onClick={() => setModal(null)}>Cancel</button>
            <button className="btn btn-primary" onClick={saveStudent} disabled={saving}>{saving ? 'Saving...' : 'Create Student'}</button>
          </div>
        </Modal>
      )}
    </div>
  )
}
