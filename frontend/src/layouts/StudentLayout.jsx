import { LayoutDashboard, MessageSquare, Globe2, PlusCircle, GraduationCap } from 'lucide-react'
import PortalShell from '../components/PortalShell'

export default function StudentLayout() {
  return (
    <PortalShell
      brandIcon={GraduationCap}
      portalTitle="Student Portal"
      portalDescription="Use a verified student account to review eligibility, file complaints, and track your cases."
      sectionLabel="Student Workspace"
      roleLabel="Student"
      navItems={[
        { to: '/student/dashboard', label: 'Dashboard', icon: LayoutDashboard },
        { to: '/student/explore', label: 'Explore Colleges', icon: Globe2 },
        { to: '/student/complaints/new', label: 'File Complaint', icon: PlusCircle },
        { to: '/student/complaints', label: 'My Complaints', icon: MessageSquare, end: true },
      ]}
    />
  )
}
