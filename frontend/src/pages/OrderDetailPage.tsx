import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { fetchVisitDetail } from '../api/operations'
import ErrorBanner from '../components/ErrorBanner'
import type { VisitDetail } from '../types'

function formatWhen(iso: string | null | undefined): string {
  if (!iso) return '—'
  return new Date(iso).toLocaleString('vi-VN')
}

function money(n: number): string {
  return n.toLocaleString('vi-VN') + ' ₫'
}

/** Chi tiết visit: bàn, khách, món, thanh toán, kiểm tra phụ kiện */
export default function OrderDetailPage() {
  const { visitId } = useParams()
  const id = Number(visitId)
  const [detail, setDetail] = useState<VisitDetail | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    if (!Number.isFinite(id) || id <= 0) {
      setError('Mã visit không hợp lệ')
      setLoading(false)
      return
    }
    setLoading(true)
    fetchVisitDetail(id)
      .then(setDetail)
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được chi tiết đơn')
      })
      .finally(() => setLoading(false))
  }, [id])

  return (
    <div className="page page--fill">
      <header className="page-header">
        <h1>Chi tiết đơn — Visit #{id}</h1>
        <p>
          <Link to="/orders">← Danh sách đơn</Link>
          {detail?.visit.status === 'ACTIVE' && (
            <>
              {' · '}
              <Link to={`/pos?tableId=${detail.visit.tableId}`}>Mở POS</Link>
            </>
          )}
        </p>
      </header>
      <ErrorBanner message={error} onDismiss={() => setError(null)} />
      <div className="scroll-region scroll-region--plain">
      {loading && !detail ? (
        <p className="muted">Đang tải…</p>
      ) : detail ? (
        <div className="detail-grid">
          <section className="pos-panel">
            <h2>Phiên ngồi</h2>
            <p><strong>Trạng thái:</strong> {detail.visit.status}</p>
            <p><strong>Check-in:</strong> {formatWhen(detail.visit.checkedInAt)}</p>
            <p><strong>Checkout:</strong> {formatWhen(detail.visit.checkedOutAt)}</p>
            {detail.booking && (
              <p>
                <strong>Booking:</strong>{' '}
                <Link to={`/orders/bookings/${detail.booking.id}`}>#{detail.booking.id}</Link>
                {' '}({detail.booking.status})
              </p>
            )}
          </section>
          <section className="pos-panel">
            <h2>Bàn</h2>
            {detail.table ? (
              <>
                <p><strong>{detail.table.code}</strong> · {detail.table.status}</p>
                <p className="muted">
                  {detail.table.floorName ?? 'Tầng'} · {detail.table.areaName ?? 'Khu'} · {detail.table.capacity} chỗ
                </p>
              </>
            ) : (
              <p className="muted">Bàn #{detail.visit.tableId}</p>
            )}
          </section>
          <section className="pos-panel">
            <h2>Khách</h2>
            <p>{detail.customer.email}</p>
            <p className="muted">{detail.customer.phone || 'Không có SĐT'} · {detail.customer.status}</p>
          </section>
          <section className="pos-panel pos-panel--wide">
            <h2>Đơn món</h2>
            {detail.orders.length === 0 && <p className="muted">Chưa có phiếu order</p>}
            {detail.orders.map((ticket) => (
              <div key={ticket.order.id} className="order-ticket-block">
                <p>
                  <strong>Order #{ticket.order.id}</strong> · {ticket.order.status}
                  <span className="muted"> · {formatWhen(ticket.order.createdAt)}</span>
                </p>
                {ticket.items.length === 0 ? (
                  <p className="muted">Không có món</p>
                ) : (
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Món</th>
                        <th>SL</th>
                        <th>Đơn giá</th>
                        <th>Thành tiền</th>
                      </tr>
                    </thead>
                    <tbody>
                      {ticket.items.map((line) => (
                        <tr key={line.id}>
                          <td>{line.menuItemName}</td>
                          <td>{line.quantity}</td>
                          <td>{money(line.unitPrice)}</td>
                          <td>{money(line.lineTotal)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                )}
              </div>
            ))}
          </section>
          <section className="pos-panel">
            <h2>Thanh toán</h2>
            {detail.payments.length === 0 && <p className="muted">Chưa thanh toán</p>}
            <ul className="ops-list">
              {detail.payments.map((p) => (
                <li key={p.id}>
                  <strong>{money(p.amount)}</strong> · {p.method} · {p.status}
                  <span>{formatWhen(p.paidAt)}</span>
                </li>
              ))}
            </ul>
          </section>
          <section className="pos-panel">
            <h2>Kiểm tra phụ kiện</h2>
            {!detail.inspection ? (
              <p className="muted">Chưa có phiếu kiểm tra</p>
            ) : (
              <>
                <p>
                  {detail.inspection.allOk ? (
                    <span className="badge badge--ok">Tất cả OK</span>
                  ) : (
                    <span className="badge badge--warn">Có hỏng</span>
                  )}
                  <span className="muted"> · {formatWhen(detail.inspection.inspectedAt)}</span>
                </p>
                <ul className="inspect-list">
                  {detail.inspection.items.map((item) => (
                    <li key={item.accessoryId}>
                      <span>{item.accessoryName}</span>
                      <span>{item.result}{item.note ? ` — ${item.note}` : ''}</span>
                    </li>
                  ))}
                </ul>
              </>
            )}
          </section>
        </div>
      ) : null}
      </div>
    </div>
  )
}
