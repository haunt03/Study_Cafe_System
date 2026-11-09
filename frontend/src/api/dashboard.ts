import { apiFetch } from './client'
import type { DashboardSummary, ProfitReport } from '../types'

/** Tổng hợp doanh thu và occupancy cho dashboard */
export function fetchDashboardSummary(): Promise<DashboardSummary> {
  return apiFetch<DashboardSummary>('/api/v1/dashboard/summary')
}

export function fetchProfitReport(from: string, to: string, day: string): Promise<ProfitReport> {
  const query = new URLSearchParams({ from, to, day })
  return apiFetch<ProfitReport>(`/api/v1/dashboard/profit?${query}`)
}
