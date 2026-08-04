import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { fetchMenuItems } from '../api/menu'
import {
  addOrderItem,
  confirmOrder,
  createOrder,
  payVisit,
} from '../api/orders'
import { checkIn } from '../api/visits'
import { useAuth } from '../auth/AuthContext'
import ErrorBanner from '../components/ErrorBanner'
import type { MenuItem, OrderItem, OrderTicket, Visit } from '../types'

const DEFAULT_BRANCH = 1

/** POS — check-in → order → thêm món → xác nhận → thanh toán */
export default function PosPage() {
  const { userId } = useAuth()
  const [params] = useSearchParams()
  const initialTableId = Number(params.get('tableId') ?? 0)

  const [tableId, setTableId] = useState(initialTableId || 1)
  // Walk-in/demo: dùng user hiện tại làm customerId (có thể sửa trên form)
  const [customerId, setCustomerId] = useState(userId ?? 1)
  const [bookingId, setBookingId] = useState('')
  const [visit, setVisit] = useState<Visit | null>(null)
  const [order, setOrder] = useState<OrderTicket | null>(null)
  const [menu, setMenu] = useState<MenuItem[]>([])
  const [cart, setCart] = useState<OrderItem[]>([])
  const [selectedItem, setSelectedItem] = useState<number>(0)
  const [quantity, setQuantity] = useState(1)
  const [payMethod, setPayMethod] = useState('CASH')
  const [error, setError] = useState<string | null>(null)
  const [info, setInfo] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (userId != null) setCustomerId(userId)
  }, [userId])

  useEffect(() => {
    fetchMenuItems()
      .then((items) => {
        setMenu(items.filter((i) => i.active && !i.soldOut))
        if (items.length > 0) setSelectedItem(items[0].id)
      })
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được thực đơn')
      })
  }, [])

  /** Bước 1: check-in khách vào bàn */
  const handleCheckIn = async () => {
    setError(null)
    setInfo(null)
    setLoading(true)
    try {
      const payload = {
        tableId,
        customerId,
        ...(bookingId ? { bookingId: Number(bookingId) } : {}),
      }
      const v = await checkIn(payload)
      setVisit(v)
      setInfo(`Check-in thành công — visit #${v.id}`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Check-in thất bại')
    } finally {
      setLoading(false)
    }
  }

  /** Bước 2: tạo order mới cho visit */
  const handleCreateOrder = async () => {
    if (!visit) return
    setError(null)
    setLoading(true)
    try {
      const o = await createOrder({
        visitId: visit.id,
        branchId: DEFAULT_BRANCH,
      })
      setOrder(o)
      setCart([])
      setInfo(`Tạo order #${o.id}`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Tạo order thất bại')
    } finally {
      setLoading(false)
    }
  }

  /** Bước 3: thêm món vào order hiện tại */
  const handleAddItem = async () => {
    if (!order) return
    setError(null)
    setLoading(true)
    try {
      const item = await addOrderItem(order.id, selectedItem, quantity)
      setCart((prev) => [...prev, item])
      setInfo(`Đã thêm món #${item.menuItemId} × ${item.quantity}`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Thêm món thất bại')
    } finally {
      setLoading(false)
    }
  }

  /** Bước 4: xác nhận order trước thanh toán */
  const handleConfirm = async () => {
    if (!order) return
    setError(null)
    setLoading(true)
    try {
      const confirmed = await confirmOrder(order.id)
      setOrder(confirmed)
      setInfo(`Order #${confirmed.id} đã xác nhận (${confirmed.status})`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Xác nhận order thất bại')
    } finally {
      setLoading(false)
    }
  }

  /** Bước 5: thanh toán visit */
  const handlePay = async () => {
    if (!visit) return
    setError(null)
    setLoading(true)
    try {
      const payment = await payVisit(visit.id, payMethod)
      setInfo(
        `Thanh toán thành công — ${payment.amount} (${payment.method}, ${payment.status})`,
      )
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Thanh toán thất bại')
    } finally {
      setLoading(false)
    }
  }

  const menuName = (id: number) => menu.find((m) => m.id === id)?.name ?? `#${id}`

  return (
    <div className="page">
      <header className="page-header">
        <h1>POS</h1>
        <p>Check-in, gọi món và thanh toán</p>
      </header>

      <ErrorBanner message={error} onDismiss={() => setError(null)} />
      {info && <div className="info-banner">{info}</div>}

      <div className="pos-layout">
        <section className="pos-panel">
          <h2>1. Check-in</h2>
          <div className="form form--inline">
            <label className="field">
              <span>Bàn (tableId)</span>
              <input
                type="number"
                min={1}
                value={tableId}
                onChange={(e) => setTableId(Number(e.target.value))}
              />
            </label>
            <label className="field">
              <span>Khách (customerId)</span>
              <input
                type="number"
                min={1}
                value={customerId}
                onChange={(e) => setCustomerId(Number(e.target.value))}
              />
            </label>
            <label className="field">
              <span>Booking (tuỳ chọn)</span>
              <input
                type="number"
                value={bookingId}
                onChange={(e) => setBookingId(e.target.value)}
                placeholder="bookingId"
              />
            </label>
            <button
              type="button"
              className="btn btn--primary"
              onClick={handleCheckIn}
              disabled={loading}
            >
              Check-in
            </button>
          </div>
          {visit && (
            <p className="muted">
              Visit #{visit.id} · bàn {visit.tableId} · {visit.status}
            </p>
          )}
        </section>

        <section className="pos-panel">
          <h2>2. Order</h2>
          <button
            type="button"
            className="btn btn--secondary"
            onClick={handleCreateOrder}
            disabled={!visit || loading}
          >
            Tạo order
          </button>
          {order && (
            <p className="muted">
              Order #{order.id} · {order.status}
            </p>
          )}
        </section>

        <section className="pos-panel">
          <h2>3. Thêm món</h2>
          <div className="form form--inline">
            <label className="field">
              <span>Món</span>
              <select
                value={selectedItem}
                onChange={(e) => setSelectedItem(Number(e.target.value))}
              >
                {menu.map((m) => (
                  <option key={m.id} value={m.id}>
                    {m.name} — {m.price}
                  </option>
                ))}
              </select>
            </label>
            <label className="field field--short">
              <span>SL</span>
              <input
                type="number"
                min={1}
                value={quantity}
                onChange={(e) => setQuantity(Number(e.target.value))}
              />
            </label>
            <button
              type="button"
              className="btn btn--secondary"
              onClick={handleAddItem}
              disabled={!order || loading}
            >
              Thêm
            </button>
          </div>
          {cart.length > 0 && (
            <ul className="cart-list">
              {cart.map((c) => (
                <li key={c.id}>
                  {menuName(c.menuItemId)} × {c.quantity} — {c.unitPrice}
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className="pos-panel">
          <h2>4. Xác nhận &amp; thanh toán</h2>
          <button
            type="button"
            className="btn btn--secondary"
            onClick={handleConfirm}
            disabled={!order || loading}
          >
            Xác nhận order
          </button>
          <div className="form form--inline">
            <label className="field">
              <span>Phương thức</span>
              <select value={payMethod} onChange={(e) => setPayMethod(e.target.value)}>
                <option value="CASH">Tiền mặt</option>
                <option value="CARD">Thẻ</option>
                <option value="TRANSFER">Chuyển khoản</option>
              </select>
            </label>
            <button
              type="button"
              className="btn btn--primary"
              onClick={handlePay}
              disabled={!visit || loading}
            >
              Thanh toán
            </button>
          </div>
        </section>
      </div>
    </div>
  )
}
