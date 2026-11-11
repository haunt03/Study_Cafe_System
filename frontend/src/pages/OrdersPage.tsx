import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { fetchOperationsBoard } from '../api/operations'
import ErrorBanner from '../components/ErrorBanner'
import type { OperationsBoard } from '../types'

function formatWhen(iso: string): string {
  return new Date(iso).toLocaleString('vi-VN')
}

/** Đơn: chưa tới giờ / đang học / đã checkout trong ngày */
export default function OrdersPage() {
  const [board, setBoard] = useState<OperationsBoard | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  const load = () => {
    setLoading(true)
    fetchOperationsBoard()
      .then(setBoard)
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được danh sách đơn')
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
          <h1>Danh sách đơn</h1>
          <p>Chưa bắt đầu (đặt trước) · Đang học · Đã hoàn thành hôm nay — bấm vào đơn để xem chi tiết</p>
        </div>
        <button type="button" className="btn btn--secondary" onClick={load} disabled={loading}>
          Làm mới
        </button>
      </header>
      <ErrorBanner message={error} onDismiss={() => setError(null)} />
      {loading && !board ? (
        <p className="muted">Đang tải…</p>
      ) : board ? (
        <div className="ops-board ops-board--fill">
          <section className="ops-col">
            <h2>Chưa hoàn thành</h2>
            <p className="muted">Booking đã đặt, chưa tới giờ ngồi</p>
            <div className="scroll-region scroll-region--plain">
            <ul className="ops-list">
              {board.upcoming.length === 0 && <li className="muted">Không có</li>}
              {board.upcoming.map((b) => (
                <li key={b.id}>
                  <Link className="ops-card" to={`/orders/bookings/${b.id}`}>
                    <strong>Booking #{b.id}</strong> bàn {b.tableId} · {b.status}
                    <span>Khách #{b.customerId}</span>
                    <span>{formatWhen(b.startAt)} → {formatWhen(b.endAt)}</span>
                  </Link>
                </li>
              ))}
            </ul>
            </div>
          </section>
          <section className="ops-col">
            <h2>Đang thực hiện</h2>
            <p className="muted">Khách đã check-in, đang tính giờ</p>
            <div className="scroll-region scroll-region--plain">
            <ul className="ops-list">
              {board.inProgress.length === 0 && <li className="muted">Không có</li>}
              {board.inProgress.map((v) => (
                <li key={v.id}>
                  <Link className="ops-card" to={`/orders/visits/${v.id}`}>
                    <strong>Visit #{v.id}</strong> bàn {v.tableId}
                    <span>Khách #{v.customerId}{v.bookingId ? ` · booking #${v.bookingId}` : ''}</span>
                    <span>Check-in {formatWhen(v.checkedInAt)}</span>
                  </Link>
                </li>
              ))}
            </ul>
            </div>
          </section>
          <section className="ops-col">
            <h2>Đã hoàn thành</h2>
            <p className="muted">Checkout trong ngày</p>
            <div className="scroll-region scroll-region--plain">
            <ul className="ops-list">
              {board.completed.length === 0 && <li className="muted">Không có</li>}
              {board.completed.map((v) => (
                <li key={v.id}>
                  <Link className="ops-card" to={`/orders/visits/${v.id}`}>
                    <strong>Visit #{v.id}</strong> bàn {v.tableId} · {v.status}
                    <span>Khách #{v.customerId}</span>
                    {v.checkedOutAt && <span>Checkout {formatWhen(v.checkedOutAt)}</span>}
                  </Link>
                </li>
              ))}
            </ul>
            </div>
          </section>
        </div>
      ) : null}
    </div>
  )
}
