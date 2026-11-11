import { apiFetch } from './client'
import type { StudyCombo } from '../types'

export function fetchCombos(branchId: number): Promise<StudyCombo[]> {
  return apiFetch<StudyCombo[]>(`/api/v1/combos?branchId=${branchId}`)
}
