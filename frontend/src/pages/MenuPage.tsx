import { useEffect, useState } from 'react'
import {
  createCategory,
  createMenuItem,
  deleteMenuItem,
  fetchCategories,
  fetchMenuItems,
  updateCategory,
  updateMenuItem,
  type MenuCategory,
} from '../api/menu'
import { useBranch } from '../auth/BranchContext'
import Dialog from '../components/Dialog'
import ErrorBanner from '../components/ErrorBanner'
import type { MenuItem } from '../types'

type EditingItem = {
  id?: number
  categoryId: number
  name: string
  price: string
  soldOut: boolean
  active: boolean
  isNew: boolean
}

type EditingCategory = {
  id?: number
  name: string
  sortOrder: string
  isNew: boolean
}

/** Quản lý thực đơn — CRUD cho danh mục và món */
export default function MenuPage() {
  const { currentBranch } = useBranch()
  const [items, setItems] = useState<MenuItem[]>([])
  const [categories, setCategories] = useState<MenuCategory[]>([])
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  // Edit state
  const [editingItem, setEditingItem] = useState<EditingItem | null>(null)
  const [editingCategory, setEditingCategory] = useState<EditingCategory | null>(null)
  const [filter, setFilter] = useState<'all' | 'active' | 'soldOut'>('all')

  // Load data
  useEffect(() => {
    Promise.all([fetchMenuItems(), fetchCategories()])
      .then(([itemsData, categoriesData]) => {
        setItems(itemsData)
        setCategories(categoriesData)
      })
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được thực đơn')
      })
      .finally(() => setLoading(false))
  }, [])

  // Filter items by branch
  const filteredItems = items.filter((item) => {
    if (currentBranch && item.branchId !== currentBranch.id) return false
    if (filter === 'active') return item.active && !item.soldOut
    if (filter === 'soldOut') return item.soldOut
    return item.active
  })

  // Group items by category
  const itemsByCategory = filteredItems.reduce<Record<number, MenuItem[]>>((acc, item) => {
    if (!acc[item.categoryId]) acc[item.categoryId] = []
    acc[item.categoryId].push(item)
    return acc
  }, {})

  // --- Category handlers ---
  const startAddCategory = () => {
    setEditingCategory({ name: '', sortOrder: String(categories.length + 1), isNew: true })
  }

  const startEditCategory = (cat: MenuCategory) => {
    setEditingCategory({ id: cat.id, name: cat.name, sortOrder: String(cat.sortOrder), isNew: false })
  }

  const handleSaveCategory = async () => {
    if (!editingCategory) return
    setSaving(true)
    setError(null)
    try {
      if (editingCategory.isNew) {
        const created = await createCategory({
          branchId: currentBranch?.id ?? 1,
          name: editingCategory.name,
          sortOrder: Number(editingCategory.sortOrder),
        })
        setCategories((prev) => [...prev, created])
      } else {
        const updated = await updateCategory(editingCategory.id!, {
          name: editingCategory.name,
          sortOrder: Number(editingCategory.sortOrder),
        })
        setCategories((prev) => prev.map((c) => (c.id === updated.id ? updated : c)))
      }
      setEditingCategory(null)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Lưu danh mục thất bại')
    } finally {
      setSaving(false)
    }
  }

  // --- Item handlers ---
  const startAddItem = (categoryId: number) => {
    setEditingItem({
      categoryId,
      name: '',
      price: '',
      soldOut: false,
      active: true,
      isNew: true,
    })
  }

  const startEditItem = (item: MenuItem) => {
    setEditingItem({
      id: item.id,
      categoryId: item.categoryId,
      name: item.name,
      price: String(item.price),
      soldOut: item.soldOut,
      active: item.active,
      isNew: false,
    })
  }

  const handleSaveItem = async () => {
    if (!editingItem) return
    setSaving(true)
    setError(null)
    try {
      if (editingItem.isNew) {
        const created = await createMenuItem({
          categoryId: editingItem.categoryId,
          branchId: currentBranch?.id ?? 1,
          name: editingItem.name,
          price: Number(editingItem.price),
          soldOut: editingItem.soldOut,
          active: editingItem.active,
        })
        setItems((prev) => [...prev, created])
      } else {
        const updated = await updateMenuItem(editingItem.id!, {
          categoryId: editingItem.categoryId,
          name: editingItem.name,
          price: Number(editingItem.price),
          soldOut: editingItem.soldOut,
          active: editingItem.active,
        })
        setItems((prev) => prev.map((i) => (i.id === updated.id ? updated : i)))
      }
      setEditingItem(null)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Lưu món thất bại')
    } finally {
      setSaving(false)
    }
  }

  const handleToggleSoldOut = async (item: MenuItem) => {
    try {
      const updated = await updateMenuItem(item.id, { soldOut: !item.soldOut })
      setItems((prev) => prev.map((i) => (i.id === updated.id ? updated : i)))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Cập nhật thất bại')
    }
  }

  const handleToggleActive = async (item: MenuItem) => {
    try {
      const updated = await updateMenuItem(item.id, { active: !item.active })
      setItems((prev) => prev.map((i) => (i.id === updated.id ? updated : i)))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Cập nhật thất bại')
    }
  }

  const handleDelete = async (item: MenuItem) => {
    if (!confirm(`Xóa món "${item.name}"?`)) return
    try {
      await deleteMenuItem(item.id)
      setItems((prev) => prev.filter((i) => i.id !== item.id))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Xóa thất bại')
    }
  }

  const getCategoryName = (categoryId: number) =>
    categories.find((c) => c.id === categoryId)?.name ?? `Danh mục #${categoryId}`

  return (
    <div className="page page--fill">
      <header className="page-header">
        <h1>Thực đơn</h1>
        <p>Quản lý danh mục và món ăn</p>
        {currentBranch && <p className="muted">Chi nhánh: {currentBranch.name}</p>}
      </header>

      {!editingCategory && !editingItem && (
        <ErrorBanner message={error} onDismiss={() => setError(null)} />
      )}

      {loading ? (
        <p className="muted">Đang tải…</p>
      ) : (
        <>
          {/* Toolbar */}
          <div className="page-toolbar">
            <div className="filter-group">
              <label>
                Lọc:
                <select value={filter} onChange={(e) => setFilter(e.target.value as typeof filter)}>
                  <option value="all">Tất cả</option>
                  <option value="active">Đang bán</option>
                  <option value="soldOut">Hết hàng</option>
                </select>
              </label>
            </div>
            <button type="button" className="btn btn--secondary" onClick={startAddCategory}>
              + Danh mục
            </button>
          </div>

          <Dialog
            open={editingCategory != null}
            title={editingCategory?.isNew ? 'Thêm danh mục' : 'Sửa danh mục'}
            onClose={() => setEditingCategory(null)}
            footer={
              <>
                <button type="button" className="btn btn--secondary" onClick={() => setEditingCategory(null)}>
                  Hủy
                </button>
                <button type="submit" form="category-editor" className="btn btn--primary" disabled={saving}>
                  {saving ? 'Đang lưu…' : 'Lưu'}
                </button>
              </>
            }
          >
            <ErrorBanner message={error} onDismiss={() => setError(null)} />
            {editingCategory && (
              <form
                id="category-editor"
                className="form"
                onSubmit={(e) => {
                  e.preventDefault()
                  void handleSaveCategory()
                }}
              >
                <label className="field">
                  <span>Tên</span>
                  <input
                    type="text"
                    value={editingCategory.name}
                    onChange={(e) =>
                      setEditingCategory((prev) => prev && { ...prev, name: e.target.value })
                    }
                    required
                  />
                </label>
                <label className="field">
                  <span>Thứ tự</span>
                  <input
                    type="number"
                    value={editingCategory.sortOrder}
                    onChange={(e) =>
                      setEditingCategory((prev) =>
                        prev && { ...prev, sortOrder: e.target.value }
                      )
                    }
                  />
                </label>
              </form>
            )}
          </Dialog>

          <Dialog
            open={editingItem != null}
            title={
              editingItem
                ? `${editingItem.isNew ? 'Thêm món' : 'Sửa món'} · ${getCategoryName(editingItem.categoryId)}`
                : 'Món'
            }
            onClose={() => setEditingItem(null)}
            footer={
              <>
                <button type="button" className="btn btn--secondary" onClick={() => setEditingItem(null)}>
                  Hủy
                </button>
                <button type="submit" form="item-editor" className="btn btn--primary" disabled={saving}>
                  {saving ? 'Đang lưu…' : 'Lưu'}
                </button>
              </>
            }
          >
            <ErrorBanner message={error} onDismiss={() => setError(null)} />
            {editingItem && (
              <form
                id="item-editor"
                className="form"
                onSubmit={(e) => {
                  e.preventDefault()
                  void handleSaveItem()
                }}
              >
                <label className="field">
                  <span>Tên món</span>
                  <input
                    type="text"
                    value={editingItem.name}
                    onChange={(e) =>
                      setEditingItem((prev) => prev && { ...prev, name: e.target.value })
                    }
                    required
                  />
                </label>
                <label className="field">
                  <span>Giá (đ)</span>
                  <input
                    type="number"
                    value={editingItem.price}
                    onChange={(e) =>
                      setEditingItem((prev) => prev && { ...prev, price: e.target.value })
                    }
                    required
                  />
                </label>
                <label className="field field--check">
                  <input
                    type="checkbox"
                    checked={editingItem.soldOut}
                    onChange={(e) =>
                      setEditingItem((prev) => prev && { ...prev, soldOut: e.target.checked })
                    }
                  />
                  Hết hàng
                </label>
                <label className="field field--check">
                  <input
                    type="checkbox"
                    checked={editingItem.active}
                    onChange={(e) =>
                      setEditingItem((prev) => prev && { ...prev, active: e.target.checked })
                    }
                  />
                  Đang bán
                </label>
              </form>
            )}
          </Dialog>

          <div className="scroll-region scroll-region--plain">
          <div className="menu-categories">
            {categories.filter((cat) => !currentBranch || cat.branchId === currentBranch.id).length === 0 && (
              <p className="muted">Chưa có danh mục. Bấm + Danh mục để thêm.</p>
            )}
            {categories
              .filter((cat) => !currentBranch || cat.branchId === currentBranch.id)
              .map((cat) => (
                <div key={cat.id} className="menu-category">
                  <div className="menu-category__header">
                    <h3>
                      {getCategoryName(cat.id)}
                      <span className="badge">{itemsByCategory[cat.id]?.length ?? 0} món</span>
                    </h3>
                    <div className="menu-category__actions">
                      <button type="button" className="btn btn--small" onClick={() => startEditCategory(cat)}>
                        Sửa
                      </button>
                      <button type="button" className="btn btn--small btn--secondary" onClick={() => startAddItem(cat.id)}>
                        + Món
                      </button>
                    </div>
                  </div>

                  {/* Items table */}
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Tên</th>
                        <th>Giá</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                      </tr>
                    </thead>
                    <tbody>
                      {(itemsByCategory[cat.id] || []).map((item) => (
                        <tr key={item.id}>
                          <td>{item.name}</td>
                          <td>{Number(item.price).toLocaleString('vi-VN')} đ</td>
                          <td>
                            <span className={`badge ${!item.active ? 'badge--muted' : item.soldOut ? 'badge--warn' : 'badge--ok'}`}>
                              {!item.active ? 'Ngưng' : item.soldOut ? 'Hết hàng' : 'Đang bán'}
                            </span>
                          </td>
                          <td>
                            <button type="button" className="btn btn--small" onClick={() => startEditItem(item)}>
                              Sửa
                            </button>
                            <button
                              type="button"
                              className="btn btn--small"
                              onClick={() => handleToggleSoldOut(item)}
                            >
                              {item.soldOut ? 'Còn' : 'Hết'}
                            </button>
                            <button
                              type="button"
                              className="btn btn--small"
                              onClick={() => handleToggleActive(item)}
                            >
                              {item.active ? 'Ngưng' : 'Bán'}
                            </button>
                            <button
                              type="button"
                              className="btn btn--small btn--danger"
                              onClick={() => handleDelete(item)}
                            >
                              Xóa
                            </button>
                          </td>
                        </tr>
                      ))}
                      {(itemsByCategory[cat.id] || []).length === 0 && (
                        <tr>
                          <td colSpan={4} className="muted">
                            Chưa có món trong danh mục này
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
              ))}
          </div>
          </div>
        </>
      )}
    </div>
  )
}
