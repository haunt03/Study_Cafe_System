import { useEffect, useState } from 'react'
import { fetchDashboardSummary, fetchProfitReport } from '../api/dashboard'
import { fetchIngredients, updateIngredientCost, type Ingredient } from '../api/inventory'
import Dialog from '../components/Dialog'
import ErrorBanner from '../components/ErrorBanner'
import type { DashboardSummary, ProfitBucket, ProfitReport } from '../types'

function todayInput(): string {
  const now = new Date()
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())}`
}

function daysAgo(days: number): string {
  const date = new Date()
  date.setDate(date.getDate() - days)
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

function money(n: number): string {
  return `${Number(n).toLocaleString('vi-VN')} ₫`
}

function sum(rows: ProfitBucket[], key: 'revenue' | 'profit'): number {
  return rows.reduce((total, row) => total + Number(row[key]), 0)
}

/** Doanh thu, giá vốn và lợi nhuận theo ngày / theo giờ */
export default function DashboardPage() {
  const [summary, setSummary] = useState<DashboardSummary | null>(null)
  const [report, setReport] = useState<ProfitReport | null>(null)
  const [ingredients, setIngredients] = useState<Ingredient[]>([])
  const [costs, setCosts] = useState<Record<number, string>>({})
  const [from, setFrom] = useState(daysAgo(6))
  const [to, setTo] = useState(todayInput())
  const [day, setDay] = useState(todayInput())
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [costsOpen, setCostsOpen] = useState(false)

  const load = () => {
    setLoading(true)
    Promise.all([fetchDashboardSummary(), fetchProfitReport(from, to, day), fetchIngredients()])
      .then(([board, profit, stock]) => {
        setSummary(board)
        setReport(profit)
        setIngredients(stock)
        const next: Record<number, string> = {}
        stock.forEach((item) => {
          next[item.id] = String(item.unitCost ?? 0)
        })
        setCosts(next)
      })
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được báo cáo')
      })
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    load()
  }, [])

  return (
    <div className="page page--fill">
      <header className="page-header page-header--split">
        <div>
          <h1>Doanh thu</h1>
          <p>Tiền thu, giá vốn xuất kho và lợi nhuận theo ngày hoặc theo giờ.</p>
        </div>
        <button type="button" className="btn btn--secondary" onClick={() => setCostsOpen(true)}>
          Giá vốn nguyên liệu
        </button>
      </header>

      <ErrorBanner message={error} onDismiss={() => setError(null)} />

      <form
        className="form form--inline"
        onSubmit={(e) => {
          e.preventDefault()
          load()
        }}
      >
        <label className="field">
          <span>Từ ngày</span>
          <input type="date" value={from} onChange={(e) => setFrom(e.target.value)} required />
        </label>
        <label className="field">
          <span>Đến ngày</span>
          <input type="date" value={to} onChange={(e) => setTo(e.target.value)} required />
        </label>
        <label className="field">
          <span>Xem giờ của ngày</span>
          <input type="date" value={day} onChange={(e) => setDay(e.target.value)} required />
        </label>
        <button type="submit" className="btn btn--primary" disabled={loading}>
          Xem báo cáo
        </button>
      </form>

      <Dialog
        open={costsOpen}
        title="Giá vốn nguyên liệu"
        onClose={() => setCostsOpen(false)}
      >
        <ErrorBanner message={error} onDismiss={() => setError(null)} />
        <p className="muted">Lợi nhuận = doanh thu − giá vốn lúc xuất kho. Đổi giá chỉ áp dụng cho lần bán sau.</p>
        {ingredients.length === 0 && <p className="muted">Chưa có nguyên liệu.</p>}
        <ul className="cost-list">
          {ingredients.map((item) => (
            <li key={item.id}>
              <div>
                <strong>{item.name}</strong>
                <p className="muted">Tồn {item.stockQty} {item.unit}</p>
              </div>
              <label className="field">
                <span>Giá vốn</span>
                <input
                  type="number"
                  min={0}
                  step="0.01"
                  value={costs[item.id] ?? '0'}
                  onChange={(e) => setCosts((prev) => ({ ...prev, [item.id]: e.target.value }))}
                />
              </label>
              <button
                type="button"
                className="btn btn--secondary"
                onClick={async () => {
                  try {
                    const saved = await updateIngredientCost(item.id, Number(costs[item.id] ?? 0))
                    setIngredients((prev) => prev.map((row) => (row.id === saved.id ? saved : row)))
                  } catch (err) {
                    setError(err instanceof Error ? err.message : 'Không lưu được giá vốn')
                  }
                }}
              >
                Lưu
              </button>
            </li>
          ))}
        </ul>
      </Dialog>

      {loading && !report ? (
        <p className="muted">Đang tải…</p>
      ) : (
        <div className="scroll-region scroll-region--plain">
          {summary && (
            <div className="dashboard-grid">
              <div className="stat-block">
                <span className="stat-block__label">Thu hôm nay</span>
                <span className="stat-block__value">{money(summary.revenueToday)}</span>
              </div>
              <div className="stat-block">
                <span className="stat-block__label">Tổng bàn</span>
                <span className="stat-block__value">
                  {Object.values(summary.tableOccupancy).reduce((a, b) => a + b, 0)}
                </span>
              </div>
              {report && (
                <div className="stat-block">
                  <span className="stat-block__label">Lợi nhuận khoảng đã chọn</span>
                  <span className="stat-block__value">{money(sum(report.byDay, 'profit'))}</span>
                </div>
              )}
            </div>
          )}

          {summary && summary.topItems.length > 0 && (
            <section className="pos-panel">
              <h2>Top món bán chạy hôm nay</h2>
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
                    <tr key={item.name}>
                      <td>{idx + 1}</td>
                      <td>{item.name}</td>
                      <td>{item.quantitySold}</td>
                      <td>{money(item.revenue)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </section>
          )}

          {report && (
            <div className="report-grid">
              <section className="pos-panel">
                <h2>Theo ngày</h2>
                <div className="report-scroll">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Ngày</th>
                      <th>Doanh thu</th>
                      <th>Giá vốn</th>
                      <th>Lợi nhuận</th>
                    </tr>
                  </thead>
                  <tbody>
                    {report.byDay.map((row) => (
                      <tr key={row.label}>
                        <td>{row.label}</td>
                        <td>{money(row.revenue)}</td>
                        <td>{money(row.cogs)}</td>
                        <td>{money(row.profit)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
                </div>
              </section>
              <section className="pos-panel">
                <h2>Theo giờ · {report.day}</h2>
                <div className="report-scroll">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Giờ</th>
                      <th>Doanh thu</th>
                      <th>Giá vốn</th>
                      <th>Lợi nhuận</th>
                    </tr>
                  </thead>
                  <tbody>
                    {report.byHour
                      .filter((row) => Number(row.revenue) !== 0 || Number(row.cogs) !== 0)
                      .map((row) => (
                        <tr key={row.label}>
                          <td>{row.label}</td>
                          <td>{money(row.revenue)}</td>
                          <td>{money(row.cogs)}</td>
                          <td>{money(row.profit)}</td>
                        </tr>
                      ))}
                  </tbody>
                </table>
                </div>
                {report.byHour.every((row) => Number(row.revenue) === 0 && Number(row.cogs) === 0) && (
                  <p className="muted">Ngày này chưa có thu hoặc xuất kho.</p>
                )}
              </section>
            </div>
          )}

          {summary && (
            <div className="stat-block">
              <span className="stat-block__label">Bàn theo trạng thái</span>
              <ul className="occupancy-list">
                {Object.entries(summary.tableOccupancy).map(([status, count]) => (
                  <li key={status}>
                    <span>{status}</span>
                    <strong>{count}</strong>
                  </li>
                ))}
              </ul>
            </div>
          )}

        </div>
      )}
    </div>
  )
}
