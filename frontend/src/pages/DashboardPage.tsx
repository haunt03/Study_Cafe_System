import { useEffect, useState } from 'react'
import { fetchDashboardSummary } from '../api/dashboard'
import ErrorBanner from '../components/ErrorBanner'
import type { DashboardSummary } from '../types'

/** Dashboard doanh thu và occupancy */
export default function DashboardPage() {
  const [summary, setSummary] = useState<DashboardSummary | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let cancelled = false
    fetchDashboardSummary()
      .then((data) => {
        if (!cancelled) setSummary(data)
      })
      .catch((err) => {
        if (!cancelled) {
          setError(err instanceof Error ? err.message : 'Không tải được dashboard')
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
        <h1>Dashboard</h1>
        <p>Doanh thu hôm nay và tình trạng bàn</p>
      </header>

      <ErrorBanner message={error} onDismiss={() => setError(null)} />

      {loading ? (
        <p className="muted">Đang tải…</p>
      ) : summary ? (
        <div className="dashboard-grid">
          <div className="stat-block">
            <span className="stat-block__label">Doanh thu hôm nay</span>
            <span className="stat-block__value">
              {Number(summary.revenueToday).toLocaleString('vi-VN')} ₫
            </span>
          </div>

          <div className="stat-block">
            <span className="stat-block__label">Tổng bàn</span>
            <span className="stat-block__value">
              {Object.values(summary.tableOccupancy).reduce((a, b) => a + b, 0)}
            </span>
          </div>

          <div className="stat-block stat-block--wide">
            <span className="stat-block__label">Occupancy theo trạng thái</span>
            <ul className="occupancy-list">
              {Object.entries(summary.tableOccupancy).map(([status, count]) => (
                <li key={status}>
                  <span className={`legend__item legend__item--${status.toLowerCase()}`}>
                    {status}
                  </span>
                  <strong>{count}</strong>
                </li>
              ))}
            </ul>
          </div>

          {summary.topItems.length > 0 && (
            <div className="stat-block stat-block--wide">
              <span className="stat-block__label">Top món bán chạy hôm nay</span>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>#</th>
                    <th>Tên món</th>
                    <th>Đã bán</th>
                    <th>Doanh thu</th>
                  </tr>
                </thead>
                <tbody>
                  {summary.topItems.map((item, idx) => (
                    <tr key={idx}>
                      <td>{idx + 1}</td>
                      <td>{item.name}</td>
                      <td>{item.quantitySold} cái</td>
                      <td>{Number(item.revenue).toLocaleString('vi-VN')} ₫</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {summary.topItems.length === 0 && (
            <div className="stat-block stat-block--wide">
              <span className="stat-block__label">Top món bán chạy hôm nay</span>
              <p className="muted">Chưa có dữ liệu bán hàng hôm nay</p>
            </div>
          )}
        </div>
      ) : null}
    </div>
  )
}
