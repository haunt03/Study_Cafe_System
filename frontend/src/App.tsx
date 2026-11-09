import { Navigate, Route, Routes } from 'react-router-dom'
import type { ReactNode } from 'react'
import { AuthProvider, useAuth } from './auth/AuthContext'
import Layout from './components/Layout'
import AreasAdminPage from './pages/AreasAdminPage'
import BookingPage from './pages/BookingPage'
import DashboardPage from './pages/DashboardPage'
import FloorPage from './pages/FloorPage'
import LoginPage from './pages/LoginPage'
import MenuPage from './pages/MenuPage'
import OrdersPage from './pages/OrdersPage'
import OrderDetailPage from './pages/OrderDetailPage'
import BookingDetailPage from './pages/BookingDetailPage'
import PosPage from './pages/PosPage'
import RegisterPage from './pages/RegisterPage'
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
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      <Route
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Navigate to="/floor" replace />} />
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
        <Route
          path="orders"
          element={
            <RoleRoute roles={['STAFF', 'MANAGER', 'ADMIN']}>
              <OrdersPage />
            </RoleRoute>
          }
        />
        <Route
          path="orders/visits/:visitId"
          element={
            <RoleRoute roles={['STAFF', 'MANAGER', 'ADMIN']}>
              <OrderDetailPage />
            </RoleRoute>
          }
        />
        <Route
          path="orders/bookings/:bookingId"
          element={
            <RoleRoute roles={['CUSTOMER', 'STAFF', 'MANAGER', 'ADMIN']}>
              <BookingDetailPage />
            </RoleRoute>
          }
        />
        <Route
          path="dashboard"
          element={
            <RoleRoute roles={['MANAGER', 'ADMIN']}>
              <DashboardPage />
            </RoleRoute>
          }
        />
        <Route
          path="menu"
          element={
            <RoleRoute roles={['MANAGER', 'ADMIN']}>
              <MenuPage />
            </RoleRoute>
          }
        />
        <Route
          path="areas"
          element={
            <RoleRoute roles={['ADMIN']}>
              <AreasAdminPage />
            </RoleRoute>
          }
        />
      </Route>

      <Route path="*" element={<Navigate to="/floor" replace />} />
    </Routes>
  )
}

export default function App() {
  return (
    <AuthProvider>
      <AppRoutes />
    </AuthProvider>
  )
}
