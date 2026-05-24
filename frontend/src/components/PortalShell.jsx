import { NavLink, Outlet } from 'react-router-dom'
import { LogOut } from 'lucide-react'
import { useAuth } from '../context/AuthContext'

export default function PortalShell({
  brandIcon: BrandIcon,
  portalTitle,
  portalDescription,
  sectionLabel,
  navItems,
  roleLabel,
}) {
  const { user, logout } = useAuth()
  const initials = user?.fullName?.split(' ').map((word) => word[0]).join('').slice(0, 2).toUpperCase() || 'U'
  const themeClass = ['SUPER_ADMIN', 'STATE_ADMIN', 'UNIVERSITY_ADMIN', 'COLLEGE_ADMIN'].includes(user?.role)
    ? 'theme-admin'
    : user?.role === 'STUDENT'
      ? 'theme-student'
      : user?.role === 'TEACHER'
        ? 'theme-teacher'
        : 'theme-review'

  return (
    <div className={`workspace-shell ${themeClass}`}>
      <header className="workspace-header">
        <div className="workspace-header-row">
          <div className="workspace-brand">
            <div className="brand-mark workspace-brand-mark">
              <BrandIcon size={20} />
            </div>
            <div>
              <div className="sidebar-kicker">{sectionLabel}</div>
              <h1 className="workspace-title">{portalTitle}</h1>
            </div>
          </div>

          <div className="workspace-meta">
            <div className="workspace-meta-copy">
              <div className="shell-status">{roleLabel}</div>
              <div className="shell-meta">{user?.collegeName || user?.stateName || 'Education Feedback System'}</div>
            </div>
            <div className="user-card workspace-user-card">
              <div className="user-avatar">{initials}</div>
              <div className="user-info">
                <div className="name">{user?.fullName}</div>
                <div className="role">{user?.email}</div>
              </div>
              <button className="workspace-logout-btn" onClick={logout} title="Logout">
                <LogOut size={15} />
                <span>Logout</span>
              </button>
            </div>
          </div>
        </div>

        <p className="workspace-description">{portalDescription}</p>

        <nav className="workspace-nav">
          {navItems.map((item) => {
            const ItemIcon = item.icon
            return (
              <NavLink key={item.to} to={item.to} end={item.end} className={({ isActive }) => `workspace-nav-item ${isActive ? 'active' : ''}`}>
                <ItemIcon size={17} /> {item.label}
              </NavLink>
            )
          })}
        </nav>
      </header>

      <main className="workspace-main">
        <Outlet />
      </main>
    </div>
  )
}
