import { useEffect, useMemo, useState } from 'react'
import { CalendarDays, Clock3, MapPin, Search } from 'lucide-react'
import { studentApi } from '../../api/services'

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

export default function TeacherSchedule() {
  const [schedules, setSchedules] = useState([])
  const [loading, setLoading] = useState(true)
  const [search, setSearch] = useState('')

  useEffect(() => {
    studentApi.getSchedules()
      .then((response) => setSchedules(response.data.data || []))
      .finally(() => setLoading(false))
  }, [])

  const filteredSchedules = useMemo(() => (
    schedules.filter((schedule) => {
      const value = search.trim().toLowerCase()
      if (!value) return true
      return schedule.subjectName?.toLowerCase().includes(value)
        || schedule.subjectCode?.toLowerCase().includes(value)
        || schedule.section?.toLowerCase().includes(value)
        || schedule.classroomDisplayName?.toLowerCase().includes(value)
        || schedule.departmentName?.toLowerCase().includes(value)
    })
  ), [schedules, search])

  const groupedByDay = useMemo(() => (
    Object.entries(
      filteredSchedules.reduce((accumulator, schedule) => {
        const key = schedule.scheduledDay
        if (!accumulator[key]) accumulator[key] = []
        accumulator[key].push(schedule)
        return accumulator
      }, {})
    )
      .sort((left, right) => Number(left[0]) - Number(right[0]))
      .map(([day, items]) => [day, [...items].sort((left, right) => left.startTime.localeCompare(right.startTime))])
  ), [filteredSchedules])

  if (loading) {
    return <div className="page-loader"><div className="spinner" style={{ width: 36, height: 36 }} /></div>
  }

  return (
    <div>
      <div className="page-header">
        <h1>My Teaching Schedule</h1>
        <p>See all assigned subjects, sections, timings, and classrooms for the week.</p>
      </div>

      <div className="page-body">
        <div className="card" style={{ marginBottom: 24 }}>
          <div className="search-box" style={{ maxWidth: 420 }}>
            <Search size={15} />
            <input
              className="form-input"
              placeholder="Search by subject, section, code, or classroom..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
            />
          </div>
        </div>

        {groupedByDay.length === 0 ? (
          <div className="card">
            <div className="empty-state">
              <CalendarDays size={30} />
              <p>No teaching slots match your search.</p>
            </div>
          </div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 18 }}>
            {groupedByDay.map(([day, items]) => (
              <div key={day} className="card">
                <div className="section-header" style={{ marginBottom: 14 }}>
                  <h2>{DAYS[day]}</h2>
                  <span className="badge badge-blue">{items.length} class{items.length > 1 ? 'es' : ''}</span>
                </div>
                <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                  {items.map((schedule) => (
                    <div key={schedule.id} style={{ padding: 14, borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)', background: 'var(--bg-input)' }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 14 }}>
                        <div>
                          <div style={{ fontWeight: 700 }}>{schedule.subjectName}</div>
                          <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                            {schedule.subjectCode} | {schedule.departmentName} | Section {schedule.section}
                          </div>
                        </div>
                        <div style={{ textAlign: 'right' }}>
                          <div className="text-sm" style={{ fontWeight: 700 }}>
                            <Clock3 size={13} style={{ display: 'inline', marginRight: 5 }} />
                            {formatTime(schedule.startTime)} - {formatTime(schedule.endTime)}
                          </div>
                          <div className="text-xs text-muted" style={{ marginTop: 4 }}>
                            <MapPin size={12} style={{ display: 'inline', marginRight: 4 }} />
                            {schedule.classroomDisplayName}
                          </div>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
