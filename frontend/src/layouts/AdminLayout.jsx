import { LayoutDashboard, Building2, Users, Camera, ShieldCheck, BookOpenCheck } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import PortalShell from '../components/PortalShell'

export default function AdminLayout() {
  const { user } = useAuth()
  const isCollegeAdmin = user?.role === 'COLLEGE_ADMIN'

  return (
    <PortalShell
      brandIcon={ShieldCheck}
      portalTitle={isCollegeAdmin ? 'College Portal' : 'Administration'}
      portalDescription={isCollegeAdmin
        ? 'Run academic operations, staff management, and camera oversight for one college.'
        : 'Control institutions, users, and statewide accountability operations from one desk.'}
      sectionLabel={isCollegeAdmin ? 'College Operations' : 'Administrative System'}
      roleLabel={isCollegeAdmin ? 'College Administrator' : 'Administrator'}
      navItems={[
        { to: '/admin/dashboard', label: 'Dashboard', icon: LayoutDashboard },
        ...(!isCollegeAdmin ? [{ to: '/admin/institutions', label: 'Institutions', icon: Building2 }] : []),
        { to: '/admin/users', label: isCollegeAdmin ? 'Teachers' : 'Users and Teachers', icon: Users },
        { to: '/admin/academics', label: 'Academics', icon: BookOpenCheck },
        { to: '/admin/cameras', label: 'Cameras', icon: Camera },
      ]}
    />
  )
}
