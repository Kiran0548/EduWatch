import { useEffect, useMemo, useState } from 'react'
import { CalendarDays, BookOpen, Users, Building2, Clock3 } from 'lucide-react'
import { teacherApi, studentApi } from '../../api/services'
import { useAuth } from '../../context/AuthContext'

const DAYS = {
  1: 'Monday',
  2: 'Tuesday',
  3: 'Wednesday',
  4: 'Thursday',
  5: 'Friday',
  6: 'Saturday',
  7: 'Sunday',
}

function formatTime(value) {
  return value?.slice(0, 5) || '--:--'
}

export default function TeacherDashboard() {
  const { user } = useAuth()
  const [teacher, setTeacher] = useState(null)
  const [schedules, setSchedules] = useState([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    Promise.all([
      teacherApi.getMe(),
      studentApi.getSchedules(),
    ])
      .then(([teacherRes, schedulesRes]) => {
        setTeacher(teacherRes.data.data)
        setSchedules(schedulesRes.data.data || [])
      })
      .finally(() => setLoading(false))
  }, [])

  const sections = useMemo(() => [...new Set(schedules.map((schedule) => schedule.section))], [schedules])
  const subjects = useMemo(() => [...new Set(schedules.map((schedule) => schedule.subjectId))], [schedules])
  const classrooms = useMemo(() => [...new Set(schedules.map((schedule) => schedule.classroomId))], [schedules])

  const profile = {
    fullName: teacher?.fullName || user?.fullName || '-',
    email: teacher?.email || user?.email || '-',
    employeeCode: teacher?.employeeCode || '-',
    designation: teacher?.designation || 'Faculty',
    collegeName: teacher?.collegeName || user?.collegeName || '-',
    departmentName: teacher?.departmentName || '-',
  }

  const nextClasses = useMemo(() => (
    [...schedules]
      .sort((left, right) => (left.scheduledDay - right.scheduledDay) || left.startTime.localeCompare(right.startTime))
      .slice(0, 5)
  ), [schedules])

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  return (
    <div>
      <div className="page-header">
        <h1>Welcome, {user?.fullName?.split(' ')[0]}</h1>
        <p>{teacher?.collegeName} | {teacher?.departmentName} | {teacher?.designation || 'Faculty Member'}</p>
      </div>

      <div className="page-body">
        <div className="stats-grid">
          <div className="stat-card">
            <div className="stat-icon blue"><CalendarDays size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{schedules.length}</div>
              <div className="stat-label">Weekly Class Slots</div>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon purple"><BookOpen size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{subjects.length}</div>
              <div className="stat-label">Subjects Assigned</div>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon amber"><Users size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{sections.length}</div>
              <div className="stat-label">Sections Assigned</div>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon cyan"><Building2 size={20} /></div>
            <div className="stat-body">
              <div className="stat-value">{classrooms.length}</div>
              <div className="stat-label">Classrooms Used</div>
            </div>
          </div>
        </div>

        <div className="grid-2" style={{ gap: 24, alignItems: 'start' }}>
          <div className="card">
            <div className="section-header">
              <h2>Teacher Profile</h2>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, minmax(0, 1fr))', gap: 14 }}>
              {[
                ['Name', profile.fullName],
                ['Email', profile.email],
                ['Employee Code', profile.employeeCode],
                ['Designation', profile.designation],
                ['College', profile.collegeName],
                ['Department', profile.departmentName],
              ].map(([label, value]) => (
                <div key={label} style={{ padding: 14, borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)', background: 'var(--bg-input)' }}>
                  <div className="text-xs text-muted" style={{ marginBottom: 4 }}>{label}</div>
                  <div style={{ fontWeight: 700 }}>{value}</div>
                </div>
              ))}
            </div>
          </div>

          <div className="card">
            <div className="section-header">
              <h2>Upcoming Teaching Slots</h2>
            </div>
            {nextClasses.length === 0 ? (
              <div className="empty-state" style={{ padding: '30px 0' }}>
                <CalendarDays size={28} />
                <p>No class schedules assigned yet.</p>
              </div>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                {nextClasses.map((schedule) => (
                  <div key={schedule.id} style={{ padding: 14, borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)', background: 'var(--bg-input)' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12 }}>
                      <div>
                        <div style={{ fontWeight: 700 }}>{schedule.subjectName}</div>
                        <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                          {schedule.departmentName} | Section {schedule.section}
                        </div>
                        <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                          {schedule.classroomDisplayName}
                        </div>
                      </div>
                      <div style={{ textAlign: 'right' }}>
                        <div className="badge badge-blue">{DAYS[schedule.scheduledDay]}</div>
                        <div className="text-xs text-secondary" style={{ marginTop: 6 }}>
                          <Clock3 size={12} style={{ display: 'inline', marginRight: 4 }} />
                          {formatTime(schedule.startTime)} - {formatTime(schedule.endTime)}
                        </div>
                      </div>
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
