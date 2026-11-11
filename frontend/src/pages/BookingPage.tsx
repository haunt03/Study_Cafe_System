import { useEffect, useState, type FormEvent } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { confirmBooking, createBooking, listBookings, prepayBooking } from '../api/bookings'
import { fetchTables, quoteTable } from '../api/facility'
import { useAuth } from '../auth/AuthContext'
import { useBranch } from '../auth/BranchContext'
import Dialog from '../components/Dialog'
import ErrorBanner from '../components/ErrorBanner'
import type { Booking, CafeTable, SeatQuote } from '../types'

const DURATIONS = [60, 120, 180, 240]

function pad(n: number): string {
  return String(n).padStart(2, '0')
}

function toInput(date: Date): string {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`
}

function toApi(value: string): string {
  return value.length === 16 ? `${value}:00` : value
}

function money(n: number): string {
  return `${n.toLocaleString('vi-VN')} ₫`
}

/** Đặt chỗ: chọn giờ, xem giá, trả trước hoặc giữ chỗ rồi thanh toán lúc checkout */
export default function BookingPage() {
  const { userId, hasRole } = useAuth()
  const { currentBranch } = useBranch()
  const [params] = useSearchParams()
  const presetTable = Number(params.get('tableId') ?? 0)
  const staff = hasRole('STAFF', 'MANAGER', 'ADMIN')
  const [tables, setTables] = useState<CafeTable[]>([])
  const [tableId, setTableId] = useState<number>(presetTable)
  const [customerId, setCustomerId] = useState(userId ?? 1)
  const [startAt, setStartAt] = useState(() => toInput(new Date()))
  const [duration, setDuration] = useState(120)
  const [endAt, setEndAt] = useState('')
  const [method, setMethod] = useState('TRANSFER')
  const [quote, setQuote] = useState<SeatQuote | null>(null)
  const [mine, setMine] = useState<Booking[]>([])
  const [error, setError] = useState<string | null>(null)
  const [success, setSuccess] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const [formOpen, setFormOpen] = useState(presetTable > 0)

  useEffect(() => {
    if (userId != null) setCustomerId(userId)
  }, [userId])

  useEffect(() => {
    const start = new Date(startAt)
    if (Number.isNaN(start.getTime())) return
    setEndAt(toInput(new Date(start.getTime() + duration * 60_000)))
  }, [startAt, duration])

  const reloadMine = () => {
    if (!customerId) return
    listBookings(staff ? undefined : customerId)
      .then(setMine)
      .catch(() => setMine([]))
  }

  useEffect(() => {
    fetchTables()
      .then((data) => {
        const rows = currentBranch ? data.filter((t) => t.branchId === currentBranch.id) : data
        setTables(rows)
        if (presetTable && rows.some((t) => t.id === presetTable)) {
          setTableId(presetTable)
          return
        }
        const empty = rows.find((t) => t.status === 'EMPTY')
        if (empty) setTableId(empty.id)
        else if (rows.length > 0) setTableId(rows[0].id)
      })
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được bàn')
      })
  }, [presetTable, currentBranch])

  useEffect(() => {
    reloadMine()
  }, [customerId, staff])

  useEffect(() => {
    if (!tableId || !startAt || !endAt) return
    quoteTable(tableId, toApi(startAt), toApi(endAt))
      .then(setQuote)
      .catch(() => setQuote(null))
  }, [tableId, startAt, endAt])

  const submit = async (payNow: boolean) => {
    setError(null)
    setSuccess(null)
    setLoading(true)
    try {
      const booking = await createBooking({
        branchId: currentBranch?.id ?? 1,
        tableId,
        customerId,
        startAt: toApi(startAt),
        endAt: toApi(endAt),
      })
      if (payNow) {
        const payment = await prepayBooking(booking.id, method)
        setSuccess(`Đã giữ bàn #${booking.id} và thanh toán trước ${money(payment.amount)}`)
      } else {
        const confirmed = await confirmBooking(booking.id)
        setSuccess(`Đã giữ chỗ #${confirmed.id} — thanh toán khi checkout`)
      }
      reloadMine()
      setFormOpen(false)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Đặt chỗ thất bại')
    } finally {
      setLoading(false)
    }
  }

  const handleSubmit = (e: FormEvent) => {
    e.preventDefault()
    void submit(true)
  }

  return (
    <div className="page page--fill">
      <header className="page-header page-header--split">
        <div>
          <h1>Đặt chỗ</h1>
          <p>Chọn bàn, thời lượng, xem giá rồi thanh toán trước để giữ chỗ.</p>
        </div>
        <button type="button" className="btn btn--primary" onClick={() => setFormOpen(true)}>
          Đặt chỗ mới
        </button>
      </header>

      {!formOpen && <ErrorBanner message={error} onDismiss={() => setError(null)} />}
      {success && <div className="success-banner">{success}</div>}

      <Dialog
        open={formOpen}
        title="Đặt chỗ mới"
        onClose={() => setFormOpen(false)}
        footer={
          <>
            <button type="button" className="btn btn--secondary" disabled={loading} onClick={() => void submit(false)}>
              Giữ chỗ, trả sau
            </button>
            <button type="submit" form="booking-editor" className="btn btn--primary" disabled={loading}>
              {loading ? 'Đang gửi…' : 'Thanh toán trước và giữ chỗ'}
            </button>
          </>
        }
      >
        <ErrorBanner message={error} onDismiss={() => setError(null)} />
      <form id="booking-editor" className="form" onSubmit={handleSubmit}>
        <label className="field">
          <span>Bàn</span>
          <select value={tableId} onChange={(e) => setTableId(Number(e.target.value))} required>
            {tables.map((t) => (
              <option key={t.id} value={t.id}>
                {t.code}
                {t.areaName ? ` · ${t.areaName}` : ''} — {t.status}
              </option>
            ))}
          </select>
        </label>

        {staff && (
          <label className="field">
            <span>Mã khách</span>
            <input
              type="number"
              min={1}
              value={customerId}
              onChange={(e) => setCustomerId(Number(e.target.value))}
              required
            />
          </label>
        )}

        <label className="field">
          <span>Bắt đầu</span>
          <input type="datetime-local" value={startAt} onChange={(e) => setStartAt(e.target.value)} required />
        </label>

        <div className="chip-row">
          {DURATIONS.map((minutes) => (
            <button
              key={minutes}
              type="button"
              className={`btn ${duration === minutes ? 'btn--primary' : 'btn--secondary'}`}
              onClick={() => setDuration(minutes)}
            >
              {minutes / 60} giờ
            </button>
          ))}
        </div>

        <label className="field">
          <span>Kết thúc</span>
          <input type="datetime-local" value={endAt} onChange={(e) => setEndAt(e.target.value)} required />
        </label>

        {quote && (
          <p className="quote-box">
            {quote.areaName} · {quote.pricingMode === 'COMBO' ? 'Combo' : `${money(quote.hourlyRate)}/giờ`}
            <strong> Phí ngồi {money(quote.seatFee)}</strong>
            <span className="muted"> · {quote.minutes} phút</span>
          </p>
        )}

        <label className="field">
          <span>Thanh toán trước</span>
          <select value={method} onChange={(e) => setMethod(e.target.value)}>
            <option value="TRANSFER">Chuyển khoản</option>
            <option value="CARD">Thẻ</option>
            <option value="CASH">Tiền mặt</option>
          </select>
        </label>

      </form>
      </Dialog>

      <section className="pos-panel page--fill">
        <h2>{staff ? 'Đặt chỗ gần đây' : 'Lịch của tôi'}</h2>
        <div className="scroll-region scroll-region--plain">
        {mine.length === 0 && <p className="muted">Chưa có lịch. Bấm Đặt chỗ mới để giữ bàn.</p>}
        <ul className="ops-list">
          {mine.map((b) => (
            <li key={b.id}>
              <Link to={`/orders/bookings/${b.id}`}>
                #{b.id} · bàn {b.tableId} · {b.status}
              </Link>
              <span>
                {new Date(b.startAt).toLocaleString('vi-VN')} → {new Date(b.endAt).toLocaleString('vi-VN')}
              </span>
            </li>
          ))}
        </ul>
        </div>
      </section>
    </div>
  )
}
