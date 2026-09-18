import { Navigate, Route, Routes } from 'react-router-dom'
import type { ReactNode } from 'react'
import { AuthProvider, useAuth } from './auth/AuthContext'
import { BranchProvider } from './auth/BranchContext'
import Layout from './components/Layout'
import BookingPage from './pages/BookingPage'
import DashboardPage from './pages/DashboardPage'
import FloorPage from './pages/FloorPage'
import InventoryPage from './pages/InventoryPage'
import LandingPage from './pages/LandingPage'
import LoginPage from './pages/LoginPage'
import MenuPage from './pages/MenuPage'
import PosPage from './pages/PosPage'
import RegisterPage from './pages/RegisterPage'
import UsersPage from './pages/UsersPage'
import type { RoleCode } from './types'

function ProtectedRoute({ children }: { children: ReactNode }) {
  const { isAuthenticated } = useAuth()
  if (!isAuthenticated) {
    return <Navigate to="/login" replace />
  }
  return <>{children}</>
}

function RoleRoute({
  roles,
  children,
}: {
  roles: RoleCode[]
  children: ReactNode
}) {
  const { hasRole } = useAuth()
  if (!hasRole(...roles)) {
    return <Navigate to="/floor" replace />
  }
  return <>{children}</>
}

function AppRoutes() {
  return (
    <Routes>
      {/* Public routes */}
      <Route path="/" element={<LandingPage />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      {/* Protected routes */}
      <Route
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route path="/app" element={<Navigate to="/floor" replace />} />
        <Route path="floor" element={<FloorPage />} />
        <Route
          path="booking"
          element={
            <RoleRoute roles={['CUSTOMER', 'STAFF', 'MANAGER', 'ADMIN']}>
              <BookingPage />
            </RoleRoute>
          }
        />
        <Route
          path="pos"
          element={
            <RoleRoute roles={['STAFF', 'MANAGER', 'ADMIN']}>
              <PosPage />
            </RoleRoute>
          }
        />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route
          path="menu"
          element={
            <RoleRoute roles={['MANAGER', 'ADMIN']}>
              <MenuPage />
            </RoleRoute>
          }
        />
        <Route
          path="inventory"
          element={
            <RoleRoute roles={['MANAGER', 'ADMIN']}>
              <InventoryPage />
            </RoleRoute>
          }
        />
        <Route
          path="users"
          element={
            <RoleRoute roles={['ADMIN']}>
              <UsersPage />
            </RoleRoute>
          }
        />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <BranchProvider>
        <AppRoutes />
      </BranchProvider>
    </AuthProvider>
  )
}
