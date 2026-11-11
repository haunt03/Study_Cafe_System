import { NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { BranchSelector } from './BranchSelector'
import type { RoleCode } from '../types'

interface NavItem {
  to: string
  label: string
  roles?: RoleCode[]
}

const NAV_ITEMS: NavItem[] = [
  { to: '/floor', label: 'Sơ đồ bàn' },
  { to: '/booking', label: 'Đặt bàn', roles: ['CUSTOMER', 'STAFF', 'MANAGER', 'ADMIN'] },
  { to: '/pos', label: 'POS', roles: ['STAFF', 'MANAGER', 'ADMIN'] },
  { to: '/orders', label: 'Danh sách đơn', roles: ['STAFF', 'MANAGER', 'ADMIN'] },
  { to: '/dashboard', label: 'Doanh thu', roles: ['MANAGER', 'ADMIN'] },
  { to: '/menu', label: 'Thực đơn', roles: ['MANAGER', 'ADMIN'] },
  { to: '/areas', label: 'Khu vực & giá', roles: ['ADMIN'] },
  { to: '/inventory', label: 'Kho', roles: ['MANAGER', 'ADMIN'] },
  { to: '/users', label: 'Người dùng', roles: ['ADMIN'] },
]

/** Layout chính — điều hướng theo vai trò người dùng */
export default function Layout() {
  const { email, roles, logout, hasRole } = useAuth()
  const navigate = useNavigate()

  const visibleNav = NAV_ITEMS.filter(
    (item) => !item.roles || item.roles.some((r) => hasRole(r)),
  )

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand__mark" aria-hidden="true">S</span>
          <span>
            <span className="brand__title">Study Cafe</span>
            <span className="brand__tagline">Vận hành quán</span>
          </span>
        </div>

        <div className="sidebar__branch">
          <BranchSelector />
        </div>

        <nav className="sidebar__nav">
          {visibleNav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) =>
                `nav-link${isActive ? ' nav-link--active' : ''}`
              }
            >
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar__footer">
          <p className="user-info">{email}</p>
          <p className="user-roles">{roles.join(', ')}</p>
          <button type="button" className="btn btn--ghost" onClick={handleLogout}>
            Đăng xuất
          </button>
        </div>
      </aside>

      <main className="main-content">
        <Outlet />
      </main>
    </div>
  )
}
