import { LayoutDashboard, CalendarDays, GraduationCap } from 'lucide-react'
import PortalShell from '../components/PortalShell'

export default function TeacherLayout() {
  return (
    <PortalShell
      brandIcon={GraduationCap}
      portalTitle="Teacher Portal"
      portalDescription="View assigned schedules, sections, and teaching responsibilities without extra admin clutter."
      sectionLabel="Faculty Workspace"
      roleLabel="Faculty Member"
      navItems={[
        { to: '/teacher/dashboard', label: 'Dashboard', icon: LayoutDashboard },
        { to: '/teacher/schedule', label: 'My Schedule', icon: CalendarDays },
      ]}
    />
  )
}
