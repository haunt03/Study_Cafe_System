import { useEffect, useMemo, useState, type FormEvent } from 'react'
import {
  createArea,
  deleteArea,
  fetchAreas,
  fetchFloors,
  updateArea,
  type AreaPayload,
} from '../api/facility'
import Dialog from '../components/Dialog'
import ErrorBanner from '../components/ErrorBanner'
import type { Area, Floor } from '../types'

const EMPTY_FORM: AreaPayload = {
  branchId: 1,
  floorId: 1,
  name: '',
  description: '',
  pricingMode: 'HOURLY',
  hourlyRate: 25000,
  comboPrice: null,
  comboDurationMinutes: null,
  comboIncludesDrink: false,
  comboDrinkNote: '',
}

function toForm(area: Area): AreaPayload {
  return {
    branchId: area.branchId,
    floorId: area.floorId,
    name: area.name,
    description: area.description ?? '',
    pricingMode: area.pricingMode,
    hourlyRate: Number(area.hourlyRate),
    comboPrice: area.comboPrice == null ? null : Number(area.comboPrice),
    comboDurationMinutes: area.comboDurationMinutes,
    comboIncludesDrink: area.comboIncludesDrink,
    comboDrinkNote: area.comboDrinkNote ?? '',
  }
}

function formatPrice(area: Area): string {
  if (area.pricingMode === 'COMBO') {
    return `Combo ${area.comboDurationMinutes}p · ${Number(area.comboPrice).toLocaleString('vi-VN')}đ`
  }
  return `${Number(area.hourlyRate).toLocaleString('vi-VN')}đ / giờ`
}

