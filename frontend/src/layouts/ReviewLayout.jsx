import { LayoutDashboard, ClipboardList, BarChart2, SearchCheck } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import PortalShell from '../components/PortalShell'

export default function ReviewLayout() {
  const { user } = useAuth()

  return (
    <PortalShell
      brandIcon={SearchCheck}
      portalTitle="Review Desk"
      portalDescription="Triage complaints, track evidence, and produce formal findings with a calmer review workflow."
      sectionLabel="Review Operations"
      roleLabel={user?.role === 'REVIEW_SUPERVISOR' ? 'Review Supervisor' : 'Review Officer'}
      navItems={[
        { to: '/review/dashboard', label: 'Dashboard', icon: LayoutDashboard },
        { to: '/review/complaints', label: 'Complaint Queue', icon: ClipboardList },
        { to: '/review/reports', label: 'Reports', icon: BarChart2 },
      ]}
    />
  )
}
