import { apiFetch } from './client'
import type { DashboardSummary } from '../types'

/** Tổng hợp doanh thu và occupancy cho dashboard */
export function fetchDashboardSummary(): Promise<DashboardSummary> {
  return apiFetch<DashboardSummary>('/api/v1/dashboard/summary')
}
