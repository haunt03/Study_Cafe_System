import { useEffect, useMemo, useState, type FormEvent } from 'react'
import { createBooking, fetchBookings } from '../api/bookings'
import { fetchTables } from '../api/facility'
import { useAuth } from '../auth/AuthContext'
import { useBranch } from '../auth/BranchContext'
import ErrorBanner from '../components/ErrorBanner'
import type { CafeTable } from '../types'

type Tab = 'create' | 'list'

/** Form đặt bàn — có validation và danh sách booking */
export default function BookingPage() {
  const { userId } = useAuth()
  const { currentBranch } = useBranch()
  const [tab, setTab] = useState<Tab>('create')
  const [tables, setTables] = useState<CafeTable[]>([])
  const [bookings, setBookings] = useState<any[]>([])
  const [tableId, setTableId] = useState<number>(0)
  const [customerId, setCustomerId] = useState(userId ?? 1)
  const [startAt, setStartAt] = useState('')
  const [endAt, setEndAt] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [success, setSuccess] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)
  const [loadingList, setLoadingList] = useState(false)

  // Đồng bộ customerId khi session có userId
  useEffect(() => {
    if (userId != null) setCustomerId(userId)
  }, [userId])

  // Lọc bàn theo branch hiện tại
  useEffect(() => {
    fetchTables()
      .then((data) => {
        const filteredTables = currentBranch
          ? data.filter((t) => t.branchId === currentBranch.id)
          : data
        setTables(filteredTables)
      })
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được bàn')
      })
  }, [currentBranch])

  // Load bookings when switching tab
  useEffect(() => {
    if (tab === 'list') {
      loadBookings()
    }
  }, [tab])

  const loadBookings = async () => {
    setLoadingList(true)
    setError(null)
    try {
      const data = await fetchBookings()
      const filtered = currentBranch
        ? data.filter((b: any) => b.branchId === currentBranch.id)
        : data
      setBookings(filtered)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không tải được danh sách booking')
    } finally {
      setLoadingList(false)
    }
  }

  // Set default start time = now
  useEffect(() => {
    if (!startAt) {
      const now = new Date()
      now.setMinutes(now.getMinutes() - now.getTimezoneOffset())
      setStartAt(now.toISOString().slice(0, 16))
    }
    if (!endAt) {
      const inTwoHours = new Date()
      inTwoHours.setHours(inTwoHours.getHours() + 2)
      inTwoHours.setMinutes(inTwoHours.getMinutes() - inTwoHours.getTimezoneOffset())
      setEndAt(inTwoHours.toISOString().slice(0, 16))
    }
  }, [])

  // Validation
  const validationError = useMemo(() => {
    if (!tableId) return 'Vui lòng chọn bàn'
    if (!customerId || customerId < 1) return 'Mã khách hàng không hợp lệ'
    if (!startAt) return 'Vui lòng chọn thời gian bắt đầu'
    if (!endAt) return 'Vui lòng chọn thời gian kết thúc'
    if (new Date(startAt) >= new Date(endAt)) return 'Thời gian kết thúc phải sau thời gian bắt đầu'
    if (new Date(startAt) < new Date()) return 'Thời gian bắt đầu phải ở tương lai'
    return null
  }, [tableId, customerId, startAt, endAt])

  /** Gửi yêu cầu tạo booking lên API */
  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    if (validationError) {
      setError(validationError)
      return
    }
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
      // Reset form
      setTableId(0)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Đặt bàn thất bại')
    } finally {
      setLoading(false)
    }
  }

  const formatDate = (dateStr: string) => {
    return new Date(dateStr).toLocaleString('vi-VN')
  }

  const tableCode = (id: number) =>
    tables.find((t) => t.id === id)?.code ?? `Bàn #${id}`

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

      {/* Tabs */}
      <div className="page-tabs">
        <button
          type="button"
          className={`tab-btn ${tab === 'create' ? 'tab-btn--active' : ''}`}
          onClick={() => setTab('create')}
        >
          Tạo booking
        </button>
        <button
          type="button"
          className={`tab-btn ${tab === 'list' ? 'tab-btn--active' : ''}`}
          onClick={() => setTab('list')}
        >
          Danh sách ({bookings.length})
        </button>
      </div>

      {tab === 'create' ? (
        <form className="form form--narrow" onSubmit={handleSubmit}>
          <label className="field">
            <span>Chi nhánh</span>
            <input
              type="text"
              value={currentBranch?.name ?? 'Tất cả chi nhánh'}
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

          {validationError && !error && (
            <p className="muted" style={{ color: '#8b3a32' }}>{validationError}</p>
          )}

          <button
            type="submit"
            className="btn btn--primary"
            disabled={loading || !!validationError}
          >
            {loading ? 'Đang gửi…' : 'Tạo booking'}
          </button>
        </form>
      ) : (
        <>
          {loadingList ? (
            <p className="muted">Đang tải…</p>
          ) : bookings.length === 0 ? (
            <p className="muted">Chưa có booking nào</p>
          ) : (
            <table className="data-table">
              <thead>
                <tr>
                  <th>Mã</th>
                  <th>Bàn</th>
                  <th>Khách hàng</th>
                  <th>Bắt đầu</th>
                  <th>Kết thúc</th>
                  <th>Trạng thái</th>
                </tr>
              </thead>
              <tbody>
                {bookings.slice(0, 30).map((b: any) => (
                  <tr key={b.id}>
                    <td>#{b.id}</td>
                    <td>{tableCode(b.tableId)}</td>
                    <td>#{b.customerId}</td>
                    <td>{formatDate(b.startAt)}</td>
                    <td>{formatDate(b.endAt)}</td>
                    <td>
                      <span
                        className={`badge ${
                          b.status === 'CONFIRMED' || b.status === 'ACTIVE'
                            ? 'badge--ok'
                            : b.status === 'COMPLETED'
                              ? 'badge--muted'
                              : 'badge--warn'
                        }`}
                      >
                        {b.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </>
      )}
    </div>
  )
}
