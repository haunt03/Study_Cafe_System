import { useEffect, useState } from 'react'
import {
  addStock,
  createIngredient,
  fetchIngredients,
  fetchTransactions,
  reduceStock,
  updateIngredient,
  type Ingredient,
  type InventoryTransaction,
} from '../api/inventory'
import { useBranch } from '../auth/BranchContext'
import ErrorBanner from '../components/ErrorBanner'

type Tab = 'stock' | 'history'
type EditingIngredient = {
  id?: number
  name: string
  unit: string
  reorderLevel: string
  isNew: boolean
}
type StockAdjust = {
  ingredientId: number
  type: 'add' | 'reduce'
  qty: string
}

/** Quản lý kho — nguyên liệu, nhập/trừ kho, lịch sử */
export default function InventoryPage() {
  const { currentBranch } = useBranch()
  const [tab, setTab] = useState<Tab>('stock')
  const [ingredients, setIngredients] = useState<Ingredient[]>([])
  const [transactions, setTransactions] = useState<InventoryTransaction[]>([])
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  // Edit state
  const [editing, setEditing] = useState<EditingIngredient | null>(null)
  const [stockAdjust, setStockAdjust] = useState<StockAdjust | null>(null)

  // Load data
  useEffect(() => {
    Promise.all([fetchIngredients(), fetchTransactions()])
      .then(([ingData, txData]) => {
        setIngredients(ingData)
        setTransactions(txData)
      })
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được dữ liệu kho')
      })
      .finally(() => setLoading(false))
  }, [])

  // Filter by branch
  const filteredIngredients = currentBranch
    ? ingredients.filter((i) => i.branchId === currentBranch.id)
    : ingredients

  const filteredTransactions = currentBranch
    ? transactions.filter((t) => {
        const ing = ingredients.find((i) => i.id === t.ingredientId)
        return ing && ing.branchId === currentBranch.id
      })
    : transactions

  // --- Ingredient handlers ---
  const startAdd = () => {
    setEditing({ name: '', unit: 'cái', reorderLevel: '10', isNew: true })
  }

  const startEdit = (ing: Ingredient) => {
    setEditing({
      id: ing.id,
      name: ing.name,
      unit: ing.unit,
      reorderLevel: String(ing.reorderLevel),
      isNew: false,
    })
  }

  const handleSave = async () => {
    if (!editing) return
    setSaving(true)
    setError(null)
    try {
      if (editing.isNew) {
        const created = await createIngredient({
          branchId: currentBranch?.id ?? 1,
          name: editing.name,
          unit: editing.unit,
          stockQty: 0,
          reorderLevel: Number(editing.reorderLevel),
        })
        setIngredients((prev) => [...prev, created])
      } else {
        const updated = await updateIngredient(editing.id!, {
          name: editing.name,
          unit: editing.unit,
          reorderLevel: Number(editing.reorderLevel),
        })
        setIngredients((prev) => prev.map((i) => (i.id === updated.id ? updated : i)))
      }
      setEditing(null)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Lưu thất bại')
    } finally {
      setSaving(false)
    }
  }

  // --- Stock adjust handlers ---
  const startAddStock = (id: number) => {
    setStockAdjust({ ingredientId: id, type: 'add', qty: '' })
  }

  const startReduceStock = (id: number) => {
    setStockAdjust({ ingredientId: id, type: 'reduce', qty: '' })
  }

  const handleStockAdjust = async () => {
    if (!stockAdjust) return
    setSaving(true)
    setError(null)
    try {
      const qty = Number(stockAdjust.qty)
      if (stockAdjust.type === 'add') {
        const updated = await addStock(stockAdjust.ingredientId, qty)
        setIngredients((prev) => prev.map((i) => (i.id === updated.id ? updated : i)))
      } else {
        const updated = await reduceStock(stockAdjust.ingredientId, qty)
        setIngredients((prev) => prev.map((i) => (i.id === updated.id ? updated : i)))
      }
      setStockAdjust(null)
      // Reload transactions
      const txData = await fetchTransactions()
      setTransactions(txData)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Cập nhật kho thất bại')
    } finally {
      setSaving(false)
    }
  }

  const getIngredientName = (id: number) =>
    ingredients.find((i) => i.id === id)?.name ?? `#${id}`

  const formatDate = (dateStr: string) => {
    const d = new Date(dateStr)
    return d.toLocaleString('vi-VN')
  }

  return (
    <div className="page">
      <header className="page-header">
        <h1>Kho nguyên liệu</h1>
        <p>Quản lý tồn kho và công thức</p>
        {currentBranch && <p className="muted">Chi nhánh: {currentBranch.name}</p>}
      </header>

      <ErrorBanner message={error} onDismiss={() => setError(null)} />

      {loading ? (
        <p className="muted">Đang tải…</p>
      ) : (
        <>
          {/* Tabs */}
          <div className="page-tabs">
            <button
              type="button"
              className={`tab-btn ${tab === 'stock' ? 'tab-btn--active' : ''}`}
              onClick={() => setTab('stock')}
            >
              Tồn kho
            </button>
            <button
              type="button"
              className={`tab-btn ${tab === 'history' ? 'tab-btn--active' : ''}`}
              onClick={() => setTab('history')}
            >
              Lịch sử ({filteredTransactions.length})
            </button>
          </div>

          {tab === 'stock' && (
            <>
              {/* Toolbar */}
              <div className="page-toolbar">
                <div className="filter-group" />
                <button type="button" className="btn btn--secondary" onClick={startAdd}>
                  + Nguyên liệu
                </button>
              </div>

              {/* Add/Edit form */}
              {editing && (
                <div className="form-panel">
                  <h3>{editing.isNew ? 'Thêm nguyên liệu' : 'Sửa nguyên liệu'}</h3>
                  <div className="form form--inline">
                    <label className="field">
                      <span>Tên</span>
                      <input
                        type="text"
                        value={editing.name}
                        onChange={(e) =>
                          setEditing((prev) => prev && { ...prev, name: e.target.value })
                        }
                        required
                      />
                    </label>
                    <label className="field field--short">
                      <span>Đơn vị</span>
                      <input
                        type="text"
                        value={editing.unit}
                        onChange={(e) =>
                          setEditing((prev) => prev && { ...prev, unit: e.target.value })
                        }
                      />
                    </label>
                    <label className="field field--short">
                      <span>Tồn tối thiểu</span>
                      <input
                        type="number"
                        value={editing.reorderLevel}
                        onChange={(e) =>
                          setEditing((prev) =>
                            prev && { ...prev, reorderLevel: e.target.value }
                          )
                        }
                      />
                    </label>
                    <button
                      type="button"
                      className="btn btn--primary"
                      onClick={handleSave}
                      disabled={saving}
                    >
                      {saving ? 'Đang lưu…' : 'Lưu'}
                    </button>
                    <button
                      type="button"
                      className="btn btn--ghost"
                      onClick={() => setEditing(null)}
                    >
                      Hủy
                    </button>
                  </div>
                </div>
              )}

              {/* Stock adjust form */}
              {stockAdjust && (
                <div className="form-panel">
                  <h3>{stockAdjust.type === 'add' ? 'Nhập kho' : 'Trừ kho'}</h3>
                  <div className="form form--inline">
                    <label className="field">
                      <span>Nguyên liệu</span>
                      <input
                        type="text"
                        value={getIngredientName(stockAdjust.ingredientId)}
                        readOnly
                      />
                    </label>
                    <label className="field field--short">
                      <span>Số lượng</span>
                      <input
                        type="number"
                        min="1"
                        value={stockAdjust.qty}
                        onChange={(e) =>
                          setStockAdjust((prev) =>
                            prev && { ...prev, qty: e.target.value }
                          )
                        }
                        required
                      />
                    </label>
                    <button
                      type="button"
                      className="btn btn--primary"
                      onClick={handleStockAdjust}
                      disabled={saving}
                    >
                      {saving ? 'Đang xử lý…' : stockAdjust.type === 'add' ? 'Nhập kho' : 'Trừ kho'}
                    </button>
                    <button
                      type="button"
                      className="btn btn--ghost"
                      onClick={() => setStockAdjust(null)}
                    >
                      Hủy
                    </button>
                  </div>
                </div>
              )}

              {/* Ingredients table */}
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Tên</th>
                    <th>Đơn vị</th>
                    <th>Tồn kho</th>
                    <th>Tối thiểu</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredIngredients.map((ing) => {
                    const isLow = ing.stockQty <= ing.reorderLevel
                    return (
                      <tr key={ing.id}>
                        <td>{ing.name}</td>
                        <td>{ing.unit}</td>
                        <td>
                          <strong>{ing.stockQty}</strong>
                        </td>
                        <td>{ing.reorderLevel}</td>
                        <td>
                          {isLow ? (
                            <span className="badge badge--warn">Thấp</span>
                          ) : (
                            <span className="badge badge--ok">OK</span>
                          )}
                        </td>
                        <td>
                          <button
                            type="button"
                            className="btn btn--small btn--secondary"
                            onClick={() => startAddStock(ing.id)}
                          >
                            +
                          </button>
                          <button
                            type="button"
                            className="btn btn--small"
                            onClick={() => startReduceStock(ing.id)}
                          >
                            -
                          </button>
                          <button
                            type="button"
                            className="btn btn--small"
                            onClick={() => startEdit(ing)}
                          >
                            Sửa
                          </button>
                        </td>
                      </tr>
                    )
                  })}
                  {filteredIngredients.length === 0 && (
                    <tr>
                      <td colSpan={6} className="muted">
                        Chưa có nguyên liệu nào
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </>
          )}

          {tab === 'history' && (
            <table className="data-table">
              <thead>
                <tr>
                  <th>Thời gian</th>
                  <th>Nguyên liệu</th>
                  <th>Loại</th>
                  <th>Số lượng</th>
                  <th>Ghi chú</th>
                </tr>
              </thead>
              <tbody>
                {filteredTransactions.slice(0, 50).map((tx) => (
                  <tr key={tx.id}>
                    <td>{formatDate(tx.createdAt)}</td>
                    <td>{getIngredientName(tx.ingredientId)}</td>
                    <td>
                      <span
                        className={`badge ${
                          tx.type === 'IN' ? 'badge--ok' : tx.type === 'OUT' ? 'badge--warn' : 'badge--muted'
                        }`}
                      >
                        {tx.type === 'IN' ? 'Nhập' : tx.type === 'OUT' ? 'Trừ' : 'Điều chỉnh'}
                      </span>
                    </td>
                    <td>
                      <strong>{tx.type === 'OUT' ? '-' : '+'}{tx.qty}</strong>
                    </td>
                    <td className="muted">
                      {tx.refType ? `${tx.refType} #${tx.refId}` : 'Thủ công'}
                    </td>
                  </tr>
                ))}
                {filteredTransactions.length === 0 && (
                  <tr>
                    <td colSpan={5} className="muted">
                      Chưa có giao dịch nào
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          )}
        </>
      )}
    </div>
  )
}
