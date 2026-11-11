import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { fetchBookingDetail } from '../api/operations'
import { checkIn } from '../api/visits'
import { useAuth } from '../auth/AuthContext'
import ErrorBanner from '../components/ErrorBanner'
import type { BookingDetail } from '../types'

function formatWhen(iso: string): string {
  return new Date(iso).toLocaleString('vi-VN')
}

/** Chi tiết booking chưa check-in (hoặc đã gắn visit) */
export default function BookingDetailPage() {
  const { bookingId } = useParams()
  const navigate = useNavigate()
  const { hasRole } = useAuth()
  const staff = hasRole('STAFF', 'MANAGER', 'ADMIN')
  const id = Number(bookingId)
  const [detail, setDetail] = useState<BookingDetail | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [working, setWorking] = useState(false)

  useEffect(() => {
    if (!Number.isFinite(id) || id <= 0) {
      setError('Mã booking không hợp lệ')
      setLoading(false)
      return
    }
    setLoading(true)
    fetchBookingDetail(id)
      .then(setDetail)
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được chi tiết đặt chỗ')
      })
      .finally(() => setLoading(false))
  }, [id])

  return (
    <div className="page page--fill">
      <header className="page-header">
        <h1>Chi tiết đặt chỗ — Booking #{id}</h1>
        <p>
          <Link to={staff ? '/orders' : '/booking'}>← Quay lại</Link>
        </p>
      </header>
      <ErrorBanner message={error} onDismiss={() => setError(null)} />
      <div className="scroll-region scroll-region--plain">
      {loading && !detail ? (
        <p className="muted">Đang tải…</p>
      ) : detail ? (
        <div className="detail-grid">
          <section className="pos-panel">
            <h2>Đặt chỗ</h2>
            <p><strong>Mã booking:</strong> #{detail.booking.id}</p>
            <p><strong>Trạng thái:</strong> {detail.booking.status}{detail.booking.prepaid ? ' · đã trả trước' : ' · chưa thanh toán'}</p>
            <p><strong>Bắt đầu:</strong> {formatWhen(detail.booking.startAt)}</p>
            <p><strong>Kết thúc:</strong> {formatWhen(detail.booking.endAt)}</p>
            {detail.comboName && <p><strong>Combo:</strong> {detail.comboName}</p>}
            {detail.items.length > 0 && (
              <ul className="ops-list">
                {detail.items.map((item) => (
                  <li key={`${item.name}-${item.included}`}>
                    {item.name}
                    {item.included ? ' · trong combo' : ` · ${item.price.toLocaleString('vi-VN')} ₫`}
                  </li>
                ))}
              </ul>
            )}
            {detail.visit ? (
              staff ? (
                <p>
                  Đã check-in:{' '}
                  <Link to={`/orders/visits/${detail.visit.id}`}>Visit #{detail.visit.id}</Link>
                </p>
              ) : (
                <p>Đã check-in — visit #{detail.visit.id}</p>
              )
            ) : staff && (detail.booking.status === 'CONFIRMED' || detail.booking.status === 'PENDING') ? (
              <button
                type="button"
                className="btn btn--primary"
                disabled={working}
                onClick={async () => {
                  setWorking(true)
                  setError(null)
                  try {
                    const visit = await checkIn({
                      tableId: detail.booking.tableId,
                      customerId: detail.booking.customerId,
                      bookingId: detail.booking.id,
                    })
                    navigate(`/pos?tableId=${visit.tableId}`)
                  } catch (err) {
                    setError(err instanceof Error ? err.message : 'Check-in thất bại')
                  } finally {
                    setWorking(false)
                  }
                }}
              >
                Check-in ngay
              </button>
            ) : (
              <p className="muted">Chưa check-in. Mang mã #{detail.booking.id} đến quầy.</p>
            )}
          </section>
          <section className="pos-panel">
            <h2>Bàn</h2>
            {detail.table ? (
              <>
                <p><strong>{detail.table.code}</strong> · {detail.table.status}</p>
                <p className="muted">
                  {detail.table.floorName ?? 'Tầng'} · {detail.table.areaName ?? 'Khu'}
                </p>
              </>
            ) : (
              <p>Bàn #{detail.booking.tableId}</p>
            )}
          </section>
          <section className="pos-panel">
            <h2>Khách</h2>
            <p>{detail.customer.email}</p>
            <p className="muted">{detail.customer.phone || 'Không có SĐT'} · {detail.customer.status}</p>
          </section>
        </div>
      ) : null}
      </div>
    </div>
  )
}
