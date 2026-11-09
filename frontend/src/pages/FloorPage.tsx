import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { fetchTables } from '../api/facility'
import { useBranch } from '../auth/BranchContext'
import ErrorBanner from '../components/ErrorBanner'
import type { CafeTable, TableStatus } from '../types'

const STATUS_LABEL: Record<TableStatus, string> = {
  EMPTY: 'Trống',
  BOOKED: 'Đã đặt',
  CHECKIN: 'Đang dùng',
  CLEANING: 'Dọn dẹp',
  MAINTENANCE: 'Bảo trì',
}

/** Màu nền theo trạng thái bàn */
function statusClass(status: TableStatus): string {
  return `table-cell table-cell--${status.toLowerCase()}`
}

/** Sơ đồ bàn — click để mở POS */
export default function FloorPage() {
  const navigate = useNavigate()
  const { currentBranch } = useBranch()
  const [tables, setTables] = useState<CafeTable[]>([])
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let cancelled = false
    setLoading(true)
    fetchTables()
      .then((data) => {
        if (!cancelled) {
          // Lọc bàn theo branch nếu có
          const filtered = currentBranch
            ? data.filter((t) => t.branchId === currentBranch.id)
            : data
          setTables(filtered)
        }
      })
      .catch((err) => {
        if (!cancelled) {
          setError(err instanceof Error ? err.message : 'Không tải được danh sách bàn')
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [currentBranch])

  const handleTableClick = (tableId: number) => {
    navigate(`/pos?tableId=${tableId}`)
  }

  // Đếm bàn theo trạng thái
  const statusCounts = tables.reduce<Record<string, number>>((acc, t) => {
    acc[t.status] = (acc[t.status] || 0) + 1
    return acc
  }, {})

  return (
    <div className="page">
      <header className="page-header">
        <h1>Sơ đồ bàn</h1>
        <p>Chọn bàn để mở POS hoặc xem trạng thái</p>
        {currentBranch && (
          <p className="muted">Chi nhánh: {currentBranch.name}</p>
        )}
      </header>

      <ErrorBanner message={error} onDismiss={() => setError(null)} />

      <div className="legend">
        {(Object.keys(STATUS_LABEL) as TableStatus[]).map((s) => (
          <span key={s} className={`legend__item legend__item--${s.toLowerCase()}`}>
            {STATUS_LABEL[s]} ({statusCounts[s] || 0})
          </span>
        ))}
      </div>

      {loading ? (
        <p className="muted">Đang tải…</p>
      ) : tables.length === 0 ? (
        <p className="muted">Chưa có bàn nào trong chi nhánh này</p>
      ) : (
        <div className="table-grid">
          {tables.map((t) => (
            <button
              key={t.id}
              type="button"
              className={statusClass(t.status)}
              onClick={() => handleTableClick(t.id)}
            >
              <span className="table-cell__code">{t.code}</span>
              <span className="table-cell__meta">
                {t.capacity} chỗ · {STATUS_LABEL[t.status]}
              </span>
            </button>
          ))}
        </div>
      )}
    </div>
  )
}
