import { useEffect, useState, type FormEvent } from 'react'
import { createBooking } from '../api/bookings'
import { fetchTables } from '../api/facility'
import { useAuth } from '../auth/AuthContext'
import { useBranch } from '../auth/BranchContext'
import ErrorBanner from '../components/ErrorBanner'
import type { CafeTable } from '../types'

/** Form đặt bàn — mặc định customerId = user đang đăng nhập */
export default function BookingPage() {
  const { userId } = useAuth()
  const { currentBranch } = useBranch()
  const [tables, setTables] = useState<CafeTable[]>([])
  const [tableId, setTableId] = useState<number>(0)
  const [customerId, setCustomerId] = useState(userId ?? 1)
  const [startAt, setStartAt] = useState('')
  const [endAt, setEndAt] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [success, setSuccess] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  // Đồng bộ customerId khi session có userId
  useEffect(() => {
    if (userId != null) setCustomerId(userId)
  }, [userId])

  // Lọc bàn theo branch hiện tại
  useEffect(() => {
    fetchTables()
      .then((data) => {
        // Lọc bàn theo branch nếu có branch được chọn
        const filteredTables = currentBranch
          ? data.filter((t) => t.branchId === currentBranch.id)
          : data
        setTables(filteredTables)
        const empty = filteredTables.find((t) => t.status === 'EMPTY')
        if (empty) setTableId(empty.id)
        else if (filteredTables.length > 0) setTableId(filteredTables[0].id)
      })
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được bàn')
      })
  }, [currentBranch])

  /** Gửi yêu cầu tạo booking lên API */
  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    setSuccess(null)
    setLoading(true)
    try {
      const branchId = currentBranch?.id ?? 1
      const booking = await createBooking({
        branchId,
        tableId,
        customerId,
        startAt,
        endAt,
      })
      setSuccess(`Đặt bàn thành công — mã #${booking.id} (${booking.status})`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Đặt bàn thất bại')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="page">
      <header className="page-header">
        <h1>Đặt bàn</h1>
        <p>Chọn bàn và khung giờ cho khách hàng</p>
        {currentBranch && (
          <p className="muted">Chi nhánh: {currentBranch.name}</p>
        )}
      </header>

      <ErrorBanner message={error} onDismiss={() => setError(null)} />
      {success && <div className="success-banner">{success}</div>}

      <form className="form form--narrow" onSubmit={handleSubmit}>
        <label className="field">
          <span>Chi nhánh</span>
          <input
            type="text"
            value={currentBranch?.name ?? 'Tất cả'}
            readOnly
          />
        </label>

        <label className="field">
          <span>Bàn</span>
          <select
            value={tableId}
            onChange={(e) => setTableId(Number(e.target.value))}
            required
          >
            <option value={0}>-- Chọn bàn --</option>
            {tables.map((t) => (
              <option key={t.id} value={t.id}>
                {t.code} — {t.status} ({t.capacity} chỗ)
              </option>
            ))}
          </select>
        </label>

        <label className="field">
          <span>Mã khách hàng (customerId)</span>
          <input
            type="number"
            min={1}
            value={customerId}
            onChange={(e) => setCustomerId(Number(e.target.value))}
            required
          />
        </label>

        <label className="field">
          <span>Bắt đầu</span>
          <input
            type="datetime-local"
            value={startAt}
            onChange={(e) => setStartAt(e.target.value)}
            required
          />
        </label>

        <label className="field">
          <span>Kết thúc</span>
          <input
            type="datetime-local"
            value={endAt}
            onChange={(e) => setEndAt(e.target.value)}
            required
          />
        </label>

        <button type="submit" className="btn btn--primary" disabled={loading}>
          {loading ? 'Đang gửi…' : 'Tạo booking'}
        </button>
      </form>
    </div>
  )
}
