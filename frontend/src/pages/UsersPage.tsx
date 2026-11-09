import { useEffect, useState } from 'react'
import { apiFetch } from '../api/client'
import ErrorBanner from '../components/ErrorBanner'

interface User {
  id: number
  email: string
  phone: string
  status: string
  createdAt: string
}

/** Quản lý người dùng — khóa/mở khóa, phân quyền */
export default function UsersPage() {
  const [users, setUsers] = useState<User[]>([])
  const [allRoles, setAllRoles] = useState<string[]>([])
  const [userRoles, setUserRoles] = useState<Record<number, string[]>>({})
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [actionLoading, setActionLoading] = useState<number | null>(null)
  const [editingRoles, setEditingRoles] = useState<number | null>(null)
  const [selectedRoles, setSelectedRoles] = useState<string[]>([])

  // Load users and roles
  useEffect(() => {
    Promise.all([
      apiFetch<User[]>('/api/v1/users'),
      // Get roles from auth controller or just use known roles
      Promise.resolve(['ADMIN', 'MANAGER', 'STAFF', 'CUSTOMER']),
    ])
      .then(([usersData, roles]) => {
        setUsers(usersData)
        setAllRoles(roles as string[])
        // Load roles for each user
        return Promise.all(
          usersData.map((u) =>
            apiFetch<string[]>(`/api/v1/users/${u.id}/roles`).catch(() => [])
          )
        )
      })
      .then((rolesArrays) => {
        const rolesMap: Record<number, string[]> = {}
        users.forEach((u, i) => {
          rolesMap[u.id] = rolesArrays[i] || []
        })
        setUserRoles(rolesMap)
      })
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được danh sách người dùng')
      })
      .finally(() => setLoading(false))
  }, [])

  // Lock user
  const handleLock = async (id: number) => {
    setActionLoading(id)
    setError(null)
    try {
      await apiFetch(`/api/v1/users/${id}/lock`, { method: 'POST' })
      setUsers((prev) =>
        prev.map((u) => (u.id === id ? { ...u, status: 'LOCKED' } : u))
      )
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Khóa thất bại')
    } finally {
      setActionLoading(null)
    }
  }

  // Unlock user
  const handleUnlock = async (id: number) => {
    setActionLoading(id)
    setError(null)
    try {
      await apiFetch(`/api/v1/users/${id}/unlock`, { method: 'POST' })
      setUsers((prev) =>
        prev.map((u) => (u.id === id ? { ...u, status: 'ACTIVE' } : u))
      )
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Mở khóa thất bại')
    } finally {
      setActionLoading(null)
    }
  }

  // Start editing roles
  const startEditRoles = (id: number) => {
    setEditingRoles(id)
    setSelectedRoles(userRoles[id] || [])
  }

  // Save roles
  const handleSaveRoles = async (id: number) => {
    setActionLoading(id)
    setError(null)
    try {
      const roles = await apiFetch<string[]>(`/api/v1/users/${id}/roles`, {
        method: 'PUT',
        body: selectedRoles,
      })
      setUserRoles((prev) => ({ ...prev, [id]: roles }))
      setEditingRoles(null)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Cập nhật quyền thất bại')
    } finally {
      setActionLoading(null)
    }
  }

  const toggleRole = (role: string) => {
    setSelectedRoles((prev) =>
      prev.includes(role) ? prev.filter((r) => r !== role) : [...prev, role]
    )
  }

  const formatDate = (dateStr: string) => {
    return new Date(dateStr).toLocaleDateString('vi-VN')
  }

  return (
    <div className="page">
      <header className="page-header">
        <h1>Người dùng</h1>
        <p>Quản lý tài khoản và phân quyền</p>
      </header>

      <ErrorBanner message={error} onDismiss={() => setError(null)} />

      {loading ? (
        <p className="muted">Đang tải…</p>
      ) : (
        <table className="data-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Email</th>
              <th>Điện thoại</th>
              <th>Trạng thái</th>
              <th>Vai trò</th>
              <th>Ngày tạo</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {users.map((user) => (
              <tr key={user.id}>
                <td>{user.id}</td>
                <td>{user.email}</td>
                <td>{user.phone}</td>
                <td>
                  <span
                    className={`badge ${user.status === 'ACTIVE' ? 'badge--ok' : 'badge--warn'}`}
                  >
                    {user.status === 'ACTIVE' ? 'Hoạt động' : 'Bị khóa'}
                  </span>
                </td>
                <td>
                  {editingRoles === user.id ? (
                    <div className="role-editor">
                      <div className="role-checkboxes">
                        {allRoles.map((role) => (
                          <label key={role} className="role-checkbox">
                            <input
                              type="checkbox"
                              checked={selectedRoles.includes(role)}
                              onChange={() => toggleRole(role)}
                            />
                            {role}
                          </label>
                        ))}
                      </div>
                      <div className="role-actions">
                        <button
                          type="button"
                          className="btn btn--small btn--primary"
                          onClick={() => handleSaveRoles(user.id)}
                          disabled={actionLoading === user.id}
                        >
                          Lưu
                        </button>
                        <button
                          type="button"
                          className="btn btn--small"
                          onClick={() => setEditingRoles(null)}
                        >
                          Hủy
                        </button>
                      </div>
                    </div>
                  ) : (
                    <span className="roles-list">
                      {(userRoles[user.id] || []).map((role) => (
                        <span key={role} className="badge badge--muted">
                          {role}
                        </span>
                      ))}
                    </span>
                  )}
                </td>
                <td>{formatDate(user.createdAt)}</td>
                <td>
                  {editingRoles !== user.id && (
                    <>
                      {user.status === 'ACTIVE' ? (
                        <button
                          type="button"
                          className="btn btn--small btn--danger"
                          onClick={() => handleLock(user.id)}
                          disabled={actionLoading === user.id}
                        >
                          Khóa
                        </button>
                      ) : (
                        <button
                          type="button"
                          className="btn btn--small btn--secondary"
                          onClick={() => handleUnlock(user.id)}
                          disabled={actionLoading === user.id}
                        >
                          Mở khóa
                        </button>
                      )}
                      <button
                        type="button"
                        className="btn btn--small"
                        onClick={() => startEditRoles(user.id)}
                      >
                        Phân quyền
                      </button>
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}