/** Admin: CRUD khu vực và setup giá theo giờ / combo */
export default function AreasAdminPage() {
  const [floors, setFloors] = useState<Floor[]>([])
  const [areas, setAreas] = useState<Area[]>([])
  const [form, setForm] = useState<AreaPayload>(EMPTY_FORM)
  const [editingId, setEditingId] = useState<number | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [info, setInfo] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [formOpen, setFormOpen] = useState(false)

  const floorName = useMemo(() => {
    const map = new Map(floors.map((f) => [f.id, f.name]))
    return (id: number) => map.get(id) ?? `Tầng #${id}`
  }, [floors])

  const load = () => {
    setLoading(true)
    Promise.all([fetchFloors(), fetchAreas()])
      .then(([floorList, areaList]) => {
        setFloors(floorList)
        setAreas(areaList)
        setForm((prev) => ({
          ...prev,
          floorId: floorList[0]?.id ?? 1,
        }))
      })
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được khu vực')
      })
      .finally(() => setLoading(false))
  }

  useEffect(() => {
    load()
  }, [])

  const resetForm = () => {
    setEditingId(null)
    setForm({
      ...EMPTY_FORM,
      floorId: floors[0]?.id ?? 1,
    })
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setError(null)
    setInfo(null)
    setSaving(true)
    const payload: AreaPayload = {
      ...form,
      comboPrice: form.pricingMode === 'COMBO' ? Number(form.comboPrice) : null,
      comboDurationMinutes: form.pricingMode === 'COMBO' ? Number(form.comboDurationMinutes) : null,
      comboDrinkNote: form.comboIncludesDrink ? form.comboDrinkNote : null,
    }
    try {
      if (editingId == null) {
        await createArea(payload)
        setInfo('Đã tạo khu vực')
      } else {
        await updateArea(editingId, payload)
        setInfo('Đã cập nhật khu vực và giá')
      }
      setFormOpen(false)
      resetForm()
      load()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Lưu khu vực thất bại')
    } finally {
      setSaving(false)
    }
  }

  const openCreate = () => {
    resetForm()
    setFormOpen(true)
  }

  const handleEdit = (area: Area) => {
    setEditingId(area.id)
    setForm(toForm(area))
    setFormOpen(true)
  }

  const closeEditor = () => {
    setFormOpen(false)
    resetForm()
  }

  const handleDelete = async (area: Area) => {
    if (!window.confirm(`Xóa khu "${area.name}"? Chỉ xóa được khi khu không còn bàn.`)) return
    setError(null)
    try {
      await deleteArea(area.id)
      setInfo('Đã xóa khu vực')
      if (editingId === area.id) closeEditor()
      load()
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Xóa thất bại')
    }
  }

  return (
    <div className="page page--fill">
      <header className="page-header page-header--split">
        <div>
          <h1>Khu vực &amp; giá</h1>
          <p>Admin: tạo / sửa / xóa khu theo tầng và setup giá theo giờ hoặc combo.</p>
        </div>
        <button type="button" className="btn btn--primary" onClick={openCreate}>
          Tạo khu vực
        </button>
      </header>

      {!formOpen && <ErrorBanner message={error} onDismiss={() => setError(null)} />}
      {info && <div className="info-banner">{info}</div>}

      <Dialog
        open={formOpen}
        title={editingId == null ? 'Thêm khu vực' : `Sửa ${form.name || 'khu vực'}`}
        onClose={closeEditor}
        footer={
          <>
            <button type="button" className="btn btn--secondary" onClick={closeEditor}>
              Hủy
            </button>
            <button type="submit" form="area-editor" className="btn btn--primary" disabled={saving}>
              {saving ? 'Đang lưu…' : editingId == null ? 'Tạo khu' : 'Lưu giá'}
            </button>
          </>
        }
      >
        <ErrorBanner message={error} onDismiss={() => setError(null)} />
        <form id="area-editor" className="form" onSubmit={handleSubmit}>

        <label className="field">
          <span>Tầng</span>
          <select
            value={form.floorId}
            onChange={(e) => setForm({ ...form, floorId: Number(e.target.value) })}
            required
          >
            {floors.map((f) => (
              <option key={f.id} value={f.id}>
                {f.name}
              </option>
            ))}
          </select>
        </label>

        <label className="field">
          <span>Tên khu</span>
          <input
            value={form.name}
            onChange={(e) => setForm({ ...form, name: e.target.value })}
            required
          />
        </label>

        <label className="field">
          <span>Mô tả</span>
          <input
            value={form.description}
            onChange={(e) => setForm({ ...form, description: e.target.value })}
          />
        </label>

        <label className="field">
          <span>Kiểu giá</span>
          <select
            value={form.pricingMode}
            onChange={(e) =>
              setForm({
                ...form,
                pricingMode: e.target.value as 'HOURLY' | 'COMBO',
              })
            }
          >
            <option value="HOURLY">Theo giờ</option>
            <option value="COMBO">Combo (giờ + nước)</option>
          </select>
        </label>

        <label className="field">
          <span>{form.pricingMode === 'COMBO' ? 'Giá giờ phụ (quá gói)' : 'Giá / giờ (VNĐ)'}</span>
          <input
            type="number"
            min={0}
            value={form.hourlyRate}
            onChange={(e) => setForm({ ...form, hourlyRate: Number(e.target.value) })}
            required
          />
        </label>

        {form.pricingMode === 'COMBO' && (
          <>
            <label className="field">
              <span>Giá combo (VNĐ)</span>
              <input
                type="number"
                min={0}
                value={form.comboPrice ?? 0}
                onChange={(e) => setForm({ ...form, comboPrice: Number(e.target.value) })}
                required
              />
            </label>
            <label className="field">
              <span>Thời lượng combo (phút)</span>
              <input
                type="number"
                min={1}
                value={form.comboDurationMinutes ?? 120}
                onChange={(e) =>
                  setForm({ ...form, comboDurationMinutes: Number(e.target.value) })
                }
                required
              />
            </label>
            <label className="field field--check">
              <input
                type="checkbox"
                checked={form.comboIncludesDrink}
                onChange={(e) =>
                  setForm({ ...form, comboIncludesDrink: e.target.checked })
                }
              />
              Combo gồm nước
            </label>
            {form.comboIncludesDrink && (
              <label className="field">
                <span>Nước / ghi chú combo</span>
                <input
                  value={form.comboDrinkNote ?? ''}
                  onChange={(e) => setForm({ ...form, comboDrinkNote: e.target.value })}
                />
              </label>
            )}
          </>
        )}

        </form>
      </Dialog>

      {loading ? (
        <p className="muted">Đang tải…</p>
      ) : (
        <div className="scroll-region scroll-region--table">
          <table className="data-table">
            <thead>
              <tr>
                <th>Tầng</th>
                <th>Khu</th>
                <th>Giá</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {areas.length === 0 && (
                <tr>
                  <td colSpan={4} className="muted">Chưa có khu vực. Bấm Tạo khu vực để thêm.</td>
                </tr>
              )}
              {areas.map((area) => (
                <tr key={area.id}>
                  <td>{floorName(area.floorId)}</td>
                  <td>
                    <strong>{area.name}</strong>
                    <div className="muted">{area.description}</div>
                  </td>
                  <td>
                    <span className={`badge ${area.pricingMode === 'COMBO' ? 'badge--warn' : 'badge--ok'}`}>
                      {area.pricingMode}
                    </span>{' '}
                    {formatPrice(area)}
                  </td>
                  <td>
                    <div className="table-actions">
                      <button type="button" className="btn btn--secondary" onClick={() => handleEdit(area)}>
                        Sửa
                      </button>
                      <button type="button" className="btn btn--secondary" onClick={() => handleDelete(area)}>
                        Xóa
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
