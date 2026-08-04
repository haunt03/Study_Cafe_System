import { useEffect, useState } from 'react'
import { fetchMenuItems } from '../api/menu'
import ErrorBanner from '../components/ErrorBanner'
import type { MenuItem } from '../types'

/** Quản lý thực đơn — xem danh sách món (manager) */
export default function MenuPage() {
  const [items, setItems] = useState<MenuItem[]>([])
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let cancelled = false
    fetchMenuItems()
      .then((data) => {
        if (!cancelled) setItems(data)
      })
      .catch((err) => {
        if (!cancelled) {
          setError(err instanceof Error ? err.message : 'Không tải được thực đơn')
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [])

  return (
    <div className="page">
      <header className="page-header">
        <h1>Thực đơn</h1>
        <p>Danh sách món tại chi nhánh</p>
      </header>

      <ErrorBanner message={error} onDismiss={() => setError(null)} />

      {loading ? (
        <p className="muted">Đang tải…</p>
      ) : (
        <div className="menu-table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>Tên</th>
                <th>Giá</th>
                <th>Trạng thái</th>
              </tr>
            </thead>
            <tbody>
              {items.map((item) => (
                <tr key={item.id}>
                  <td>{item.id}</td>
                  <td>{item.name}</td>
                  <td>{Number(item.price).toLocaleString('vi-VN')} ₫</td>
                  <td>
                    {!item.active && <span className="badge badge--muted">Ngưng</span>}
                    {item.soldOut && <span className="badge badge--warn">Hết</span>}
                    {item.active && !item.soldOut && (
                      <span className="badge badge--ok">Đang bán</span>
                    )}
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
