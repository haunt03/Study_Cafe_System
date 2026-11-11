import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { fetchFloorMap } from '../api/facility'
import { useAuth } from '../auth/AuthContext'
import { useBranch } from '../auth/BranchContext'
import ErrorBanner from '../components/ErrorBanner'
import type { Area, CafeTable, FloorMap, TableStatus } from '../types'

const STATUS_LABEL: Record<TableStatus, string> = {
  EMPTY: 'Trống',
  BOOKED: 'Đã đặt',
  CHECKIN: 'Đang học',
  CLEANING: 'Dọn',
  MAINTENANCE: 'Bảo trì',
}

/** Bàn còn nhận khách (walk-in / đặt chỗ) */
function isFree(status: TableStatus): boolean {
  return status === 'EMPTY'
}

function areaTone(area: Area): 'hourly' | 'combo' {
  return area.pricingMode === 'COMBO' ? 'combo' : 'hourly'
}

function pricingLabel(area: Area): string {
  if (area.pricingMode === 'COMBO') {
    return `Combo ${area.comboDurationMinutes}p · ${area.comboPrice?.toLocaleString('vi-VN')}đ`
  }
  return `${area.hourlyRate.toLocaleString('vi-VN')}đ/giờ`
}

function tableClass(table: CafeTable, area: Area, selected: boolean): string {
  const tone = areaTone(area)
  const wide = table.capacity >= 2
  const occupied = !isFree(table.status)
  return [
    'seat',
    wide ? 'seat--wide' : '',
    occupied ? 'seat--taken' : `seat--${tone}`,
    selected ? 'seat--selected' : '',
  ]
    .filter(Boolean)
    .join(' ')
}

function countFree(tables: CafeTable[]): number {
  return tables.filter((t) => isFree(t.status)).length
}

/** Sơ đồ tầng kiểu bản đồ chỗ ngồi: mỗi tầng một khung, khu + bàn trống/đã dùng */
export default function FloorPage() {
  const navigate = useNavigate()
  const { hasRole } = useAuth()
  const { currentBranch } = useBranch()
  const [floors, setFloors] = useState<FloorMap[]>([])
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)
  const [selected, setSelected] = useState<CafeTable | null>(null)

  useEffect(() => {
    let cancelled = false
    fetchFloorMap()
      .then((data) => {
        if (!cancelled) {
          const filtered = currentBranch
            ? data.filter((floor) => floor.branchId === currentBranch.id)
            : data
          setFloors(filtered)
        }
      })
      .catch((err) => {
        if (!cancelled) {
          setError(err instanceof Error ? err.message : 'Không tải được sơ đồ bàn')
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })
    return () => {
      cancelled = true
    }
  }, [currentBranch])

  const selectedArea = useMemo(() => {
    if (!selected) return null
    for (const floor of floors) {
      for (const block of floor.areas) {
        if (block.tables.some((t) => t.id === selected.id)) return block.area
      }
    }
    return null
  }, [floors, selected])

  const handleSelect = (table: CafeTable) => {
    setSelected(table)
  }

  return (
    <div className="page page--fill floor-page">
      <header className="page-header">
        <h1>Sơ đồ bàn</h1>
        <p>Chọn tầng, xem khu còn trống, rồi chọn bàn để tiếp tục.</p>
        {currentBranch && <p className="muted">Chi nhánh: {currentBranch.name}</p>}
      </header>

      <ErrorBanner message={error} onDismiss={() => setError(null)} />

      <div className="seat-legend">
        <span className="seat-legend__item">
          <i className="seat-swatch seat-swatch--hourly" /> Theo giờ
        </span>
        <span className="seat-legend__item">
          <i className="seat-swatch seat-swatch--combo" /> Combo (kèm nước)
        </span>
        <span className="seat-legend__item">
          <i className="seat-swatch seat-swatch--taken" /> Đã dùng / không trống
        </span>
      </div>

      <div className="scroll-region scroll-region--plain">
      {loading ? (
        <p className="muted">Đang tải…</p>
      ) : floors.length === 0 ? (
        <p className="muted">Chưa có tầng nào trong chi nhánh này.</p>
      ) : (
        <div className="floor-list">
          {floors.map((floor) => {
            const allTables = floor.areas.flatMap((a) => a.tables)
            const free = countFree(allTables)
            return (
              <section key={floor.id} className="floor-hall">
                <header className="floor-hall__bar">
                  <div>
                    <h2>{floor.name}</h2>
                    <p className="muted">
                      {floor.areas.length} khu · {free}/{allTables.length} bàn trống
                    </p>
                  </div>
                  <span className={`floor-hall__badge ${free > 0 ? 'is-open' : 'is-full'}`}>
                    {free > 0 ? 'Còn chỗ' : 'Hết chỗ'}
                  </span>
                </header>

                <div className="floor-hall__stage">Khu học tập</div>

                <div className="floor-hall__zones">
                  {floor.areas.map(({ area, tables }) => {
                    const areaFree = countFree(tables)
                    return (
                      <div key={area.id} className={`zone zone--${areaTone(area)}`}>
                        <div className="zone__head">
                          <h3>{area.name}</h3>
                          <p>{pricingLabel(area)}</p>
                          <strong className={areaFree > 0 ? 'zone__stock--ok' : 'zone__stock--full'}>
                            {areaFree > 0 ? `Còn trống ${areaFree}/${tables.length}` : 'Hết chỗ'}
                          </strong>
                        </div>
                        <div className="seat-row">
                          {tables.map((table) => (
                            <button
                              key={table.id}
                              type="button"
                              className={tableClass(table, area, selected?.id === table.id)}
                              onClick={() => handleSelect(table)}
                              title={`${table.code} · ${STATUS_LABEL[table.status]}`}
                            >
                              <span>{table.code}</span>
                              {table.capacity >= 2 && <small>{table.capacity} chỗ</small>}
                            </button>
                          ))}
                        </div>
                      </div>
                    )
                  })}
                </div>
              </section>
            )
          })}
        </div>
      )}
      </div>

      <footer className="seat-footer">
        <p>
          {selected ? (
            <>
              Đã chọn <strong>{selected.code}</strong>
              {selectedArea ? ` · ${selectedArea.name}` : ''} · {STATUS_LABEL[selected.status]}
            </>
          ) : (
            'Vui lòng chọn bàn trên sơ đồ tầng để tiếp tục'
          )}
        </p>
        <button
          type="button"
          className="btn btn--secondary"
          disabled={!selected || !isFree(selected.status)}
          onClick={() => selected && navigate(`/booking?tableId=${selected.id}`)}
        >
          Đặt chỗ
        </button>
        {hasRole('STAFF', 'MANAGER', 'ADMIN') && (
          <button
            type="button"
            className="btn btn--primary"
            disabled={!selected}
            onClick={() => selected && navigate(`/pos?tableId=${selected.id}`)}
          >
            Check-in / POS
          </button>
        )}
      </footer>
    </div>
  )
}
