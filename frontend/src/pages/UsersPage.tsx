import { useEffect, useState } from 'react'
import { apiFetch } from '../api/client'
import Dialog from '../components/Dialog'
import ErrorBanner from '../components/ErrorBanner'

interface User {
  id: number
  email: string
  phone: string
  status: string
  createdAt?: string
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
        return Promise.all(
          usersData.map((u) =>
            apiFetch<string[]>(`/api/v1/users/${u.id}/roles`).catch(() => [])
          )
        ).then((rolesArrays) => ({ usersData, rolesArrays }))
      })
      .then(({ usersData, rolesArrays }) => {
        const rolesMap: Record<number, string[]> = {}
        usersData.forEach((user, index) => {
          rolesMap[user.id] = rolesArrays[index] || []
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

  const formatDate = (dateStr?: string) => {
    if (!dateStr) return '—'
    const date = new Date(dateStr)
    return Number.isNaN(date.getTime()) ? '—' : date.toLocaleDateString('vi-VN')
  }

  const editingUser = users.find((user) => user.id === editingRoles) ?? null

  return (
    <div className="page page--fill">
      <header className="page-header">
        <h1>Người dùng</h1>
        <p>Quản lý tài khoản và phân quyền</p>
      </header>

      {editingRoles == null && <ErrorBanner message={error} onDismiss={() => setError(null)} />}

      <Dialog
        open={editingUser != null}
        title={editingUser ? `Phân quyền · ${editingUser.email}` : 'Phân quyền'}
        onClose={() => setEditingRoles(null)}
        footer={
          <>
            <button type="button" className="btn btn--secondary" onClick={() => setEditingRoles(null)}>
              Hủy
            </button>
            <button
              type="button"
              className="btn btn--primary"
              onClick={() => editingUser && void handleSaveRoles(editingUser.id)}
              disabled={!editingUser || actionLoading === editingUser.id}
            >
              {editingUser && actionLoading === editingUser.id ? 'Đang lưu…' : 'Lưu quyền'}
            </button>
          </>
        }
      >
        <ErrorBanner message={error} onDismiss={() => setError(null)} />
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
      </Dialog>

      {loading ? (
        <p className="muted">Đang tải…</p>
      ) : (
        <div className="scroll-region scroll-region--table">
        <table className="data-table data-table--wide">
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
                  <span className="roles-list">
                    {(userRoles[user.id] || []).length === 0 && <span className="muted">Chưa gán</span>}
                    {(userRoles[user.id] || []).map((role) => (
                      <span key={role} className="badge badge--muted">
                        {role}
                      </span>
                    ))}
                  </span>
                </td>
                <td>{formatDate(user.createdAt)}</td>
                <td>
                  <div className="table-actions">
                    {user.status === 'ACTIVE' ? (
                      <button
                        type="button"
                        className="btn btn--danger"
                        onClick={() => handleLock(user.id)}
                        disabled={actionLoading === user.id}
                      >
                        Khóa
                      </button>
                    ) : (
                      <button
                        type="button"
                        className="btn btn--secondary"
                        onClick={() => handleUnlock(user.id)}
                        disabled={actionLoading === user.id}
                      >
                        Mở khóa
                      </button>
                    )}
                    <button
                      type="button"
                      className="btn btn--secondary"
                      onClick={() => startEditRoles(user.id)}
                    >
                      Phân quyền
                    </button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        </div>
      )}
    </div>
  )
}
