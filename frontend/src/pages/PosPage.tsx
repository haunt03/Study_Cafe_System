import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { fetchMenuItems } from '../api/menu'
import {
  addOrderItem,
  confirmOrder,
  createOrder,
  payVisit,
} from '../api/orders'
import { fetchTableAccessories, fetchTables } from '../api/facility'
import { checkIn, fetchActiveVisit, fetchVisitBill, submitInspection } from '../api/visits'
import { useAuth } from '../auth/AuthContext'
import ErrorBanner from '../components/ErrorBanner'
import type { Accessory, CafeTable, MenuItem, OrderItem, OrderTicket, Visit, VisitBill } from '../types'

const DEFAULT_BRANCH = 1

/** POS — check-in → order → thêm món → xác nhận → thanh toán */
export default function PosPage() {
  const { userId } = useAuth()
  const [params] = useSearchParams()
  const initialTableId = Number(params.get('tableId') ?? 0)

  const [tableId, setTableId] = useState(initialTableId || 1)
  const [tables, setTables] = useState<CafeTable[]>([])
  const [customerId, setCustomerId] = useState(userId ?? 1)
  const [bookingId, setBookingId] = useState('')
  const [visit, setVisit] = useState<Visit | null>(null)
  const [bill, setBill] = useState<VisitBill | null>(null)
  const [order, setOrder] = useState<OrderTicket | null>(null)
  const [menu, setMenu] = useState<MenuItem[]>([])
  const [cart, setCart] = useState<OrderItem[]>([])
  const [selectedItem, setSelectedItem] = useState<number>(0)
  const [quantity, setQuantity] = useState(1)
  const [payMethod, setPayMethod] = useState('CASH')
  const [accessories, setAccessories] = useState<Accessory[]>([])
  const [checks, setChecks] = useState<Record<number, 'OK' | 'DAMAGED'>>({})
  const [inspected, setInspected] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [info, setInfo] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    fetchTables()
      .then((rows) => {
        setTables(rows)
        if (!initialTableId && rows.length > 0) setTableId(rows[0].id)
      })
      .catch(() => setTables([]))
  }, [initialTableId])

  const loadGear = async (id: number) => {
    const gear = await fetchTableAccessories(id)
    setAccessories(gear)
    const initial: Record<number, 'OK' | 'DAMAGED'> = {}
    gear.forEach((a) => {
      initial[a.id] = 'OK'
    })
    setChecks(initial)
  }

  useEffect(() => {
    if (!tableId) return
    fetchActiveVisit(tableId)
      .then(async (active) => {
        setVisit(active)
        setCustomerId(active.customerId)
        setBookingId(active.bookingId ? String(active.bookingId) : '')
        setBill(await fetchVisitBill(active.id))
        await loadGear(tableId)
      })
      .catch(() => {
        setVisit(null)
        setBill(null)
      })
  }, [tableId])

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
      setInspected(false)
      await loadGear(tableId)
      setBill(await fetchVisitBill(v.id))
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

  /** Bắt buộc kiểm tra đồ dùng trước khi khách checkout */
  const handleInspect = async () => {
    if (!visit) return
    setError(null)
    setLoading(true)
    try {
      const items = accessories.map((a) => ({
        accessoryId: a.id,
        result: checks[a.id] ?? 'OK',
      }))
      const result = await submitInspection(visit.id, userId, items)
      setInspected(true)
      setInfo(
        result.allOk
          ? 'Kiểm tra đồ OK — có thể thanh toán / checkout'
          : 'Có hỏng hóc — bàn sẽ chuyển bảo trì sau checkout',
      )
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Kiểm tra đồ thất bại')
    } finally {
      setLoading(false)
    }
  }

  /** Bước 5: thanh toán visit — chỉ sau khi đã inspect */
  const handlePay = async () => {
    if (!visit) return
    setError(null)
    setLoading(true)
    try {
      const payment = await payVisit(visit.id, payMethod)
      setVisit(null)
      setBill(null)
      setInspected(false)
      setInfo(`Checkout xong — thu thêm ${Number(payment.amount).toLocaleString('vi-VN')} ₫ (${payment.method})`)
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
              <span>Bàn</span>
              <select value={tableId} onChange={(e) => setTableId(Number(e.target.value))}>
                {tables.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.code}{t.areaName ? ` · ${t.areaName}` : ''} — {t.status}
                  </option>
                ))}
              </select>
            </label>
            <label className="field">
              <span>Khách (mã)</span>
              <input
                type="number"
                min={1}
                value={customerId}
                onChange={(e) => setCustomerId(Number(e.target.value))}
              />
            </label>
            <label className="field">
              <span>Mã booking đã trả trước</span>
              <input
                type="number"
                value={bookingId}
                onChange={(e) => setBookingId(e.target.value)}
                placeholder="Để trống nếu walk-in"
              />
            </label>
            <button
              type="button"
              className="btn btn--primary"
              onClick={handleCheckIn}
              disabled={loading || Boolean(visit)}
            >
              {visit ? `Đang ngồi #${visit.id}` : 'Check-in'}
            </button>
          </div>
          {visit && (
            <p className="muted">
              Visit #{visit.id} · bàn {visit.tableId} · {visit.status}
              {visit.bookingId ? ` · booking #${visit.bookingId}` : ''}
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
          <h2>4. Kiểm tra đồ dùng trước checkout</h2>
          <p className="muted">
            Phải tick đủ đèn / ổ điện trước khi khách ra. Phát hiện hỏng lúc này, không để sót sau checkout.
          </p>
          {accessories.length === 0 && visit && (
            <p className="muted">Bàn chưa gắn phụ kiện — vẫn cần bấm lưu phiếu kiểm tra.</p>
          )}
          <ul className="inspect-list">
            {accessories.map((a) => (
              <li key={a.id}>
                <span>
                  {a.name} <em>({a.kind})</em>
                </span>
                <select
                  value={checks[a.id] ?? 'OK'}
                  onChange={(e) =>
                    setChecks((prev) => ({
                      ...prev,
                      [a.id]: e.target.value as 'OK' | 'DAMAGED',
                    }))
                  }
                >
                  <option value="OK">OK</option>
                  <option value="DAMAGED">Hỏng</option>
                </select>
              </li>
            ))}
          </ul>
          <button
            type="button"
            className="btn btn--secondary"
            onClick={handleInspect}
            disabled={!visit || loading || inspected}
          >
            {inspected ? 'Đã kiểm tra' : 'Lưu phiếu kiểm tra'}
          </button>
        </section>

        <section className="pos-panel">
          <h2>5. Checkout</h2>
          {bill && (
            <p>
              Phí ngồi {Number(bill.seatFee).toLocaleString('vi-VN')} ₫
              {' · '}món {Number(bill.foodAmount).toLocaleString('vi-VN')} ₫
              {' · '}đã trả trước {Number(bill.prepaid).toLocaleString('vi-VN')} ₫
              {' · '}
              <strong>còn thu {Number(bill.due).toLocaleString('vi-VN')} ₫</strong>
            </p>
          )}
          <button
            type="button"
            className="btn btn--secondary"
            onClick={async () => {
              if (!visit) return
              try {
                setBill(await fetchVisitBill(visit.id))
              } catch (err) {
                setError(err instanceof Error ? err.message : 'Không tính được hóa đơn')
              }
            }}
            disabled={!visit || loading}
          >
            Tính lại tiền
          </button>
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
              disabled={!visit || !inspected || loading}
            >
              Thanh toán &amp; checkout
            </button>
          </div>
        </section>
      </div>
    </div>
  )
}
